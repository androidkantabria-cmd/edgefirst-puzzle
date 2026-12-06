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
}
