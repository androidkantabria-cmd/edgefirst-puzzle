package com.example.puzzle.network

actual object PlatformQrBridge {
    actual val deviceRole: String = "pc"
    actual val canScanQrWithCamera: Boolean = false

    actual fun launchQrScanner(onResult: (String?) -> Unit) {
        onResult(null)
    }

    actual fun consumePendingIncomingPairCode(): String? = null

    actual fun consumeAutoOpenQrRequest(): Boolean = false
}
