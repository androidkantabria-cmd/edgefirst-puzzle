package com.example.puzzle.engine

import androidx.compose.ui.graphics.Path
import com.example.puzzle.model.PuzzlePiece
import kotlin.math.min

object JigsawPathGenerator {

    /**
     * Generates a classic interlocking jigsaw [Path] in local piece coordinates where the
     * core cell spans (0, 0) to (cellW, cellH), and tabs extend outward by ~22% of min(cellW, cellH).
     */
    fun buildPiecePath(piece: PuzzlePiece, cellW: Float, cellH: Float): Path {
        val tabDepth = min(cellW, cellH) * 0.22f
        return Path().apply {
            moveTo(0f, 0f)

            // Top edge: (0, 0) -> (cellW, 0), outward normal is -Y
            addHorizontalEdge(
                x0 = 0f,
                x1 = cellW,
                y = 0f,
                direction = -piece.topEdge,
                tabDepth = tabDepth
            )

            // Right edge: (cellW, 0) -> (cellW, cellH), outward normal is +X
            addVerticalEdge(
                x = cellW,
                y0 = 0f,
                y1 = cellH,
                direction = piece.rightEdge,
                tabDepth = tabDepth
            )

            // Bottom edge: (cellW, cellH) -> (0, cellH), outward normal is +Y
            addHorizontalEdge(
                x0 = cellW,
                x1 = 0f,
                y = cellH,
                direction = piece.bottomEdge,
                tabDepth = tabDepth
            )

            // Left edge: (0, cellH) -> (0, 0), outward normal is -X
            addVerticalEdge(
                x = 0f,
                y0 = cellH,
                y1 = 0f,
                direction = -piece.leftEdge,
                tabDepth = tabDepth
            )

            close()
        }
    }

    private fun Path.addHorizontalEdge(
        x0: Float,
        x1: Float,
        y: Float,
        direction: Int,
        tabDepth: Float
    ) {
        if (direction == 0) {
            lineTo(x1, y)
            return
        }
        val dx = x1 - x0
        val d = direction * tabDepth
        lineTo(x0 + dx * 0.34f, y)
        cubicTo(
            x0 + dx * 0.39f, y,
            x0 + dx * 0.33f, y + d * 0.85f,
            x0 + dx * 0.42f, y + d * 0.96f
        )
        cubicTo(
            x0 + dx * 0.48f, y + d * 1.04f,
            x0 + dx * 0.52f, y + d * 1.04f,
            x0 + dx * 0.58f, y + d * 0.96f
        )
        cubicTo(
            x0 + dx * 0.67f, y + d * 0.85f,
            x0 + dx * 0.61f, y,
            x0 + dx * 0.66f, y
        )
        lineTo(x1, y)
    }

    private fun Path.addVerticalEdge(
        x: Float,
        y0: Float,
        y1: Float,
        direction: Int,
        tabDepth: Float
    ) {
        if (direction == 0) {
            lineTo(x, y1)
            return
        }
        val dy = y1 - y0
        val d = direction * tabDepth
        lineTo(x, y0 + dy * 0.34f)
        cubicTo(
            x, y0 + dy * 0.39f,
            x + d * 0.85f, y0 + dy * 0.33f,
            x + d * 0.96f, y0 + dy * 0.42f
        )
        cubicTo(
            x + d * 1.04f, y0 + dy * 0.48f,
            x + d * 1.04f, y0 + dy * 0.52f,
            x + d * 0.96f, y0 + dy * 0.58f
        )
        cubicTo(
            x + d * 0.85f, y0 + dy * 0.67f,
            x, y0 + dy * 0.61f,
            x, y0 + dy * 0.66f
        )
        lineTo(x, y1)
    }
}
