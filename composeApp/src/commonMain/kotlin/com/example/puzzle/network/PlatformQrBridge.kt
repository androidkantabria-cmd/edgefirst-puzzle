package com.example.puzzle.network

expect object PlatformQrBridge {
    val deviceRole: String
    val canScanQrWithCamera: Boolean
    fun launchQrScanner(onResult: (String?) -> Unit)
    fun consumePendingIncomingPairCode(): String?
    fun consumeAutoOpenQrRequest(): Boolean
}
