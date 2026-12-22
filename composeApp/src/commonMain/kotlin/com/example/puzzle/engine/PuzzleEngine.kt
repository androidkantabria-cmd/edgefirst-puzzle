package com.example.puzzle.engine

import androidx.compose.ui.graphics.PixelMap
import com.example.puzzle.model.DifficultyLevel
import com.example.puzzle.model.PuzzlePiece
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.random.Random

object PuzzleEngine {

    /**
     * Adapts a preset [DifficultyLevel] to the board's real aspect ratio so every jigsaw piece
     * stays classic & near-square (`cellW ≈ cellH`, like Ravensburger/Educa physical puzzles)
     * instead of stretching into wide rectangles on 16:9 / 3:2 / 4:3 images.
     */
    fun adaptDifficultyForAspect(
        base: DifficultyLevel,
        boardW: Float,
        boardH: Float
    ): DifficultyLevel {
        val target = base.totalPieces
        if (target <= 4 || boardW <= 0f || boardH <= 0f) return base
        val aspect = (boardW / boardH).coerceIn(0.45f, 2.5f)
        val maxCountTol = when {
            target <= 9 -> 0.25
            target <= 36 -> 0.14
            else -> 0.10
        }
        var bestRows = base.rows
        var bestCols = base.cols
        var bestScore = Double.MAX_VALUE
        for (r in 1..target) {
            val cCenter = (target.toDouble() / r).roundToInt().coerceAtLeast(1)
            for (c in (cCenter - 1)..(cCenter + 1)) {
                if (c < 1) continue
                val count = r * c
                val cntErr = abs(count - target).toDouble() / target.toDouble()
                if (cntErr > maxCountTol) continue
                val cellAspect = (aspect * r.toDouble()) / c.toDouble()
                val sqErr = abs(ln(cellAspect))
                val score = sqErr + cntErr * 0.45
                if (score < bestScore) {
                    bestScore = score
                    bestRows = r
                    bestCols = c
                }
            }
        }
        val actualTotal = bestRows * bestCols
        return if (bestRows == base.rows && bestCols == base.cols) {
            base
        } else {
            base.copy(
                label = "$actualTotal piezas",
                rows = bestRows,
                cols = bestCols
            )
        }
    }

    /**
     * Size of each piece packet ("paquete de fichas") in the tray so even 1000-piece puzzles
     * stay organized into manageable groups.
     */
    fun packSizeFor(totalPieces: Int): Int = when {
        totalPieces <= 16 -> totalPieces
        totalPieces <= 100 -> 16
        totalPieces <= 400 -> 20
        else -> 25
    }

    /**
     * Generates a deterministic or random interlocking jigsaw grid of [PuzzlePiece]s,
     * shuffled into packets ("paquetes de fichas") ready for the tray.
     */
    fun generatePieces(
        difficulty: DifficultyLevel,
        enableRotation: Boolean = true,
        seed: Int = Random.nextInt()
    ): List<PuzzlePiece> {
        val rows = difficulty.rows
        val cols = difficulty.cols
        val rng = Random(seed)

        val hEdges = Array(rows) { IntArray(cols) }
        val vEdges = Array(rows) { IntArray(cols) }

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (c < cols - 1) {
                    hEdges[r][c] = if (rng.nextBoolean()) 1 else -1
                }
                if (r < rows - 1) {
                    vEdges[r][c] = if (rng.nextBoolean()) 1 else -1
                }
            }
        }

        val rawPieces = ArrayList<PuzzlePiece>(rows * cols)
        var idCounter = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val top = if (r == 0) 0 else -vEdges[r - 1][c]
                val right = if (c == cols - 1) 0 else hEdges[r][c]
                val bottom = if (r == rows - 1) 0 else vEdges[r][c]
                val left = if (c == 0) 0 else -hEdges[r][c - 1]
                val startRotation = if (enableRotation) listOf(0, 90, 180, 270)[rng.nextInt(4)] else 0
                rawPieces.add(
                    PuzzlePiece(
                        id = idCounter++,
                        row = r,
                        col = c,
                        topEdge = top,
                        rightEdge = right,
                        bottomEdge = bottom,
                        leftEdge = left,
                        packIndex = 0,
                        rotation = startRotation,
                        inTray = true,
                        isPlaced = false
                    )
                )
            }
        }

        // Shuffle pieces, assign packets, and auto-split interior pieces proportionally across Boxes 1..5 (keeping Bordes in boxIndex = 0)
        val shuffled = rawPieces.shuffled(rng)
        val packSize = packSizeFor(shuffled.size).coerceAtLeast(1)
        var interiorIdx = 0
        return shuffled.mapIndexed { idx, piece ->
            val initialBox = if (piece.isEdgePiece) 0 else ((interiorIdx++ % 5) + 1)
            piece.copy(
                packIndex = idx / packSize,
                boxIndex = initialBox
            )
        }
    }

    /**
     * Checks if a piece's current board position (boardX, boardY) is within snap tolerance
     * of its true slot (col * cellW, row * cellH).
     */
    fun shouldSnap(
        piece: PuzzlePiece,
        cellW: Float,
        cellH: Float,
        toleranceFraction: Float = 0.28f
    ): Boolean {
        if (piece.rotation % 360 != 0) return false
        val targetX = piece.col * cellW
        val targetY = piece.row * cellH
        val dist = hypot(piece.boardX - targetX, piece.boardY - targetY)
        val threshold = minOf(cellW, cellH) * toleranceFraction
        return dist <= threshold
    }

    /**
     * Attempts either to snap a moved piece/cluster into the main board slots or to lock
     * adjacent unplaced board pieces together into one shared [PuzzlePiece.groupId] cluster.
     * Returns the updated pieces list and the IDs that snapped (empty if no snap occurred).
     */
    fun snapAndMergeGroups(
        pieces: List<PuzzlePiece>,
        movedIds: Set<Int>,
        cellW: Float,
        cellH: Float,
        toleranceFraction: Float = 0.28f
    ): Pair<List<PuzzlePiece>, Set<Int>> {
        val movedPieces = pieces.filter { it.id in movedIds && !it.inTray && !it.isPlaced }
        if (movedPieces.isEmpty()) return pieces to emptySet()

        if (movedPieces.all { it.rotation % 360 == 0 } &&
            movedPieces.any { shouldSnap(it, cellW, cellH, toleranceFraction) }
        ) {
            val updated = pieces.map { p ->
                if (p.id in movedIds && !p.inTray) {
                    p.copy(
                        isPlaced = true,
                        boardX = p.col * cellW,
                        boardY = p.row * cellH
                    )
                } else p
            }
            return updated to movedIds
        }

        val threshold = minOf(cellW, cellH) * toleranceFraction
        val candidateOthers = pieces.filter { !it.inTray && !it.isPlaced && it.id !in movedIds }
        for (m in movedPieces) {
            if (m.rotation % 360 != 0) continue
            for (other in candidateOthers) {
                if (other.rotation % 360 != 0) continue
                val manhattan = kotlin.math.abs(m.row - other.row) + kotlin.math.abs(m.col - other.col)
                if (manhattan != 1) continue

                val expectedX = other.boardX + (m.col - other.col) * cellW
                val expectedY = other.boardY + (m.row - other.row) * cellH
                if (hypot(m.boardX - expectedX, m.boardY - expectedY) <= threshold) {
                    val shiftX = expectedX - m.boardX
                    val shiftY = expectedY - m.boardY
                    val targetGroup = other.groupId

                    val shifted = pieces.map { p ->
                        if (p.id in movedIds && !p.inTray && !p.isPlaced) {
                            p.copy(
                                boardX = p.boardX + shiftX,
                                boardY = p.boardY + shiftY,
                                groupId = targetGroup
                            )
                        } else p
                    }

                    val mergedCluster = shifted.filter { it.groupId == targetGroup && !it.inTray && !it.isPlaced }
                    val finalPieces = if (mergedCluster.any { shouldSnap(it, cellW, cellH, toleranceFraction) }) {
                        shifted.map { p ->
                            if (p.groupId == targetGroup && !p.inTray && !p.isPlaced) {
                                p.copy(
                                    isPlaced = true,
                                    boardX = p.col * cellW,
                                    boardY = p.row * cellH
                                )
                            } else p
                        }
                    } else {
                        shifted
                    }
                    return finalPieces to (movedIds + other.id)
                }
            }
        }
        return pieces to emptySet()
    }

    /**
     * Normalizes box assignments (0 = Bordes, 1..5 = 5 interior boxes) when restoring
     * older saved games where interior pieces defaulted to box 0 or box 6.
     */
    fun normalizeBoxes(pieces: List<PuzzlePiece>): List<PuzzlePiece> {
        val hasAnyInteriorAssigned = pieces.any { !it.isEdgePiece && it.boxIndex in 1..5 }
        val needsFullInteriorSplit = !hasAnyInteriorAssigned && pieces.any { it.inTray && !it.isEdgePiece && it.boxIndex == 0 }
        val hasOutOfRange = pieces.any { it.boxIndex !in 0..5 }
        if (!needsFullInteriorSplit && !hasOutOfRange) return pieces

        var interiorIdx = 0
        var remapIdx = 0
        return pieces.map { p ->
            when {
                needsFullInteriorSplit && !p.isEdgePiece -> {
                    val b = (interiorIdx++ % 5) + 1
                    p.copy(boxIndex = b)
                }
                needsFullInteriorSplit && p.isEdgePiece -> {
                    if (p.boxIndex != 0) p.copy(boxIndex = 0) else p
                }
                p.boxIndex !in 0..5 -> {
                    val b = if (p.isEdgePiece) 0 else ((remapIdx++ % 5) + 1)
                    p.copy(boxIndex = b)
                }
                else -> p
            }
        }
    }

    /**
     * Sorts interior tray pieces (`inTray && !isPlaced && !isEdgePiece`) into Boxes 1..5
     * by sampling each piece's dominant perceptual color (1=Cool/Blue, 2=Green, 3=Warm,
     * 4=Bright, 5=Dark), rebalancing evenly by luminance if the photo is monochromatic.
     * Edge pieces keep boxIndex = 0 (Bordes).
     */
    fun sortBoxesByColor(
        pieces: List<PuzzlePiece>,
        pixelMap: PixelMap,
        cropOffsetX: Int,
        cropOffsetY: Int,
        cropW: Int,
        cropH: Int,
        cols: Int,
        rows: Int
    ): List<PuzzlePiece> {
        if (pixelMap.width <= 0 || pixelMap.height <= 0 || cols <= 0 || rows <= 0) return pieces
        val cellW = (cropW.toFloat() / cols).coerceAtLeast(1f)
        val cellH = (cropH.toFloat() / rows).coerceAtLeast(1f)
        val assigned = HashMap<Int, Int>()
        val luminances = HashMap<Int, Float>()
        val counts = IntArray(6)

        for (p in pieces) {
            if (p.isEdgePiece || !p.inTray || p.isPlaced) continue
            var rSum = 0f
            var gSum = 0f
            var bSum = 0f
            var samples = 0
            for (ix in 0..2) {
                for (iy in 0..2) {
                    val fx = (ix + 0.5f) / 3f
                    val fy = (iy + 0.5f) / 3f
                    val px = (cropOffsetX + (p.col + fx) * cellW).roundToInt().coerceIn(0, pixelMap.width - 1)
                    val py = (cropOffsetY + (p.row + fy) * cellH).roundToInt().coerceIn(0, pixelMap.height - 1)
                    val c = pixelMap[px, py]
                    rSum += c.red
                    gSum += c.green
                    bSum += c.blue
                    samples++
                }
            }
            val (h, s, v) = rgbToHsv(rSum / samples, gSum / samples, bSum / samples)
            val box = when {
                v > 0.76f && s < 0.28f -> 4
                v < 0.28f -> 5
                h in 165f..290f -> 1
                h in 72f..165f -> 2
                else -> 3
            }
            assigned[p.id] = box
            luminances[p.id] = v
            counts[box]++
        }

        val emptyInteriorBoxes = (1..5).count { counts[it] == 0 }
        if (emptyInteriorBoxes > 1 && assigned.size >= 5) {
            val byLum = assigned.keys.sortedByDescending { luminances[it] ?: 0f }
            val perBox = (byLum.size.toFloat() / 5f).coerceAtLeast(1f)
            byLum.forEachIndexed { idx, id ->
                assigned[id] = ((idx / perBox).toInt().coerceIn(0, 4)) + 1
            }
        }

        return pieces.map { p ->
            val targetBox = assigned[p.id]
            if (targetBox != null) p.copy(boxIndex = targetBox) else p
        }
    }

    private fun rgbToHsv(r: Float, g: Float, b: Float): Triple<Float, Float, Float> {
        val maxVal = maxOf(r, g, b)
        val minVal = minOf(r, g, b)
        val delta = maxVal - minVal
        val v = maxVal
        val s = if (maxVal <= 0f) 0f else delta / maxVal
        val h = when {
            delta <= 0.0001f -> 0f
            maxVal == r -> (60f * ((g - b) / delta) + 360f) % 360f
            maxVal == g -> (60f * ((b - r) / delta) + 120f) % 360f
            else -> (60f * ((r - g) / delta) + 240f) % 360f
        }
        return Triple(h, s, v)
    }
}
