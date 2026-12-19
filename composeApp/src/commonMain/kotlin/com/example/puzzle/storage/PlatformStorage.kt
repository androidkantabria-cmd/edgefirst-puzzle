package com.example.puzzle.storage

expect object PlatformStorage {
    fun saveText(key: String, value: String)
    fun loadText(key: String): String?
    fun remove(key: String)
    fun systemLanguageCode(): String
    fun currentLocalDateKey(): String
}
