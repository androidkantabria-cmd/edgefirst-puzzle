package com.example.puzzle

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.Density
import com.example.puzzle.ui.DesktopPromoDialog
import com.example.puzzle.ui.shouldShowDesktopPromo
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesktopPromoDialogTest {
    @Test
    fun promoTriggersOnOddTransitionsOnly() {
        assertFalse(shouldShowDesktopPromo(0))
        assertTrue(shouldShowDesktopPromo(1))
        assertFalse(shouldShowDesktopPromo(2))
        assertTrue(shouldShowDesktopPromo(3))
        assertFalse(shouldShowDesktopPromo(4))
    }

    @Test
    fun desktopPromoDialogRendersCleanlyInSpanishAndEnglish() {
        for (lang in listOf("es", "en", "fr", "unknown")) {
            val scene = ImageComposeScene(width = 800, height = 600, density = Density(1f)) {
                DesktopPromoDialog(langCode = lang, onDismiss = {})
            }
            try {
                val image = scene.render(100_000_000L)
                assertTrue(image.width == 800 && image.height == 600)
            } finally {
                scene.close()
            }
        }
    }
}
