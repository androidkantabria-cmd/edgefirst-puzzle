package com.example.puzzle.data

import com.example.puzzle.network.PlatformQrBridge
import com.example.puzzle.network.httpPostJson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Sends crash and user bug reports to the EdgeFirst Puzzle Supabase endpoint (and Telegram alert). */
object BugReportRepository {
    const val ENDPOINT = "https://tkvckbcbpdseperbhflp.supabase.co/functions/v1/puzzle-bug-report"

    private fun jsonEscape(text: String): String {
        val sb = StringBuilder("\"")
        for (ch in text) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (ch.code < 0x20) sb.append(' ') else sb.append(ch)
            }
        }
        sb.append('"')
        return sb.toString()
    }

    fun buildPayloadJson(
        reportType: String,
        severity: String,
        title: String,
        description: String,
        stacktrace: String = "",
        screen: String = "",
        deviceModel: String = "",
        osVersion: String = "",
        platform: String = PlatformQrBridge.deviceRole,
        appVersion: String = "1.0",
        versionCode: Int = 1
    ): String {
        return "{" +
            "\"reportType\":${jsonEscape(reportType)}," +
            "\"severity\":${jsonEscape(severity)}," +
            "\"platform\":${jsonEscape(platform)}," +
            "\"appVersion\":${jsonEscape(appVersion)}," +
            "\"versionCode\":$versionCode," +
            "\"deviceModel\":${jsonEscape(deviceModel)}," +
            "\"osVersion\":${jsonEscape(osVersion)}," +
            "\"screen\":${jsonEscape(screen)}," +
            "\"title\":${jsonEscape(title.take(160))}," +
            "\"description\":${jsonEscape(description.take(4000))}," +
            "\"stacktrace\":${jsonEscape(stacktrace.take(12000))}" +
            "}"
    }

    suspend fun submitReport(
        reportType: String = "user_bug",
        severity: String = "medium",
        title: String,
        description: String,
        stacktrace: String = "",
        screen: String = "settings",
        deviceModel: String = "",
        osVersion: String = "",
        platform: String = PlatformQrBridge.deviceRole,
        appVersion: String = "1.0",
        versionCode: Int = 1
    ): Pair<Boolean, String?> {
        val body = buildPayloadJson(
            reportType = reportType,
            severity = severity,
            title = title,
            description = description,
            stacktrace = stacktrace,
            screen = screen,
            deviceModel = deviceModel,
            osVersion = osVersion,
            platform = platform,
            appVersion = appVersion,
            versionCode = versionCode
        )
        val raw = runCatching { httpPostJson(ENDPOINT, body) }.getOrNull()
        if (raw.isNullOrBlank()) {
            return false to "No se pudo conectar con el servidor de reportes."
        }
        val map = SimpleJson.parseObject(raw)
        val ok = map?.get("ok") as? Boolean ?: false
        return if (ok) {
            true to null
        } else {
            false to ((map?.get("error") as? String) ?: "Error al enviar el reporte.")
        }
    }

    fun submitReportFireAndForget(
        reportType: String,
        severity: String,
        title: String,
        description: String,
        stacktrace: String = "",
        screen: String = "",
        deviceModel: String = "",
        osVersion: String = "",
        platform: String = PlatformQrBridge.deviceRole,
        appVersion: String = "1.0",
        versionCode: Int = 1
    ) {
        CoroutineScope(Dispatchers.Default).launch {
            runCatching {
                submitReport(
                    reportType = reportType,
                    severity = severity,
                    title = title,
                    description = description,
                    stacktrace = stacktrace,
                    screen = screen,
                    deviceModel = deviceModel,
                    osVersion = osVersion,
                    platform = platform,
                    appVersion = appVersion,
                    versionCode = versionCode
                )
            }
        }
    }
}
