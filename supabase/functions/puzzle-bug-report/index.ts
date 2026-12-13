import "jsr:@supabase/functions-js/edge-runtime.d.ts";
import { createClient } from "npm:@supabase/supabase-js@2.49.1";

const corsHeaders: Record<string, string> = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
};

const ALLOWED_REPORT_TYPES = new Set([
  "user_bug",
  "auto_crash",
  "ad_error",
  "network_issue",
  "ui_issue",
]);
const ALLOWED_SEVERITIES = new Set(["low", "medium", "high", "critical"]);

function jsonResponse(body: unknown, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      ...corsHeaders,
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store",
    },
  });
}

function escapeHtml(text: string): string {
  return text
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;");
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
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  const supabaseUrl = Deno.env.get("SUPABASE_URL")!;
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
  const sb = createClient(supabaseUrl, serviceRoleKey, {
    auth: { persistSession: false, autoRefreshToken: false },
  });

  if (req.method === "GET") {
    const { botToken, chatId } = await resolveTelegramConfig(sb);
    return jsonResponse({
      ok: true,
      service: "puzzle-bug-report",
      telegramConfigured: Boolean(botToken && chatId),
    });
  }

  if (req.method !== "POST") {
    return jsonResponse({ ok: false, error: "Method not allowed" }, 405);
  }

  try {
    const body = await req.json().catch(() => ({}));
    const rawType = String(body.reportType ?? "user_bug").trim();
    const reportType = ALLOWED_REPORT_TYPES.has(rawType) ? rawType : "user_bug";

    const rawSeverity = String(
      body.severity ?? (reportType === "auto_crash" ? "critical" : "medium")
    ).trim();
    const severity = ALLOWED_SEVERITIES.has(rawSeverity) ? rawSeverity : "medium";

    const platform = String(body.platform ?? "android").trim().slice(0, 32) || "android";
    const appVersion = String(body.appVersion ?? "1.0").trim().slice(0, 40) || "1.0";
    const versionCodeRaw = Number(body.versionCode ?? 1);
    const versionCode = Number.isFinite(versionCodeRaw) ? Math.max(1, Math.trunc(versionCodeRaw)) : 1;
    const deviceModel = String(body.deviceModel ?? "").trim().slice(0, 120);
    const osVersion = String(body.osVersion ?? "").trim().slice(0, 60);
    const screen = String(body.screen ?? "").trim().slice(0, 80);
    const title = String(body.title ?? "").trim().slice(0, 160);
    const description = String(body.description ?? "").trim().slice(0, 4000);
    const stacktrace = String(body.stacktrace ?? "").trim().slice(0, 12000);

    if (!title && !description && !stacktrace) {
      return jsonResponse({ ok: false, error: "Describe brevemente el fallo antes de enviarlo." }, 400);
    }

    const finalTitle =
      title ||
      (reportType === "auto_crash" ? "Crash inesperado en EdgeFirst Puzzle" : "Reporte de fallo");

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

    if (error) {
      return jsonResponse({ ok: false, error: error.message }, 500);
    }

    const { botToken, chatId } = await resolveTelegramConfig(sb);
    let telegramSent = false;
    let telegramNote: string | null = null;

    if (!botToken || !chatId) {
      telegramNote = "Telegram no configurado en puzzle_alert_config / secrets";
    } else {
      const lines = [
        `${severityIcon(severity)} <b>EdgeFirst Puzzle · ${escapeHtml(reportType.toUpperCase())}</b> (#${data.id})`,
        `<b>Gravedad:</b> ${escapeHtml(severity)} | <b>Plataforma:</b> ${escapeHtml(platform)}`,
        `<b>Versión:</b> ${escapeHtml(appVersion)} (${versionCode})`,
      ];
      if (deviceModel || osVersion) {
        lines.push(`<b>Dispositivo:</b> ${escapeHtml([deviceModel, osVersion].filter(Boolean).join(" · "))}`);
      }
      if (screen) {
        lines.push(`<b>Pantalla:</b> ${escapeHtml(screen)}`);
      }
      lines.push("", `<b>Título:</b> ${escapeHtml(finalTitle)}`);
      if (description) {
        lines.push(`<b>Detalle:</b> ${escapeHtml(description.slice(0, 900))}`);
      }
      if (stacktrace) {
        lines.push("", `<b>Traza:</b>`, `<pre>${escapeHtml(stacktrace.slice(0, 1800))}</pre>`);
      }

      const tgText = lines.join("\n").slice(0, 4000);
      const tgRes = await fetch(`https://api.telegram.org/bot${botToken}/sendMessage`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          chat_id: chatId,
          text: tgText,
          parse_mode: "HTML",
          disable_web_page_preview: true,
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
        telegramNote = `Telegram HTTP ${tgRes.status}: ${tgErr.slice(0, 200)}`;
      }
    }

    return jsonResponse({
      ok: true,
      bugId: data.id,
      status: data.status,
      createdAt: data.created_at,
      telegramSent,
      telegramNote,
    });
  } catch (err) {
    return jsonResponse({ ok: false, error: (err as Error).message }, 500);
  }
});
