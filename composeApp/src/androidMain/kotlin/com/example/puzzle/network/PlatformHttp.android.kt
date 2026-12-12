package com.example.puzzle.network

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private const val USER_AGENT = "EdgeFirstPuzzle/1.0 (https://androidkantabria-cmd.github.io/edgefirst-puzzle/)"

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

private fun postWithContentType(url: String, body: String, contentType: String): String? {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Content-Type", contentType)
            connectTimeout = 12_000
            readTimeout = 15_000
        }
        conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        if (conn.responseCode in 200..299) {
            conn.inputStream.use { it.readBytes().decodeToString() }
        } else {
            null
        }
    } catch (_: Throwable) {
        null
    } finally {
        conn?.disconnect()
    }
}

actual suspend fun httpPostForm(url: String, formBody: String): String? = withContext(Dispatchers.IO) {
    postWithContentType(url, formBody, "application/x-www-form-urlencoded")
}

actual suspend fun httpPostJson(url: String, jsonBody: String): String? = withContext(Dispatchers.IO) {
    postWithContentType(url, jsonBody, "application/json; charset=utf-8")
}

actual suspend fun httpGetImageBitmap(url: String): ImageBitmap? = withContext(Dispatchers.IO) {
    val bytes = downloadBytes(url) ?: return@withContext null
    decodeBoundedBitmap(bytes, maxDimension = 2048)?.asImageBitmap()
}

internal fun decodeBoundedBitmap(bytes: ByteArray, maxDimension: Int = 2048): Bitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val rawW = bounds.outWidth
        val rawH = bounds.outHeight
        if (rawW <= 0 || rawH <= 0) return@runCatching null

        var sampleSize = 1
        while (rawW / sampleSize > maxDimension || rawH / sampleSize > maxDimension) {
            sampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        try {
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        } catch (_: OutOfMemoryError) {
            val fallbackOpts = BitmapFactory.Options().apply {
                inSampleSize = (sampleSize * 2).coerceAtLeast(2)
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, fallbackOpts)
        }
    }.getOrNull()
}
