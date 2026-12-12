package com.example.puzzle

import com.example.puzzle.data.MuseumRepository
import com.example.puzzle.data.PaintingCatalog
import com.example.puzzle.data.SimpleJson
import com.example.puzzle.engine.PuzzleEngine
import com.example.puzzle.model.DefaultBoardThemes
import com.example.puzzle.model.DefaultDifficulties
import com.example.puzzle.model.WorldCollections
import com.example.puzzle.storage.GameSaveRepository
import com.example.puzzle.storage.SavedPuzzleGame
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PuzzleEngineTest {

    @Test
    fun allDifficultiesGenerateExactPiecesAndComplementaryEdges() {
        for (diff in DefaultDifficulties) {
            val pieces = PuzzleEngine.generatePieces(diff, seed = 42)
            assertEquals(diff.totalPieces, pieces.size, "Piece count mismatch for ${diff.id}")

            val byCoord = pieces.associateBy { it.row to it.col }
            for (r in 0 until diff.rows) {
                for (c in 0 until diff.cols) {
                    val p = byCoord.getValue(r to c)
                    if (r == 0) assertEquals(0, p.topEdge)
                    if (r == diff.rows - 1) assertEquals(0, p.bottomEdge)
                    if (c == 0) assertEquals(0, p.leftEdge)
                    if (c == diff.cols - 1) assertEquals(0, p.rightEdge)

                    if (c < diff.cols - 1) {
                        val rightNeighbor = byCoord.getValue(r to (c + 1))
                        assertEquals(-p.rightEdge, rightNeighbor.leftEdge)
                    }
                    if (r < diff.rows - 1) {
                        val bottomNeighbor = byCoord.getValue((r + 1) to c)
                        assertEquals(-p.bottomEdge, bottomNeighbor.topEdge)
                    }
                }
            }
        }
    }

    @Test
    fun packSizesRemainManageableUpTo1000Pieces() {
        val diff1000 = DefaultDifficulties.last()
        assertEquals(1000, diff1000.totalPieces)
        val pieces = PuzzleEngine.generatePieces(diff1000, seed = 7)
        val maxPack = pieces.maxOf { it.packIndex }
        assertTrue(maxPack >= 39, "Expected 40 packs of 25 pieces for 1000-piece puzzle")
        val grouped = pieces.groupBy { it.packIndex }
        assertTrue(grouped.values.all { it.size <= 25 })
    }

    @Test
    fun snapDetectionRequiresZeroRotationAndClosePosition() {
        val diff = DefaultDifficulties.first() // 2x2
        val pieces = PuzzleEngine.generatePieces(diff, enableRotation = false, seed = 1)
        val target = pieces.first { it.row == 1 && it.col == 1 }
        val cellW = 500f
        val cellH = 400f

        val closePiece = target.copy(boardX = 510f, boardY = 390f, rotation = 0)
        assertTrue(PuzzleEngine.shouldSnap(closePiece, cellW, cellH))

        val rotatedPiece = target.copy(boardX = 500f, boardY = 400f, rotation = 90)
        assertFalse(PuzzleEngine.shouldSnap(rotatedPiece, cellW, cellH))

        val farPiece = target.copy(boardX = 100f, boardY = 100f, rotation = 0)
        assertFalse(PuzzleEngine.shouldSnap(farPiece, cellW, cellH))
    }

    @Test
    fun simpleJsonParsesWikimediaPages() {
        val sample = """{"query":{"pages":{"123":{"title":"File:Las_Meninas.jpg","imageinfo":[{"thumburl":"https://example.com/thumb.jpg"}]}}}}"""
        val root = SimpleJson.parseObject(sample)
        assertNotNull(root)
        @Suppress("UNCHECKED_CAST")
        val query = root["query"] as Map<String, Any?>
        @Suppress("UNCHECKED_CAST")
        val pages = query["pages"] as Map<String, Any?>
        @Suppress("UNCHECKED_CAST")
        val page = pages["123"] as Map<String, Any?>
        assertEquals("File:Las_Meninas.jpg", page["title"])
    }

    @Test
    fun savedGameRoundTripPreserves1000Pieces() {
        val diff = DefaultDifficulties.last() // 1000 pieces
        val pieces = PuzzleEngine.generatePieces(diff, seed = 99).mapIndexed { idx, p ->
            if (idx == 0) p.copy(inTray = false, isPlaced = true, boardX = 123.5f, boardY = 456.25f) else p
        }
        val original = SavedPuzzleGame(
            painting = PaintingCatalog.paintings.first(),
            difficulty = diff,
            theme = DefaultBoardThemes[1],
            showGhost = false,
            elapsedSeconds = 321,
            pieces = pieces
        )
        val encoded = GameSaveRepository.encodeSavedGame(original)
        val decoded = GameSaveRepository.decodeSavedGame(encoded)
        assertNotNull(decoded)
        assertEquals(original.painting.id, decoded.painting.id)
        assertEquals(original.difficulty.id, decoded.difficulty.id)
        assertEquals(original.theme.id, decoded.theme.id)
        assertEquals(321, decoded.elapsedSeconds)
        assertEquals(1000, decoded.pieces.size)
        assertTrue(decoded.pieces.first().isPlaced)
        assertFalse(decoded.pieces.first().inTray)
    }

    @Test
    fun proCodesIncludePurchaseAndUniversalGiftCodes() {
        assertTrue(GameSaveRepository.verifyProCode("MUSEO-PRO-2026"))
        assertTrue(GameSaveRepository.verifyProCode("museo-vip"))
        assertTrue(GameSaveRepository.verifyProCode(" MUSEO-REGALO "))
        assertFalse(GameSaveRepository.verifyProCode("INVALIDO"))
    }

    @Test
    fun allWorldCollectionsHavePreloadedFallbackDrawables() {
        for (col in WorldCollections) {
            assertNotNull(
                PaintingCatalog.collectionFallbackDrawable(col.id),
                "Expected preloaded fallback drawable for collection ${col.id}"
            )
        }
        assertTrue(PaintingCatalog.paintings.all { it.title.isNotBlank() && it.style.isNotBlank() })
    }

    @Test
    fun museumRepositoryPeekCacheAndSeriesKeyAreSafe() {
        assertEquals(null, MuseumRepository.peekCachedImage(null))
        assertEquals(null, MuseumRepository.peekCachedImage(""))
        assertTrue(MuseumRepository.seriesKey("Colosseum of Rome (2024) - 01").isNotBlank())
    }

    @Test
    fun completedPuzzlesPersistDeduplicateAndCheckStatus() {
        GameSaveRepository.clearCompletedIds()
        assertTrue(GameSaveRepository.loadCompletedIds().isEmpty())

        GameSaveRepository.markPuzzleCompleted("off_monuments")
        GameSaveRepository.markPuzzleCompleted("off_bridges")
        GameSaveRepository.markPuzzleCompleted("off_monuments")

        val completed = GameSaveRepository.loadCompletedIds()
        assertEquals(2, completed.size)
        assertTrue(GameSaveRepository.isPuzzleCompleted("off_monuments"))
        assertTrue(GameSaveRepository.isPuzzleCompleted("off_bridges"))
        assertFalse(GameSaveRepository.isPuzzleCompleted("off_wonders"))

        GameSaveRepository.clearCompletedIds()
    }

    @Test
    fun kidsPuzzlesAndCollectionsAreConfiguredForAges3Plus() {
        val kidsPaintings = PaintingCatalog.paintings.filter { it.id.startsWith("kids_") }
        assertEquals(90, kidsPaintings.size)
        assertEquals(90, kidsPaintings.map { it.id }.toSet().size)
        assertTrue(kidsPaintings.all { it.drawableRes != null && it.isUnlockedByDefault })

        val kidsCollections = WorldCollections.filter { it.id.startsWith("kids_") }
        assertEquals(5, kidsCollections.size)
        assertTrue(kidsCollections.all { !it.isProOnly && PaintingCatalog.collectionFallbackDrawable(it.id) != null })

        assertEquals(4, DefaultDifficulties.first().totalPieces)
        assertTrue(DefaultDifficulties.any { it.totalPieces == 6 && it.rows == 2 && it.cols == 3 })
        assertEquals(1000, DefaultDifficulties.last().totalPieces)
    }
}
