package com.example.puzzle.network

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.puzzle.storage.PlatformStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

private const val USER_AGENT = "EdgeFirstPuzzle/1.0 (https://edgefirst.es/)"
private const val DISK_CACHE_MAX_FILES = 480
private const val DISK_CACHE_MAX_BYTES = 55L * 1024L * 1024L

private fun imageCacheDir(): File? {
    val base = PlatformStorage.cacheDirectory() ?: return null
    val dir = File(base, "img_cache")
    if (!dir.exists()) dir.mkdirs()
    return dir
}

private fun cacheFileForUrl(url: String): File? {
    val dir = imageCacheDir() ?: return null
    val digest = MessageDigest.getInstance("SHA-256").digest(url.toByteArray(Charsets.UTF_8))
    val hex = digest.joinToString("") { "%02x".format(it) }.take(32)
    return File(dir, "$hex.img")
}

private fun pruneDiskCacheIfNeeded(dir: File) {
    runCatching {
        val files = dir.listFiles() ?: return
        val totalBytes = files.sumOf { it.length() }
        if (files.size <= DISK_CACHE_MAX_FILES && totalBytes <= DISK_CACHE_MAX_BYTES) return
        val sorted = files.sortedBy { it.lastModified() }
        var remainingFiles = files.size
        var remainingBytes = totalBytes
        for (f in sorted) {
            if (remainingFiles <= DISK_CACHE_MAX_FILES * 3 / 4 && remainingBytes <= DISK_CACHE_MAX_BYTES * 3 / 4) break
            val len = f.length()
            if (f.delete()) {
                remainingFiles--
                remainingBytes -= len
            }
        }
    }
}

private fun downloadBytes(urlString: String, fastMode: Boolean = false): ByteArray? {
    var conn: HttpURLConnection? = null
    return try {
        val url = URL(urlString)
        conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Connection", "keep-alive")
            setRequestProperty("Accept", "image/webp,image/jpeg,image/*,*/*;q=0.8")
            connectTimeout = if (fastMode) 8_000 else 12_000
            readTimeout = if (fastMode) 10_000 else 15_000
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
    downloadBytes(url, fastMode = true)?.decodeToString()
}

private fun postWithContentType(url: String, body: String, contentType: String): String? {
    var conn: HttpURLConnection? = null
    return try {
        conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Content-Type", contentType)
            connectTimeout = 10_000
            readTimeout = 14_000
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
    val cacheFile = cacheFileForUrl(url)
    val cachedBytes = runCatching {
        if (cacheFile != null && cacheFile.exists() && cacheFile.length() > 64L) {
            cacheFile.setLastModified(System.currentTimeMillis())
            cacheFile.readBytes()
        } else null
    }.getOrNull()

    val bytes = cachedBytes ?: downloadBytes(url, fastMode = maxDimension <= 640)?.also { fresh ->
        if (cacheFile != null && fresh.size > 64) {
            runCatching {
                val tmp = File(cacheFile.parentFile, "${cacheFile.name}.tmp")
                tmp.writeBytes(fresh)
                if (!tmp.renameTo(cacheFile)) {
                    cacheFile.writeBytes(fresh)
                    tmp.delete()
                }
                cacheFile.parentFile?.let(::pruneDiskCacheIfNeeded)
            }
        }
    } ?: return@withContext null

    decodeBoundedBitmap(bytes, maxDimension = maxDimension)?.asImageBitmap()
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
        val useRgb565 = maxDimension <= 640
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = if (useRgb565) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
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
