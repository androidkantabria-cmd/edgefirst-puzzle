package com.example.puzzle.engine

import androidx.compose.ui.graphics.Path
import com.example.puzzle.model.CutStyle
import com.example.puzzle.model.PuzzlePiece
import kotlin.math.abs
import kotlin.math.min

object JigsawPathGenerator {

    /**
     * Generates a classic or asymmetric interlocking jigsaw [Path] in local piece coordinates
     * where the core cell spans (0, 0) to (cellW, cellH), with prominent rounded mushroom tabs
     * extending outward by ~25.5% of min(cellW, cellH).
     */
    fun buildPiecePath(
        piece: PuzzlePiece,
        cellW: Float,
        cellH: Float,
        cutStyle: CutStyle = CutStyle.CLASSIC
    ): Path {
        val tabUnit = min(cellW, cellH)
        val isAsym = cutStyle == CutStyle.ASYMMETRIC
        val topShift = if (isAsym) sharedShift(piece.row, piece.col, horizontal = true) * cellW else 0f
        val rightShift = if (isAsym) sharedShift(piece.row, piece.col + 1, horizontal = false) * cellH else 0f
        val bottomShift = if (isAsym) sharedShift(piece.row + 1, piece.col, horizontal = true) * cellW else 0f
        val leftShift = if (isAsym) sharedShift(piece.row, piece.col, horizontal = false) * cellH else 0f

        return Path().apply {
            moveTo(0f, 0f)

            // Top edge: (0, 0) -> (cellW, 0), outward normal is -Y
            addHorizontalEdge(
                x0 = 0f,
                x1 = cellW,
                y = 0f,
                direction = -piece.topEdge,
                tabUnit = tabUnit,
                shiftPx = topShift
            )

            // Right edge: (cellW, 0) -> (cellW, cellH), outward normal is +X
            addVerticalEdge(
                x = cellW,
                y0 = 0f,
                y1 = cellH,
                direction = piece.rightEdge,
                tabUnit = tabUnit,
                shiftPx = rightShift
            )

            // Bottom edge: (cellW, cellH) -> (0, cellH), outward normal is +Y
            addHorizontalEdge(
                x0 = cellW,
                x1 = 0f,
                y = cellH,
                direction = piece.bottomEdge,
                tabUnit = tabUnit,
                shiftPx = bottomShift
            )

            // Left edge: (0, cellH) -> (0, 0), outward normal is -X
            addVerticalEdge(
                x = 0f,
                y0 = cellH,
                y1 = 0f,
                direction = -piece.leftEdge,
                tabUnit = tabUnit,
                shiftPx = leftShift
            )

            close()
        }
    }

    private fun sharedShift(rowKey: Int, colKey: Int, horizontal: Boolean): Float {
        val seed = rowKey * 73856093 xor colKey * 19349663 xor (if (horizontal) 83492791 else 297121507)
        val bucket = ((seed ushr 3) % 3 + 3) % 3 - 1 // -1, 0, +1
        return bucket * 0.08f
    }

    private fun Path.addHorizontalEdge(
        x0: Float,
        x1: Float,
        y: Float,
        direction: Int,
        tabUnit: Float,
        shiftPx: Float = 0f
    ) {
        if (direction == 0) {
            lineTo(x1, y)
            return
        }
        val mid = (x0 + x1) * 0.5f + shiftPx
        val spanHalf = abs(x1 - x0) * 0.5f
        val sign = if (x1 >= x0) 1f else -1f
        val d = direction * (tabUnit * 0.255f)
        val neckHalf = tabUnit * 0.112f
        val headHalf = tabUnit * 0.235f
        val waistX = spanHalf * 0.48f

        // Smooth continuous Ravensburger-style organic S-curve with zero ruler-flat inner runs
        cubicTo(
            mid - sign * waistX, y + d * 0.03f,
            mid - sign * (neckHalf * 1.65f), y - d * 0.08f,
            mid - sign * neckHalf, y + d * 0.10f
        )
        cubicTo(
            mid - sign * (neckHalf * 0.78f), y + d * 0.24f,
            mid - sign * (headHalf * 1.06f), y + d * 0.44f,
            mid - sign * (headHalf * 0.96f), y + d * 0.72f
        )
        cubicTo(
            mid - sign * (headHalf * 0.86f), y + d * 0.98f,
            mid - sign * (headHalf * 0.40f), y + d * 1.05f,
            mid, y + d * 1.05f
        )
        cubicTo(
            mid + sign * (headHalf * 0.40f), y + d * 1.05f,
            mid + sign * (headHalf * 0.86f), y + d * 0.98f,
            mid + sign * (headHalf * 0.96f), y + d * 0.72f
        )
        cubicTo(
            mid + sign * (headHalf * 1.06f), y + d * 0.44f,
            mid + sign * (neckHalf * 0.78f), y + d * 0.24f,
            mid + sign * neckHalf, y + d * 0.10f
        )
        cubicTo(
            mid + sign * (neckHalf * 1.65f), y - d * 0.08f,
            mid + sign * waistX, y + d * 0.03f,
            x1, y
        )
    }

    private fun Path.addVerticalEdge(
        x: Float,
        y0: Float,
        y1: Float,
        direction: Int,
        tabUnit: Float,
        shiftPx: Float = 0f
    ) {
        if (direction == 0) {
            lineTo(x, y1)
            return
        }
        val mid = (y0 + y1) * 0.5f + shiftPx
        val spanHalf = abs(y1 - y0) * 0.5f
        val sign = if (y1 >= y0) 1f else -1f
        val d = direction * (tabUnit * 0.255f)
        val neckHalf = tabUnit * 0.112f
        val headHalf = tabUnit * 0.235f
        val waistY = spanHalf * 0.48f

        cubicTo(
            x + d * 0.03f, mid - sign * waistY,
            x - d * 0.08f, mid - sign * (neckHalf * 1.65f),
            x + d * 0.10f, mid - sign * neckHalf
        )
        cubicTo(
            x + d * 0.24f, mid - sign * (neckHalf * 0.78f),
            x + d * 0.44f, mid - sign * (headHalf * 1.06f),
            x + d * 0.72f, mid - sign * (headHalf * 0.96f)
        )
        cubicTo(
            x + d * 0.98f, mid - sign * (headHalf * 0.86f),
            x + d * 1.05f, mid - sign * (headHalf * 0.40f),
            x + d * 1.05f, mid
        )
        cubicTo(
            x + d * 1.05f, mid + sign * (headHalf * 0.40f),
            x + d * 0.98f, mid + sign * (headHalf * 0.86f),
            x + d * 0.72f, mid + sign * (headHalf * 0.96f)
        )
        cubicTo(
            x + d * 0.44f, mid + sign * (headHalf * 1.06f),
            x + d * 0.24f, mid + sign * (neckHalf * 0.78f),
            x + d * 0.10f, mid + sign * neckHalf
        )
        cubicTo(
            x - d * 0.08f, mid + sign * (neckHalf * 1.65f),
            x + d * 0.03f, mid + sign * waistY,
            x, y1
        )
    }
}
