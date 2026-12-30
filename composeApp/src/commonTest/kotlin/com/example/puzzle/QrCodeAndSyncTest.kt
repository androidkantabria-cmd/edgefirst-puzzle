package com.example.puzzle

import com.example.puzzle.data.DesktopAdConfigRepository
import com.example.puzzle.data.DeviceSyncRepository
import com.example.puzzle.data.QrCodeEncoder
import com.example.puzzle.model.DefaultDifficulties
import com.example.puzzle.model.WorldCollections
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class QrCodeAndSyncTest {
    @Test
    fun qrEncoderProducesValidMatrixWithFinderAndDarkModuleAcrossSizes() {
        val payloads = listOf(
            "K7M2PX",                                          // Version 1 (21x21, max 17B)
            "https://ep.app/p?c=K7M2PX",                       // Version 2 (25x25, max 32B)
            "edgefirstpuzzle://pair?code=K7M2PX",              // Version 3 (29x29, 34B)
            "https://androidkantabria-cmd.github.io/edgefirst-puzzle/play/?pair=K7M2PX" // Version 4 (33x33, 67B)
        )
        val expectedSizes = listOf(21, 25, 29, 33)

        payloads.forEachIndexed { idx, payload ->
            val matrix = QrCodeEncoder.encode(payload)
            assertEquals(expectedSizes[idx], matrix.size)
            assertEquals(expectedSizes[idx], matrix.modules.size)
            // Finder corner borders (0,0), (0, size-7), (size-7, 0)
            assertTrue(matrix.isDark(0, 0))
            assertTrue(matrix.isDark(3, 3))
            assertTrue(matrix.isDark(0, matrix.size - 1))
            assertTrue(matrix.isDark(matrix.size - 1, 0))
            // Mandatory dark module at (size - 8, 8)
            assertTrue(matrix.isDark(matrix.size - 8, 8))
            // Verify Copy 1 and Copy 2 format bits match ISO/IEC 18004
            val copy1 = (0..5).map { matrix.isDark(8, it) } +
                listOf(matrix.isDark(8, 7), matrix.isDark(8, 8), matrix.isDark(7, 8)) +
                (5 downTo 0).map { matrix.isDark(it, 8) }
            val copy2 = (0..6).map { matrix.isDark(matrix.size - 1 - it, 8) } +
                (0..7).map { matrix.isDark(8, matrix.size - 8 + it) }
            assertEquals(copy1, copy2)
            // Balanced dark ratio
            val darkModules = matrix.modules.sumOf { row -> row.count { it } }
            assertTrue(darkModules in (matrix.size * matrix.size / 4)..(matrix.size * matrix.size * 3 / 4))
        }
    }

    @Test
    fun extractPairCodeParsesRawCodesDeepLinksAndWebUrls() {
        assertEquals("K7M2PX", DeviceSyncRepository.extractPairCodeFromInput("k7m2px"))
        assertEquals("FGELGS", DeviceSyncRepository.extractPairCodeFromInput("edgefirstpuzzle://pair?code=FGELGS"))
        assertEquals(
            "AB12CD",
            DeviceSyncRepository.extractPairCodeFromInput("https://edgefirst.es/play/?pair=ab12cd")
        )
        assertEquals(
            "AB12CD",
            DeviceSyncRepository.extractPairCodeFromInput("https://androidkantabria-cmd.github.io/edgefirst-puzzle/play/?pair=ab12cd")
        )
        assertNull(DeviceSyncRepository.extractPairCodeFromInput("no"))
    }

    @Test
    fun desktopFallbackAdsAreAlwaysConfiguredAndSafeForKids() {
        assertTrue(DesktopAdConfigRepository.fallbackAds.size >= 3)
        assertNotNull(DesktopAdConfigRepository.fallbackAds.firstOrNull { it.rewardHints > 0 })
        assertTrue(DesktopAdConfigRepository.fallbackAds.all { it.safeForKids && it.title.isNotBlank() && it.targetUrl.isNotBlank() })
    }

    @Test
    fun freeRulesAllowAllCollectionsAndUpTo64PiecesIncludingDailyChallenge() {
        assertTrue(WorldCollections.none { it.isProOnly })
        val dailyDiff = DefaultDifficulties.first { it.id == "36" }
        assertEquals(36, dailyDiff.cols * dailyDiff.rows)
        assertFalse(dailyDiff.isProOnly)
        val maxFreeDiff = DefaultDifficulties.first { it.id == "64" }
        assertEquals(64, maxFreeDiff.cols * maxFreeDiff.rows)
        assertFalse(maxFreeDiff.isProOnly)
        assertTrue(DefaultDifficulties.filter { it.cols * it.rows <= 64 }.none { it.isProOnly })
        assertTrue(DefaultDifficulties.filter { it.cols * it.rows > 64 }.all { it.isProOnly })
    }
}
