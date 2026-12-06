package com.example.puzzle.storage

import kotlinx.browser.localStorage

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
}
