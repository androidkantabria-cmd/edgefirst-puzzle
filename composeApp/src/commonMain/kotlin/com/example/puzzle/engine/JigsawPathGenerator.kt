package com.example.puzzle.engine

import androidx.compose.ui.graphics.Path
import com.example.puzzle.model.PuzzlePiece
import kotlin.math.min

object JigsawPathGenerator {

    /**
     * Generates a classic interlocking jigsaw [Path] in local piece coordinates where the
     * core cell spans (0, 0) to (cellW, cellH), with prominent rounded mushroom tabs
     * extending outward by ~26% of min(cellW, cellH).
     */
    fun buildPiecePath(piece: PuzzlePiece, cellW: Float, cellH: Float): Path {
        val tabUnit = min(cellW, cellH)
        return Path().apply {
            moveTo(0f, 0f)

            // Top edge: (0, 0) -> (cellW, 0), outward normal is -Y
            addHorizontalEdge(
                x0 = 0f,
                x1 = cellW,
                y = 0f,
                direction = -piece.topEdge,
                tabUnit = tabUnit
            )

            // Right edge: (cellW, 0) -> (cellW, cellH), outward normal is +X
            addVerticalEdge(
                x = cellW,
                y0 = 0f,
                y1 = cellH,
                direction = piece.rightEdge,
                tabUnit = tabUnit
            )

            // Bottom edge: (cellW, cellH) -> (0, cellH), outward normal is +Y
            addHorizontalEdge(
                x0 = cellW,
                x1 = 0f,
                y = cellH,
                direction = piece.bottomEdge,
                tabUnit = tabUnit
            )

            // Left edge: (0, cellH) -> (0, 0), outward normal is -X
            addVerticalEdge(
                x = 0f,
                y0 = cellH,
                y1 = 0f,
                direction = -piece.leftEdge,
                tabUnit = tabUnit
            )

            close()
        }
    }

    private fun Path.addHorizontalEdge(
        x0: Float,
        x1: Float,
        y: Float,
        direction: Int,
        tabUnit: Float
    ) {
        if (direction == 0) {
            lineTo(x1, y)
            return
        }
        val mid = (x0 + x1) * 0.5f
        val sign = if (x1 >= x0) 1f else -1f
        val d = direction * (tabUnit * 0.28f)
        val shoulderHalf = tabUnit * 0.25f
        val neckHalf = tabUnit * 0.105f
        val headHalf = tabUnit * 0.225f

        lineTo(mid - sign * shoulderHalf, y)
        cubicTo(
            mid - sign * (shoulderHalf * 0.72f), y - d * 0.05f,
            mid - sign * neckHalf, y + d * 0.05f,
            mid - sign * neckHalf, y + d * 0.16f
        )
        cubicTo(
            mid - sign * (headHalf * 1.08f), y + d * 0.44f,
            mid - sign * (headHalf * 0.86f), y + d * 1.02f,
            mid, y + d * 1.02f
        )
        cubicTo(
            mid + sign * (headHalf * 0.86f), y + d * 1.02f,
            mid + sign * (headHalf * 1.08f), y + d * 0.44f,
            mid + sign * neckHalf, y + d * 0.16f
        )
        cubicTo(
            mid + sign * neckHalf, y + d * 0.05f,
            mid + sign * (shoulderHalf * 0.72f), y - d * 0.05f,
            mid + sign * shoulderHalf, y
        )
        lineTo(x1, y)
    }

    private fun Path.addVerticalEdge(
        x: Float,
        y0: Float,
        y1: Float,
        direction: Int,
        tabUnit: Float
    ) {
        if (direction == 0) {
            lineTo(x, y1)
            return
        }
        val mid = (y0 + y1) * 0.5f
        val sign = if (y1 >= y0) 1f else -1f
        val d = direction * (tabUnit * 0.28f)
        val shoulderHalf = tabUnit * 0.25f
        val neckHalf = tabUnit * 0.105f
        val headHalf = tabUnit * 0.225f

        lineTo(x, mid - sign * shoulderHalf)
        cubicTo(
            x - d * 0.05f, mid - sign * (shoulderHalf * 0.72f),
            x + d * 0.05f, mid - sign * neckHalf,
            x + d * 0.16f, mid - sign * neckHalf
        )
        cubicTo(
            x + d * 0.44f, mid - sign * (headHalf * 1.08f),
            x + d * 1.02f, mid - sign * (headHalf * 0.86f),
            x + d * 1.02f, mid
        )
        cubicTo(
            x + d * 1.02f, mid + sign * (headHalf * 0.86f),
            x + d * 0.44f, mid + sign * (headHalf * 1.08f),
            x + d * 0.16f, mid + sign * neckHalf
        )
        cubicTo(
            x + d * 0.05f, mid + sign * neckHalf,
            x - d * 0.05f, mid + sign * (shoulderHalf * 0.72f),
            x, mid + sign * shoulderHalf
        )
        lineTo(x, y1)
    }
}
