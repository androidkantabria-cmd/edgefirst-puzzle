package com.example.puzzle.data

import androidx.compose.ui.graphics.ImageBitmap

object CustomPhotoStore {
    private val bitmaps = mutableMapOf<String, ImageBitmap>()
    private var counter = 0

    fun register(bitmap: ImageBitmap): String {
        val id = "custom_${++counter}"
        if (bitmaps.size > 10) {
            bitmaps.clear()
        }
        bitmaps[id] = bitmap
        return id
    }

    fun get(id: String?): ImageBitmap? = if (id == null) null else bitmaps[id]
}
