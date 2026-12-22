package com.example.puzzle.network

import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.net.URI

actual fun openExternalUrl(url: String): Boolean {
    val target = if (url.startsWith("market://details?id=")) {
        "https://play.google.com/store/apps/details?id=${url.removePrefix("market://details?id=")}"
    } else {
        url
    }
    return runCatching {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(URI(target))
            true
        } else {
            false
        }
    }.getOrDefault(false)
}

actual fun shareAppText(title: String, text: String): Boolean {
    return runCatching {
        Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
        true
    }.getOrDefault(false)
}
