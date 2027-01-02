/* Lightweight zero-cookie visit & UTM source tracker for EdgeFirst Puzzle (Zero Trace Labs) */
(function () {
  if (typeof window === "undefined" || window.__efMetricsInit) return;
  window.__efMetricsInit = true;
  if (["127.0.0.1", "localhost"].includes(window.location.hostname)) return;

  const SUPABASE_BASE = "https://tkvckbcbpdseperbhflp.supabase.co/functions/v1";
  const PUBLISHABLE_KEY = "sb_publishable_WD3VIntIE0RMOcCJiiVdRQ_bKwAH8h2";

  const rawPath = (window.location.pathname || "/").replace(/\/+$/, "") || "/";
  const qs = new URLSearchParams(window.location.search || "");
  const src = String(qs.get("src") || qs.get("utm_source") || "").replace(/[^a-zA-Z0-9._-]/g, "").slice(0, 24);
  const basePage = rawPath === "/" ? "/edgefirst" : `/edgefirst${rawPath}`;
  const page = (src ? `${basePage}?src=${src}` : basePage).slice(0, 64);

  try {
    fetch(`${SUPABASE_BASE}/get-download-stats`, {
      method: "POST",
      keepalive: true,
      headers: {
        apikey: PUBLISHABLE_KEY,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({ action: "record_visit", page }),
    }).catch(() => {});
  } catch (_) {}
})();
