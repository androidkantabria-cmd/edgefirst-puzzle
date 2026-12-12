package com.example.puzzle

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.toPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import javax.imageio.ImageIO

fun main() = application {
    val windowState = rememberWindowState(placement = WindowPlacement.Fullscreen)
    val appIcon = remember {
        Thread.currentThread().contextClassLoader
            .getResourceAsStream("app_icon.png")
            ?.use { ImageIO.read(it)?.toPainter() }
    }

    val toggleFullscreen = {
        windowState.placement = if (windowState.placement == WindowPlacement.Fullscreen) {
            WindowPlacement.Maximized
        } else {
            WindowPlacement.Fullscreen
        }
    }
    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "EdgeFirst Puzzle",
        icon = appIcon,
        onKeyEvent = { event ->
            if (event.key == Key.F11 && event.type == KeyEventType.KeyDown) {
                toggleFullscreen()
                true
            } else {
                false
            }
        }
    ) {
        CompositionLocalProvider(
            LocalFullscreenController provides FullscreenController(
                isFullscreen = windowState.placement == WindowPlacement.Fullscreen,
                onToggle = toggleFullscreen
            )
        ) {
            PuzzleApp()
        }
    }
}
