package com.example.puzzle.storage

import kotlinx.browser.localStorage
import kotlinx.browser.window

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
}
