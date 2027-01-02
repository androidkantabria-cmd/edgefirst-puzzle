/* CSP-safe Smart OS & QR-Pair Router for https://edgefirst.es/play/ */
(function () {
  const params = new URLSearchParams(window.location.search || "");
  if (params.has("pair") || params.has("room") || params.has("share")) {
    window.location.replace("/j9k4p/" + (window.location.search || ""));
    return;
  }

  const ua = (navigator.userAgent || "").toLowerCase();
  const isAndroid = /android/.test(ua);
  const isIOS = /iphone|ipad|ipod/.test(ua) || (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);
  const isEn = (navigator.language || "es").toLowerCase().startsWith("en");

  const src = (params.get("src") || params.get("utm_source") || "social_share").replace(/[^a-zA-Z0-9_-]/g, "").slice(0, 32) || "social_share";
  const med = (params.get("utm_medium") || "play_card").replace(/[^a-zA-Z0-9_-]/g, "").slice(0, 32) || "play_card";
  const playUrl = `https://play.google.com/store/apps/details?id=com.edgefirst.puzzle&referrer=${encodeURIComponent(`utm_source=${src}&utm_medium=${med}`)}`;

  const titleEl = document.getElementById("playHeading");
  const descEl = document.getElementById("playDesc");
  const primaryBtn = document.getElementById("playPrimaryBtn");
  const secondaryBtn = document.getElementById("playSecondaryBtn");
  const tertiaryBtn = document.getElementById("playTertiaryBtn");

  if (isAndroid) {
    if (titleEl) titleEl.textContent = isEn ? "Opening Google Play…" : "Abriendo Google Play…";
    if (descEl) descEl.textContent = isEn
      ? "EdgeFirst Puzzle: 2,300+ HD jigsaw puzzles (4 to 1,000 pieces), Online Co-op & 1v1, Daily Challenge, and Kids Zone 3+."
      : "EdgeFirst Puzzle: +2.300 puzzles HD (4 a 1.000 piezas), multijugador Co-op y 1v1, Reto Diario y Zona Infantil 3+.";
    if (primaryBtn) {
      primaryBtn.href = playUrl;
      primaryBtn.textContent = isEn ? "▶ Open in Google Play" : "▶ Abrir en Google Play";
    }
    if (secondaryBtn) {
      secondaryBtn.href = "/j9k4p/";
      secondaryBtn.textContent = isEn ? "🌐 Or play instantly in browser" : "🌐 O jugar al instante en el navegador";
    }
    if (tertiaryBtn) {
      tertiaryBtn.href = isEn ? "/" : "/es/";
      tertiaryBtn.textContent = isEn ? "🏠 Official website (edgefirst.es)" : "🏠 Web oficial (edgefirst.es)";
    }
    setTimeout(() => {
      window.location.replace(playUrl);
    }, 350);
  } else {
    if (titleEl) {
      titleEl.textContent = isIOS
        ? (isEn ? "Play EdgeFirst Puzzle on iPhone / iPad" : "Juega a EdgeFirst Puzzle en iPhone / iPad")
        : (isEn ? "Play EdgeFirst Puzzle on Web, Windows, Mac or Android" : "Juega a EdgeFirst Puzzle en Web, Windows, Mac o Android");
    }
    if (descEl) {
      descEl.textContent = isEn
        ? "Play 2,300+ HD jigsaw puzzles right in your browser with zero install, download Windows/Mac, or get the Android app on Google Play."
        : "Juega a +2.300 puzzles HD directamente en tu navegador sin instalar nada, descarga Windows/Mac o instala la app Android en Google Play.";
    }
    if (primaryBtn) {
      primaryBtn.href = "/j9k4p/";
      primaryBtn.textContent = isIOS
        ? (isEn ? "🌐 Play Now in Safari (Zero Install)" : "🌐 Jugar ahora en Safari (Sin instalar)")
        : (isEn ? "🌐 Play Now in Browser (Zero Install)" : "🌐 Jugar ahora en el Navegador (Sin instalar)");
    }
    if (secondaryBtn) {
      secondaryBtn.href = playUrl;
      secondaryBtn.textContent = isEn ? "▶ Get Android App on Google Play" : "▶ Descargar App Android en Google Play";
    }
    if (tertiaryBtn) {
      tertiaryBtn.href = isEn ? "/" : "/es/";
      tertiaryBtn.textContent = isEn ? "💻 Download for Windows & Mac" : "💻 Descargar para Windows y Mac";
    }
  }
})();
