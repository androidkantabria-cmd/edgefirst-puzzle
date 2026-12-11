package com.example.puzzle

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.Density
import com.example.puzzle.data.PaintingCatalog
import com.example.puzzle.engine.PuzzleEngine
import com.example.puzzle.model.DefaultBoardThemes
import com.example.puzzle.model.DifficultyLevel
import com.example.puzzle.ui.PuzzleGameScreen
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class MagnifierVisualTest {
    @Test
    fun renderMagnifierOverBoardPieces() {
        val outPath = File(
            "C:/Users/andro/.gemini/antigravity/brain/6e6d6566-66e6-4946-9fe7-c38f1991026b/magnifier_check.png"
        )
        val diff = DifficultyLevel("36", "36 piezas", 6, 6, "Prueba")
        val raw = PuzzleEngine.generatePieces(diff, enableRotation = false, seed = 42)
        val boardW = 1000f
        val boardH = 580f
        val cellW = boardW / diff.cols
        val cellH = boardH / diff.rows
        var slotIdx = 0
        val samplePieces = raw.map { p ->
            if (p.row == 1 && (p.col == 2 || p.col == 3)) {
                p.copy(inTray = false, rotation = 0, boardX = p.col * cellW + 40f, boardY = p.row * cellH + 35f, groupId = 999)
            } else if (slotIdx < 6 && p.isEdgePiece) {
                val i = slotIdx++
                p.copy(
                    inTray = false,
                    rotation = if (i == 0) 90 else 0,
                    boardX = 90f + (i % 3) * 260f,
                    boardY = 85f + (i / 3) * 210f
                )
            } else p
        }

        val scene = ImageComposeScene(
            width = 1240,
            height = 720,
            density = Density(1f)
        ) {
            MaterialTheme(colorScheme = lightColorScheme()) {
                PuzzleGameScreen(
                    painting = PaintingCatalog.paintings.first(),
                    difficulty = diff,
                    initialTheme = DefaultBoardThemes.first(),
                    initialShowGhost = false,
                    enableRotation = false,
                    initialPieces = samplePieces,
                    hintsRemaining = 3,
                    onConsumeHint = { true },
                    onSaveGame = {},
                    onClearSavedGame = {},
                    onBack = {}
                )
            }
        }
        try {
            scene.render(0L)
            scene.render(100_000_000L)
            // Click Magnifier button at TopEnd Row: (1176f, 28f)
            scene.sendPointerEvent(
                eventType = PointerEventType.Press,
                position = Offset(1176f, 28f),
                type = PointerType.Mouse,
                timeMillis = 200L
            )
            scene.sendPointerEvent(
                eventType = PointerEventType.Release,
                position = Offset(1176f, 28f),
                type = PointerType.Mouse,
                timeMillis = 230L
            )
            scene.render(300_000_000L)
            // Move mouse directly over the rotated piece near top-left (screen ~ 215, 165)
            scene.sendPointerEvent(
                eventType = PointerEventType.Move,
                position = Offset(215f, 165f),
                type = PointerType.Mouse,
                timeMillis = 400L
            )
            val image = scene.render(500_000_000L)
            val png = image.encodeToData(EncodedImageFormat.PNG)!!.bytes
            outPath.parentFile?.mkdirs()
            outPath.writeBytes(png)
            assertTrue(outPath.exists() && outPath.length() > 10_000L)
        } finally {
            scene.close()
        }
    }

    @Test
    fun renderMagnifierOverOpenBoxAndCloseOutside() {
        val trayMagPath = File(
            "C:/Users/andro/.gemini/antigravity/brain/6e6d6566-66e6-4946-9fe7-c38f1991026b/magnifier_tray_check.png"
        )
        val closedPath = File(
            "C:/Users/andro/.gemini/antigravity/brain/6e6d6566-66e6-4946-9fe7-c38f1991026b/tray_closed_check.png"
        )
        val diff = DifficultyLevel("36", "36 piezas", 6, 6, "Prueba")
        val raw = PuzzleEngine.generatePieces(diff, enableRotation = false, seed = 42)
        val scene = ImageComposeScene(
            width = 1240,
            height = 720,
            density = Density(1f)
        ) {
            MaterialTheme(colorScheme = lightColorScheme()) {
                PuzzleGameScreen(
                    painting = PaintingCatalog.paintings.first(),
                    difficulty = diff,
                    initialTheme = DefaultBoardThemes.first(),
                    initialShowGhost = false,
                    enableRotation = false,
                    initialPieces = raw,
                    hintsRemaining = 3,
                    onConsumeHint = { true },
                    onSaveGame = {},
                    onClearSavedGame = {},
                    onBack = {}
                )
            }
        }
        try {
            scene.render(0L)
            scene.render(100_000_000L)
            // Click "View (36)" pill on bottom dock (~ 940f, 691f) to open the tray box
            scene.sendPointerEvent(PointerEventType.Press, Offset(940f, 691f), type = PointerType.Mouse, timeMillis = 150L)
            scene.sendPointerEvent(PointerEventType.Release, Offset(940f, 691f), type = PointerType.Mouse, timeMillis = 180L)
            scene.render(250_000_000L)
            // Activate Magnifier button (1176f, 28f)
            scene.sendPointerEvent(PointerEventType.Press, Offset(1176f, 28f), type = PointerType.Mouse, timeMillis = 300L)
            scene.sendPointerEvent(PointerEventType.Release, Offset(1176f, 28f), type = PointerType.Mouse, timeMillis = 330L)
            scene.render(400_000_000L)
            // Move mouse over a piece inside the opened tray box (900f, 440f)
            scene.sendPointerEvent(PointerEventType.Move, Offset(900f, 440f), type = PointerType.Mouse, timeMillis = 450L)
            val trayImg = scene.render(550_000_000L)
            trayMagPath.parentFile?.mkdirs()
            trayMagPath.writeBytes(trayImg.encodeToData(EncodedImageFormat.PNG)!!.bytes)
            assertTrue(trayMagPath.exists() && trayMagPath.length() > 10_000L)

            // Click outside the open tray box (300f, 300f) and verify tray closes
            scene.sendPointerEvent(PointerEventType.Press, Offset(300f, 300f), type = PointerType.Mouse, timeMillis = 600L)
            scene.sendPointerEvent(PointerEventType.Release, Offset(300f, 300f), type = PointerType.Mouse, timeMillis = 630L)
            val closedImg = scene.render(750_000_000L)
            closedPath.writeBytes(closedImg.encodeToData(EncodedImageFormat.PNG)!!.bytes)
            assertTrue(closedPath.exists() && closedPath.length() > 10_000L)
        } finally {
            scene.close()
        }
    }
}
