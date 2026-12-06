package com.example.puzzle.network

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberPhotoPickerLauncher(
    onPhotoPicked: (bitmap: ImageBitmap, fileName: String) -> Unit
): PhotoPickerLauncher {
    val context = LocalContext.current
    val currentCallback by rememberUpdatedState(onPhotoPicked)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    if (bmp != null) {
                        val name = uri.lastPathSegment?.substringAfterLast('/') ?: "Mi foto"
                        currentCallback(bmp, name)
                    }
                }
            }
        }
    }

    return remember(launcher) {
        object : PhotoPickerLauncher {
            override fun launch() {
                launcher.launch("image/*")
            }
        }
    }
}
