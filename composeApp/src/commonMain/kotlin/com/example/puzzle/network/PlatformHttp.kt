package com.example.puzzle.network

import androidx.compose.ui.graphics.ImageBitmap

expect suspend fun httpGetText(url: String): String?

expect suspend fun httpPostForm(url: String, formBody: String): String?

expect suspend fun httpPostJson(url: String, jsonBody: String): String?

expect suspend fun httpGetImageBitmap(url: String, maxDimension: Int = 2048): ImageBitmap?
