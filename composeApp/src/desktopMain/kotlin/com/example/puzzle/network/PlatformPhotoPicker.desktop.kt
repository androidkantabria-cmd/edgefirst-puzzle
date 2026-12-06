package com.example.puzzle.network

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
actual fun rememberPhotoPickerLauncher(
    onPhotoPicked: (bitmap: ImageBitmap, fileName: String) -> Unit
): PhotoPickerLauncher {
    val currentCallback by rememberUpdatedState(onPhotoPicked)

    return remember {
        object : PhotoPickerLauncher {
            override fun launch() {
                val dialog = FileDialog(null as Frame?, "Elige una imagen para tu puzzle", FileDialog.LOAD).apply {
                    setFilenameFilter { _, name ->
                        val lower = name.lowercase()
                        lower.endsWith(".jpg") || lower.endsWith(".jpeg") ||
                            lower.endsWith(".png") || lower.endsWith(".webp") || lower.endsWith(".bmp")
                    }
                    isVisible = true
                }
                val fileName = dialog.file ?: return
                val dir = dialog.directory ?: return
                val file = File(dir, fileName)
                if (file.exists()) {
                    runCatching {
                        val bytes = file.readBytes()
                        val bmp = Image.makeFromEncoded(bytes).toComposeImageBitmap()
                        currentCallback(bmp, file.nameWithoutExtension)
                    }
                }
            }
        }
    }
}
