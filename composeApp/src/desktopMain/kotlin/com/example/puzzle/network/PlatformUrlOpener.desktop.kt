package com.example.puzzle.network

import java.awt.Desktop
import java.net.URI

actual fun openExternalUrl(url: String): Boolean {
    return runCatching {
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().browse(URI(url))
            true
        } else {
            false
        }
    }.getOrDefault(false)
}
