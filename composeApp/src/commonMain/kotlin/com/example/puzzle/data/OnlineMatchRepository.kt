package com.example.puzzle.data

import com.example.puzzle.model.CutStyle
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

data class CoopPlayerState(
    val id: String,
    val name: String,
    val placedCount: Int,
    val colorHex: String,
    val activePieceId: Int?,
    val activeX: Float,
    val activeY: Float
)

data class OnlineChatMessage(
    val id: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val ts: Long
)

data class OnlineRoomState(
    val roomCode: String,
    val role: String,
    val mode: String = "versus",
    val seed: Int = 42,
    val cutStyleId: String = "classic",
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
    val guest: OnlinePlayerState?,
    val placedPieceIds: Set<Int> = emptySet(),
    val players: List<CoopPlayerState> = emptyList(),
    val myPlayerId: String = "host",
    val chatEnabled: Boolean = true,
    val chatMessages: List<OnlineChatMessage> = emptyList(),
    /** True for public matchmaking rooms (strangers): only preset quick phrases are allowed. */
    val isPublic: Boolean = false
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

data class DailyScoreEntry(
    val playerName: String,
    val elapsedSeconds: Int,
    val pieces: Int
)

data class DailyChallengeInfo(
    val dateKey: String,
    val seed: Int,
    val paintingIndex: Int,
    val difficultyId: String,
    val leaderboard: List<DailyScoreEntry> = emptyList()
)

data class DailyScoreResult(
    val rank: Int? = null,
    val leaderboard: List<DailyScoreEntry> = emptyList()
)

data class SharedPuzzleData(
    val code: String,
    val title: String,
    val artist: String,
    val imageUrl: String,
    val difficultyId: String,
    val cols: Int,
    val rows: Int,
    val cutStyleId: String,
    val seed: Int
)

object OnlineMatchRepository {
    var serverBaseUrl: String = "https://panoramix-online.androidkantabria.workers.dev"

    /** Preset quick phrases: the ONLY chat allowed in public matchmaking rooms (no free text with strangers). */
    val PUBLIC_QUICK_PHRASES: List<String> = listOf(
        "👋 ¡Hola!",
        "👍 ¡Bien hecho!",
        "😄 ¡Genial!",
        "🧩 Voy con los bordes",
        "🎨 Busco el centro",
        "⏳ Un momento",
        "🙏 ¡Gracias!",
        "🏆 ¡Buena partida!"
    )

    private val publicRoomCodes = mutableSetOf<String>()
    private val blockedChatKeys = mutableSetOf<String>()

    fun isChatSenderBlocked(roomCode: String, senderId: String): Boolean =
        "${roomCode.uppercase()}:$senderId" in blockedChatKeys

    fun blockChatSender(roomCode: String, senderId: String) {
        blockedChatKeys += "${roomCode.uppercase()}:$senderId"
    }

    /** Messages safe to display: hides blocked senders and any non-preset text in public rooms. */
    fun visibleChatMessages(room: OnlineRoomState): List<OnlineChatMessage> =
        room.chatMessages.filter { msg ->
            val mine = msg.senderId == room.myPlayerId
            (mine || !isChatSenderBlocked(room.roomCode, msg.senderId)) &&
                (!room.isPublic || mine || msg.text in PUBLIC_QUICK_PHRASES)
        }

    fun reportChatMessage(room: OnlineRoomState, msg: OnlineChatMessage) {
        blockChatSender(room.roomCode, msg.senderId)
        BugReportRepository.submitReportFireAndForget(
            reportType = "user_bug",
            severity = "high",
            title = "[CHAT REPORT] Sala ${room.roomCode}",
            description = "Reported sender: ${msg.senderName} (${msg.senderId})\nPublic room: ${room.isPublic}\nMessage: ${msg.text}",
            screen = "online_chat"
        )
    }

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
        isPublic: Boolean,
        mode: String = "versus",
        cutStyle: CutStyle = CutStyle.CLASSIC,
        chatEnabled: Boolean = true
    ): String {
        val imageUrl = painting.imageUrl ?: painting.thumbnailUrl ?: ""
        return """{
            "playerName": ${jsonEscape(playerName.ifBlank { "Jugador" })},
            "isPublic": $isPublic,
            "mode": ${jsonEscape(mode)},
            "cutStyle": ${jsonEscape(cutStyle.id)},
            "chatEnabled": $chatEnabled,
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
        isPublic: Boolean = false,
        mode: String = "versus",
        cutStyle: CutStyle = CutStyle.CLASSIC,
        chatEnabled: Boolean = true
    ): OnlineMatchResult {
        val body = buildRoomRequestJson(playerName, painting, difficulty, isPublic, mode, cutStyle, chatEnabled)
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
        difficulty: DifficultyLevel,
        chatEnabled: Boolean = true
    ): OnlineMatchResult {
        val body = buildRoomRequestJson(playerName, painting, difficulty, isPublic = true, chatEnabled = chatEnabled)
        val raw = httpPostJson("${serverBaseUrl.trimEnd('/')}/api/matchmaking", body)
            ?: return OnlineMatchResult(error = "Sin conexión con el servidor de matchmaking.")
        val result = parseMatchResult(raw, fallbackRole = "host")
        val code = result.room?.roomCode?.uppercase()
        if (!code.isNullOrBlank()) publicRoomCodes += code
        return result.copy(room = result.room?.copy(isPublic = true))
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

    suspend fun syncCoopRoom(
        roomCode: String,
        playerId: String,
        playerName: String,
        newlyPlacedIds: Set<Int>,
        activePieceId: Int?,
        activeX: Float,
        activeY: Float
    ): OnlineRoomState? {
        val idsJson = newlyPlacedIds.joinToString(",", "[", "]")
        val activePieceJson = activePieceId?.toString() ?: "null"
        val body = """{
            "playerId": ${jsonEscape(playerId)},
            "playerName": ${jsonEscape(playerName.ifBlank { "Jugador" })},
            "newlyPlacedIds": $idsJson,
            "activePieceId": $activePieceJson,
            "activeX": $activeX,
            "activeY": $activeY
        }""".trimIndent()
        val raw = httpPostJson("${serverBaseUrl.trimEnd('/')}/api/rooms/${roomCode.trim().uppercase()}/coop-sync", body)
            ?: return null
        return parseMatchResult(raw, fallbackRole = playerId).room
    }

    suspend fun fetchRoomState(roomCode: String, myRole: String): OnlineRoomState? {
        val raw = httpGetText("${serverBaseUrl.trimEnd('/')}/api/rooms/${roomCode.trim().uppercase()}")
            ?: return null
        return parseMatchResult(raw, fallbackRole = myRole).room
    }

    suspend fun sendChatMessage(
        roomCode: String,
        senderId: String,
        senderName: String,
        text: String
    ): OnlineRoomState? {
        val clean = text.trim().take(220)
        if (clean.isEmpty()) return null
        val body = """{"senderId": ${jsonEscape(senderId)}, "senderName": ${jsonEscape(senderName.ifBlank { "Jugador" })}, "text": ${jsonEscape(clean)}}"""
        val raw = httpPostJson("${serverBaseUrl.trimEnd('/')}/api/rooms/${roomCode.trim().uppercase()}/chat", body)
            ?: return null
        return parseMatchResult(raw, fallbackRole = senderId).room
    }

    suspend fun sendPresencePing(
        sessionId: String,
        platform: String,
        isPro: Boolean,
        screen: String,
        lang: String,
        version: String = "1.0.2",
        inRoom: Boolean = false
    ) {
        val body = """{"sessionId": ${jsonEscape(sessionId)}, "platform": ${jsonEscape(platform)}, "isPro": $isPro, "screen": ${jsonEscape(screen)}, "lang": ${jsonEscape(lang)}, "version": ${jsonEscape(version)}, "inRoom": $inRoom}"""
        runCatching {
            httpPostJson("${serverBaseUrl.trimEnd('/')}/api/presence/ping", body)
        }
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun fetchDailyChallenge(): DailyChallengeInfo? {
        val raw = httpGetText("${serverBaseUrl.trimEnd('/')}/api/daily/today") ?: return null
        val root = SimpleJson.parseObject(raw) ?: return null
        if (root["ok"] as? Boolean != true) return null
        val dateKey = (root["dateKey"] as? String).orEmpty()
        val seed = (root["seed"] as? Number)?.toInt() ?: 20261210
        val paintingIndex = (root["paintingIndex"] as? Number)?.toInt() ?: 0
        val difficultyId = (root["difficultyId"] as? String) ?: "100"
        val leaderboard = parseDailyLeaderboard(root["leaderboard"] as? List<Any?>)
        return DailyChallengeInfo(
            dateKey = dateKey,
            seed = seed,
            paintingIndex = paintingIndex,
            difficultyId = difficultyId,
            leaderboard = leaderboard
        )
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun submitDailyScore(
        dateKey: String,
        playerName: String,
        elapsedSeconds: Int,
        pieces: Int
    ): DailyScoreResult? {
        val body = """{
            "playerName": ${jsonEscape(playerName.ifBlank { "Jugador" })},
            "elapsedSeconds": $elapsedSeconds,
            "pieces": $pieces
        }""".trimIndent()
        val raw = httpPostJson("${serverBaseUrl.trimEnd('/')}/api/daily/${dateKey.trim()}/score", body) ?: return null
        val root = SimpleJson.parseObject(raw) ?: return null
        if (root["ok"] as? Boolean != true) return null
        val rank = (root["rank"] as? Number)?.toInt()
        val leaderboard = parseDailyLeaderboard(root["leaderboard"] as? List<Any?>)
        return DailyScoreResult(rank = rank, leaderboard = leaderboard)
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun createSharedPuzzle(
        painting: Painting,
        difficulty: DifficultyLevel,
        cutStyle: CutStyle
    ): Pair<String?, String?> {
        val imageUrl = painting.imageUrl ?: painting.thumbnailUrl
        if (imageUrl.isNullOrBlank()) {
            return null to "Las fotos locales sin URL no se pueden compartir por código."
        }
        val body = """{
            "title": ${jsonEscape(painting.title)},
            "artist": ${jsonEscape(painting.artist)},
            "imageUrl": ${jsonEscape(imageUrl)},
            "difficultyId": ${jsonEscape(difficulty.id)},
            "cols": ${difficulty.cols},
            "rows": ${difficulty.rows},
            "cutStyle": ${jsonEscape(cutStyle.id)}
        }""".trimIndent()
        val raw = httpPostJson("${serverBaseUrl.trimEnd('/')}/api/shares/create", body)
            ?: return null to "Sin conexión con el servidor al crear el código."
        val root = SimpleJson.parseObject(raw) ?: return null to "Respuesta inválida del servidor."
        if (root["ok"] as? Boolean != true) {
            return null to ((root["error"] as? String) ?: "No se pudo generar el código.")
        }
        return (root["code"] as? String) to null
    }

    @Suppress("UNCHECKED_CAST")
    suspend fun fetchSharedPuzzle(code: String): Pair<SharedPuzzleData?, String?> {
        val clean = code.trim().uppercase()
        if (clean.isEmpty()) return null to "Introduce un código válido."
        val raw = httpGetText("${serverBaseUrl.trimEnd('/')}/api/shares/$clean")
            ?: return null to "Código \"$clean\" no encontrado o servidor sin conexión."
        val root = SimpleJson.parseObject(raw) ?: return null to "Respuesta inválida."
        if (root["ok"] as? Boolean != true) {
            return null to ((root["error"] as? String) ?: "Código no encontrado.")
        }
        val map = root["share"] as? Map<String, Any?> ?: return null to "Datos incompletos."
        return SharedPuzzleData(
            code = (map["code"] as? String) ?: clean,
            title = (map["title"] as? String) ?: "Puzzle compartido",
            artist = (map["artist"] as? String) ?: "EdgeFirst Puzzle",
            imageUrl = (map["imageUrl"] as? String).orEmpty(),
            difficultyId = (map["difficultyId"] as? String) ?: "36",
            cols = (map["cols"] as? Number)?.toInt() ?: 6,
            rows = (map["rows"] as? Number)?.toInt() ?: 6,
            cutStyleId = (map["cutStyle"] as? String) ?: "classic",
            seed = (map["seed"] as? Number)?.toInt() ?: 42
        ) to null
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseDailyLeaderboard(rawList: List<Any?>?): List<DailyScoreEntry> {
        if (rawList == null) return emptyList()
        return rawList.mapNotNull { item ->
            val m = item as? Map<String, Any?> ?: return@mapNotNull null
            DailyScoreEntry(
                playerName = (m["playerName"] as? String) ?: "Jugador",
                elapsedSeconds = (m["elapsedSeconds"] as? Number)?.toInt() ?: 0,
                pieces = (m["pieces"] as? Number)?.toInt() ?: 100
            )
        }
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
        val playerId = (root["playerId"] as? String) ?: role
        val matched = root["matched"] as? Boolean ?: false
        return OnlineMatchResult(
            room = parseRoom(roomMap, role, playerId),
            matched = matched
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseRoom(map: Map<String, Any?>, role: String, myPlayerId: String): OnlineRoomState {
        val hostMap = map["host"] as? Map<String, Any?> ?: emptyMap()
        val guestMap = map["guest"] as? Map<String, Any?>
        val placedIdsRaw = map["placedPieceIds"] as? List<Any?>
        val placedIds = placedIdsRaw?.mapNotNull { (it as? Number)?.toInt() }?.toSet() ?: emptySet()
        val playersRaw = map["players"] as? List<Any?>
        val players = playersRaw?.mapNotNull { item ->
            val pm = item as? Map<String, Any?> ?: return@mapNotNull null
            CoopPlayerState(
                id = (pm["id"] as? String) ?: "host",
                name = (pm["name"] as? String)?.takeIf { it.isNotBlank() } ?: "Jugador",
                placedCount = (pm["placedCount"] as? Number)?.toInt() ?: 0,
                colorHex = (pm["color"] as? String) ?: "#0EA5E9",
                activePieceId = (pm["activePieceId"] as? Number)?.toInt(),
                activeX = (pm["activeX"] as? Number)?.toFloat() ?: 0f,
                activeY = (pm["activeY"] as? Number)?.toFloat() ?: 0f
            )
        } ?: emptyList()

        val chatMessagesRaw = map["chatMessages"] as? List<Any?>
        val chatMessages = chatMessagesRaw?.mapNotNull { item ->
            val cm = item as? Map<String, Any?> ?: return@mapNotNull null
            val txt = (cm["text"] as? String).orEmpty()
            if (txt.isBlank()) return@mapNotNull null
            OnlineChatMessage(
                id = (cm["id"] as? String).orEmpty(),
                senderId = (cm["senderId"] as? String) ?: "host",
                senderName = (cm["senderName"] as? String)?.takeIf { it.isNotBlank() } ?: "Jugador",
                text = txt,
                ts = (cm["ts"] as? Number)?.toLong() ?: 0L
            )
        } ?: emptyList()

        return OnlineRoomState(
            roomCode = (map["roomCode"] as? String).orEmpty(),
            role = role,
            mode = (map["mode"] as? String) ?: "versus",
            seed = (map["seed"] as? Number)?.toInt() ?: 42,
            cutStyleId = (map["cutStyle"] as? String) ?: "classic",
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
            guest = guestMap?.let { parsePlayer(it, "Jugador 2") },
            placedPieceIds = placedIds,
            players = players,
            myPlayerId = myPlayerId,
            chatEnabled = (map["chatEnabled"] as? Boolean) ?: true,
            chatMessages = chatMessages,
            isPublic = (map["isPublic"] as? Boolean)
                ?: ((map["roomCode"] as? String).orEmpty().uppercase() in publicRoomCodes)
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
