package com.example.puzzle.network

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private const val USER_AGENT = "ObrasMaestrasPuzzle/1.0 (https://example.com)"

private fun downloadBytes(urlString: String): ByteArray? {
    var conn: HttpURLConnection? = null
    return try {
        val url = URL(urlString)
        conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", USER_AGENT)
            connectTimeout = 12_000
            readTimeout = 15_000
            instanceFollowRedirects = true
        }
        if (conn.responseCode in 200..299) {
            conn.inputStream.use { it.readBytes() }
        } else {
            null
        }
    } catch (_: Throwable) {
        null
    } finally {
        conn?.disconnect()
    }
}

actual suspend fun httpGetText(url: String): String? = withContext(Dispatchers.IO) {
    downloadBytes(url)?.decodeToString()
}

actual suspend fun httpGetImageBitmap(url: String): ImageBitmap? = withContext(Dispatchers.IO) {
    val bytes = downloadBytes(url) ?: return@withContext null
    runCatching {
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}
