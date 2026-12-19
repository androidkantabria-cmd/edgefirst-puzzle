@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.puzzle.network

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.coroutines.await
import org.jetbrains.skia.Image
import org.khronos.webgl.ArrayBuffer
import org.khronos.webgl.Int32Array
import org.khronos.webgl.Int8Array
import org.khronos.webgl.get
import org.w3c.fetch.Response
import kotlin.js.JsAny
import kotlin.js.JsString
import kotlin.js.Promise
import kotlin.js.toJsString

private fun fetchGetWithTimeout(url: JsString, timeoutMs: Int): Promise<Response> = js(
    "(() => { const c = typeof AbortController !== 'undefined' ? new AbortController() : null; const t = c ? setTimeout(() => c.abort(), timeoutMs) : 0; return fetch(url, c ? { signal: c.signal } : undefined).finally(() => { if (t) clearTimeout(t); }); })()"
)

private fun fetchPostWithTimeout(
    url: JsString,
    contentType: JsString,
    body: JsString,
    timeoutMs: Int
): Promise<Response> = js(
    "(() => { const c = typeof AbortController !== 'undefined' ? new AbortController() : null; const t = c ? setTimeout(() => c.abort(), timeoutMs) : 0; return fetch(url, { method: 'POST', headers: { 'Content-Type': contentType }, body: body, signal: c ? c.signal : undefined }).finally(() => { if (t) clearTimeout(t); }); })()"
)

actual suspend fun httpGetText(url: String): String? {
    return runCatching {
        val response: Response = fetchGetWithTimeout(url.toJsString(), 12_000).await()
        if (!response.ok) return null
        val text: JsString = response.text().await()
        text.toString()
    }.getOrNull()
}

private suspend fun postText(url: String, contentType: String, body: String): String? {
    return runCatching {
        val response: Response = fetchPostWithTimeout(
            url.toJsString(),
            contentType.toJsString(),
            body.toJsString(),
            15_000
        ).await()
        if (!response.ok) return null
        val text: JsString = response.text().await()
        text.toString()
    }.getOrNull()
}

actual suspend fun httpPostForm(url: String, formBody: String): String? =
    postText(url, "application/x-www-form-urlencoded", formBody)

actual suspend fun httpPostJson(url: String, jsonBody: String): String? =
    postText(url, "application/json; charset=utf-8", jsonBody)

actual suspend fun httpGetImageBitmap(url: String, maxDimension: Int): ImageBitmap? {
    return runCatching {
        val response: Response = fetchGetWithTimeout(url.toJsString(), 18_000).await()
        if (!response.ok) return null
        val buffer: ArrayBuffer = response.arrayBuffer().await<JsAny>() as ArrayBuffer
        val totalBytes = buffer.byteLength
        val bytes = ByteArray(totalBytes)
        val alignedInts = totalBytes / 4
        if (alignedInts > 0) {
            val int32 = Int32Array(buffer, 0, alignedInts)
            var outIdx = 0
            for (i in 0 until alignedInts) {
                val word = int32[i]
                bytes[outIdx++] = (word and 0xFF).toByte()
                bytes[outIdx++] = ((word ushr 8) and 0xFF).toByte()
                bytes[outIdx++] = ((word ushr 16) and 0xFF).toByte()
                bytes[outIdx++] = ((word ushr 24) and 0xFF).toByte()
            }
        }
        val remStart = alignedInts * 4
        if (remStart < totalBytes) {
            val int8 = Int8Array(buffer)
            for (i in remStart until totalBytes) {
                bytes[i] = int8[i]
            }
        }
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    }.getOrNull()
}
