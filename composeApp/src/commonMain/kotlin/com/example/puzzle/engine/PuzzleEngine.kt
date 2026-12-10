package com.example.puzzle.engine

import com.example.puzzle.model.DifficultyLevel
import com.example.puzzle.model.PuzzlePiece
import kotlin.math.hypot
import kotlin.random.Random

object PuzzleEngine {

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

        // Shuffle pieces and assign them to packets of manageable size
        val shuffled = rawPieces.shuffled(rng)
        val packSize = packSizeFor(shuffled.size).coerceAtLeast(1)
        return shuffled.mapIndexed { idx, piece ->
            piece.copy(packIndex = idx / packSize)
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
}
