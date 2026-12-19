@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package com.example.puzzle.storage

import kotlinx.browser.localStorage
import kotlinx.browser.window

private fun jsCurrentLocalDateKey(): String = js(
    "(() => { const d = new Date(); const y = d.getFullYear(); const m = String(d.getMonth() + 1).padStart(2, '0'); const day = String(d.getDate()).padStart(2, '0'); return y + '-' + m + '-' + day; })()"
)

actual object PlatformStorage {
    actual fun saveText(key: String, value: String) {
        runCatching { localStorage.setItem(key, value) }
    }

    actual fun loadText(key: String): String? {
        return runCatching { localStorage.getItem(key) }.getOrNull()
    }

    actual fun remove(key: String) {
        runCatching { localStorage.removeItem(key) }
    }

    actual fun systemLanguageCode(): String = runCatching {
        val raw = window.navigator.language.trim().lowercase()
        val code = raw.substringBefore('-').substringBefore('_')
        if (code == "in") "id" else code
    }.getOrDefault("en")

    actual fun currentLocalDateKey(): String = runCatching {
        jsCurrentLocalDateKey()
    }.getOrDefault("2026-01-01")
}
