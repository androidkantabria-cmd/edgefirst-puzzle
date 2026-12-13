package com.example.puzzle.data

import com.example.puzzle.network.httpGetText
import com.example.puzzle.network.httpPostJson

data class QrPairSession(
    val pairCode: String,
    val qrUri: String,
    val webUrl: String,
    val linkedDevices: List<String>,
    val playerName: String,
    val isPro: Boolean,
    val hintsRemaining: Int,
    val completedIds: Set<String>,
    val sharedRoomCode: String = "",
    val sharedCode: String = "",
    val adGateToken: String = "",
    val adGateClearedToken: String = "",
    val adGatePuzzleTitle: String = "",
    val adGateUpdatedAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class DesktopRemoteAd(
    val id: String,
    val placement: String,
    val badge: String,
    val title: String,
    val subtitle: String,
    val cta: String,
    val targetUrl: String,
    val accent: String = "gold",
    val countdownSec: Int = 4,
    val rewardHints: Int = 2,
    val safeForKids: Boolean = true
)

object DeviceSyncRepository {
    private fun baseUrl(): String = OnlineMatchRepository.serverBaseUrl.trimEnd('/')

    private fun jsonEscape(text: String): String {
        val sb = StringBuilder("\"")
        for (ch in text) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> sb.append(ch)
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private fun jsonStringArray(items: Collection<String>): String =
        items.take(1000).joinToString(prefix = "[", postfix = "]") { jsonEscape(it) }

    fun extractPairCodeFromInput(rawInput: String): String? {
        val clean = rawInput.trim()
        if (clean.isEmpty()) return null
        val queryMatch = Regex("[?&](?:code|pair)=([A-Za-z0-9]{4,12})").find(clean)
        if (queryMatch != null) {
            return queryMatch.groupValues[1].uppercase()
        }
        val direct = clean.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }
        return direct.takeIf { it.length in 4..10 }
    }

    suspend fun createPairSession(
        deviceRole: String,
        playerName: String,
        isPro: Boolean,
        hintsRemaining: Int,
        completedIds: Set<String>,
        sharedRoomCode: String = "",
        sharedCode: String = "",
        requestAdGate: Boolean = false,
        adGatePuzzleTitle: String = ""
    ): Pair<QrPairSession?, String?> {
        val gateFields = if (requestAdGate) {
            ""","requestAdGate": true,"adGatePuzzleTitle": ${jsonEscape(adGatePuzzleTitle)}"""
        } else {
            ""
        }
        val body = """{
            "deviceRole": ${jsonEscape(deviceRole)},
            "playerName": ${jsonEscape(playerName)},
            "isPro": $isPro,
            "hintsRemaining": $hintsRemaining,
            "completedIds": ${jsonStringArray(completedIds)},
            "sharedRoomCode": ${jsonEscape(sharedRoomCode)},
            "sharedCode": ${jsonEscape(sharedCode)}
            $gateFields
        }""".trimIndent()
        val raw = httpPostJson("${baseUrl()}/api/pair/create", body)
            ?: return null to "Sin conexión con el servidor para generar el QR."
        return parsePairResponse(raw)
    }

    suspend fun syncPairSession(
        pairCode: String,
        deviceRole: String,
        playerName: String,
        isPro: Boolean,
        hintsRemaining: Int,
        completedIds: Set<String>,
        sharedRoomCode: String? = null,
        sharedCode: String? = null,
        requestAdGate: Boolean = false,
        adGatePuzzleTitle: String? = null,
        clearAdGateToken: String? = null
    ): Pair<QrPairSession?, String?> {
        val cleanCode = extractPairCodeFromInput(pairCode)
            ?: return null to "Código QR inválido."
        val roomField = if (sharedRoomCode != null) ""","sharedRoomCode": ${jsonEscape(sharedRoomCode)}""" else ""
        val shareField = if (sharedCode != null) ""","sharedCode": ${jsonEscape(sharedCode)}""" else ""
        val reqGateField = if (requestAdGate) ""","requestAdGate": true""" else ""
        val gateTitleField = if (adGatePuzzleTitle != null) ""","adGatePuzzleTitle": ${jsonEscape(adGatePuzzleTitle)}""" else ""
        val clearGateField = if (clearAdGateToken != null) ""","clearAdGateToken": ${jsonEscape(clearAdGateToken)}""" else ""
        val body = """{
            "deviceRole": ${jsonEscape(deviceRole)},
            "playerName": ${jsonEscape(playerName)},
            "isPro": $isPro,
            "hintsRemaining": $hintsRemaining,
            "completedIds": ${jsonStringArray(completedIds)}
            $roomField
            $shareField
            $reqGateField
            $gateTitleField
            $clearGateField
        }""".trimIndent()
        val raw = httpPostJson("${baseUrl()}/api/pair/$cleanCode/sync", body)
            ?: return null to "No se pudo conectar con el código $cleanCode."
        return parsePairResponse(raw)
    }

    suspend fun requestDesktopAdUnlock(
        existingPairCode: String?,
        deviceRole: String,
        playerName: String,
        isPro: Boolean,
        hintsRemaining: Int,
        completedIds: Set<String>,
        puzzleTitle: String
    ): Pair<QrPairSession?, String?> {
        val clean = existingPairCode?.let { extractPairCodeFromInput(it) }
        if (clean != null) {
            val (synced, _) = syncPairSession(
                pairCode = clean,
                deviceRole = deviceRole,
                playerName = playerName,
                isPro = isPro,
                hintsRemaining = hintsRemaining,
                completedIds = completedIds,
                requestAdGate = true,
                adGatePuzzleTitle = puzzleTitle
            )
            if (synced != null) return synced to null
        }
        return createPairSession(
            deviceRole = deviceRole,
            playerName = playerName,
            isPro = isPro,
            hintsRemaining = hintsRemaining,
            completedIds = completedIds,
            requestAdGate = true,
            adGatePuzzleTitle = puzzleTitle
        )
    }

    suspend fun confirmMobileAdWatched(
        pairCode: String,
        adGateToken: String,
        playerName: String,
        isPro: Boolean,
        hintsRemaining: Int,
        completedIds: Set<String>
    ): Pair<QrPairSession?, String?> = syncPairSession(
        pairCode = pairCode,
        deviceRole = "mobile",
        playerName = playerName,
        isPro = isPro,
        hintsRemaining = hintsRemaining,
        completedIds = completedIds,
        clearAdGateToken = adGateToken.ifBlank { "*" }
    )

    suspend fun fetchPairSession(pairCode: String): Pair<QrPairSession?, String?> {
        val cleanCode = extractPairCodeFromInput(pairCode)
            ?: return null to "Código QR inválido."
        val raw = httpGetText("${baseUrl()}/api/pair/$cleanCode")
            ?: return null to "Código $cleanCode no encontrado o caducado."
        return parsePairResponse(raw)
    }

    @Suppress("UNCHECKED_CAST")
    private fun parsePairResponse(raw: String): Pair<QrPairSession?, String?> {
        val root = SimpleJson.parseObject(raw) ?: return null to "Respuesta inválida del servidor."
        if (root["ok"] as? Boolean != true) {
            return null to ((root["error"] as? String) ?: "No se pudo vincular el QR.")
        }
        val map = root["pair"] as? Map<String, Any?> ?: return null to "Sesión QR incompleta."
        val code = (map["pairCode"] as? String)?.trim()?.uppercase().orEmpty()
        if (code.isEmpty()) return null to "Código QR vacío."
        val devicesRaw = map["linkedDevices"] as? List<Any?>
        val devices = devicesRaw?.mapNotNull { it as? String }?.filter { it.isNotBlank() } ?: emptyList()
        val completedRaw = map["completedIds"] as? List<Any?>
        val completed = completedRaw?.mapNotNull { it as? String }?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
        return QrPairSession(
            pairCode = code,
            qrUri = (root["qrUri"] as? String) ?: "edgefirstpuzzle://pair?code=$code",
            webUrl = (root["webUrl"] as? String)
                ?: "https://edgefirst.es/play/?pair=$code",
            linkedDevices = devices,
            playerName = (map["playerName"] as? String)?.takeIf { it.isNotBlank() } ?: "Jugador",
            isPro = map["isPro"] as? Boolean ?: false,
            hintsRemaining = (map["hintsRemaining"] as? Number)?.toInt() ?: 3,
            completedIds = completed,
            sharedRoomCode = (map["sharedRoomCode"] as? String).orEmpty(),
            sharedCode = (map["sharedCode"] as? String).orEmpty(),
            adGateToken = (map["adGateToken"] as? String).orEmpty(),
            adGateClearedToken = (map["adGateClearedToken"] as? String).orEmpty(),
            adGatePuzzleTitle = (map["adGatePuzzleTitle"] as? String).orEmpty(),
            adGateUpdatedAt = (map["adGateUpdatedAt"] as? Number)?.toLong() ?: 0L,
            updatedAt = (map["updatedAt"] as? Number)?.toLong() ?: 0L
        ) to null
    }
}

object DesktopAdConfigRepository {
    val fallbackAds: List<DesktopRemoteAd> = listOf(
        DesktopRemoteAd(
            id = "qr_companion",
            placement = "banner",
            badge = "QR · MÓVIL ↔ PC",
            title = "Conecta tu móvil Android por código QR",
            subtitle = "Sincroniza tus puzzles completados y salas Co-op al instante estilo WhatsApp Web.",
            cta = "Abrir QR",
            targetUrl = "app://open-qr",
            accent = "cyan",
            countdownSec = 0,
            rewardHints = 0
        ),
        DesktopRemoteAd(
            id = "web_official",
            placement = "both",
            badge = "WEB OFICIAL",
            title = "Juega también gratis en navegador",
            subtitle = "Abre EdgeFirst Puzzle Web para continuar tus partidas en escritorio o navegador sin instalar nada.",
            cta = "Jugar en Web",
            targetUrl = "https://edgefirst.es/play/",
            accent = "emerald",
            countdownSec = 4,
            rewardHints = 2
        ),
        DesktopRemoteAd(
            id = "daily_challenge",
            placement = "both",
            badge = "RETO DIARIO · 100 PIEZAS",
            title = "Completa el reto diario con racha mundial",
            subtitle = "Un puzzle clásico cada día con 100 piezas y clasificación compartida.",
            cta = "Abrir en Web",
            targetUrl = "https://edgefirst.es/play/",
            accent = "gold",
            countdownSec = 4,
            rewardHints = 2
        )
    )

    @Suppress("UNCHECKED_CAST")
    suspend fun fetchDesktopAds(): List<DesktopRemoteAd> {
        val url = "${OnlineMatchRepository.serverBaseUrl.trimEnd('/')}/api/ads/desktop"
        val raw = httpGetText(url) ?: return fallbackAds
        val root = SimpleJson.parseObject(raw) ?: return fallbackAds
        if (root["ok"] as? Boolean != true) return fallbackAds
        val list = root["ads"] as? List<Any?> ?: return fallbackAds
        val parsed = list.mapNotNull { item ->
            val m = item as? Map<String, Any?> ?: return@mapNotNull null
            val id = (m["id"] as? String)?.trim().orEmpty()
            val title = (m["title"] as? String)?.trim().orEmpty()
            val cta = (m["cta"] as? String)?.trim().orEmpty()
            val targetUrl = (m["targetUrl"] as? String)?.trim().orEmpty()
            if (id.isEmpty() || title.isEmpty() || cta.isEmpty() || targetUrl.isEmpty()) {
                return@mapNotNull null
            }
            DesktopRemoteAd(
                id = id,
                placement = (m["placement"] as? String) ?: "both",
                badge = (m["badge"] as? String) ?: "PROMO",
                title = title,
                subtitle = (m["subtitle"] as? String).orEmpty(),
                cta = cta,
                targetUrl = targetUrl,
                accent = (m["accent"] as? String) ?: "gold",
                countdownSec = (m["countdownSec"] as? Number)?.toInt()?.coerceIn(0, 10) ?: 4,
                rewardHints = (m["rewardHints"] as? Number)?.toInt()?.coerceIn(0, 10) ?: 0,
                safeForKids = m["safeForKids"] as? Boolean ?: true
            )
        }
        return parsed.ifEmpty { fallbackAds }
    }

    suspend fun trackAdEvent(adId: String, placement: String, eventType: String) {
        val url = "${OnlineMatchRepository.serverBaseUrl.trimEnd('/')}/api/ads/event"
        val safeId = adId.replace("\"", "")
        val safePlacement = placement.replace("\"", "")
        val safeType = eventType.replace("\"", "")
        httpPostJson(
            url,
            """{"adId":"$safeId","placement":"$safePlacement","eventType":"$safeType"}"""
        )
    }
}
