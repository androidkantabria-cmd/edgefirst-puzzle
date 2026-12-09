package com.example.puzzle.network

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.browser.window
import kotlinx.coroutines.await
import org.jetbrains.skia.Image
import org.khronos.webgl.ArrayBuffer
import org.khronos.webgl.Int8Array
import org.khronos.webgl.get
import org.w3c.fetch.RequestInit
import org.w3c.fetch.Response
import kotlin.js.JsAny

actual suspend fun httpGetText(url: String): String? {
    return runCatching {
        val response: Response = window.fetch(url).await()
        if (!response.ok) return null
        val text: JsString = response.text().await()
        text.toString()
    }.getOrNull()
}

private fun formUrlEncodedHeaders(): JsAny = js("({ 'Content-Type': 'application/x-www-form-urlencoded' })")

private fun jsonHeaders(): JsAny = js("({ 'Content-Type': 'application/json; charset=utf-8' })")

private suspend fun postText(url: String, headers: JsAny, body: String): String? {
    return runCatching {
        val init = RequestInit(
            method = "POST",
            headers = headers,
            body = body.toJsString()
        )
        val response: Response = window.fetch(url, init).await()
        if (!response.ok) return null
        val text: JsString = response.text().await()
        text.toString()
    }.getOrNull()
}

actual suspend fun httpPostForm(url: String, formBody: String): String? =
    postText(url, formUrlEncodedHeaders(), formBody)

actual suspend fun httpPostJson(url: String, jsonBody: String): String? =
    postText(url, jsonHeaders(), jsonBody)

actual suspend fun httpGetImageBitmap(url: String): ImageBitmap? {
    return runCatching {
        val response: Response = window.fetch(url).await()
        if (!response.ok) return null
        val buffer: ArrayBuffer = response.arrayBuffer().await<JsAny>() as ArrayBuffer
        val int8 = Int8Array(buffer)
        val bytes = ByteArray(int8.length) { i -> int8[i] }
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    }.getOrNull()
}
