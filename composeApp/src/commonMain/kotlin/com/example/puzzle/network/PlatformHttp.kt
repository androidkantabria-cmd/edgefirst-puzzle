package com.example.puzzle.network

import androidx.compose.ui.graphics.ImageBitmap

expect suspend fun httpGetText(url: String): String?

expect suspend fun httpGetImageBitmap(url: String): ImageBitmap?
