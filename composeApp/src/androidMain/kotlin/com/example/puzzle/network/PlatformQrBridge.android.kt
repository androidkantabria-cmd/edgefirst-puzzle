package com.example.puzzle.network

import com.example.puzzle.data.DeviceSyncRepository

object AndroidQrHost {
    var launchScanner: ((onResult: (String?) -> Unit) -> Unit)? = null
    var pendingPairUriOrCode: String? = null
    var isTelevisionDevice: Boolean = false
}

actual object PlatformQrBridge {
    actual val deviceRole: String = "mobile"

    actual val canScanQrWithCamera: Boolean
        get() = AndroidQrHost.launchScanner != null && !AndroidQrHost.isTelevisionDevice

    actual fun launchQrScanner(onResult: (String?) -> Unit) {
        val launcher = AndroidQrHost.launchScanner
        if (launcher == null) {
            onResult(null)
            return
        }
        launcher(onResult)
    }

    actual fun consumePendingIncomingPairCode(): String? {
        val raw = AndroidQrHost.pendingPairUriOrCode ?: return null
        AndroidQrHost.pendingPairUriOrCode = null
        return DeviceSyncRepository.extractPairCodeFromInput(raw)
    }

    actual fun consumeAutoOpenQrRequest(): Boolean = false
}
