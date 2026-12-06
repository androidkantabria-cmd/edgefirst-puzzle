package com.example.puzzle

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Obras Maestras Puzzle"
    ) {
        PuzzleApp()
    }
}
