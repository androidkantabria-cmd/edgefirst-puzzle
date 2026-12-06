package com.example.puzzle.network

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.browser.document
import org.jetbrains.skia.Image
import org.khronos.webgl.ArrayBuffer
import org.khronos.webgl.Int8Array
import org.khronos.webgl.get
import org.w3c.dom.HTMLInputElement
import org.w3c.files.FileReader
import org.w3c.files.get

@Composable
actual fun rememberPhotoPickerLauncher(
    onPhotoPicked: (bitmap: ImageBitmap, fileName: String) -> Unit
): PhotoPickerLauncher {
    val currentCallback by rememberUpdatedState(onPhotoPicked)

    return remember {
        object : PhotoPickerLauncher {
            override fun launch() {
                val input = document.createElement("input") as HTMLInputElement
                input.type = "file"
                input.accept = "image/*"
                input.onchange = {
                    val file = input.files?.get(0)
                    if (file != null) {
                        val reader = FileReader()
                        reader.onload = {
                            runCatching {
                                val buffer = reader.result as ArrayBuffer
                                val int8 = Int8Array(buffer)
                                val bytes = ByteArray(int8.length) { i -> int8[i] }
                                val bmp = Image.makeFromEncoded(bytes).toComposeImageBitmap()
                                currentCallback(bmp, file.name.substringBeforeLast('.'))
                            }
                        }
                        reader.readAsArrayBuffer(file)
                    }
                }
                input.click()
            }
        }
    }
}
