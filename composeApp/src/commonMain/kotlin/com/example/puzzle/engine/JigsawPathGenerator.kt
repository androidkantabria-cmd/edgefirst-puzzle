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
        val tabDepth = min(cellW, cellH) * 0.26f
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
        // Classic narrow neck + round mushroom head
        lineTo(x0 + dx * 0.36f, y)
        cubicTo(
            x0 + dx * 0.41f, y + d * 0.05f,
            x0 + dx * 0.31f, y + d * 0.65f,
            x0 + dx * 0.38f, y + d * 0.90f
        )
        cubicTo(
            x0 + dx * 0.43f, y + d * 1.06f,
            x0 + dx * 0.57f, y + d * 1.06f,
            x0 + dx * 0.62f, y + d * 0.90f
        )
        cubicTo(
            x0 + dx * 0.69f, y + d * 0.65f,
            x0 + dx * 0.59f, y + d * 0.05f,
            x0 + dx * 0.64f, y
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
        // Classic narrow neck + round mushroom head
        lineTo(x, y0 + dy * 0.36f)
        cubicTo(
            x + d * 0.05f, y0 + dy * 0.41f,
            x + d * 0.65f, y0 + dy * 0.31f,
            x + d * 0.90f, y0 + dy * 0.38f
        )
        cubicTo(
            x + d * 1.06f, y0 + dy * 0.43f,
            x + d * 1.06f, y0 + dy * 0.57f,
            x + d * 0.90f, y0 + dy * 0.62f
        )
        cubicTo(
            x + d * 0.65f, y0 + dy * 0.69f,
            x + d * 0.05f, y0 + dy * 0.59f,
            x, y0 + dy * 0.64f
        )
        lineTo(x, y1)
    }
}
