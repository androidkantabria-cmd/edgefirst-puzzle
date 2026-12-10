package com.example.puzzle

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.ImageComposeScene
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

class DesktopSideTrayScreenshotTest {
    @Test
    fun renderDesktop1240x720ShowsSideTray() {
        val outPath = File(
            "C:/Users/andro/.gemini/antigravity/brain/6e6d6566-66e6-4946-9fe7-c38f1991026b/desktop_side_tray_check.png"
        )
        val diff = DifficultyLevel("36", "36 piezas", 6, 6, "Prueba")
        val raw = PuzzleEngine.generatePieces(diff, enableRotation = false, seed = 42)
        // Scatter 8 preview pieces onto the board (including 2 interlocked neighbors + 6 floating)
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
                p.copy(inTray = false, rotation = 0, boardX = 90f + (i % 3) * 260f, boardY = 85f + (i / 3) * 210f)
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
                    initialShowGhost = true,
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
            // Advance a couple frames so LaunchedEffect(canvasSize) fits the board
            scene.render(0L)
            val image = scene.render(100_000_000L)
            val png = image.encodeToData(EncodedImageFormat.PNG)!!.bytes
            outPath.parentFile?.mkdirs()
            outPath.writeBytes(png)
            assertTrue(outPath.exists() && outPath.length() > 10_000L)
        } finally {
            scene.close()
        }
    }
}
