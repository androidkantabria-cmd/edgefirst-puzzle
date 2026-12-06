package com.example.puzzle.network

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

interface PhotoPickerLauncher {
    fun launch()
}

@Composable
expect fun rememberPhotoPickerLauncher(
    onPhotoPicked: (bitmap: ImageBitmap, fileName: String) -> Unit
): PhotoPickerLauncher
