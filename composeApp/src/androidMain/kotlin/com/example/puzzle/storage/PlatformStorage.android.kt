package com.example.puzzle.storage

import android.content.Context
import java.io.File

actual object PlatformStorage {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private fun fileFor(key: String): File? {
        val dir = appContext?.filesDir ?: return null
        val safeName = key.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(dir, "$safeName.dat")
    }

    actual fun saveText(key: String, value: String) {
        runCatching {
            fileFor(key)?.writeText(value, Charsets.UTF_8)
        }
    }

    actual fun loadText(key: String): String? {
        return runCatching {
            val f = fileFor(key) ?: return null
            if (f.exists()) f.readText(Charsets.UTF_8) else null
        }.getOrNull()
    }

    actual fun remove(key: String) {
        runCatching {
            fileFor(key)?.delete()
        }
    }

    actual fun systemLanguageCode(): String {
        val code = java.util.Locale.getDefault().language.lowercase()
        return if (code == "in") "id" else code
    }
}
