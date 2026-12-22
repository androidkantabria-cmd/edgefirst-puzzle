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

    @Test
    fun adaptiveSquareGridProducesNearSquareClassicPiecesAcrossAspects() {
        val diff36 = DefaultDifficulties.first { it.id == "36" }
        val diff64 = DefaultDifficulties.first { it.id == "64" }
        val diff100 = DefaultDifficulties.first { it.id == "100" }
        val diff4 = DefaultDifficulties.first { it.id == "4" }

        // Kids 2x2 stays 2x2
        val kidsAdapted = PuzzleEngine.adaptDifficultyForAspect(diff4, 1000f, 562f)
        assertEquals(2, kidsAdapted.rows)
        assertEquals(2, kidsAdapted.cols)

        // 16:9 landscape (1000x562): 36 -> 8x5 (40) ratio ~1.11, 64 -> 11x6 (66) ratio ~0.97
        val a36 = PuzzleEngine.adaptDifficultyForAspect(diff36, 1000f, 562.5f)
        val r36 = (1000f / a36.cols) / (562.5f / a36.rows)
        assertTrue(r36 in 0.80f..1.25f, "36 on 16:9 should be near-square, got ${a36.cols}x${a36.rows} ratio=$r36")

        val a64 = PuzzleEngine.adaptDifficultyForAspect(diff64, 1000f, 562.5f)
        val r64 = (1000f / a64.cols) / (562.5f / a64.rows)
        assertTrue(r64 in 0.80f..1.25f, "64 on 16:9 should be near-square, got ${a64.cols}x${a64.rows} ratio=$r64")

        val a100 = PuzzleEngine.adaptDifficultyForAspect(diff100, 1000f, 562.5f)
        val r100 = (1000f / a100.cols) / (562.5f / a100.rows)
        assertTrue(r100 in 0.80f..1.25f, "100 on 16:9 should be near-square, got ${a100.cols}x${a100.rows} ratio=$r100")

        // All medium/large presets stay near-square across 4:3, 3:2, 16:9, 1:1, and 3:4 portrait
        val boards = listOf(1000f to 1000f, 1000f to 750f, 1000f to 667f, 1000f to 562.5f, 1000f to 1333f)
        for (base in DefaultDifficulties.filter { it.totalPieces >= 25 }) {
            for ((w, h) in boards) {
                val adapted = PuzzleEngine.adaptDifficultyForAspect(base, w, h)
                val cellRatio = (w / adapted.cols) / (h / adapted.rows)
                assertTrue(
                    cellRatio in 0.78f..1.28f,
                    "${base.id} on ${w}x$h produced ${adapted.cols}x${adapted.rows} ratio=$cellRatio"
                )
            }
        }

        // Saved game round-trip preserves adaptive non-square dimensions (e.g. 11x6 = 66 for id="64")
        val pieces = PuzzleEngine.generatePieces(a64, seed = 77)
        val encoded = GameSaveRepository.encodeSavedGame(
            SavedPuzzleGame(
                painting = PaintingCatalog.paintings.first(),
                difficulty = a64,
                theme = DefaultBoardThemes.first(),
                showGhost = true,
                elapsedSeconds = 42,
                pieces = pieces
            )
        )
        val decoded = GameSaveRepository.decodeSavedGame(encoded)
        assertNotNull(decoded)
        assertEquals(a64.rows, decoded.difficulty.rows)
        assertEquals(a64.cols, decoded.difficulty.cols)
        assertEquals(a64.totalPieces, decoded.pieces.size)

        // Phone 20:9 full-screen landscape board (1000 x 450): 36 pieces -> 9x4 near-square
        val phone36 = PuzzleEngine.adaptDifficultyForAspect(
            DefaultDifficulties.first { it.id == "36" },
            boardW = 1000f,
            boardH = 450f
        )
        assertEquals(4, phone36.rows)
        assertEquals(9, phone36.cols)
        val cellAspect36 = (1000f / phone36.cols) / (450f / phone36.rows)
        assertTrue(cellAspect36 in 0.85f..1.15f, "Expected near-square 36p cell on 20:9 landscape, got $cellAspect36")

        // Phone 20:9 full-screen landscape board (1000 x 450): 64 pieces -> near-square
        val phone64 = PuzzleEngine.adaptDifficultyForAspect(
            diff64,
            boardW = 1000f,
            boardH = 450f
        )
        val cellAspect64 = (1000f / phone64.cols) / (450f / phone64.rows)
        assertTrue(cellAspect64 in 0.80f..1.25f, "Expected near-square 64p cell on 20:9 landscape, got $cellAspect64")
    }
}
