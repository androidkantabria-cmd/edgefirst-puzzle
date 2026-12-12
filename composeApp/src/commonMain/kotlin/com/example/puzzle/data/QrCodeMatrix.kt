package com.example.puzzle.data

/**
 * Pure Kotlin ISO/IEC 18004 QR Code encoder (Byte mode, ECC Level L, Versions 1..4).
 * Zero external dependencies — works identically across Android, Desktop (JVM), and WasmJS.
 */
data class QrCodeMatrix(
    val size: Int,
    val modules: List<BooleanArray>
) {
    fun isDark(row: Int, col: Int): Boolean =
        row in 0 until size && col in 0 until size && modules[row][col]
}

object QrCodeEncoder {
    private data class VersionSpec(
        val version: Int,
        val size: Int,
        val dataCodewords: Int,
        val ecCodewords: Int,
        val alignmentCenters: IntArray
    )

    private val versions = listOf(
        VersionSpec(1, 21, 19, 7, intArrayOf()),
        VersionSpec(2, 25, 34, 10, intArrayOf(6, 18)),
        VersionSpec(3, 29, 55, 15, intArrayOf(6, 22)),
        VersionSpec(4, 33, 80, 20, intArrayOf(6, 26))
    )

    private val gfExp = IntArray(512)
    private val gfLog = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            gfExp[i] = x
            gfLog[x] = i
            x = x shl 1
            if (x and 0x100 != 0) {
                x = x xor 0x11D
            }
        }
        for (i in 255 until 512) {
            gfExp[i] = gfExp[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return gfExp[gfLog[a] + gfLog[b]]
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val factor = gfExp[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], factor)
            }
            poly = next
        }
        return poly
    }

    internal fun computeReedSolomonEc(data: IntArray, ecCount: Int): IntArray {
        val gen = rsGeneratorPoly(ecCount)
        val remainder = IntArray(ecCount)
        for (byteVal in data) {
            val factor = byteVal xor remainder[0]
            for (i in 0 until ecCount - 1) {
                remainder[i] = remainder[i + 1]
            }
            remainder[ecCount - 1] = 0
            if (factor != 0) {
                for (i in 0 until ecCount) {
                    remainder[i] = remainder[i] xor gfMul(gen[i + 1], factor)
                }
            }
        }
        return remainder
    }

    fun encode(text: String): QrCodeMatrix {
        val payloadBytes = text.encodeToByteArray()
        val spec = versions.firstOrNull { payloadBytes.size + 2 <= it.dataCodewords }
            ?: throw IllegalArgumentException("QR payload too long (${payloadBytes.size} bytes, max 78)")

        val bits = ArrayList<Boolean>(spec.dataCodewords * 8)
        fun appendBits(value: Int, bitCount: Int) {
            for (shift in bitCount - 1 downTo 0) {
                bits.add(((value ushr shift) and 1) != 0)
            }
        }

        // Byte mode indicator (0100) + 8-bit character count (Versions 1..9)
        appendBits(0b0100, 4)
        appendBits(payloadBytes.size, 8)
        for (b in payloadBytes) {
            appendBits(b.toInt() and 0xFF, 8)
        }

        val capacityBits = spec.dataCodewords * 8
        val terminatorBits = minOf(4, capacityBits - bits.size)
        repeat(terminatorBits) { bits.add(false) }
        while (bits.size % 8 != 0) bits.add(false)

        var padIndex = 0
        while (bits.size < capacityBits) {
            appendBits(if (padIndex % 2 == 0) 0xEC else 0x11, 8)
            padIndex++
        }

        val dataCodewords = IntArray(spec.dataCodewords) { idx ->
            var v = 0
            for (b in 0 until 8) {
                v = (v shl 1) or if (bits[idx * 8 + b]) 1 else 0
            }
            v
        }
        val ecCodewords = computeReedSolomonEc(dataCodewords, spec.ecCodewords)
        val allCodewords = IntArray(dataCodewords.size + ecCodewords.size)
        dataCodewords.copyInto(allCodewords, 0)
        ecCodewords.copyInto(allCodewords, dataCodewords.size)

        val size = spec.size
        val baseModules = Array(size) { BooleanArray(size) }
        val isFunction = Array(size) { BooleanArray(size) }

        fun setFunctionModule(r: Int, c: Int, dark: Boolean) {
            if (r in 0 until size && c in 0 until size) {
                baseModules[r][c] = dark
                isFunction[r][c] = true
            }
        }

        fun drawFinderPattern(topRow: Int, leftCol: Int) {
            for (dy in -1..7) {
                for (dx in -1..7) {
                    val r = topRow + dy
                    val c = leftCol + dx
                    if (r !in 0 until size || c !in 0 until size) continue
                    val inCore = dy in 0..6 && dx in 0..6
                    val dark = inCore && (
                        dy == 0 || dy == 6 || dx == 0 || dx == 6 || (dy in 2..4 && dx in 2..4)
                        )
                    setFunctionModule(r, c, dark)
                }
            }
        }

        drawFinderPattern(0, 0)
        drawFinderPattern(0, size - 7)
        drawFinderPattern(size - 7, 0)

        // Timing patterns
        for (i in 8 until size - 8) {
            val dark = i % 2 == 0
            if (!isFunction[6][i]) setFunctionModule(6, i, dark)
            if (!isFunction[i][6]) setFunctionModule(i, 6, dark)
        }

        // Alignment patterns (Versions 2..4)
        for (rCenter in spec.alignmentCenters) {
            for (cCenter in spec.alignmentCenters) {
                if (isFunction[rCenter][cCenter]) continue
                for (dy in -2..2) {
                    for (dx in -2..2) {
                        val dist = maxOf(kotlin.math.abs(dy), kotlin.math.abs(dx))
                        setFunctionModule(rCenter + dy, cCenter + dx, dist == 0 || dist == 2)
                    }
                }
            }
        }

        // Dark module
        setFunctionModule(4 * spec.version + 9, 8, true)

        // Reserve format information cells
        for (i in 0..8) {
            if (!isFunction[8][i]) setFunctionModule(8, i, false)
            if (!isFunction[i][8]) setFunctionModule(i, 8, false)
        }
        for (i in 0 until 8) {
            setFunctionModule(8, size - 1 - i, false)
        }
        for (i in 0 until 7) {
            setFunctionModule(size - 1 - i, 8, false)
        }

        // Place data + EC bits in standard 2-column zig-zag
        var bitIdx = 0
        val totalBits = allCodewords.size * 8
        var right = size - 1
        var upward = true
        while (right >= 1) {
            if (right == 6) right--
            for (step in 0 until size) {
                val r = if (upward) size - 1 - step else step
                for (dx in 0..1) {
                    val c = right - dx
                    if (!isFunction[r][c]) {
                        val dark = if (bitIdx < totalBits) {
                            val cw = allCodewords[bitIdx ushr 3]
                            val bitPos = 7 - (bitIdx and 7)
                            ((cw ushr bitPos) and 1) != 0
                        } else {
                            false
                        }
                        baseModules[r][c] = dark
                        bitIdx++
                    }
                }
            }
            right -= 2
            upward = !upward
        }

        var bestMask = 0
        var bestScore = Int.MAX_VALUE
        var bestGrid: Array<BooleanArray>? = null

        for (mask in 0 until 8) {
            val candidate = Array(size) { r ->
                BooleanArray(size) { c ->
                    if (isFunction[r][c]) {
                        baseModules[r][c]
                    } else {
                        val invert = when (mask) {
                            0 -> (r + c) % 2 == 0
                            1 -> r % 2 == 0
                            2 -> c % 3 == 0
                            3 -> (r + c) % 3 == 0
                            4 -> (r / 2 + c / 3) % 2 == 0
                            5 -> (r * c) % 2 + (r * c) % 3 == 0
                            6 -> ((r * c) % 2 + (r * c) % 3) % 2 == 0
                            else -> ((r + c) % 2 + (r * c) % 3) % 2 == 0
                        }
                        baseModules[r][c] xor invert
                    }
                }
            }
            applyFormatBits(candidate, size, mask)
            val score = penaltyScore(candidate, size)
            if (score < bestScore) {
                bestScore = score
                bestMask = mask
                bestGrid = candidate
            }
        }

        val finalGrid = bestGrid ?: baseModules
        return QrCodeMatrix(
            size = size,
            modules = finalGrid.toList()
        )
    }

    private fun applyFormatBits(grid: Array<BooleanArray>, size: Int, mask: Int) {
        // ECC Level L = 0b01; bits = b14..b0 (b14 is MSB)
        val data = (0b01 shl 3) or mask
        var rem = data
        repeat(10) {
            rem = (rem shl 1) xor ((rem ushr 9) * 0x537)
        }
        val bits = ((data shl 10) or rem) xor 0x5412

        // Copy 1 (top-left around finder): b14 at (8,0) .. b0 at (0,8)
        fun bit(pos: Int): Boolean = ((bits ushr pos) and 1) != 0
        for (i in 0..5) {
            grid[8][i] = bit(14 - i)
        }
        grid[8][7] = bit(8)
        grid[8][8] = bit(7)
        grid[7][8] = bit(6)
        for (i in 0..5) {
            grid[5 - i][8] = bit(5 - i)
        }

        // Copy 2 (bottom-left + top-right): b14 at (size-1,8) .. b0 at (8,size-1)
        for (i in 0..6) {
            grid[size - 1 - i][8] = bit(14 - i)
        }
        for (i in 0..7) {
            grid[8][size - 8 + i] = bit(7 - i)
        }
        grid[size - 8][8] = true
    }

    private fun penaltyScore(grid: Array<BooleanArray>, size: Int): Int {
        var score = 0
        // N1: 5+ consecutive modules in row or column
        for (r in 0 until size) {
            var runColor = grid[r][0]
            var runLen = 1
            for (c in 1 until size) {
                if (grid[r][c] == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) score += 3 + (runLen - 5)
                    runColor = grid[r][c]
                    runLen = 1
                }
            }
            if (runLen >= 5) score += 3 + (runLen - 5)
        }
        for (c in 0 until size) {
            var runColor = grid[0][c]
            var runLen = 1
            for (r in 1 until size) {
                if (grid[r][c] == runColor) {
                    runLen++
                } else {
                    if (runLen >= 5) score += 3 + (runLen - 5)
                    runColor = grid[r][c]
                    runLen = 1
                }
            }
            if (runLen >= 5) score += 3 + (runLen - 5)
        }

        // N2: 2x2 blocks of same color
        for (r in 0 until size - 1) {
            for (c in 0 until size - 1) {
                val color = grid[r][c]
                if (grid[r][c + 1] == color && grid[r + 1][c] == color && grid[r + 1][c + 1] == color) {
                    score += 3
                }
            }
        }

        // N3: finder-like 1:1:3:1:1 patterns
        for (r in 0 until size) {
            for (c in 0..size - 11) {
                if (matchesFinderLikeRow(grid, r, c)) score += 40
            }
        }
        for (c in 0 until size) {
            for (r in 0..size - 11) {
                if (matchesFinderLikeCol(grid, r, c)) score += 40
            }
        }

        // N4: dark ratio deviation from 50%
        var darkCount = 0
        for (r in 0 until size) {
            for (c in 0 until size) {
                if (grid[r][c]) darkCount++
            }
        }
        val total = size * size
        val k = kotlin.math.abs(darkCount * 20 - total * 10) / total
        score += k * 10
        return score
    }

    private fun matchesFinderLikeRow(grid: Array<BooleanArray>, r: Int, c: Int): Boolean {
        val pat1 = grid[r][c] && !grid[r][c + 1] && grid[r][c + 2] && grid[r][c + 3] &&
            grid[r][c + 4] && !grid[r][c + 5] && grid[r][c + 6] &&
            !grid[r][c + 7] && !grid[r][c + 8] && !grid[r][c + 9] && !grid[r][c + 10]
        val pat2 = !grid[r][c] && !grid[r][c + 1] && !grid[r][c + 2] && !grid[r][c + 3] &&
            grid[r][c + 4] && !grid[r][c + 5] && grid[r][c + 6] &&
            grid[r][c + 7] && grid[r][c + 8] && !grid[r][c + 9] && grid[r][c + 10]
        return pat1 || pat2
    }

    private fun matchesFinderLikeCol(grid: Array<BooleanArray>, r: Int, c: Int): Boolean {
        val pat1 = grid[r][c] && !grid[r + 1][c] && grid[r + 2][c] && grid[r + 3][c] &&
            grid[r + 4][c] && !grid[r + 5][c] && grid[r + 6][c] &&
            !grid[r + 7][c] && !grid[r + 8][c] && !grid[r + 9][c] && !grid[r + 10][c]
        val pat2 = !grid[r][c] && !grid[r + 1][c] && !grid[r + 2][c] && !grid[r + 3][c] &&
            grid[r + 4][c] && !grid[r + 5][c] && grid[r + 6][c] &&
            grid[r + 7][c] && grid[r + 8][c] && !grid[r + 9][c] && grid[r + 10][c]
        return pat1 || pat2
    }
}
