import { DurableObject } from "cloudflare:workers";

const CORS_HEADERS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type",
};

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

export class PuzzleRoomDO extends DurableObject {
  async fetch(request) {
    const url = new URL(request.url);
    const path = url.pathname;

    if (request.method === "POST" && path === "/init") {
      const body = await request.json();
      const now = Date.now();
      const totalPieces = (Number(body.cols) || 4) * (Number(body.rows) || 4);
      const room = {
        roomCode: body.roomCode,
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
          name: body.playerName || "Jugador 1",
          placedCount: 0,
          elapsedSeconds: 0,
          completed: false,
        },
        guest: null,
      };
      await this.ctx.storage.put("room", room);
      return jsonResponse({ ok: true, role: "host", room });
    }

    if (request.method === "POST" && path === "/join") {
      const room = await this.ctx.storage.get("room");
      if (!room) {
        return jsonResponse({ ok: false, error: "Sala no encontrada" }, 404);
      }
      const body = await request.json();
      const now = Date.now();
      if (!room.guest) {
        room.guest = {
          name: body.playerName || "Jugador 2",
          placedCount: 0,
          elapsedSeconds: 0,
          completed: false,
        };
        room.status = "playing";
        room.updatedAt = now;
        await this.ctx.storage.put("room", room);
      }
      return jsonResponse({ ok: true, role: "guest", room });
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

    if (request.method === "GET" && path === "/state") {
      const room = await this.ctx.storage.get("room");
      if (!room) {
        return jsonResponse({ ok: false, error: "Sala no encontrada" }, 404);
      }
      return jsonResponse({ ok: true, room });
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
      return jsonResponse({ ok: true, service: "panoramix-online" });
    }

    if (request.method === "POST" && path === "/api/rooms/create") {
      const body = await request.json();
      const roomCode = generateRoomCode();
      const stub = env.ROOMS.get(env.ROOMS.idFromName(roomCode));
      const res = await stub.fetch("https://room/init", {
        method: "POST",
        body: JSON.stringify({ ...body, roomCode }),
      });
      return res;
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

    return jsonResponse({ ok: false, error: "Ruta no encontrada" }, 404);
  },
};
