import { createClient } from "npm:@supabase/supabase-js@2.49.1";

const EXPECTED_PRICE_CENTS = 990;
const MAX_BODY_BYTES = 16 * 1024;
const KEY_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

const ALLOWED_ORIGINS = new Set([
  "https://edgefirst.es",
  "https://www.edgefirst.es",
  "https://androidkantabria-cmd.github.io",
]);

function buildCorsHeaders(origin: string | null): Record<string, string> {
  const headers: Record<string, string> = {
    "Access-Control-Allow-Headers": "content-type, apikey, authorization, x-client-info",
    "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
    "Vary": "Origin",
  };
  if (origin && ALLOWED_ORIGINS.has(origin)) {
    headers["Access-Control-Allow-Origin"] = origin;
  }
  return headers;
}

function jsonResponse(body: unknown, status = 200, origin: string | null = null): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      ...buildCorsHeaders(origin),
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store",
    },
  });
}

function htmlResponse(html: string, status = 200): Response {
  return new Response(html, {
    status,
    headers: {
      "Content-Type": "text/html; charset=utf-8",
      "Cache-Control": "no-store",
      "X-Content-Type-Options": "nosniff",
      "Referrer-Policy": "no-referrer",
      "Content-Security-Policy": "default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; img-src https://edgefirst.es data:;",
    },
  });
}

function escapeHtml(text: string): string {
  return text
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
}

function getClientIp(req: Request): string {
  const raw =
    req.headers.get("cf-connecting-ip") ||
    req.headers.get("x-forwarded-for")?.split(",")[0] ||
    req.headers.get("x-real-ip") ||
    "unknown";
  return raw.trim().slice(0, 64) || "unknown";
}

function isAllowedPostClient(req: Request): boolean {
  const origin = req.headers.get("origin")?.trim() || null;
  if (origin) return ALLOWED_ORIGINS.has(origin);
  const ua = req.headers.get("user-agent")?.trim() || "";
  return (
    ua.startsWith("EdgeFirstPuzzle/") ||
    ua.startsWith("Java/") ||
    ua.includes("Dalvik/")
  );
}

function cleanDeviceId(raw: unknown): string {
  const s = typeof raw === "string" ? raw.trim() : "";
  return /^[A-Za-z0-9_-]{8,128}$/.test(s) ? s : "";
}

function cleanSessionId(raw: unknown): string {
  const s = typeof raw === "string" ? raw.trim() : "";
  return /^cs_(?:test_|live_)[A-Za-z0-9_]{12,180}$/.test(s) ? s : "";
}

function cleanLicenseKey(raw: unknown): string {
  if (typeof raw !== "string") return "";
  const norm = raw
    .trim()
    .toUpperCase()
    .replace(/[–—−\s]+/g, "-");
  return /^PUZ-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}$/.test(norm) ? norm : "";
}

function cleanEmail(raw: unknown): string {
  if (typeof raw !== "string") return "";
  const norm = raw.trim().toLowerCase();
  if (norm.length < 5 || norm.length > 160) return "";
  return /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(norm) ? norm : "";
}

function cleanText(raw: unknown, maxLen: number): string {
  if (typeof raw !== "string") return "";
  return raw.replace(/[\u0000-\u001F\u007F]/g, " ").trim().slice(0, maxLen);
}

function maskEmail(email: string | null | undefined): string {
  const e = (email || "").trim().toLowerCase();
  const at = e.indexOf("@");
  if (at <= 1) return "";
  const local = e.slice(0, at);
  const domain = e.slice(at + 1);
  return `${local.slice(0, 2)}***@${domain}`;
}

function generateLicenseKey(): string {
  const bytes = new Uint8Array(12);
  crypto.getRandomValues(bytes);
  const chars: string[] = [];
  for (let i = 0; i < 12; i++) {
    chars.push(KEY_ALPHABET[bytes[i] % KEY_ALPHABET.length]);
  }
  return `PUZ-${chars.slice(0, 4).join("")}-${chars.slice(4, 8).join("")}-${chars.slice(8, 12).join("")}`;
}

async function readBodyLimited(req: Request, maxBytes: number): Promise<string | null> {
  const contentLength = Number(req.headers.get("content-length") || "0");
  if (Number.isFinite(contentLength) && contentLength > maxBytes) return null;
  if (!req.body) return "";
  const reader = req.body.getReader();
  const chunks: Uint8Array[] = [];
  let total = 0;
  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      if (!value) continue;
      total += value.byteLength;
      if (total > maxBytes) {
        try { await reader.cancel(); } catch { /* ignore */ }
        return null;
      }
      chunks.push(value);
    }
  } finally {
    reader.releaseLock();
  }
  const merged = new Uint8Array(total);
  let offset = 0;
  for (const c of chunks) {
    merged.set(c, offset);
    offset += c.byteLength;
  }
  return new TextDecoder().decode(merged);
}

function createServiceClient() {
  const supabaseUrl = Deno.env.get("SUPABASE_URL")!;
  const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
  return createClient(supabaseUrl, serviceKey, {
    auth: { persistSession: false, autoRefreshToken: false },
  });
}

async function consumeRateLimit(
  sb: ReturnType<typeof createServiceClient>,
  bucketKey: string,
  windowSeconds: number,
  maxHits: number
): Promise<boolean> {
  const { data, error } = await sb.rpc("consume_puzzle_bug_rate_limit", {
    p_bucket_key: bucketKey,
    p_window_seconds: windowSeconds,
    p_max_hits: maxHits,
  });
  if (error) return true;
  const row = Array.isArray(data) ? data[0] : data;
  return row?.allowed !== false;
}

async function stripeGetSession(sessionId: string, stripeKey: string) {
  const resp = await fetch(
    `https://api.stripe.com/v1/checkout/sessions/${encodeURIComponent(sessionId)}`,
    {
      method: "GET",
      headers: { Authorization: `Bearer ${stripeKey}` },
    }
  );
  const data = await resp.json().catch(() => ({}));
  return { ok: resp.ok, status: resp.status, data };
}

interface LicenseRow {
  id: number;
  license_key: string;
  stripe_session_id: string | null;
  customer_email: string | null;
  status: string;
  max_activations: number;
  plan: string;
}

async function activateDeviceForLicense(
  sb: ReturnType<typeof createServiceClient>,
  license: LicenseRow,
  deviceId: string,
  osName: string,
  deviceLabel: string,
  appVersion: string
) {
  const { data, error } = await sb.rpc("activate_puzzle_desktop_device", {
    p_license_id: license.id,
    p_device_id: deviceId,
    p_os_name: osName,
    p_device_label: deviceLabel,
    p_app_version: appVersion,
  });
  if (error) {
    return {
      ok: false,
      errorCode: "DB_ERROR",
      activeDevices: 0,
      maxActivations: license.max_activations,
      licenseStatus: license.status,
    };
  }
  const row = Array.isArray(data) ? data[0] : data;
  return {
    ok: Boolean(row?.ok),
    errorCode: String(row?.error_code || ""),
    activeDevices: Number(row?.active_devices || 0),
    maxActivations: Number(row?.max_activations || license.max_activations),
    licenseStatus: String(row?.license_status || license.status),
  };
}

async function fulfillStripeSession(
  sb: ReturnType<typeof createServiceClient>,
  stripeKey: string,
  sessionId: string,
  callerDeviceId = "",
  osName = "",
  deviceLabel = "",
  appVersion = ""
): Promise<{
  state: "active" | "pending" | "cancelled" | "inactive" | "invalid";
  license?: LicenseRow;
  activation?: {
    ok: boolean;
    errorCode: string;
    activeDevices: number;
    maxActivations: number;
    licenseStatus: string;
  };
  error?: string;
}> {
  // 1. Check if license was already minted for this session
  const { data: existingLic } = await sb
    .from("puzzle_desktop_licenses")
    .select("id, license_key, stripe_session_id, customer_email, status, max_activations, plan")
    .eq("stripe_session_id", sessionId)
    .maybeSingle();

  let license = existingLic as LicenseRow | null;

  // 2. Otherwise verify directly with Stripe API (works even before webhook arrives!)
  if (!license) {
    if (!stripeKey.startsWith("sk_")) {
      return { state: "invalid", error: "Stripe no está configurado." };
    }
    const res = await stripeGetSession(sessionId, stripeKey);
    if (!res.ok || !res.data?.id) {
      return { state: "invalid", error: "Sesión de pago no encontrada en Stripe." };
    }

    const session = res.data;
    if (
      String(session.metadata?.app || "") !== "edgefirst_puzzle" ||
      String(session.metadata?.product || "") !== "desktop_pro_lifetime"
    ) {
      return { state: "invalid", error: "Esta sesión de pago no pertenece a EdgeFirst Puzzle." };
    }

    const sessionStatus = String(session.status || "");
    const paymentStatus = String(session.payment_status || "");

    if (sessionStatus === "expired") {
      await sb
        .from("puzzle_stripe_sessions")
        .update({ status: "expired", updated_at: new Date().toISOString() })
        .eq("stripe_session_id", sessionId);
      return { state: "cancelled", error: "La sesión de pago caducó." };
    }

    if (paymentStatus !== "paid" && paymentStatus !== "no_payment_required") {
      return { state: "pending" };
    }

    const amountTotal = Number(session.amount_total ?? 0);
    const currency = String(session.currency || "eur").toLowerCase();
    // Allow promo-code discounts (no_payment_required or discounted EUR) while blocking wrong-currency tampering
    if (currency !== "eur" || (paymentStatus === "paid" && amountTotal <= 0 && amountTotal !== EXPECTED_PRICE_CENTS)) {
      return { state: "invalid", error: "Importe o divisa no válidos." };
    }

    const customerEmail =
      String(session.customer_details?.email || session.customer_email || "")
        .trim()
        .toLowerCase() || null;
    const customerName = cleanText(session.customer_details?.name || "", 120);
    const paymentIntentId = typeof session.payment_intent === "string" ? session.payment_intent : null;
    const customerId = typeof session.customer === "string" ? session.customer : null;

    // Insert idempotently (handle race with webhook via 23505)
    let minted: LicenseRow | null = null;
    for (let attempt = 0; attempt < 4; attempt++) {
      const candidateKey = generateLicenseKey();
      const { data: inserted, error: insErr } = await sb
        .from("puzzle_desktop_licenses")
        .insert({
          license_key: candidateKey,
          stripe_session_id: sessionId,
          stripe_payment_intent_id: paymentIntentId,
          stripe_customer_id: customerId,
          customer_email: customerEmail,
          customer_name: customerName,
          amount_cents: Number.isFinite(amountTotal) ? amountTotal : EXPECTED_PRICE_CENTS,
          currency,
          plan: "DESKTOP_PRO_LIFETIME",
          status: "active",
          max_activations: 3,
          livemode: Boolean(session.livemode),
          issued_by: "stripe_session_verify",
        })
        .select("id, license_key, stripe_session_id, customer_email, status, max_activations, plan")
        .single();

      if (!insErr && inserted) {
        minted = inserted as LicenseRow;
        break;
      }
      if (insErr?.code === "23505") {
        // Either stripe_session_id already won the race, or (vanishingly rare) key collision
        const { data: raced } = await sb
          .from("puzzle_desktop_licenses")
          .select("id, license_key, stripe_session_id, customer_email, status, max_activations, plan")
          .eq("stripe_session_id", sessionId)
          .maybeSingle();
        if (raced) {
          minted = raced as LicenseRow;
          break;
        }
        continue;
      }
      return { state: "invalid", error: "No se pudo registrar la licencia." };
    }

    if (!minted) {
      return { state: "invalid", error: "No se pudo generar la licencia." };
    }
    license = minted;

    const metaDeviceId = cleanDeviceId(session.metadata?.device_id || session.client_reference_id);
    const metaOs = cleanText(session.metadata?.os_name, 64);
    const metaLabel = cleanText(session.metadata?.device_label, 80);
    const metaVer = cleanText(session.metadata?.app_version, 24);

    await sb.from("puzzle_stripe_sessions").upsert(
      {
        stripe_session_id: sessionId,
        device_id: metaDeviceId || callerDeviceId || "web_unknown",
        os_name: metaOs || osName,
        device_label: metaLabel || deviceLabel,
        app_version: metaVer || appVersion,
        status: "completed",
        license_key: license.license_key,
        livemode: Boolean(session.livemode),
        updated_at: new Date().toISOString(),
      },
      { onConflict: "stripe_session_id" }
    );

    if (metaDeviceId && !metaDeviceId.startsWith("web_")) {
      await activateDeviceForLicense(
        sb,
        license,
        metaDeviceId,
        metaOs || osName,
        metaLabel || deviceLabel,
        metaVer || appVersion
      );
    }
  }

  if (license.status !== "active") {
    return {
      state: "inactive",
      license,
      error:
        license.status === "refunded"
          ? "Esta compra fue reembolsada y la licencia está desactivada."
          : "Esta licencia fue revocada.",
    };
  }

  if (callerDeviceId && !callerDeviceId.startsWith("web_")) {
    const act = await activateDeviceForLicense(sb, license, callerDeviceId, osName, deviceLabel, appVersion);
    return { state: "active", license, activation: act };
  }

  return { state: "active", license };
}

function cleanReturnTo(raw: string | null): string {
  if (!raw) return "";
  const trimmed = raw.trim();
  if (
    trimmed.startsWith("https://edgefirst.es/") ||
    trimmed.startsWith("https://www.edgefirst.es/") ||
    trimmed.startsWith("https://androidkantabria-cmd.github.io/edgefirst-puzzle/")
  ) {
    return trimmed.split("#")[0].slice(0, 220);
  }
  return "";
}

function renderReturnHtml(params: {
  ok: boolean;
  title: string;
  subtitle: string;
  licenseKey?: string;
  emailMasked?: string;
  returnAppUrl?: string;
}): string {
  const safeTitle = escapeHtml(params.title);
  const safeSub = escapeHtml(params.subtitle);
  const safeKey = params.licenseKey ? escapeHtml(params.licenseKey) : "";
  const safeEmail = params.emailMasked ? escapeHtml(params.emailMasked) : "";
  const safeReturnApp = params.returnAppUrl ? escapeHtml(params.returnAppUrl) : "";
  const accent = params.ok ? "#34d399" : "#f59e0b";

  return `<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>${safeTitle} · EdgeFirst Puzzle Pro</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      min-height: 100vh;
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Inter, sans-serif;
      background: radial-gradient(circle at 20% 15%, rgba(232,192,120,0.16), transparent 45%),
                  linear-gradient(180deg, #132038 0%, #0b1220 70%);
      color: #f8fafc;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 24px 16px;
    }
    .card {
      width: 100%;
      max-width: 540px;
      background: #101b33;
      border: 1px solid rgba(232,192,120,0.3);
      border-radius: 24px;
      padding: 32px 28px;
      box-shadow: 0 24px 64px rgba(0,0,0,0.45);
      text-align: center;
    }
    .badge {
      display: inline-block;
      padding: 6px 14px;
      border-radius: 999px;
      font-size: 0.8rem;
      font-weight: 800;
      color: ${accent};
      background: rgba(52,211,153,0.12);
      border: 1px solid ${accent};
      margin-bottom: 16px;
    }
    h1 { font-size: 1.65rem; color: #fde68a; margin-bottom: 10px; }
    p { color: #cbd5e1; font-size: 0.96rem; line-height: 1.55; margin-bottom: 16px; }
    .key-box {
      background: #0b1220;
      border: 1.5px solid rgba(232,192,120,0.55);
      border-radius: 16px;
      padding: 18px 14px;
      margin: 18px 0;
    }
    .key-label { font-size: 0.78rem; color: #94a3b8; text-transform: uppercase; letter-spacing: 0.08em; margin-bottom: 6px; }
    .key-val { font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; font-size: 1.45rem; font-weight: 800; letter-spacing: 0.1em; color: #fde68a; word-break: break-all; }
    .btn {
      display: inline-flex; align-items: center; justify-content: center; gap: 8px;
      padding: 12px 22px; border-radius: 12px; border: 0; cursor: pointer;
      font-weight: 800; font-size: 0.95rem; text-decoration: none;
      background: linear-gradient(135deg, #fde68a, #e8c078); color: #241805;
      margin: 6px;
    }
    .btn-sec {
      background: #1a2844; color: #f8fafc; border: 1px solid rgba(232,192,120,0.3);
    }
    .note { font-size: 0.84rem; color: #94a3b8; margin-top: 14px; }
  </style>
</head>
<body>
  <div class="card">
    <div class="badge">${params.ok ? "PAGO CONFIRMADO · PC Y MAC" : "EDGEFIRST PUZZLE PRO"}</div>
    <h1>${safeTitle}</h1>
    <p>${safeSub}</p>
    ${safeKey ? `
      <div class="key-box">
        <div class="key-label">Tu clave de licencia (Windows y Mac · hasta 3 equipos)</div>
        <div class="key-val" id="licenseKey" data-key="${safeKey}">${safeKey}</div>
      </div>
      <button type="button" class="btn" id="copyBtn" onclick="copyLicenseKey()">Copiar clave de licencia</button>
    ` : ""}
    ${safeReturnApp ? `<a class="btn" href="${safeReturnApp}">Volver a EdgeFirst Puzzle (Activar ahora)</a>` : ""}
    <a class="btn btn-sec" href="https://edgefirst.es/">Ir a edgefirst.es</a>
    ${safeEmail ? `<div class="note">Email asociado: ${safeEmail} · Guarda esta clave por si cambias de ordenador.</div>` : ""}
    <div class="note">Ya puedes volver a <strong>EdgeFirst Puzzle</strong> en tu Windows o Mac: la edición Premium se activará automáticamente en unos segundos (o pulsa <em>Ya tengo licencia</em> y pega la clave).</div>
  </div>
  <script>
    function copyLicenseKey() {
      var el = document.getElementById("licenseKey");
      var btn = document.getElementById("copyBtn");
      if (!el) return;
      var key = el.getAttribute("data-key") || "";
      if (navigator.clipboard && key) {
        navigator.clipboard.writeText(key).then(function() {
          if (btn) btn.textContent = "Clave copiada";
        });
      }
    }
  </script>
</body>
</html>`;
}

Deno.serve(async (req: Request) => {
  const origin = req.headers.get("origin")?.trim() || null;

  if (req.method === "OPTIONS") {
    if (origin && !ALLOWED_ORIGINS.has(origin)) {
      return new Response(null, { status: 403 });
    }
    return new Response(null, { status: 204, headers: buildCorsHeaders(origin) });
  }

  const sb = createServiceClient();
  const stripeKey =
    Deno.env.get("PUZZLE_STRIPE_API_KEY")?.trim() ||
    Deno.env.get("STRIPE_API_KEY")?.trim() ||
    "";

  if (req.method === "GET") {
    const url = new URL(req.url);
    const action = (url.searchParams.get("action") || "").trim();
    const sessionId = cleanSessionId(url.searchParams.get("session_id"));
    const returnTo = cleanReturnTo(url.searchParams.get("return_to"));

    if (action === "stripe_cancel") {
      if (sessionId) {
        await sb
          .from("puzzle_stripe_sessions")
          .update({ status: "cancelled", updated_at: new Date().toISOString() })
          .eq("stripe_session_id", sessionId)
          .eq("status", "pending");
      }
      return htmlResponse(
        renderReturnHtml({
          ok: false,
          title: "Pago cancelado",
          subtitle:
            "No se ha realizado ningún cargo. Puedes cerrar esta pestaña y seguir jugando gratis en EdgeFirst Puzzle o intentarlo más tarde.",
          returnAppUrl: returnTo || undefined,
        }),
        200
      );
    }

    if (action === "stripe_return" && sessionId) {
      const result = await fulfillStripeSession(sb, stripeKey, sessionId);
      const returnWithSession = returnTo
        ? `${returnTo}${returnTo.includes("?") ? "&" : "?"}stripe_session_id=${encodeURIComponent(sessionId)}`
        : "";
      if (result.state === "active" && result.license) {
        return htmlResponse(
          renderReturnHtml({
            ok: true,
            title: "¡EdgeFirst Puzzle Pro activado!",
            subtitle:
              "Gracias por tu compra (9,90 € pago único). Ya tienes desbloqueados todos los puzzles de 100 a 1.000 piezas, fotos propias, pistas ilimitadas y cero anuncios en Windows, Mac y Safari.",
            licenseKey: result.license.license_key,
            emailMasked: maskEmail(result.license.customer_email),
            returnAppUrl: returnWithSession || undefined,
          }),
          200
        );
      }
      if (result.state === "pending") {
        return htmlResponse(
          renderReturnHtml({
            ok: false,
            title: "Confirmando pago con Stripe...",
            subtitle:
              "Tu pago está procesándose. Vuelve a EdgeFirst Puzzle en unos segundos y pulsa «Verificar pago», o recarga esta página.",
            returnAppUrl: returnWithSession || undefined,
          }),
          200
        );
      }
      return htmlResponse(
        renderReturnHtml({
          ok: false,
          title: "No se pudo verificar el pago",
          subtitle: result.error || "Si ya se realizó el cobro, escribe a edgefirstpuzzle@proton.me con tu correo de compra.",
          returnAppUrl: returnTo || undefined,
        }),
        400
      );
    }

    return jsonResponse({ ok: false, error: "Unsupported GET action" }, 400, origin);
  }

  if (req.method !== "POST") {
    return jsonResponse({ ok: false, error: "Method not allowed" }, 405, origin);
  }

  if (!isAllowedPostClient(req)) {
    return jsonResponse({ ok: false, error: "Forbidden client" }, 403, origin);
  }

  const ct = (req.headers.get("content-type") || "").toLowerCase();
  if (!ct.includes("application/json")) {
    return jsonResponse({ ok: false, error: "Content-Type must be application/json" }, 415, origin);
  }

  const rawBody = await readBodyLimited(req, MAX_BODY_BYTES);
  if (rawBody === null) {
    return jsonResponse({ ok: false, error: "Payload too large" }, 413, origin);
  }

  let body: Record<string, unknown>;
  try {
    const parsed = JSON.parse(rawBody || "{}");
    if (!parsed || typeof parsed !== "object" || Array.isArray(parsed)) {
      return jsonResponse({ ok: false, error: "Invalid JSON payload" }, 400, origin);
    }
    body = parsed as Record<string, unknown>;
  } catch {
    return jsonResponse({ ok: false, error: "Malformed JSON" }, 400, origin);
  }

  const action = cleanText(body.action, 32);
  const deviceId = cleanDeviceId(body.deviceId);
  const osName = cleanText(body.osName, 64);
  const deviceLabel = cleanText(body.deviceLabel, 80);
  const appVersion = cleanText(body.appVersion, 24);
  const clientIp = getClientIp(req);

  if (!deviceId) {
    return jsonResponse({ ok: false, error: "deviceId inválido." }, 400, origin);
  }

  // 1) verify_device: silent check on desktop launch
  if (action === "verify_device") {
    const allowed = await consumeRateLimit(sb, `puz_ver_ip:${clientIp}`, 60, 20);
    if (!allowed) {
      return jsonResponse({ ok: false, error: "Rate limit exceeded" }, 429, origin);
    }

    const storedKey = cleanLicenseKey(body.licenseKey);
    const { data: acts } = await sb
      .from("puzzle_desktop_activations")
      .select("id, license_id, puzzle_desktop_licenses!inner(id, license_key, status, max_activations, customer_email, plan)")
      .eq("device_id", deviceId)
      .limit(5);

    const activeAct = (acts || []).find((row: Record<string, unknown>) => {
      const lic = row.puzzle_desktop_licenses as Record<string, unknown> | null;
      return lic && lic.status === "active";
    });

    if (activeAct) {
      const lic = activeAct.puzzle_desktop_licenses as unknown as LicenseRow;
      await sb
        .from("puzzle_desktop_activations")
        .update({
          last_verified_at: new Date().toISOString(),
          ...(osName ? { os_name: osName } : {}),
          ...(appVersion ? { app_version: appVersion } : {}),
        })
        .eq("id", Number((activeAct as Record<string, unknown>).id));

      return jsonResponse(
        {
          ok: true,
          isPro: true,
          status: "active",
          licenseKey: lic.license_key,
          plan: lic.plan,
          maxActivations: lic.max_activations,
          emailMasked: maskEmail(lic.customer_email),
        },
        200,
        origin
      );
    }

    // Check if device had a revoked/refunded license
    const revokedAct = (acts || []).find((row: Record<string, unknown>) => {
      const lic = row.puzzle_desktop_licenses as Record<string, unknown> | null;
      return lic && lic.status !== "active";
    });
    if (revokedAct) {
      const lic = revokedAct.puzzle_desktop_licenses as unknown as LicenseRow;
      return jsonResponse(
        {
          ok: true,
          isPro: false,
          status: lic.status,
          revoked: true,
          error: "La licencia ha sido reembolsada o revocada.",
        },
        200,
        origin
      );
    }

    // Fallback: if client supplied a storedKey not yet linked to this deviceId, check it
    if (storedKey) {
      const { data: lic } = await sb
        .from("puzzle_desktop_licenses")
        .select("id, license_key, stripe_session_id, customer_email, status, max_activations, plan")
        .eq("license_key", storedKey)
        .maybeSingle();

      if (lic && lic.status === "active") {
        const act = await activateDeviceForLicense(sb, lic as LicenseRow, deviceId, osName, deviceLabel, appVersion);
        if (act.ok) {
          return jsonResponse(
            {
              ok: true,
              isPro: true,
              status: "active",
              licenseKey: lic.license_key,
              activeDevices: act.activeDevices,
              maxActivations: act.maxActivations,
              emailMasked: maskEmail(lic.customer_email),
            },
            200,
            origin
          );
        }
      } else if (lic && lic.status !== "active") {
        return jsonResponse({ ok: true, isPro: false, status: lic.status, revoked: true }, 200, origin);
      }
    }

    return jsonResponse({ ok: true, isPro: false, status: "none" }, 200, origin);
  }

  // 2) check_session: poll after opening Stripe Checkout
  if (action === "check_session") {
    const allowed = await consumeRateLimit(sb, `puz_poll_dev:${deviceId}`, 60, 40);
    if (!allowed) {
      return jsonResponse({ ok: false, error: "Espera unos segundos antes de volver a comprobar." }, 429, origin);
    }

    let sessionId = cleanSessionId(body.sessionId);
    if (!sessionId) {
      const { data: latestSession } = await sb
        .from("puzzle_stripe_sessions")
        .select("stripe_session_id, status")
        .eq("device_id", deviceId)
        .order("created_at", { ascending: false })
        .limit(1)
        .maybeSingle();
      sessionId = cleanSessionId(latestSession?.stripe_session_id);
    }

    if (!sessionId) {
      return jsonResponse({ ok: true, isPro: false, pending: false, status: "no_session" }, 200, origin);
    }

    const result = await fulfillStripeSession(
      sb,
      stripeKey,
      sessionId,
      deviceId,
      osName,
      deviceLabel,
      appVersion
    );

    if (result.state === "active" && result.license) {
      if (result.activation && !result.activation.ok) {
        return jsonResponse(
          {
            ok: false,
            isPro: false,
            errorCode: result.activation.errorCode,
            error:
              result.activation.errorCode === "MAX_DEVICES_REACHED"
                ? `Límite de ${result.activation.maxActivations} ordenadores alcanzado para esta licencia.`
                : "No se pudo activar este equipo.",
          },
          409,
          origin
        );
      }
      return jsonResponse(
        {
          ok: true,
          isPro: true,
          pending: false,
          status: "active",
          licenseKey: result.license.license_key,
          activeDevices: result.activation?.activeDevices ?? 1,
          maxActivations: result.license.max_activations,
          emailMasked: maskEmail(result.license.customer_email),
        },
        200,
        origin
      );
    }

    if (result.state === "pending") {
      return jsonResponse({ ok: true, isPro: false, pending: true, status: "pending" }, 200, origin);
    }

    return jsonResponse(
      {
        ok: true,
        isPro: false,
        pending: false,
        status: result.state,
        error: result.error || "Pago no completado.",
      },
      200,
      origin
    );
  }

  // 3) activate_key: activate PUZ-XXXX-XXXX-XXXX key on Windows or Mac (up to 3 devices)
  if (action === "activate_key") {
    const ipAllowed = await consumeRateLimit(sb, `puz_act_ip:${clientIp}`, 600, 10);
    const devAllowed = await consumeRateLimit(sb, `puz_act_dev:${deviceId}`, 600, 10);
    if (!ipAllowed || !devAllowed) {
      return jsonResponse(
        { ok: false, error: "Demasiados intentos. Espera unos minutos antes de probar otra clave." },
        429,
        origin
      );
    }

    const key = cleanLicenseKey(body.licenseKey);
    if (!key) {
      return jsonResponse(
        { ok: false, error: "Formato de clave inválido. Debe ser PUZ-XXXX-XXXX-XXXX." },
        400,
        origin
      );
    }

    const { data: lic } = await sb
      .from("puzzle_desktop_licenses")
      .select("id, license_key, stripe_session_id, customer_email, status, max_activations, plan")
      .eq("license_key", key)
      .maybeSingle();

    if (!lic) {
      return jsonResponse(
        { ok: false, error: "Clave de licencia no encontrada. Revisa que esté bien escrita." },
        404,
        origin
      );
    }

    if (lic.status !== "active") {
      return jsonResponse(
        {
          ok: false,
          error:
            lic.status === "refunded"
              ? "Esta licencia fue reembolsada y ya no está activa."
              : "Esta licencia está desactivada.",
        },
        403,
        origin
      );
    }

    const act = await activateDeviceForLicense(sb, lic as LicenseRow, deviceId, osName, deviceLabel, appVersion);
    if (!act.ok) {
      return jsonResponse(
        {
          ok: false,
          errorCode: act.errorCode,
          error:
            act.errorCode === "MAX_DEVICES_REACHED"
              ? `Esta licencia ya está activa en el máximo de ${act.maxActivations} ordenadores PC/Mac. Escribe a edgefirstpuzzle@proton.me si cambiaste de equipo.`
              : "No se pudo activar la licencia en este ordenador.",
        },
        409,
        origin
      );
    }

    return jsonResponse(
      {
        ok: true,
        isPro: true,
        status: "active",
        licenseKey: lic.license_key,
        activeDevices: act.activeDevices,
        maxActivations: act.maxActivations,
        emailMasked: maskEmail(lic.customer_email),
      },
      200,
      origin
    );
  }

  // 4) restore_email: recover purchase using Stripe checkout email on PC or Mac
  if (action === "restore_email") {
    const email = cleanEmail(body.email);
    if (!email) {
      return jsonResponse(
        { ok: false, error: "Introduce un email válido (el mismo usado en Stripe)." },
        400,
        origin
      );
    }

    const ipAllowed = await consumeRateLimit(sb, `puz_em_ip:${clientIp}`, 600, 5);
    const devAllowed = await consumeRateLimit(sb, `puz_em_dev:${deviceId}`, 600, 5);
    const emAllowed = await consumeRateLimit(sb, `puz_em_addr:${email.slice(0, 64)}`, 3600, 6);
    if (!ipAllowed || !devAllowed || !emAllowed) {
      return jsonResponse(
        { ok: false, error: "Demasiados intentos de recuperación. Espera unos minutos." },
        429,
        origin
      );
    }

    const { data: rows } = await sb
      .from("puzzle_desktop_licenses")
      .select("id, license_key, stripe_session_id, customer_email, status, max_activations, plan")
      .ilike("customer_email", email)
      .eq("status", "active")
      .order("created_at", { ascending: false })
      .limit(1);

    const lic = (rows && rows[0]) as LicenseRow | undefined;
    if (!lic) {
      return jsonResponse(
        {
          ok: false,
          error:
            "No encontramos ninguna compra activa de EdgeFirst Puzzle Pro asociada a ese email.",
        },
        404,
        origin
      );
    }

    const act = await activateDeviceForLicense(sb, lic, deviceId, osName, deviceLabel, appVersion);
    if (!act.ok) {
      return jsonResponse(
        {
          ok: false,
          errorCode: act.errorCode,
          error:
            act.errorCode === "MAX_DEVICES_REACHED"
              ? `Esta licencia ya alcanzó el máximo de ${act.maxActivations} ordenadores PC/Mac. Escribe a edgefirstpuzzle@proton.me para liberar uno.`
              : "No se pudo restaurar la licencia.",
        },
        409,
        origin
      );
    }

    return jsonResponse(
      {
        ok: true,
        isPro: true,
        status: "active",
        licenseKey: lic.license_key,
        activeDevices: act.activeDevices,
        maxActivations: act.maxActivations,
        emailMasked: maskEmail(lic.customer_email),
      },
      200,
      origin
    );
  }

  return jsonResponse({ ok: false, error: "Unsupported action" }, 400, origin);
});
