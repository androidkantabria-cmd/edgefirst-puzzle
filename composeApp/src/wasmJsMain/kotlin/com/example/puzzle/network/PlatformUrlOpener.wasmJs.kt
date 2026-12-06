package com.example.puzzle.network

import kotlinx.browser.window

actual fun openExternalUrl(url: String): Boolean {
    return runCatching {
        window.open(url, "_blank") != null
    }.getOrDefault(false)
}
