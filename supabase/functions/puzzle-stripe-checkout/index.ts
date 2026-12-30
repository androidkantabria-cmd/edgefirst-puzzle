import { createClient } from "npm:@supabase/supabase-js@2.49.1";

const PRICE_CENTS = 990;
const CURRENCY = "eur";
const PRICE_LABEL = "9,90 €";
const MAX_ACTIVATIONS = 3;
const FREE_MAX_PIECES = 64;
const MAX_BODY_BYTES = 16 * 1024;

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

function getClientIp(req: Request): string {
  const raw =
    req.headers.get("cf-connecting-ip") ||
    req.headers.get("x-forwarded-for")?.split(",")[0] ||
    req.headers.get("x-real-ip") ||
    "unknown";
  return raw.trim().slice(0, 64) || "unknown";
}

function isAllowedClient(req: Request): boolean {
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
  if (/^[A-Za-z0-9_-]{8,128}$/.test(s)) return s;
  return "";
}

function cleanText(raw: unknown, maxLen: number): string {
  if (typeof raw !== "string") return "";
  return raw.replace(/[\u0000-\u001F\u007F]/g, " ").trim().slice(0, maxLen);
}

function cleanReturnUrl(raw: unknown): string {
  if (typeof raw !== "string") return "";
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

function mapStripeLocale(rawLang: unknown): string {
  const code = typeof rawLang === "string" ? rawLang.trim().toLowerCase().slice(0, 2) : "";
  const supported = new Set(["es", "en", "fr", "de", "pt", "it", "ja", "ko", "zh", "id"]);
  return supported.has(code) ? code : "auto";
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

async function stripeGetJson(path: string, stripeKey: string) {
  const resp = await fetch(`https://api.stripe.com${path}`, {
    method: "GET",
    headers: { Authorization: `Bearer ${stripeKey}` },
  });
  const data = await resp.json().catch(() => ({}));
  return { ok: resp.ok, status: resp.status, data };
}

async function stripePostForm(
  path: string,
  stripeKey: string,
  form: URLSearchParams,
  idempotencyKey?: string
) {
  const headers: Record<string, string> = {
    Authorization: `Bearer ${stripeKey}`,
    "Content-Type": "application/x-www-form-urlencoded",
  };
  if (idempotencyKey) {
    headers["Idempotency-Key"] = idempotencyKey;
  }
  const resp = await fetch(`https://api.stripe.com${path}`, {
    method: "POST",
    headers,
    body: form.toString(),
  });
  const data = await resp.json().catch(() => ({}));
  return { ok: resp.ok, status: resp.status, data };
}

function buildCheckoutForm(params: {
  deviceId: string;
  osName: string;
  deviceLabel: string;
  appVersion: string;
  locale: string;
  successUrl: string;
  cancelUrl: string;
  withAutomaticTax: boolean;
  priceId: string | null;
}): URLSearchParams {
  const form = new URLSearchParams();
  form.set("mode", "payment");
  form.set("client_reference_id", params.deviceId);
  form.set("locale", params.locale);
  form.set("customer_creation", "always");
  form.set("invoice_creation[enabled]", "true");
  form.set("tax_id_collection[enabled]", "true");
  form.set("billing_address_collection", "auto");
  form.set("allow_promotion_codes", "true");
  form.set("success_url", params.successUrl);
  form.set("cancel_url", params.cancelUrl);

  form.set("metadata[app]", "edgefirst_puzzle");
  form.set("metadata[product]", "desktop_pro_lifetime");
  form.set("metadata[device_id]", params.deviceId);
  form.set("metadata[os_name]", params.osName || "Desktop");
  form.set("metadata[device_label]", params.deviceLabel || "");
  form.set("metadata[app_version]", params.appVersion || "1.0.5");
  form.set("metadata[vat_included]", "true");

  form.set("payment_intent_data[metadata][app]", "edgefirst_puzzle");
  form.set("payment_intent_data[metadata][product]", "desktop_pro_lifetime");
  form.set("payment_intent_data[metadata][device_id]", params.deviceId);
  form.set("payment_intent_data[description]", "EdgeFirst Puzzle Pro · PC y Mac (Pago único)");

  if (params.withAutomaticTax) {
    form.set("automatic_tax[enabled]", "true");
  }

  if (params.priceId) {
    form.set("line_items[0][price]", params.priceId);
  } else {
    form.set("line_items[0][price_data][currency]", CURRENCY);
    form.set("line_items[0][price_data][unit_amount]", String(PRICE_CENTS));
    form.set("line_items[0][price_data][tax_behavior]", "inclusive");
    form.set("line_items[0][price_data][product_data][name]", "EdgeFirst Puzzle Pro · PC y Mac");
    form.set(
      "line_items[0][price_data][product_data][description]",
      "Pago único (IVA incluido) · Licencia de por vida para Windows y Mac (hasta 3 ordenadores): puzzles de 100 a 1.000 piezas, fotos propias, pistas ilimitadas y cero anuncios."
    );
    form.set("line_items[0][price_data][product_data][tax_code]", "txcd_10202001");
  }
  form.set("line_items[0][quantity]", "1");
  return form;
}

Deno.serve(async (req: Request) => {
  const origin = req.headers.get("origin")?.trim() || null;

  if (req.method === "OPTIONS") {
    if (origin && !ALLOWED_ORIGINS.has(origin)) {
      return new Response(null, { status: 403 });
    }
    return new Response(null, { status: 204, headers: buildCorsHeaders(origin) });
  }

  if (req.method === "GET") {
    return jsonResponse(
      {
        ok: true,
        app: "edgefirst_puzzle",
        product: "desktop_pro_lifetime",
        priceCents: PRICE_CENTS,
        currency: CURRENCY,
        priceLabel: PRICE_LABEL,
        maxActivations: MAX_ACTIVATIONS,
        freeMaxPieces: FREE_MAX_PIECES,
      },
      200,
      origin
    );
  }

  if (req.method !== "POST") {
    return jsonResponse({ ok: false, error: "Method not allowed" }, 405, origin);
  }

  if (!isAllowedClient(req)) {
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

  const supabaseUrl = Deno.env.get("SUPABASE_URL")!;
  const stripeKey =
    Deno.env.get("PUZZLE_STRIPE_API_KEY")?.trim() ||
    Deno.env.get("STRIPE_API_KEY")?.trim() ||
    "";

  if (!stripeKey.startsWith("sk_")) {
    return jsonResponse(
      { ok: false, error: "Stripe no está configurado en el servidor." },
      503,
      origin
    );
  }

  const sb = createServiceClient();
  const clientIp = getClientIp(req);

  const ipAllowed = await consumeRateLimit(sb, `puz_co_ip_1m:${clientIp}`, 60, 6);
  const ipHourlyAllowed = await consumeRateLimit(sb, `puz_co_ip_1h:${clientIp}`, 3600, 25);
  if (!ipAllowed || !ipHourlyAllowed) {
    return jsonResponse(
      { ok: false, error: "Demasiados intentos de pago. Espera un minuto y vuelve a intentarlo." },
      429,
      origin
    );
  }

  const requestedDeviceId = cleanDeviceId(body.deviceId);
  const isWebCheckout = !requestedDeviceId && origin !== null && ALLOWED_ORIGINS.has(origin);
  const deviceId = requestedDeviceId || (isWebCheckout ? `web_${crypto.randomUUID().replaceAll("-", "").slice(0, 20)}` : "");
  if (!deviceId) {
    return jsonResponse(
      { ok: false, error: "Identificador de dispositivo inválido." },
      400,
      origin
    );
  }

  const deviceAllowed = await consumeRateLimit(sb, `puz_co_dev_1m:${deviceId}`, 60, 5);
  if (!deviceAllowed) {
    return jsonResponse(
      { ok: false, error: "Espera unos segundos antes de abrir otra ventana de pago." },
      429,
      origin
    );
  }

  const osName = cleanText(body.osName, 64) || (isWebCheckout ? "Web" : "Desktop");
  const deviceLabel = cleanText(body.deviceLabel, 80);
  const appVersion = cleanText(body.appVersion, 24) || "1.0.5";
  const locale = mapStripeLocale(body.lang);

  // Prevent accidental double purchase if this computer is already activated!
  if (!deviceId.startsWith("web_")) {
    const { data: existingActs } = await sb
      .from("puzzle_desktop_activations")
      .select("license_id, puzzle_desktop_licenses!inner(license_key, status, max_activations)")
      .eq("device_id", deviceId)
      .limit(5);

    const activeMatch = (existingActs || []).find((row: Record<string, unknown>) => {
      const lic = row.puzzle_desktop_licenses as Record<string, unknown> | null;
      return lic && lic.status === "active";
    });
    if (activeMatch) {
      const lic = activeMatch.puzzle_desktop_licenses as Record<string, unknown>;
      return jsonResponse(
        {
          ok: true,
          alreadyPro: true,
          licenseKey: String(lic.license_key || ""),
          priceLabel: PRICE_LABEL,
          amountCents: PRICE_CENTS,
          currency: CURRENCY,
        },
        200,
        origin
      );
    }
  }

  const envPriceId = Deno.env.get("PUZZLE_STRIPE_PRICE_ID")?.trim() || "";
  let resolvedPriceId: string | null = null;
  if (envPriceId.startsWith("price_")) {
    const check = await stripeGetJson(`/v1/prices/${encodeURIComponent(envPriceId)}`, stripeKey);
    if (
      check.ok &&
      check.data?.active === true &&
      Number(check.data?.unit_amount) === PRICE_CENTS &&
      String(check.data?.currency || "").toLowerCase() === CURRENCY
    ) {
      resolvedPriceId = envPriceId;
    }
  }

  const taxRes = await stripeGetJson("/v1/tax/settings", stripeKey);
  const taxReady = taxRes.ok && taxRes.data?.status === "active";

  const baseLicenseUrl = `${supabaseUrl}/functions/v1/puzzle-desktop-license`;
  const safeReturnUrl = cleanReturnUrl(body.returnUrl);
  const returnParam = safeReturnUrl ? `&return_to=${encodeURIComponent(safeReturnUrl)}` : "";
  const successUrl = `${baseLicenseUrl}?action=stripe_return&session_id={CHECKOUT_SESSION_ID}${returnParam}`;
  const cancelUrl = `${baseLicenseUrl}?action=stripe_cancel&session_id={CHECKOUT_SESSION_ID}${returnParam}`;
  const idempotencyBucket = Math.floor(Date.now() / 10_000);

  const formWithTax = buildCheckoutForm({
    deviceId,
    osName,
    deviceLabel,
    appVersion,
    locale,
    successUrl,
    cancelUrl,
    withAutomaticTax: taxReady,
    priceId: resolvedPriceId,
  });

  let checkoutRes = await stripePostForm(
    "/v1/checkout/sessions",
    stripeKey,
    formWithTax,
    `puzzle-checkout-${deviceId}-${idempotencyBucket}`
  );

  if (
    !checkoutRes.ok &&
    taxReady &&
    String(checkoutRes.data?.error?.message || "").toLowerCase().includes("tax")
  ) {
    const formNoTax = buildCheckoutForm({
      deviceId,
      osName,
      deviceLabel,
      appVersion,
      locale,
      successUrl,
      cancelUrl,
      withAutomaticTax: false,
      priceId: resolvedPriceId,
    });
    checkoutRes = await stripePostForm(
      "/v1/checkout/sessions",
      stripeKey,
      formNoTax,
      `puzzle-checkout-notax-${deviceId}-${idempotencyBucket}`
    );
  }

  if (!checkoutRes.ok || !checkoutRes.data?.url || !checkoutRes.data?.id) {
    return jsonResponse(
      { ok: false, error: "No se pudo iniciar la sesión de pago en Stripe. Reintenta en unos segundos." },
      502,
      origin
    );
  }

  const sessionId = String(checkoutRes.data.id);
  const livemode = Boolean(checkoutRes.data.livemode);

  await sb.from("puzzle_stripe_sessions").upsert(
    {
      stripe_session_id: sessionId,
      device_id: deviceId,
      os_name: osName,
      device_label: deviceLabel,
      app_version: appVersion,
      status: "pending",
      livemode,
      updated_at: new Date().toISOString(),
    },
    { onConflict: "stripe_session_id" }
  );

  return jsonResponse(
    {
      ok: true,
      checkoutUrl: String(checkoutRes.data.url),
      sessionId,
      priceLabel: PRICE_LABEL,
      amountCents: PRICE_CENTS,
      currency: CURRENCY,
      maxActivations: MAX_ACTIVATIONS,
      livemode,
    },
    200,
    origin
  );
});
