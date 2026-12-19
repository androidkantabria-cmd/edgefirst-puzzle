package com.example.puzzle.network

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image
import java.net.HttpURLConnection
import java.net.URL

private const val USER_AGENT = "EdgeFirstPuzzle/1.0 (https://edgefirst.es/)"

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

actual suspend fun httpGetImageBitmap(url: String, maxDimension: Int): ImageBitmap? = withContext(Dispatchers.IO) {
    val cacheDir = java.io.File(System.getProperty("user.home"), ".obras_maestras_puzzle/img_cache").apply {
        if (!exists()) mkdirs()
    }
    val hex = java.security.MessageDigest.getInstance("SHA-256")
        .digest(url.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
        .take(32)
    val cacheFile = java.io.File(cacheDir, "$hex.img")
    val bytes = runCatching {
        if (cacheFile.exists() && cacheFile.length() > 64L) cacheFile.readBytes() else null
    }.getOrNull() ?: downloadBytes(url)?.also { fresh ->
        runCatching { if (fresh.size > 64) cacheFile.writeBytes(fresh) }
    } ?: return@withContext null
    runCatching {
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    }.getOrNull()
}
