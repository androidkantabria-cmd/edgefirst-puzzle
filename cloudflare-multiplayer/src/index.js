import { DurableObject } from "cloudflare:workers";

const CORS_HEADERS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type",
};

const COOP_COLORS = ["#0EA5E9", "#10B981", "#F59E0B", "#EC4899"];

const DEFAULT_DESKTOP_ADS = [
  {
    id: "pro_gumroad",
    placement: "both",
    badge: "PRO · SIN ANUNCIOS",
    title: "EdgeFirst Pro · Pago único 7,90 €",
    subtitle: "Hasta 1000 piezas, pistas ilimitadas, cero anuncios y Pro compartido por QR con tu móvil Android.",
    cta: "Hazte Pro (7,90 €)",
    targetUrl: "https://kantabrian.gumroad.com/l/mcvtpl",
    accent: "gold",
    countdownSec: 4,
    rewardHints: 0,
    safeForKids: true,
  },
  {
    id: "qr_companion",
    placement: "banner",
    badge: "QR · MÓVIL ↔ PC",
    title: "Conecta tu APK Android por código QR",
    subtitle: "Sincroniza tus puzzles completados, Pro y salas Co-op al instante estilo WhatsApp Web.",
    cta: "Abrir QR",
    targetUrl: "app://open-qr",
    accent: "cyan",
    countdownSec: 0,
    rewardHints: 0,
    safeForKids: true,
  },
  {
    id: "web_adsense",
    placement: "both",
    badge: "WEB OFICIAL",
    title: "Juega también gratis en navegador",
    subtitle: "Abre EdgeFirst Puzzle Web para apoyar el proyecto con anuncios web oficiales y jugar sin instalar nada.",
    cta: "Jugar en Web",
    targetUrl: "https://edgefirst.es/play/",
    accent: "emerald",
    countdownSec: 4,
    rewardHints: 2,
    safeForKids: true,
  },
];

function jsonResponse(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      ...CORS_HEADERS,
    },
  });
}

function generateRoomCode() {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  let code = "";
  for (let i = 0; i < 6; i++) {
    code += chars[Math.floor(Math.random() * chars.length)];
  }
  return code;
}

function getUtcDateKey() {
  return new Date().toISOString().slice(0, 10);
}

function hashDateSeed(dateKey) {
  let h = 2166136261;
  for (let i = 0; i < dateKey.length; i++) {
    h ^= dateKey.charCodeAt(i);
    h = Math.imul(h, 16777619);
  }
  return (h >>> 0) % 900000 + 100000;
}

export class PuzzleRoomDO extends DurableObject {
  async fetch(request) {
    const url = new URL(request.url);
    const path = url.pathname;

    if (request.method === "POST" && path === "/init") {
      const body = await request.json();
      const now = Date.now();
      const totalPieces = (Number(body.cols) || 4) * (Number(body.rows) || 4);
      const mode = body.mode === "coop" ? "coop" : "versus";
      const seed = Number.isFinite(Number(body.seed)) && Number(body.seed) > 0
        ? Number(body.seed)
        : (Math.floor(Math.random() * 900000) + 100000);
      const hostName = String(body.playerName || "Jugador 1").trim().slice(0, 24) || "Jugador 1";
      const room = {
        roomCode: body.roomCode,
        mode,
        seed,
        cutStyle: body.cutStyle || "classic",
        isPublic: Boolean(body.isPublic),
        paintingId: body.paintingId || "",
        paintingTitle: body.paintingTitle || "Puzzle",
        paintingImageUrl: body.paintingImageUrl || "",
        difficultyId: body.difficultyId || "16",
        cols: Number(body.cols) || 4,
        rows: Number(body.rows) || 4,
        totalPieces,
        status: "waiting",
        winner: null,
        chatEnabled: body.chatEnabled !== false,
        chatMessages: [],
        createdAt: now,
        updatedAt: now,
        host: {
          name: hostName,
          placedCount: 0,
          elapsedSeconds: 0,
          completed: false,
        },
        guest: null,
        placedPieceIds: [],
        players: [
          {
            id: "host",
            name: hostName,
            placedCount: 0,
            color: COOP_COLORS[0],
            activePieceId: null,
            activeX: 0,
            activeY: 0,
            lastActive: now,
          },
        ],
      };
      await this.ctx.storage.put("room", room);
      return jsonResponse({ ok: true, role: "host", playerId: "host", room });
    }

    if (request.method === "POST" && path === "/join") {
      const room = await this.ctx.storage.get("room");
      if (!room) {
        return jsonResponse({ ok: false, error: "Sala no encontrada" }, 404);
      }
      const body = await request.json();
      const now = Date.now();
      const joinName = String(body.playerName || "Jugador 2").trim().slice(0, 24) || "Jugador 2";

      if (room.mode === "coop") {
        if (!Array.isArray(room.players)) room.players = [];
        if (!Array.isArray(room.placedPieceIds)) room.placedPieceIds = [];
        let existing = room.players.find(
          (p) => p.name.toLowerCase() === joinName.toLowerCase() && p.id !== "host"
        );
        let playerId = existing?.id;
        if (!existing) {
          if (room.players.length >= 4) {
            return jsonResponse({ ok: false, error: "Sala cooperativa llena (máximo 4 jugadores)" }, 400);
          }
          const idx = room.players.length;
          playerId = `p${idx + 1}`;
          existing = {
            id: playerId,
            name: joinName,
            placedCount: 0,
            color: COOP_COLORS[idx % COOP_COLORS.length],
            activePieceId: null,
            activeX: 0,
            activeY: 0,
            lastActive: now,
          };
          room.players.push(existing);
        } else {
          existing.lastActive = now;
        }
        if (!room.guest) {
          room.guest = {
            name: joinName,
            placedCount: 0,
            elapsedSeconds: 0,
            completed: false,
          };
        }
        room.status = room.placedPieceIds.length >= room.totalPieces ? "finished" : "playing";
        room.updatedAt = now;
        await this.ctx.storage.put("room", room);
        return jsonResponse({ ok: true, role: playerId, playerId, room });
      }

      if (!room.guest) {
        room.guest = {
          name: joinName,
          placedCount: 0,
          elapsedSeconds: 0,
          completed: false,
        };
        room.status = "playing";
        room.updatedAt = now;
        await this.ctx.storage.put("room", room);
      }
      return jsonResponse({ ok: true, role: "guest", playerId: "guest", room });
    }

    if (request.method === "POST" && path === "/progress") {
      const room = await this.ctx.storage.get("room");
      if (!room) {
        return jsonResponse({ ok: false, error: "Sala no encontrada" }, 404);
      }
      const body = await request.json();
      const role = body.role === "guest" ? "guest" : "host";
      const target = role === "guest" ? room.guest : room.host;
      if (!target) {
        return jsonResponse({ ok: false, error: "Jugador no unido" }, 400);
      }
      target.placedCount = Math.max(0, Number(body.placedCount) || 0);
      target.elapsedSeconds = Math.max(0, Number(body.elapsedSeconds) || 0);
      target.completed = Boolean(body.completed) || target.placedCount >= room.totalPieces;
      if (target.completed && !room.winner) {
        room.winner = role;
        room.status = "finished";
      }
      room.updatedAt = Date.now();
      await this.ctx.storage.put("room", room);
      return jsonResponse({ ok: true, room });
    }

    if (request.method === "POST" && path === "/coop-sync") {
      const room = await this.ctx.storage.get("room");
      if (!room) {
        return jsonResponse({ ok: false, error: "Sala no encontrada" }, 404);
      }
      const body = await request.json();
      const now = Date.now();
      const playerId = String(body.playerId || "host");
      const playerName = String(body.playerName || "Jugador").trim().slice(0, 24) || "Jugador";
      if (!Array.isArray(room.players)) room.players = [];
      if (!Array.isArray(room.placedPieceIds)) room.placedPieceIds = [];

      let player = room.players.find((p) => p.id === playerId);
      if (!player && room.players.length < 4) {
        const idx = room.players.length;
        player = {
          id: playerId,
          name: playerName,
          placedCount: 0,
          color: COOP_COLORS[idx % COOP_COLORS.length],
          activePieceId: null,
          activeX: 0,
          activeY: 0,
          lastActive: now,
        };
        room.players.push(player);
      }

      const placedSet = new Set(room.placedPieceIds.map((n) => Number(n)));
      let newlyAccepted = 0;
      if (Array.isArray(body.newlyPlacedIds)) {
        for (const rawId of body.newlyPlacedIds) {
          const id = Number(rawId);
          if (Number.isInteger(id) && id >= 0 && id < room.totalPieces && !placedSet.has(id)) {
            placedSet.add(id);
            newlyAccepted++;
          }
        }
      }
      room.placedPieceIds = Array.from(placedSet);

      if (player) {
        player.placedCount = (Number(player.placedCount) || 0) + newlyAccepted;
        player.activePieceId = body.activePieceId !== null && body.activePieceId !== undefined
          ? Number(body.activePieceId)
          : null;
        player.activeX = Number.isFinite(Number(body.activeX)) ? Number(body.activeX) : 0;
        player.activeY = Number.isFinite(Number(body.activeY)) ? Number(body.activeY) : 0;
        player.lastActive = now;
      }

      if (room.placedPieceIds.length >= room.totalPieces) {
        room.status = "finished";
        room.winner = "coop";
      } else if (room.players.length >= 2) {
        room.status = "playing";
      }
      room.updatedAt = now;
      await this.ctx.storage.put("room", room);
      return jsonResponse({ ok: true, room });
    }

    if (request.method === "POST" && path === "/chat") {
      const room = await this.ctx.storage.get("room");
      if (!room) {
        return jsonResponse({ ok: false, error: "Sala no encontrada" }, 404);
      }
      if (room.chatEnabled === false) {
        return jsonResponse({ ok: false, error: "El chat está desactivado en esta sala" }, 403);
      }
      const body = await request.json();
      const text = String(body.text || "").trim().slice(0, 220);
      if (!text) {
        return jsonResponse({ ok: false, error: "Mensaje vacío" }, 400);
      }
      // Public matchmaking rooms (strangers): only preset quick phrases, never free text.
      const PUBLIC_QUICK_PHRASES = [
        "👋 ¡Hola!", "👍 ¡Bien hecho!", "😄 ¡Genial!", "🧩 Voy con los bordes",
        "🎨 Busco el centro", "⏳ Un momento", "🙏 ¡Gracias!", "🏆 ¡Buena partida!",
      ];
      if (room.isPublic && !PUBLIC_QUICK_PHRASES.includes(text)) {
        return jsonResponse({ ok: false, error: "En partidas públicas solo se permiten frases rápidas" }, 403);
      }
      const now = Date.now();
      const senderId = String(body.senderId || "host").slice(0, 24);
      const senderName = String(body.senderName || "Jugador").trim().slice(0, 24) || "Jugador";
      if (!Array.isArray(room.chatMessages)) room.chatMessages = [];
      room.chatMessages.push({
        id: `${now}_${Math.floor(Math.random() * 10000)}`,
        senderId,
        senderName,
        text,
        ts: now,
      });
      if (room.chatMessages.length > 40) {
        room.chatMessages = room.chatMessages.slice(-40);
      }
      room.updatedAt = now;
      await this.ctx.storage.put("room", room);
      return jsonResponse({ ok: true, room });
    }

    if (request.method === "GET" && path === "/state") {
      const room = await this.ctx.storage.get("room");
      if (!room) {
        return jsonResponse({ ok: false, error: "Sala no encontrada" }, 404);
      }
      return jsonResponse({ ok: true, room });
    }

    if (request.method === "GET" && path === "/daily-init-get") {
      const dateKey = url.searchParams.get("dateKey") || getUtcDateKey();
      const seed = Number(url.searchParams.get("seed")) || hashDateSeed(dateKey);
      let daily = await this.ctx.storage.get("daily");
      if (!daily) {
        daily = { dateKey, seed, leaderboard: [] };
        await this.ctx.storage.put("daily", daily);
      }
      return jsonResponse({
        ok: true,
        dateKey: daily.dateKey,
        seed: daily.seed,
        paintingIndex: daily.seed % 1000,
        difficultyId: "100",
        leaderboard: (daily.leaderboard || []).slice(0, 20),
      });
    }

    if (request.method === "POST" && path === "/daily-score") {
      const body = await request.json();
      const dateKey = String(body.dateKey || getUtcDateKey());
      const seed = Number(body.seed) || hashDateSeed(dateKey);
      const playerName = String(body.playerName || "Jugador").trim().slice(0, 24) || "Jugador";
      const elapsedSeconds = Math.max(1, Math.round(Number(body.elapsedSeconds) || 0));
      const pieces = Math.max(4, Math.round(Number(body.pieces) || 100));
      const now = Date.now();

      let daily = await this.ctx.storage.get("daily");
      if (!daily) {
        daily = { dateKey, seed, leaderboard: [] };
      }
      const list = Array.isArray(daily.leaderboard) ? [...daily.leaderboard] : [];
      const existingIdx = list.findIndex(
        (e) => String(e.playerName || "").toLowerCase() === playerName.toLowerCase()
      );
      if (existingIdx >= 0) {
        if (elapsedSeconds < list[existingIdx].elapsedSeconds) {
          list[existingIdx] = { playerName, elapsedSeconds, pieces, ts: now };
        }
      } else {
        list.push({ playerName, elapsedSeconds, pieces, ts: now });
      }
      list.sort((a, b) => a.elapsedSeconds - b.elapsedSeconds || a.ts - b.ts);
      daily.leaderboard = list.slice(0, 50);
      await this.ctx.storage.put("daily", daily);
      const rank =
        daily.leaderboard.findIndex(
          (e) => String(e.playerName || "").toLowerCase() === playerName.toLowerCase()
        ) + 1;
      return jsonResponse({
        ok: true,
        rank: rank > 0 ? rank : null,
        leaderboard: daily.leaderboard.slice(0, 20),
      });
    }

    if (request.method === "POST" && path === "/share-save") {
      const body = await request.json();
      const share = {
        code: body.code,
        title: String(body.title || "Puzzle compartido").slice(0, 80),
        artist: String(body.artist || "EdgeFirst Puzzle").slice(0, 60),
        imageUrl: String(body.imageUrl || ""),
        difficultyId: String(body.difficultyId || "36"),
        cols: Number(body.cols) || 6,
        rows: Number(body.rows) || 6,
        cutStyle: String(body.cutStyle || "classic"),
        seed: Number(body.seed) || Math.floor(Math.random() * 900000) + 100000,
        createdAt: Date.now(),
      };
      await this.ctx.storage.put("share", share);
      return jsonResponse({ ok: true, code: share.code, share });
    }

    if (request.method === "GET" && path === "/share-get") {
      const share = await this.ctx.storage.get("share");
      if (!share) {
        return jsonResponse({ ok: false, error: "Código de puzzle no encontrado" }, 404);
      }
      return jsonResponse({ ok: true, share });
    }

    if (request.method === "POST" && path === "/pair-create") {
      const body = await request.json();
      const now = Date.now();
      const completed = Array.isArray(body.completedIds)
        ? [...new Set(body.completedIds.map((x) => String(x || "").trim()).filter(Boolean))].slice(0, 1000)
        : [];
      const initialIsPro = Boolean(body.isPro);
      const wantsGate = Boolean(body.requestAdGate) && !initialIsPro;
      const pair = {
        pairCode: String(body.pairCode || "").trim().toUpperCase(),
        linkedDevices: [String(body.deviceRole || "pc").trim().toLowerCase() || "pc"],
        playerName: String(body.playerName || "Jugador").trim().slice(0, 24) || "Jugador",
        isPro: initialIsPro,
        hintsRemaining: Math.max(0, Math.round(Number(body.hintsRemaining) || 3)),
        completedIds: completed,
        sharedRoomCode: String(body.sharedRoomCode || "").trim().toUpperCase(),
        sharedCode: String(body.sharedCode || "").trim().toUpperCase(),
        adGateToken: wantsGate ? (String(body.adGateToken || "").trim() || `GATE-${generateRoomCode()}`) : "",
        adGateClearedToken: "",
        adGatePuzzleTitle: wantsGate ? String(body.adGatePuzzleTitle || "").trim().slice(0, 80) : "",
        adGateUpdatedAt: wantsGate ? now : 0,
        createdAt: now,
        updatedAt: now,
        expiresAt: now + 30 * 60 * 1000,
      };
      await this.ctx.storage.put("pair", pair);
      return jsonResponse({
        ok: true,
        pairCode: pair.pairCode,
        qrUri: `edgefirstpuzzle://pair?code=${pair.pairCode}`,
        webUrl: `https://edgefirst.es/play/?pair=${pair.pairCode}`,
        pair,
      });
    }

    if (request.method === "POST" && path === "/pair-sync") {
      const pair = await this.ctx.storage.get("pair");
      const now = Date.now();
      if (!pair || (pair.expiresAt && now > pair.expiresAt)) {
        return jsonResponse({ ok: false, error: "Código QR caducado o no encontrado" }, 404);
      }
      const body = await request.json();
      const role = String(body.deviceRole || "mobile").trim().toLowerCase() || "mobile";
      const devices = Array.isArray(pair.linkedDevices) ? [...pair.linkedDevices] : [];
      if (!devices.includes(role)) {
        devices.push(role);
      }
      const incomingCompleted = Array.isArray(body.completedIds)
        ? body.completedIds.map((x) => String(x || "").trim()).filter(Boolean)
        : [];
      const mergedCompleted = [...new Set([...(pair.completedIds || []), ...incomingCompleted])].slice(0, 1000);
      const incomingName = String(body.playerName || "").trim().slice(0, 24);
      const nextName =
        incomingName && incomingName.toLowerCase() !== "jugador" && incomingName.toLowerCase() !== "player"
          ? incomingName
          : (pair.playerName || incomingName || "Jugador");

      const nextIsPro = Boolean(pair.isPro) || Boolean(body.isPro);
      let nextAdGateToken = String(pair.adGateToken || "").trim();
      let nextAdGateClearedToken = String(pair.adGateClearedToken || "").trim();
      let nextAdGatePuzzleTitle = String(pair.adGatePuzzleTitle || "").trim();
      let nextAdGateUpdatedAt = Number(pair.adGateUpdatedAt) || 0;

      if (body.requestAdGate === true && !nextIsPro) {
        if (!nextAdGateToken) {
          nextAdGateToken = String(body.adGateToken || "").trim() || `GATE-${generateRoomCode()}-${now.toString(36).slice(-4)}`;
        }
        if (body.adGatePuzzleTitle !== undefined) {
          nextAdGatePuzzleTitle = String(body.adGatePuzzleTitle || "").trim().slice(0, 80);
        }
        nextAdGateUpdatedAt = now;
      }

      const clearTok = String(body.clearAdGateToken || "").trim();
      if (clearTok && (!nextAdGateToken || clearTok === nextAdGateToken || clearTok === "*")) {
        nextAdGateClearedToken = nextAdGateToken || clearTok;
        nextAdGateToken = "";
        nextAdGateUpdatedAt = now;
      }

      if (nextIsPro && nextAdGateToken) {
        nextAdGateClearedToken = nextAdGateToken;
        nextAdGateToken = "";
        nextAdGateUpdatedAt = now;
      }

      const nextPair = {
        ...pair,
        linkedDevices: devices,
        playerName: nextName,
        isPro: nextIsPro,
        hintsRemaining: Math.max(Number(pair.hintsRemaining) || 0, Number(body.hintsRemaining) || 0),
        completedIds: mergedCompleted,
        sharedRoomCode:
          body.sharedRoomCode !== undefined
            ? String(body.sharedRoomCode || "").trim().toUpperCase()
            : (pair.sharedRoomCode || ""),
        sharedCode:
          body.sharedCode !== undefined
            ? String(body.sharedCode || "").trim().toUpperCase()
            : (pair.sharedCode || ""),
        adGateToken: nextAdGateToken,
        adGateClearedToken: nextAdGateClearedToken,
        adGatePuzzleTitle: nextAdGatePuzzleTitle,
        adGateUpdatedAt: nextAdGateUpdatedAt,
        updatedAt: now,
        expiresAt: Math.max(Number(pair.expiresAt) || now, now + 30 * 60 * 1000),
      };
      await this.ctx.storage.put("pair", nextPair);
      return jsonResponse({ ok: true, pair: nextPair });
    }

    if (request.method === "GET" && path === "/pair-get") {
      const pair = await this.ctx.storage.get("pair");
      if (!pair || (pair.expiresAt && Date.now() > pair.expiresAt)) {
        return jsonResponse({ ok: false, error: "Código QR caducado o no encontrado" }, 404);
      }
      return jsonResponse({ ok: true, pair });
    }

    if (request.method === "GET" && path === "/ads-desktop-get") {
      const saved = await this.ctx.storage.get("desktopAds");
      const ads = Array.isArray(saved) && saved.length > 0 ? saved : DEFAULT_DESKTOP_ADS;
      return jsonResponse({ ok: true, version: 1, ads });
    }

    if (request.method === "POST" && path === "/ads-desktop-set") {
      const body = await request.json();
      if (!Array.isArray(body.ads) || body.ads.length === 0) {
        return jsonResponse({ ok: false, error: "Se requiere un array ads no vacío" }, 400);
      }
      await this.ctx.storage.put("desktopAds", body.ads.slice(0, 20));
      return jsonResponse({ ok: true, count: body.ads.length });
    }

    if (request.method === "POST" && path === "/ads-event") {
      const body = await request.json();
      const adId = String(body.adId || "unknown").trim().slice(0, 64) || "unknown";
      const placement = String(body.placement || "banner").trim().slice(0, 32) || "banner";
      const eventType = String(body.eventType || "impression").trim().slice(0, 32) || "impression";
      const stats = (await this.ctx.storage.get("desktopAdStats")) || {
        impressions: 0,
        clicks: 0,
        rewards: 0,
        byAd: {},
      };
      if (eventType === "click") stats.clicks += 1;
      else if (eventType === "reward") stats.rewards += 1;
      else stats.impressions += 1;

      const entry = stats.byAd[adId] || { impressions: 0, clicks: 0, rewards: 0, lastPlacement: placement };
      if (eventType === "click") entry.clicks += 1;
      else if (eventType === "reward") entry.rewards += 1;
      else entry.impressions += 1;
      entry.lastPlacement = placement;
      entry.updatedAt = Date.now();
      stats.byAd[adId] = entry;
      await this.ctx.storage.put("desktopAdStats", stats);
      return jsonResponse({ ok: true, stats });
    }

    if (request.method === "GET" && path === "/ads-stats") {
      const stats = (await this.ctx.storage.get("desktopAdStats")) || {
        impressions: 0,
        clicks: 0,
        rewards: 0,
        byAd: {},
      };
      return jsonResponse({ ok: true, stats });
    }

    if (request.method === "POST" && path === "/presence-ping") {
      const now = Date.now();
      const TTL_MS = 130000;
      if (!this.activeSessions) this.activeSessions = new Map();
      const body = await request.json();
      const sid = String(body.sessionId || "").trim().slice(0, 40);
      if (!sid) return jsonResponse({ ok: false, error: "missing sessionId" }, 400);

      const platformRaw = String(body.platform || "mobile").toLowerCase();
      const platform = platformRaw === "web" || platformRaw === "desktop" ? platformRaw : "mobile";
      const isPro = Boolean(body.isPro);
      const screenRaw = String(body.screen || "gallery").toLowerCase();
      const screen = screenRaw === "playing" || screenRaw === "online" ? screenRaw : "gallery";
      const lang = String(body.lang || "en").trim().toLowerCase().slice(0, 8) || "en";
      const country = String(body.country || "??").trim().toUpperCase().slice(0, 4) || "??";
      const version = String(body.version || "1.0.2").trim().slice(0, 16);
      const inRoom = Boolean(body.inRoom);

      this.activeSessions.set(sid, { platform, isPro, screen, lang, country, version, inRoom, lastSeen: now });
      for (const [k, v] of this.activeSessions.entries()) {
        if (now - v.lastSeen > TTL_MS) this.activeSessions.delete(k);
      }

      const dateKey = new Date(now).toISOString().slice(0, 10);
      if (!this.dailyPresence || this.dailyPresence.dateKey !== dateKey) {
        const stored = await this.ctx.storage.get("dailyPresence");
        if (stored && stored.dateKey === dateKey) {
          this.dailyPresence = {
            dateKey,
            peakOnline: Number(stored.peakOnline) || 0,
            seenIds: new Set(Array.isArray(stored.seenIds) ? stored.seenIds : []),
            byCountryToday: stored.byCountryToday || {},
          };
        } else {
          this.dailyPresence = { dateKey, peakOnline: 0, seenIds: new Set(), byCountryToday: {} };
        }
      }

      let dirty = false;
      const onlineNow = this.activeSessions.size;
      if (onlineNow > this.dailyPresence.peakOnline) {
        this.dailyPresence.peakOnline = onlineNow;
        dirty = true;
      }
      if (!this.dailyPresence.seenIds.has(sid)) {
        this.dailyPresence.seenIds.add(sid);
        this.dailyPresence.byCountryToday[country] = (this.dailyPresence.byCountryToday[country] || 0) + 1;
        dirty = true;
      }
      if (dirty) {
        const cappedIds = Array.from(this.dailyPresence.seenIds).slice(-2000);
        await this.ctx.storage.put("dailyPresence", {
          dateKey: this.dailyPresence.dateKey,
          peakOnline: this.dailyPresence.peakOnline,
          seenIds: cappedIds,
          byCountryToday: this.dailyPresence.byCountryToday,
        });
      }

      return jsonResponse({ ok: true, onlineNow });
    }

    if (request.method === "GET" && path === "/presence-stats") {
      const now = Date.now();
      const TTL_MS = 130000;
      if (!this.activeSessions) this.activeSessions = new Map();
      for (const [k, v] of this.activeSessions.entries()) {
        if (now - v.lastSeen > TTL_MS) this.activeSessions.delete(k);
      }

      const dateKey = new Date(now).toISOString().slice(0, 10);
      if (!this.dailyPresence || this.dailyPresence.dateKey !== dateKey) {
        const stored = await this.ctx.storage.get("dailyPresence");
        if (stored && stored.dateKey === dateKey) {
          this.dailyPresence = {
            dateKey,
            peakOnline: Number(stored.peakOnline) || 0,
            seenIds: new Set(Array.isArray(stored.seenIds) ? stored.seenIds : []),
            byCountryToday: stored.byCountryToday || {},
          };
        } else {
          this.dailyPresence = { dateKey, peakOnline: 0, seenIds: new Set(), byCountryToday: {} };
        }
      }

      const byPlatform = { mobile: 0, web: 0, desktop: 0 };
      const byEdition = { free: 0, pro: 0 };
      const byScreen = { gallery: 0, playing: 0, online: 0 };
      const byCountryNow = {};
      const byLangNow = {};
      const byVersionNow = {};
      let inRoomsNow = 0;

      for (const s of this.activeSessions.values()) {
        byPlatform[s.platform] = (byPlatform[s.platform] || 0) + 1;
        if (s.isPro) byEdition.pro += 1; else byEdition.free += 1;
        byScreen[s.screen] = (byScreen[s.screen] || 0) + 1;
        byCountryNow[s.country] = (byCountryNow[s.country] || 0) + 1;
        byLangNow[s.lang] = (byLangNow[s.lang] || 0) + 1;
        byVersionNow[s.version] = (byVersionNow[s.version] || 0) + 1;
        if (s.inRoom) inRoomsNow += 1;
      }

      return jsonResponse({
        ok: true,
        serverTime: new Date(now).toISOString(),
        onlineNow: this.activeSessions.size,
        inRoomsNow,
        byPlatform,
        byEdition,
        byScreen,
        byCountryNow,
        byLangNow,
        byVersionNow,
        today: {
          dateKey: this.dailyPresence.dateKey,
          peakOnline: this.dailyPresence.peakOnline,
          uniqueSessionsToday: this.dailyPresence.seenIds.size,
          byCountryToday: this.dailyPresence.byCountryToday,
        },
      });
    }

    return jsonResponse({ ok: false, error: "Not found" }, 404);
  }
}

export class MatchmakerDO extends DurableObject {
  async fetch(request) {
    const url = new URL(request.url);
    if (request.method === "POST" && url.pathname === "/dequeue") {
      const now = Date.now();
      const queue = (await this.ctx.storage.get("queue")) || [];
      const fresh = queue.filter((entry) => now - entry.createdAt < 120000);
      if (fresh.length > 0) {
        const match = fresh.shift();
        await this.ctx.storage.put("queue", fresh);
        return jsonResponse({ found: true, roomCode: match.roomCode });
      }
      await this.ctx.storage.put("queue", fresh);
      return jsonResponse({ found: false });
    }

    if (request.method === "POST" && url.pathname === "/enqueue") {
      const body = await request.json();
      const now = Date.now();
      const queue = (await this.ctx.storage.get("queue")) || [];
      const fresh = queue.filter((entry) => now - entry.createdAt < 120000);
      fresh.push({ roomCode: body.roomCode, createdAt: now });
      await this.ctx.storage.put("queue", fresh);
      return jsonResponse({ ok: true });
    }

    return jsonResponse({ ok: false }, 404);
  }
}

export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: CORS_HEADERS });
    }

    const url = new URL(request.url);
    const path = url.pathname;

    if (path === "/" || path === "/health") {
      return jsonResponse({
        ok: true,
        service: "panoramix-online",
        features: ["versus", "coop", "daily", "share", "pair", "desktop-ads"],
      });
    }

    if (request.method === "POST" && path === "/api/rooms/create") {
      const body = await request.json();
      const roomCode = generateRoomCode();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(roomCode));
      return stub.fetch("https://room/init", {
        method: "POST",
        body: JSON.stringify({ ...body, roomCode }),
      });
    }

    if (request.method === "POST" && path === "/api/rooms/join") {
      const body = await request.json();
      const code = String(body.roomCode || "").trim().toUpperCase();
      if (!code) {
        return jsonResponse({ ok: false, error: "Código vacío" }, 400);
      }
      const stub = env.ROOMS.get(env.ROOMS.idFromName(code));
      return stub.fetch("https://room/join", {
        method: "POST",
        body: JSON.stringify({ playerName: body.playerName }),
      });
    }

    if (request.method === "POST" && path === "/api/matchmaking") {
      const body = await request.json();
      const lobby = env.LOBBY.get(env.LOBBY.idFromName("global-lobby"));
      const deqRes = await lobby.fetch("https://lobby/dequeue", { method: "POST" });
      const deqData = await deqRes.json();
      if (deqData.found && deqData.roomCode) {
        const roomStub = env.ROOMS.get(env.ROOMS.idFromName(deqData.roomCode));
        const joinRes = await roomStub.fetch("https://room/join", {
          method: "POST",
          body: JSON.stringify({ playerName: body.playerName }),
        });
        if (joinRes.ok) {
          const joinJson = await joinRes.json();
          return jsonResponse({ ...joinJson, matched: true, roomCode: deqData.roomCode });
        }
      }

      const roomCode = generateRoomCode();
      const roomStub = env.ROOMS.get(env.ROOMS.idFromName(roomCode));
      const initRes = await roomStub.fetch("https://room/init", {
        method: "POST",
        body: JSON.stringify({ ...body, roomCode, isPublic: true }),
      });
      const initJson = await initRes.json();
      await lobby.fetch("https://lobby/enqueue", {
        method: "POST",
        body: JSON.stringify({ roomCode }),
      });
      return jsonResponse({ ...initJson, matched: false, roomCode });
    }

    const coopSyncMatch = path.match(/^\/api\/rooms\/([A-Z0-9]+)\/coop-sync$/i);
    if (request.method === "POST" && coopSyncMatch) {
      const code = coopSyncMatch[1].toUpperCase();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(code));
      return stub.fetch("https://room/coop-sync", {
        method: "POST",
        body: await request.text(),
      });
    }

    const progressMatch = path.match(/^\/api\/rooms\/([A-Z0-9]+)\/progress$/i);
    if (request.method === "POST" && progressMatch) {
      const code = progressMatch[1].toUpperCase();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(code));
      return stub.fetch("https://room/progress", {
        method: "POST",
        body: await request.text(),
      });
    }

    const chatMatch = path.match(/^\/api\/rooms\/([A-Z0-9]+)\/chat$/i);
    if (request.method === "POST" && chatMatch) {
      const code = chatMatch[1].toUpperCase();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(code));
      return stub.fetch("https://room/chat", {
        method: "POST",
        body: await request.text(),
      });
    }

    const stateMatch = path.match(/^\/api\/rooms\/([A-Z0-9]+)$/i);
    if (request.method === "GET" && stateMatch) {
      const code = stateMatch[1].toUpperCase();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(code));
      return stub.fetch("https://room/state", { method: "GET" });
    }

    if (request.method === "GET" && path === "/api/daily/today") {
      const dateKey = getUtcDateKey();
      const seed = hashDateSeed(dateKey);
      const stub = env.ROOMS.get(env.ROOMS.idFromName(`DAILY-${dateKey}`));
      return stub.fetch(
        `https://daily/daily-init-get?dateKey=${encodeURIComponent(dateKey)}&seed=${seed}`,
        { method: "GET" }
      );
    }

    const dailyScoreMatch = path.match(/^\/api\/daily\/(\d{4}-\d{2}-\d{2})\/score$/);
    if (request.method === "POST" && dailyScoreMatch) {
      const dateKey = dailyScoreMatch[1];
      const seed = hashDateSeed(dateKey);
      const raw = await request.json();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(`DAILY-${dateKey}`));
      return stub.fetch("https://daily/daily-score", {
        method: "POST",
        body: JSON.stringify({ ...raw, dateKey, seed }),
      });
    }

    if (request.method === "POST" && path === "/api/shares/create") {
      const body = await request.json();
      if (!body.imageUrl) {
        return jsonResponse({ ok: false, error: "Este puzzle no tiene URL pública para compartir." }, 400);
      }
      const code = generateRoomCode();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(`SHARE-${code}`));
      return stub.fetch("https://share/share-save", {
        method: "POST",
        body: JSON.stringify({ ...body, code }),
      });
    }

    const shareGetMatch = path.match(/^\/api\/shares\/([A-Z0-9]+)$/i);
    if (request.method === "GET" && shareGetMatch) {
      const code = shareGetMatch[1].toUpperCase();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(`SHARE-${code}`));
      return stub.fetch("https://share/share-get", { method: "GET" });
    }

    if (request.method === "POST" && path === "/api/pair/create") {
      const body = await request.json();
      const pairCode = generateRoomCode();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(`PAIR-${pairCode}`));
      return stub.fetch("https://pair/pair-create", {
        method: "POST",
        body: JSON.stringify({ ...body, pairCode }),
      });
    }

    const pairSyncMatch = path.match(/^\/api\/pair\/([A-Z0-9]+)\/sync$/i);
    if (request.method === "POST" && pairSyncMatch) {
      const pairCode = pairSyncMatch[1].toUpperCase();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(`PAIR-${pairCode}`));
      return stub.fetch("https://pair/pair-sync", {
        method: "POST",
        body: await request.text(),
      });
    }

    const pairGetMatch = path.match(/^\/api\/pair\/([A-Z0-9]+)$/i);
    if (request.method === "GET" && pairGetMatch) {
      const pairCode = pairGetMatch[1].toUpperCase();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(`PAIR-${pairCode}`));
      return stub.fetch("https://pair/pair-get", { method: "GET" });
    }

    if (request.method === "GET" && path === "/api/ads/desktop") {
      const stub = env.ROOMS.get(env.ROOMS.idFromName("DESKTOP-ADS-GLOBAL"));
      return stub.fetch("https://ads/ads-desktop-get", { method: "GET" });
    }

    if (request.method === "POST" && path === "/api/ads/desktop") {
      const stub = env.ROOMS.get(env.ROOMS.idFromName("DESKTOP-ADS-GLOBAL"));
      return stub.fetch("https://ads/ads-desktop-set", {
        method: "POST",
        body: await request.text(),
      });
    }

    if (request.method === "POST" && path === "/api/ads/event") {
      const stub = env.ROOMS.get(env.ROOMS.idFromName("DESKTOP-ADS-GLOBAL"));
      return stub.fetch("https://ads/ads-event", {
        method: "POST",
        body: await request.text(),
      });
    }

    if (request.method === "GET" && path === "/api/ads/stats") {
      const stub = env.ROOMS.get(env.ROOMS.idFromName("DESKTOP-ADS-GLOBAL"));
      return stub.fetch("https://ads/ads-stats", { method: "GET" });
    }

    if (request.method === "GET" && path === "/api/geo") {
      const country = (request.cf && request.cf.country) ? String(request.cf.country).toUpperCase() : null;
      return jsonResponse({ ok: true, country });
    }

    if (request.method === "POST" && path === "/api/presence/ping") {
      const body = await request.json();
      const country = (request.cf && request.cf.country) ? String(request.cf.country).toUpperCase() : "??";
      const stub = env.ROOMS.get(env.ROOMS.idFromName("PRESENCE-GLOBAL"));
      return stub.fetch("https://presence/presence-ping", {
        method: "POST",
        body: JSON.stringify({ ...body, country }),
      });
    }

    if (request.method === "GET" && path === "/api/presence/stats") {
      const key = url.searchParams.get("key") || "";
      if (key !== "ef92k8m4") {
        return jsonResponse({ ok: false, error: "Unauthorized" }, 401);
      }
      const stub = env.ROOMS.get(env.ROOMS.idFromName("PRESENCE-GLOBAL"));
      return stub.fetch("https://presence/presence-stats", { method: "GET" });
    }

    return jsonResponse({ ok: false, error: "Ruta no encontrada" }, 404);
  },
};
