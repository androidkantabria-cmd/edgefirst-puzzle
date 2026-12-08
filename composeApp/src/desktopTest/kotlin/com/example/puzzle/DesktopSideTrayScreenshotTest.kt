package com.example.puzzle

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import com.example.puzzle.data.PaintingCatalog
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
        val scene = ImageComposeScene(
            width = 1240,
            height = 720,
            density = Density(1f)
        ) {
            MaterialTheme(colorScheme = darkColorScheme()) {
                PuzzleGameScreen(
                    painting = PaintingCatalog.paintings.first(),
                    difficulty = DifficultyLevel("16", "16 piezas", 4, 4, "Prueba"),
                    initialTheme = DefaultBoardThemes.first(),
                    initialShowGhost = true,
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
