package com.example.puzzle.storage

import java.io.File

actual object PlatformStorage {
    private val storageDir: File by lazy {
        File(System.getProperty("user.home"), ".obras_maestras_puzzle").apply {
            if (!exists()) mkdirs()
        }
    }

    private fun fileFor(key: String): File {
        val safeName = key.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(storageDir, "$safeName.dat")
    }

    actual fun saveText(key: String, value: String) {
        runCatching {
            fileFor(key).writeText(value, Charsets.UTF_8)
        }
    }

    actual fun loadText(key: String): String? {
        return runCatching {
            val f = fileFor(key)
            if (f.exists()) f.readText(Charsets.UTF_8) else null
        }.getOrNull()
    }

    actual fun remove(key: String) {
        runCatching {
            fileFor(key).delete()
        }
    }

    actual fun systemLanguageCode(): String {
        val code = java.util.Locale.getDefault().language.lowercase()
        return if (code == "in") "id" else code
    }

    actual fun currentLocalDateKey(): String {
        val cal = java.util.Calendar.getInstance()
        val y = cal.get(java.util.Calendar.YEAR)
        val m = cal.get(java.util.Calendar.MONTH) + 1
        val d = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return "${y.toString().padStart(4, '0')}-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
    }
}
