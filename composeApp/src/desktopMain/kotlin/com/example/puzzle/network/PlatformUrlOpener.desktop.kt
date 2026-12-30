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
    val lower = target.lowercase()
    if (!lower.startsWith("https://") && !lower.startsWith("http://") && !lower.startsWith("mailto:")) {
        return false
    }
    val openedViaDesktop = runCatching {
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(URI(target))
            true
        } else {
            false
        }
    }.getOrDefault(false)
    if (openedViaDesktop) return true

    val os = System.getProperty("os.name").orEmpty().lowercase()
    return runCatching {
        when {
            os.contains("mac") -> {
                ProcessBuilder("open", target).start()
                true
            }
            os.contains("win") -> {
                ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", target).start()
                true
            }
            else -> {
                ProcessBuilder("xdg-open", target).start()
                true
            }
        }
    }.getOrDefault(false)
}

actual fun shareAppText(title: String, text: String): Boolean {
    return runCatching {
        Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
        true
    }.getOrDefault(false)
}
