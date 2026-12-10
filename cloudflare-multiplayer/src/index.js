import { DurableObject } from "cloudflare:workers";

const CORS_HEADERS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type",
};

const COOP_COLORS = ["#0EA5E9", "#10B981", "#F59E0B", "#EC4899"];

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
        difficultyId: "36",
        leaderboard: (daily.leaderboard || []).slice(0, 20),
      });
    }

    if (request.method === "POST" && path === "/daily-score") {
      const body = await request.json();
      const dateKey = String(body.dateKey || getUtcDateKey());
      const seed = Number(body.seed) || hashDateSeed(dateKey);
      const playerName = String(body.playerName || "Jugador").trim().slice(0, 24) || "Jugador";
      const elapsedSeconds = Math.max(1, Math.round(Number(body.elapsedSeconds) || 0));
      const pieces = Math.max(4, Math.round(Number(body.pieces) || 36));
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
        artist: String(body.artist || "PanoraMix").slice(0, 60),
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
      return jsonResponse({ ok: true, service: "panoramix-online", features: ["versus", "coop", "daily", "share"] });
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

    return jsonResponse({ ok: false, error: "Ruta no encontrada" }, 404);
  },
};
