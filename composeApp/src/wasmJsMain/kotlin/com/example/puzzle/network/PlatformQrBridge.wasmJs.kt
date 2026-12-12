package com.example.puzzle.network

import com.example.puzzle.data.DeviceSyncRepository
import kotlinx.browser.window

actual object PlatformQrBridge {
    actual val deviceRole: String = "web"
    actual val canScanQrWithCamera: Boolean = false

    private var consumedFromUrl = false
    private var consumedAutoOpenQr = false

    actual fun launchQrScanner(onResult: (String?) -> Unit) {
        onResult(null)
    }

    actual fun consumePendingIncomingPairCode(): String? {
        if (consumedFromUrl) return null
        val search = runCatching { window.location.search }.getOrNull().orEmpty()
        if (!search.contains("pair=") && !search.contains("code=")) return null
        consumedFromUrl = true
        return DeviceSyncRepository.extractPairCodeFromInput(search)
    }

    actual fun consumeAutoOpenQrRequest(): Boolean {
        if (consumedAutoOpenQr) return false
        consumedAutoOpenQr = true
        val search = runCatching { window.location.search }.getOrNull().orEmpty().lowercase()
        return search.contains("qr=1") || search.contains("qr=true") || search.contains("login=qr")
    }
}
