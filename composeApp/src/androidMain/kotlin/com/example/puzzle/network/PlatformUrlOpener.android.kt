package com.example.puzzle.network

import android.content.Context
import android.content.Intent
import android.net.Uri

object AndroidUrlContext {
    @Volatile
    var appContext: Context? = null
}

actual fun openExternalUrl(url: String): Boolean {
    val ctx = AndroidUrlContext.appContext ?: return false
    val cleanUrl = url.trim()
    return runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(intent)
        true
    }.getOrElse {
        if (cleanUrl.startsWith("market://details?id=")) {
            val pkg = Uri.parse(cleanUrl).getQueryParameter("id")?.trim().orEmpty()
            if (pkg.isEmpty()) return@getOrElse false
            runCatching {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=${Uri.encode(pkg)}")
                ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                ctx.startActivity(webIntent)
                true
            }.getOrDefault(false)
        } else {
            false
        }
    }
}

actual fun shareAppText(title: String, text: String): Boolean {
    val ctx = AndroidUrlContext.appContext ?: return false
    return runCatching {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        ctx.startActivity(chooser)
        true
    }.getOrDefault(false)
}
