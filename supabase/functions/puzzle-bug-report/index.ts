import "jsr:@supabase/functions-js/edge-runtime.d.ts";
import { createClient } from "npm:@supabase/supabase-js@2.49.1";

const ALLOWED_ORIGINS = new Set([
  "https://edgefirst.es",
  "https://www.edgefirst.es",
  "https://androidkantabria-cmd.github.io",
]);

const ALLOWED_REPORT_TYPES = new Set([
  "user_bug",
  "auto_crash",
  "ad_error",
  "network_issue",
  "ui_issue",
]);
const ALLOWED_SEVERITIES = new Set(["low", "medium", "high", "critical"]);
const ALLOWED_PLATFORMS = new Set([
  "android",
  "android_tv",
  "desktop",
  "web",
  "mobile",
  "ios",
  "windows",
  "macos",
  "linux",
]);
const ALLOWED_SCREENS = new Set([
  "android_runtime",
  "admob_interstitial",
  "settings",
  "settings_feedback",
]);

const MAX_BODY_BYTES = 32_768;
const MAX_INT4 = 2_147_483_647;
const MAX_TELEGRAM_CHARS = 3_800;

const IP_BURST_WINDOW_SEC = 60;
const IP_BURST_MAX_HITS = 3;
const IP_HOURLY_WINDOW_SEC = 3_600;
const IP_HOURLY_MAX_HITS = 10;
const GLOBAL_BURST_WINDOW_SEC = 60;
const GLOBAL_BURST_MAX_HITS = 6;
const DEDUP_WINDOW_SEC = 600;
const DEDUP_MAX_HITS = 1;
const TG_GLOBAL_WINDOW_SEC = 300;
const TG_GLOBAL_MAX_HITS = 3;

const APP_VERSION_RE = /^[0-9A-Za-z._+-]{1,24}$/;
const TRIVIAL_PROBE_RE = /^(?:test|probe|ping|hello|hi|asdf|qwerty|abc|xyz|12345?|x+|a+)$/i;

function isTrustedNativeUserAgent(ua: string): boolean {
  return (
    ua.startsWith("EdgeFirstPuzzle/") ||
    ua.startsWith("Dalvik/") ||
    ua.startsWith("Java/")
  );
}

function buildCorsHeaders(origin: string | null): Record<string, string> {
  const headers: Record<string, string> = {
    Vary: "Origin",
  };
  if (origin && ALLOWED_ORIGINS.has(origin)) {
    headers["Access-Control-Allow-Origin"] = origin;
    headers["Access-Control-Allow-Headers"] =
      "authorization, x-client-info, apikey, content-type, x-puzzle-report-key";
    headers["Access-Control-Allow-Methods"] = "POST, OPTIONS";
    headers["Access-Control-Max-Age"] = "86400";
  }
  return headers;
}

function jsonResponse(
  body: unknown,
  status = 200,
  origin: string | null = null,
  extraHeaders: Record<string, string> = {},
): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      ...buildCorsHeaders(origin),
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store",
      "X-Content-Type-Options": "nosniff",
      ...extraHeaders,
    },
  });
}

function constantTimeEqual(a: string, b: string): boolean {
  const enc = new TextEncoder();
  const ab = enc.encode(a);
  const bb = enc.encode(b);
  if (ab.length !== bb.length) return false;
  let diff = 0;
  for (let i = 0; i < ab.length; i++) {
    diff |= ab[i] ^ bb[i];
  }
  return diff === 0;
}

/** Strips NUL bytes, lone UTF-16 surrogates (avoids PostgREST PGRST102), and control chars. */
function sanitizeText(value: unknown, maxCodePoints: number, multiline = false): string {
  if (typeof value !== "string" && typeof value !== "number" && typeof value !== "boolean") {
    return "";
  }
  const raw = String(value).replaceAll("\r\n", "\n").replaceAll("\r", "\n");
  let out = "";
  let codePoints = 0;
  for (let i = 0; i < raw.length && codePoints < maxCodePoints; i++) {
    const code = raw.charCodeAt(i);
    if (code === 0x00 || code === 0x7f || (code < 0x20 && !(multiline && (code === 0x0a || code === 0x09)))) {
      if (!multiline && code < 0x20) {
        out += " ";
        codePoints++;
      }
      continue;
    }
    if (code >= 0xd800 && code <= 0xdbff) {
      if (i + 1 < raw.length) {
        const next = raw.charCodeAt(i + 1);
        if (next >= 0xdc00 && next <= 0xdfff) {
          out += raw[i] + raw[i + 1];
          i++;
          codePoints++;
        }
      }
      continue;
    }
    if (code >= 0xdc00 && code <= 0xdfff) {
      continue;
    }
    out += raw[i];
    codePoints++;
  }
  return multiline ? out.trim() : out.replace(/\s+/g, " ").trim();
}

/** Defangs explicit URLs so attackers cannot inject clickable phishing links into operator Telegram. */
function defangUrls(text: string): string {
  return text
    .replace(/\b(https?|ftp|tg):\/\/([^\s/]+)/gi, (_m, scheme: string, host: string) => {
      return `${scheme}[:]//${host.replaceAll(".", "[.]")}`;
    })
    .replace(/\bwww\.([A-Za-z0-9-]+(?:\.[A-Za-z0-9-]+)+)/gi, (_m, rest: string) => {
      return `www[.]${rest.replaceAll(".", "[.]")}`;
    })
    .replace(/\bt\.me\//gi, "t[.]me/");
}

function escapeHtml(text: string): string {
  return text
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;");
}

/** Truncates already-HTML-escaped plain text without splitting HTML entities or surrogate pairs. */
function truncateEscapedHtml(escaped: string, maxChars: number): string {
  if (maxChars <= 0) return "";
  if (escaped.length <= maxChars) return escaped;
  let cut = escaped.slice(0, maxChars);
  const last = cut.charCodeAt(cut.length - 1);
  if (last >= 0xd800 && last <= 0xdbff) {
    cut = cut.slice(0, -1);
  }
  cut = cut.replace(/&[a-zA-Z0-9#]{0,8}$/, "");
  return cut;
}

function severityIcon(severity: string): string {
  switch (severity) {
    case "critical":
      return "🚨";
    case "high":
      return "⚠️";
    case "low":
      return "ℹ️";
    default:
      return "🐞";
  }
}

function buildSafeTelegramHtml(params: {
  id: number;
  reportType: string;
  severity: string;
  platform: string;
  appVersion: string;
  versionCode: number;
  deviceModel: string;
  osVersion: string;
  screen: string;
  title: string;
  description: string;
  stacktrace: string;
  countryCode: string;
}): string {
  const esc = (s: string, cap: number) => truncateEscapedHtml(escapeHtml(defangUrls(s)), cap);

  const lines: string[] = [
    `${severityIcon(params.severity)} <b>EdgeFirst Puzzle · ${escapeHtml(params.reportType.toUpperCase())}</b> (#${params.id})`,
    `<b>Gravedad:</b> ${escapeHtml(params.severity)} | <b>Plataforma:</b> ${escapeHtml(params.platform)}${
      params.countryCode ? ` | <b>País:</b> ${escapeHtml(params.countryCode)}` : ""
    }`,
    `<b>Versión:</b> ${esc(params.appVersion, 40)} (${params.versionCode})`,
  ];

  if (params.deviceModel || params.osVersion) {
    const dev = [params.deviceModel, params.osVersion].filter(Boolean).join(" · ");
    lines.push(`<b>Dispositivo:</b> ${esc(dev, 200)}`);
  }
  if (params.screen) {
    lines.push(`<b>Pantalla:</b> ${esc(params.screen, 120)}`);
  }

  lines.push("", `<b>Título:</b> ${esc(params.title, 260)}`);

  if (params.description) {
    const descCap = Math.min(900, Math.max(120, MAX_TELEGRAM_CHARS - lines.join("\n").length - 400));
    lines.push(`<b>Detalle:</b> ${esc(params.description, descCap)}`);
  }

  let base = lines.join("\n");

  if (params.stacktrace) {
    const prefix = "\n\n<b>Traza:</b>\n<pre>";
    const suffix = "</pre>";
    const remaining = MAX_TELEGRAM_CHARS - base.length - prefix.length - suffix.length;
    if (remaining >= 40) {
      const safeTrace = truncateEscapedHtml(
        escapeHtml(defangUrls(params.stacktrace)),
        Math.min(1800, remaining),
      );
      if (safeTrace) {
        base += `${prefix}${safeTrace}${suffix}`;
      }
    }
  }

  return base;
}

async function sha256Hex(input: string): Promise<string> {
  const bytes = new TextEncoder().encode(input);
  const digest = await crypto.subtle.digest("SHA-256", bytes);
  return Array.from(new Uint8Array(digest))
    .map((b) => b.toString(16).padStart(2, "0"))
    .join("");
}

async function readBoundedText(
  req: Request,
  maxBytes: number,
): Promise<{ ok: true; text: string } | { ok: false; status: number; error: string }> {
  const clHeader = req.headers.get("content-length");
  if (clHeader !== null) {
    const cl = Number(clHeader);
    if (Number.isFinite(cl) && cl > maxBytes) {
      return { ok: false, status: 413, error: "Payload demasiado grande." };
    }
  }

  if (!req.body) {
    return { ok: true, text: "" };
  }

  const reader = req.body.getReader();
  const chunks: Uint8Array[] = [];
  let total = 0;
  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      if (value) {
        total += value.byteLength;
        if (total > maxBytes) {
          await reader.cancel().catch(() => {});
          return { ok: false, status: 413, error: "Payload demasiado grande." };
        }
        chunks.push(value);
      }
    }
  } catch {
    return { ok: false, status: 400, error: "No se pudo leer el cuerpo de la petición." };
  }

  const merged = new Uint8Array(total);
  let offset = 0;
  for (const chunk of chunks) {
    merged.set(chunk, offset);
    offset += chunk.byteLength;
  }
  return { ok: true, text: new TextDecoder("utf-8", { fatal: false }).decode(merged) };
}

async function checkRateLimit(
  sb: ReturnType<typeof createClient>,
  bucketKey: string,
  windowSeconds: number,
  maxHits: number,
): Promise<{ ok: boolean; allowed: boolean; retryAfter: number }> {
  const { data, error } = await sb.rpc("consume_puzzle_bug_rate_limit", {
    p_bucket_key: bucketKey,
    p_window_seconds: windowSeconds,
    p_max_hits: maxHits,
  });
  if (error || !Array.isArray(data) || data.length === 0) {
    console.error("Rate limit RPC failed:", error?.message ?? "empty result");
    return { ok: false, allowed: false, retryAfter: 30 };
  }
  const row = data[0] as { allowed?: boolean; retry_after_seconds?: number };
  return {
    ok: true,
    allowed: Boolean(row.allowed),
    retryAfter: Math.max(1, Number(row.retry_after_seconds ?? windowSeconds)),
  };
}

async function resolveTelegramConfig(sb: ReturnType<typeof createClient>): Promise<{
  botToken: string;
  chatId: string;
}> {
  let botToken = (Deno.env.get("PUZZLE_TELEGRAM_BOT_TOKEN") ?? "").trim();
  let chatId = (Deno.env.get("PUZZLE_TELEGRAM_CHAT_ID") ?? "").trim();
  if (botToken && chatId) {
    return { botToken, chatId };
  }

  const { data } = await sb
    .from("puzzle_alert_config")
    .select("telegram_bot_token, telegram_chat_id")
    .eq("id", 1)
    .maybeSingle();

  if (!botToken) {
    botToken = String(data?.telegram_bot_token ?? "").trim();
  }
  if (!chatId) {
    chatId = String(data?.telegram_chat_id ?? "").trim();
  }
  return { botToken, chatId };
}

Deno.serve(async (req: Request) => {
  const origin = req.headers.get("origin");
  if (origin !== null && !ALLOWED_ORIGINS.has(origin)) {
    return jsonResponse({ ok: false, error: "Forbidden origin" }, 403, null);
  }

  if (req.method === "OPTIONS") {
    return new Response(null, { status: 204, headers: buildCorsHeaders(origin) });
  }

  if (req.method !== "POST") {
    return jsonResponse({ ok: false, error: "Method not allowed" }, 405, origin);
  }

  // Require either a verified web Origin (WasmJS) or a native EdgeFirst/Android/JVM User-Agent.
  // Blocks automated scanners spoofing browser UAs or using Python/curl without an allowed Origin.
  const userAgent = (req.headers.get("user-agent") ?? "").trim();
  if (origin === null && !isTrustedNativeUserAgent(userAgent)) {
    return jsonResponse({ ok: false, error: "Forbidden client" }, 403, null);
  }

  // Optional shared key enforcement (enable via PUZZLE_REQUIRE_REPORT_KEY=true after client rollout)
  if ((Deno.env.get("PUZZLE_REQUIRE_REPORT_KEY") ?? "").toLowerCase() === "true") {
    const expectedKey = (Deno.env.get("PUZZLE_REPORT_KEY") ?? "").trim();
    const providedKey = (req.headers.get("x-puzzle-report-key") ?? "").trim();
    if (!expectedKey || !providedKey || !constantTimeEqual(providedKey, expectedKey)) {
      return jsonResponse({ ok: false, error: "Unauthorized" }, 401, origin);
    }
  }

  const contentType = (req.headers.get("content-type") ?? "").toLowerCase();
  if (!contentType.includes("application/json")) {
    return jsonResponse({ ok: false, error: "Content-Type debe ser application/json." }, 415, origin);
  }

  const bodyRead = await readBoundedText(req, MAX_BODY_BYTES);
  if (!bodyRead.ok) {
    return jsonResponse({ ok: false, error: bodyRead.error }, bodyRead.status, origin);
  }

  let parsed: unknown;
  try {
    parsed = JSON.parse(bodyRead.text);
  } catch {
    return jsonResponse({ ok: false, error: "JSON inválido." }, 400, origin);
  }

  if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
    return jsonResponse({ ok: false, error: "Se esperaba un objeto JSON." }, 400, origin);
  }

  const body = parsed as Record<string, unknown>;

  const rawType = sanitizeText(body.reportType, 32).toLowerCase();
  const reportType = ALLOWED_REPORT_TYPES.has(rawType) ? rawType : "user_bug";

  const rawSeverity = sanitizeText(
    body.severity ?? (reportType === "auto_crash" ? "critical" : "medium"),
    16,
  ).toLowerCase();
  const severity = ALLOWED_SEVERITIES.has(rawSeverity) ? rawSeverity : "medium";

  const rawPlatform = sanitizeText(body.platform, 32).toLowerCase();
  const platform = ALLOWED_PLATFORMS.has(rawPlatform) ? rawPlatform : "android";

  const rawAppVersion = sanitizeText(body.appVersion, 24);
  const appVersion = APP_VERSION_RE.test(rawAppVersion) ? rawAppVersion : "1.0";

  const versionCodeRaw = Number(body.versionCode ?? 1);
  const versionCode = Number.isFinite(versionCodeRaw)
    ? Math.min(MAX_INT4, Math.max(1, Math.trunc(versionCodeRaw)))
    : 1;

  const deviceModel = sanitizeText(body.deviceModel, 120);
  const osVersion = sanitizeText(body.osVersion, 60);
  const screen = sanitizeText(body.screen, 80).toLowerCase();
  const title = sanitizeText(body.title, 160);
  const description = sanitizeText(body.description, 4000, true);
  const stacktrace = sanitizeText(body.stacktrace, 12000, true);

  if (!ALLOWED_SCREENS.has(screen)) {
    return jsonResponse({ ok: false, error: "Origen de pantalla no válido." }, 400, origin);
  }

  if (reportType === "auto_crash") {
    if (stacktrace.length < 30 || deviceModel.length < 2) {
      return jsonResponse({ ok: false, error: "Datos de crash incompletos." }, 400, origin);
    }
  } else if (reportType === "ad_error") {
    if (
      description.length < 10 ||
      (!description.includes("com.edgefirst.puzzle") && !description.includes("code="))
    ) {
      return jsonResponse({ ok: false, error: "Datos de error de anuncio no válidos." }, 400, origin);
    }
  } else {
    const combined = `${title} ${description}`.trim();
    if (combined.length < 10 || TRIVIAL_PROBE_RE.test(combined)) {
      return jsonResponse(
        { ok: false, error: "Describe brevemente el fallo (mínimo 10 caracteres)." },
        400,
        origin,
      );
    }
  }

  const finalTitle =
    title ||
    (reportType === "auto_crash" ? "Crash inesperado en EdgeFirst Puzzle" : "Reporte de fallo");

  const supabaseUrl = Deno.env.get("SUPABASE_URL")!;
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
  const sb = createClient(supabaseUrl, serviceRoleKey, {
    auth: { persistSession: false, autoRefreshToken: false },
  });

  try {
    const clientIp =
      req.headers.get("cf-connecting-ip")?.trim() ||
      req.headers.get("x-real-ip")?.trim() ||
      req.headers.get("x-forwarded-for")?.split(",")[0]?.trim() ||
      "unknown";
    const countryCode = sanitizeText(req.headers.get("cf-ipcountry") ?? "", 8).toUpperCase();

    const ipHash = (await sha256Hex(`ip:${clientIp}`)).slice(0, 24);
    const dedupHash = (
      await sha256Hex(`dedup:${reportType}|${screen}|${finalTitle.toLowerCase()}|${description.slice(0, 200).toLowerCase()}`)
    ).slice(0, 24);

    const limitChecks = [
      { key: `ip_1m:${ipHash}`, windowSec: IP_BURST_WINDOW_SEC, maxHits: IP_BURST_MAX_HITS },
      { key: `ip_1h:${ipHash}`, windowSec: IP_HOURLY_WINDOW_SEC, maxHits: IP_HOURLY_MAX_HITS },
      { key: "global_1m", windowSec: GLOBAL_BURST_WINDOW_SEC, maxHits: GLOBAL_BURST_MAX_HITS },
      { key: `dedup:${dedupHash}`, windowSec: DEDUP_WINDOW_SEC, maxHits: DEDUP_MAX_HITS },
    ];

    for (const chk of limitChecks) {
      const rl = await checkRateLimit(sb, chk.key, chk.windowSec, chk.maxHits);
      if (!rl.ok) {
        return jsonResponse(
          { ok: false, error: "Servicio temporalmente ocupado. Inténtalo de nuevo." },
          503,
          origin,
          { "Retry-After": String(rl.retryAfter) },
        );
      }
      if (!rl.allowed) {
        return jsonResponse(
          { ok: false, error: "Demasiados reportes en poco tiempo. Inténtalo más tarde." },
          429,
          origin,
          { "Retry-After": String(rl.retryAfter) },
        );
      }
    }

    const { data, error } = await sb
      .from("puzzle_bug_reports")
      .insert({
        report_type: reportType,
        severity,
        platform,
        app_version: appVersion,
        version_code: versionCode,
        device_model: deviceModel,
        os_version: osVersion,
        screen,
        title: finalTitle,
        description,
        stacktrace,
        status: "open",
        telegram_sent: false,
      })
      .select("id, created_at, status")
      .single();

    if (error || !data) {
      console.error("DB insert puzzle_bug_reports failed:", error?.code, error?.message);
      return jsonResponse({ ok: false, error: "No se pudo guardar el reporte." }, 500, origin);
    }

    const { botToken, chatId } = await resolveTelegramConfig(sb);
    let telegramSent = false;
    let telegramNote: string | null = null;

    if (!botToken || !chatId) {
      telegramNote = "Telegram no configurado";
    } else {
      const tgLimit = await checkRateLimit(sb, "tg_global_5m", TG_GLOBAL_WINDOW_SEC, TG_GLOBAL_MAX_HITS);
      if (!tgLimit.ok || !tgLimit.allowed) {
        telegramNote = "Alerta Telegram pausada temporalmente por límite de ráfaga";
      } else {
        const tgText = buildSafeTelegramHtml({
          id: data.id,
          reportType,
          severity,
          platform,
          appVersion,
          versionCode,
          deviceModel,
          osVersion,
          screen,
          title: finalTitle,
          description,
          stacktrace,
          countryCode,
        });

        const controller = new AbortController();
        const timeoutId = setTimeout(() => controller.abort(), 5_000);
        try {
          const tgRes = await fetch(`https://api.telegram.org/bot${botToken}/sendMessage`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            signal: controller.signal,
            body: JSON.stringify({
              chat_id: chatId,
              text: tgText,
              parse_mode: "HTML",
              disable_web_page_preview: true,
              link_preview_options: { is_disabled: true },
            }),
          });

          if (tgRes.ok) {
            telegramSent = true;
            await sb
              .from("puzzle_bug_reports")
              .update({ telegram_sent: true })
              .eq("id", data.id);
          } else {
            const tgErr = await tgRes.text().catch(() => String(tgRes.status));
            console.error("Telegram sendMessage failed:", tgRes.status, tgErr.slice(0, 200));
            telegramNote = `Telegram HTTP ${tgRes.status}`;
          }
        } catch (tgEx) {
          console.error("Telegram fetch error:", (tgEx as Error).message);
          telegramNote = "Error temporal enviando notificación";
        } finally {
          clearTimeout(timeoutId);
        }
      }
    }

    return jsonResponse(
      {
        ok: true,
        bugId: data.id,
        status: data.status,
        createdAt: data.created_at,
        telegramSent,
        telegramNote,
      },
      200,
      origin,
    );
  } catch (err) {
    console.error("Unhandled puzzle-bug-report error:", (err as Error).message);
    return jsonResponse({ ok: false, error: "Error interno procesando el reporte." }, 500, origin);
  }
});
