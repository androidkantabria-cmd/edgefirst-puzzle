package com.example.puzzle.network

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image
import org.khronos.webgl.Int8Array
import org.khronos.webgl.get

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun openBrowserImagePicker(onLoaded: (Int8Array, String) -> Unit): Unit = js(
    """{
    const input = document.createElement('input');
    input.type = 'file';
    input.accept = 'image/*';
    input.addEventListener('change', () => {
        const file = input.files && input.files[0];
        if (!file) return;
        const reader = new FileReader();
        reader.addEventListener('load', () => {
            onLoaded(new Int8Array(reader.result), file.name || 'Mi foto');
        });
        reader.readAsArrayBuffer(file);
    });
    input.click();
}"""
)

@Composable
actual fun rememberPhotoPickerLauncher(
    onPhotoPicked: (bitmap: ImageBitmap, fileName: String) -> Unit
): PhotoPickerLauncher {
    val currentCallback by rememberUpdatedState(onPhotoPicked)

    return remember {
        object : PhotoPickerLauncher {
            override fun launch() {
                openBrowserImagePicker { int8, rawName ->
                    runCatching {
                        val bytes = ByteArray(int8.length) { i -> int8[i] }
                        val bmp = Image.makeFromEncoded(bytes).toComposeImageBitmap()
                        val cleanName = rawName.substringBeforeLast('.')
                        currentCallback(bmp, cleanName)
                    }
                }
            }
        }
    }
}
