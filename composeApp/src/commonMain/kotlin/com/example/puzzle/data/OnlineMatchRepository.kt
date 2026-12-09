package com.example.puzzle.data

import com.example.puzzle.model.DifficultyLevel
import com.example.puzzle.model.Painting
import com.example.puzzle.network.httpGetText
import com.example.puzzle.network.httpPostJson

data class OnlinePlayerState(
    val name: String,
    val placedCount: Int,
    val elapsedSeconds: Int,
    val completed: Boolean
)

data class OnlineRoomState(
    val roomCode: String,
    val role: String,
    val paintingId: String,
    val paintingTitle: String,
    val paintingImageUrl: String,
    val difficultyId: String,
    val cols: Int,
    val rows: Int,
    val totalPieces: Int,
    val status: String,
    val winner: String?,
    val host: OnlinePlayerState,
    val guest: OnlinePlayerState?
) {
    val opponent: OnlinePlayerState?
        get() = if (role == "host") guest else host

    val me: OnlinePlayerState
        get() = if (role == "guest") (guest ?: host) else host
}

data class OnlineMatchResult(
    val room: OnlineRoomState? = null,
    val matched: Boolean = false,
    val error: String? = null
)

object OnlineMatchRepository {
    // Update this URL after running `npx wrangler deploy` inside cloudflare-multiplayer/
    var serverBaseUrl: String = "https://panoramix-online.nodpp42.workers.dev"

    private fun jsonEscape(value: String): String = buildString {
        append('"')
        for (ch in value) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
        append('"')
    }

    private fun buildRoomRequestJson(
        playerName: String,
        painting: Painting,
        difficulty: DifficultyLevel,
        isPublic: Boolean
    ): String {
        val imageUrl = painting.imageUrl ?: painting.thumbnailUrl ?: ""
        return """{
            "playerName": ${jsonEscape(playerName.ifBlank { "Jugador" })},
            "isPublic": $isPublic,
            "paintingId": ${jsonEscape(painting.id)},
            "paintingTitle": ${jsonEscape(painting.title)},
            "paintingImageUrl": ${jsonEscape(imageUrl)},
            "difficultyId": ${jsonEscape(difficulty.id)},
            "cols": ${difficulty.cols},
            "rows": ${difficulty.rows}
        }""".trimIndent()
    }

    suspend fun createRoom(
        playerName: String,
        painting: Painting,
        difficulty: DifficultyLevel,
        isPublic: Boolean = false
    ): OnlineMatchResult {
        val body = buildRoomRequestJson(playerName, painting, difficulty, isPublic)
        val raw = httpPostJson("${serverBaseUrl.trimEnd('/')}/api/rooms/create", body)
            ?: return OnlineMatchResult(error = "Sin conexión con el servidor online.")
        return parseMatchResult(raw, fallbackRole = "host")
    }

    suspend fun joinRoom(roomCode: String, playerName: String): OnlineMatchResult {
        val cleanCode = roomCode.trim().uppercase()
        if (cleanCode.isEmpty()) return OnlineMatchResult(error = "Introduce un ID de sala válido.")
        val body = """{"roomCode": ${jsonEscape(cleanCode)}, "playerName": ${jsonEscape(playerName.ifBlank { "Jugador 2" })}}"""
        val raw = httpPostJson("${serverBaseUrl.trimEnd('/')}/api/rooms/join", body)
            ?: return OnlineMatchResult(error = "No se encontró la sala \"$cleanCode\" o el servidor no responde.")
        return parseMatchResult(raw, fallbackRole = "guest")
    }

    suspend fun findMatch(
        playerName: String,
        painting: Painting,
        difficulty: DifficultyLevel
    ): OnlineMatchResult {
        val body = buildRoomRequestJson(playerName, painting, difficulty, isPublic = true)
        val raw = httpPostJson("${serverBaseUrl.trimEnd('/')}/api/matchmaking", body)
            ?: return OnlineMatchResult(error = "Sin conexión con el servidor de matchmaking.")
        return parseMatchResult(raw, fallbackRole = "host")
    }

    suspend fun sendProgress(
        roomCode: String,
        role: String,
        placedCount: Int,
        elapsedSeconds: Int,
        completed: Boolean
    ): OnlineRoomState? {
        val body = """{"role": ${jsonEscape(role)}, "placedCount": $placedCount, "elapsedSeconds": $elapsedSeconds, "completed": $completed}"""
        val raw = httpPostJson("${serverBaseUrl.trimEnd('/')}/api/rooms/${roomCode.trim().uppercase()}/progress", body)
            ?: return null
        return parseMatchResult(raw, fallbackRole = role).room
    }

    suspend fun fetchRoomState(roomCode: String, myRole: String): OnlineRoomState? {
        val raw = httpGetText("${serverBaseUrl.trimEnd('/')}/api/rooms/${roomCode.trim().uppercase()}")
            ?: return null
        return parseMatchResult(raw, fallbackRole = myRole).room
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseMatchResult(raw: String, fallbackRole: String): OnlineMatchResult {
        val root = SimpleJson.parseObject(raw)
            ?: return OnlineMatchResult(error = "Respuesta inválida del servidor.")
        val ok = root["ok"] as? Boolean ?: false
        if (!ok) {
            val err = (root["error"] as? String) ?: "Error del servidor online."
            return OnlineMatchResult(error = err)
        }
        val roomMap = root["room"] as? Map<String, Any?>
            ?: return OnlineMatchResult(error = "Datos de sala incompletos.")
        val role = (root["role"] as? String) ?: fallbackRole
        val matched = root["matched"] as? Boolean ?: false
        return OnlineMatchResult(
            room = parseRoom(roomMap, role),
            matched = matched
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseRoom(map: Map<String, Any?>, role: String): OnlineRoomState {
        val hostMap = map["host"] as? Map<String, Any?> ?: emptyMap()
        val guestMap = map["guest"] as? Map<String, Any?>
        return OnlineRoomState(
            roomCode = (map["roomCode"] as? String).orEmpty(),
            role = role,
            paintingId = (map["paintingId"] as? String).orEmpty(),
            paintingTitle = (map["paintingTitle"] as? String) ?: "Puzzle Online",
            paintingImageUrl = (map["paintingImageUrl"] as? String).orEmpty(),
            difficultyId = (map["difficultyId"] as? String) ?: "16",
            cols = (map["cols"] as? Number)?.toInt() ?: 4,
            rows = (map["rows"] as? Number)?.toInt() ?: 4,
            totalPieces = (map["totalPieces"] as? Number)?.toInt() ?: 16,
            status = (map["status"] as? String) ?: "waiting",
            winner = map["winner"] as? String,
            host = parsePlayer(hostMap, "Jugador 1"),
            guest = guestMap?.let { parsePlayer(it, "Jugador 2") }
        )
    }

    private fun parsePlayer(map: Map<String, Any?>, defaultName: String): OnlinePlayerState {
        return OnlinePlayerState(
            name = (map["name"] as? String)?.takeIf { it.isNotBlank() } ?: defaultName,
            placedCount = (map["placedCount"] as? Number)?.toInt() ?: 0,
            elapsedSeconds = (map["elapsedSeconds"] as? Number)?.toInt() ?: 0,
            completed = map["completed"] as? Boolean ?: false
        )
    }
}
