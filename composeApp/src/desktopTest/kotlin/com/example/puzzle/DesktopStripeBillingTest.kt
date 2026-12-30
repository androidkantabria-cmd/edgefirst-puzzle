package com.example.puzzle

import com.example.puzzle.model.DefaultDifficulties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesktopStripeBillingTest {

    @Test
    fun freeDifficultyLimitIsSixtyFourPiecesAndProStartsAtOneHundred() {
        val freeDiffs = DefaultDifficulties.filter { !it.isProOnly }
        val proDiffs = DefaultDifficulties.filter { it.isProOnly }

        assertEquals(64, freeDiffs.maxOf { it.totalPieces }, "Free max piece limit must be 64")
        assertEquals(100, proDiffs.minOf { it.totalPieces }, "Pro difficulties must start at 100 pieces")
        assertTrue(proDiffs.any { it.totalPieces == 1000 }, "Pro must include 1000-piece boards")
    }

    @Test
    fun licenseKeyNormalizationAndValidationHandlesDashesAndRejectsInvalid() {
        assertEquals("PUZ-ABCD-2345-WXYZ", DesktopStripeBillingController.normalizeLicenseInput(" puz abcd–2345—wxyz "))
        assertTrue(DesktopStripeBillingController.isLicenseKeyFormat("PUZ-AB23-CD45-EF67"))
        assertTrue(DesktopStripeBillingController.isLicenseKeyFormat("puz ab23 cd45 ef67"))
        assertFalse(DesktopStripeBillingController.isLicenseKeyFormat("MUSEO-PRO-2026"))
        assertFalse(DesktopStripeBillingController.isLicenseKeyFormat("PUZ-123-456-789"))
        assertFalse(DesktopStripeBillingController.isLicenseKeyFormat(""))
    }

    @Test
    fun emailValidationAndJsonEscapingWorkSafely() {
        assertTrue(DesktopStripeBillingController.isEmailFormat("user@example.com"))
        assertTrue(DesktopStripeBillingController.isEmailFormat("  Player.Name+1@EdgeFirst.ES "))
        assertFalse(DesktopStripeBillingController.isEmailFormat("not-an-email"))
        assertFalse(DesktopStripeBillingController.isEmailFormat("a@b"))
        assertEquals("\"a\\\"b\\\\c\\nd\"", DesktopStripeBillingController.jsonEscape("a\"b\\c\nd"))
    }
}
