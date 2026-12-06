package com.example.puzzle.network

import android.content.Context
import android.content.Intent
import android.net.Uri

object AndroidUrlContext {
    var appContext: Context? = null
}

actual fun openExternalUrl(url: String): Boolean {
    val ctx = AndroidUrlContext.appContext ?: return false
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(intent)
        true
    }.getOrDefault(false)
}
