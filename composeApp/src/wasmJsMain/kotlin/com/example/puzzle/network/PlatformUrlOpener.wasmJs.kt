@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.puzzle.network

import kotlinx.browser.window

private fun jsShareOrCopy(title: String, text: String): Boolean = js(
    "(() => { try { if (navigator.share) { navigator.share({ title: title, text: text }).catch(() => {}); return true; } if (navigator.clipboard && navigator.clipboard.writeText) { navigator.clipboard.writeText(text).catch(() => {}); return true; } return false; } catch (_) { return false; } })()"
)

actual fun openExternalUrl(url: String): Boolean {
    val target = if (url.startsWith("market://details?id=")) {
        "https://play.google.com/store/apps/details?id=${url.removePrefix("market://details?id=")}"
    } else {
        url
    }
    return runCatching {
        window.open(target, "_blank") != null
    }.getOrDefault(false)
}

actual fun shareAppText(title: String, text: String): Boolean = runCatching {
    jsShareOrCopy(title, text)
}.getOrDefault(false)
