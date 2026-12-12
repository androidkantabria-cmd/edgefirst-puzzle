package com.example.puzzle.storage

import com.example.puzzle.data.GumroadConfig
import com.example.puzzle.data.PaintingCatalog
import com.example.puzzle.data.SimpleJson
import com.example.puzzle.model.BoardTheme
import com.example.puzzle.model.DefaultBoardThemes
import com.example.puzzle.model.DefaultDifficulties
import com.example.puzzle.model.DifficultyLevel
import com.example.puzzle.model.Painting
import com.example.puzzle.model.PuzzlePiece
import com.example.puzzle.network.httpPostForm

data class PlayerProgress(
    val hintsRemaining: Int = 3,
    val unlockedIds: Set<String> = emptySet(),
    val isPro: Boolean = false
)

data class SavedPuzzleGame(
    val painting: Painting,
    val difficulty: DifficultyLevel,
    val theme: BoardTheme,
    val showGhost: Boolean,
    val elapsedSeconds: Int,
    val pieces: List<PuzzlePiece>
) {
    val placedCount: Int get() = pieces.count { it.isPlaced }
    val totalPieces: Int get() = pieces.size
}

object GameSaveRepository {
    private const val PROGRESS_KEY = "player_progress"
    private const val ACTIVE_GAME_KEY = "active_puzzle_game"
    private const val DAILY_STREAK_KEY = "daily_challenge_streak"
    private const val LANGUAGE_KEY = "app_language_code"
    private const val SOUND_KEY = "app_sound_enabled"
    private const val PLAYER_NAME_KEY = "app_player_name"
    private const val COMPLETED_PUZZLES_KEY = "completed_puzzle_ids"

    fun loadLanguageCode(): String = PlatformStorage.loadText(LANGUAGE_KEY)?.trim().orEmpty().ifBlank { "en" }
    fun saveLanguageCode(code: String) { PlatformStorage.saveText(LANGUAGE_KEY, code.trim()) }

    fun loadSoundEnabled(): Boolean = PlatformStorage.loadText(SOUND_KEY)?.trim()?.toBooleanStrictOrNull() ?: true
    fun saveSoundEnabled(enabled: Boolean) { PlatformStorage.saveText(SOUND_KEY, enabled.toString()) }

    fun loadPlayerName(): String = PlatformStorage.loadText(PLAYER_NAME_KEY)?.trim().orEmpty().ifBlank { "Player" }
    fun savePlayerName(name: String) { PlatformStorage.saveText(PLAYER_NAME_KEY, name.trim().ifBlank { "Player" }) }

    fun loadDailyStreak(): Pair<Int, String?> {
        val raw = PlatformStorage.loadText(DAILY_STREAK_KEY) ?: return 0 to null
        val parts = raw.split("|")
        val streak = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val lastDate = parts.getOrNull(1)?.takeIf { it.isNotBlank() }
        return streak to lastDate
    }

    fun recordDailyCompletion(dateKey: String): Int {
        val (curStreak, lastDate) = loadDailyStreak()
        val updated = if (lastDate == dateKey) curStreak.coerceAtLeast(1) else (curStreak + 1)
        PlatformStorage.saveText(DAILY_STREAK_KEY, "$updated|$dateKey")
        return updated
    }

    fun savePlayerProgress(progress: PlayerProgress) {
        val unlockedStr = progress.unlockedIds.joinToString(",")
        PlatformStorage.saveText(PROGRESS_KEY, "${progress.hintsRemaining}\n$unlockedStr\n${progress.isPro}")
    }

    fun loadPlayerProgress(): PlayerProgress {
        val raw = PlatformStorage.loadText(PROGRESS_KEY) ?: return PlayerProgress()
        val lines = raw.lines()
        val hints = lines.getOrNull(0)?.toIntOrNull() ?: 3
        val unlocked = lines.getOrNull(1)
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
            ?: emptySet()
        val isPro = lines.getOrNull(2)?.trim()?.toBooleanStrictOrNull() ?: false
        return PlayerProgress(hintsRemaining = hints, unlockedIds = unlocked, isPro = isPro)
    }

    private val validProCodes = setOf(
        "MUSEO-PRO-2026",
        "PRO-PUZZLE",
        "MUSEO-VIP",
        "MUSEO-REGALO"
    )

    fun verifyProCode(code: String): Boolean {
        val normalized = code.trim()
            .uppercase()
            .replace('–', '-')
            .replace('—', '-')
            .replace('−', '-')
            .replace(' ', '-')
        return normalized in validProCodes
    }

    /**
     * Checks local/gift codes first, and if [GumroadConfig.PRODUCT_ID] is set,
     * verifies unique Gumroad license keys via https://api.gumroad.com/v2/licenses/verify.
     */
    suspend fun verifyProCodeOrGumroad(code: String): Boolean {
        if (verifyProCode(code)) return true
        val productId = GumroadConfig.PRODUCT_ID.trim()
        val licenseKey = code.trim()
        if (productId.isEmpty() || licenseKey.isEmpty()) return false

        val response = httpPostForm(
            url = "https://api.gumroad.com/v2/licenses/verify",
            formBody = "product_id=${encodeFormParam(productId)}&license_key=${encodeFormParam(licenseKey)}"
        ) ?: return false

        val parsed = SimpleJson.parseObject(response) ?: return false
        return parsed["success"] == true
    }

    private fun encodeFormParam(value: String): String {
        val sb = StringBuilder()
        for (byte in value.encodeToByteArray()) {
            val ch = byte.toInt() and 0xFF
            when {
                ch in 'a'.code..'z'.code ||
                    ch in 'A'.code..'Z'.code ||
                    ch in '0'.code..'9'.code ||
                    ch == '-'.code || ch == '_'.code || ch == '.'.code -> sb.append(ch.toChar())
                ch == ' '.code -> sb.append('+')
                else -> {
                    val hex = ch.toString(16).uppercase().padStart(2, '0')
                    sb.append('%').append(hex)
                }
            }
        }
        return sb.toString()
    }

    fun saveActiveGame(game: SavedPuzzleGame) {
        PlatformStorage.saveText(ACTIVE_GAME_KEY, encodeSavedGame(game))
    }

    fun loadActiveGame(): SavedPuzzleGame? {
        val raw = PlatformStorage.loadText(ACTIVE_GAME_KEY) ?: return null
        return decodeSavedGame(raw)
    }

    fun clearActiveGame() {
        PlatformStorage.remove(ACTIVE_GAME_KEY)
    }

    fun loadCompletedIds(): Set<String> {
        val raw = PlatformStorage.loadText(COMPLETED_PUZZLES_KEY) ?: return emptySet()
        return raw.lines().map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun markPuzzleCompleted(paintingId: String): Set<String> {
        val cleanId = paintingId.trim()
        if (cleanId.isEmpty()) return loadCompletedIds()
        val updated = loadCompletedIds() + cleanId
        PlatformStorage.saveText(COMPLETED_PUZZLES_KEY, updated.joinToString("\n"))
        return updated
    }

    fun isPuzzleCompleted(paintingId: String): Boolean =
        paintingId.trim() in loadCompletedIds()

    internal fun clearCompletedIds() {
        PlatformStorage.remove(COMPLETED_PUZZLES_KEY)
    }

    internal fun encodeSavedGame(game: SavedPuzzleGame): String {
        val sb = StringBuilder()
        fun esc(s: String): String = s.replace("\t", " ").replace("\n", " ").replace("\r", " ")
        sb.appendLine(
            listOf(
                esc(game.painting.id),
                esc(game.painting.title),
                esc(game.painting.artist),
                esc(game.painting.year),
                esc(game.painting.museum),
                esc(game.painting.style),
                esc(game.painting.imageUrl.orEmpty()),
                esc(game.painting.thumbnailUrl.orEmpty()),
                game.difficulty.id,
                game.theme.id,
                game.showGhost.toString(),
                game.elapsedSeconds.toString()
            ).joinToString("\t")
        )
        for (p in game.pieces) {
            sb.appendLine(
                "${p.id},${p.row},${p.col},${p.topEdge},${p.rightEdge},${p.bottomEdge},${p.leftEdge},${p.packIndex},${p.boardX},${p.boardY},${if (p.isPlaced) 1 else 0},${if (p.inTray) 1 else 0},${p.rotation},${p.boxIndex},${p.groupId}"
            )
        }
        return sb.toString()
    }

    internal fun decodeSavedGame(raw: String): SavedPuzzleGame? {
        val lines = raw.lines().filter { it.isNotBlank() }
        if (lines.size < 2) return null
        val header = lines[0].split("\t")
        if (header.size < 12) return null

        val paintingId = header[0]
        val difficulty = DefaultDifficulties.find { it.id == header[8] } ?: return null
        val theme = DefaultBoardThemes.find { it.id == header[9] } ?: DefaultBoardThemes.first()
        val showGhost = header[10].toBooleanStrictOrNull() ?: true
        val elapsedSeconds = header[11].toIntOrNull() ?: 0

        val localPainting = PaintingCatalog.paintings.find { it.id == paintingId }
        val painting = localPainting ?: Painting(
            id = paintingId,
            title = header[1],
            artist = header[2],
            year = header[3],
            museum = header[4],
            style = header[5],
            description = "Obra guardada de ${header[4]}.",
            drawableRes = null,
            imageUrl = header[6].ifEmpty { null },
            thumbnailUrl = header[7].ifEmpty { null },
            isUnlockedByDefault = true
        )

        val pieces = ArrayList<PuzzlePiece>(lines.size - 1)
        for (i in 1 until lines.size) {
            val cols = lines[i].split(",")
            if (cols.size < 12) continue
            val id = cols[0].toIntOrNull() ?: continue
            val row = cols[1].toIntOrNull() ?: continue
            val col = cols[2].toIntOrNull() ?: continue
            val top = cols[3].toIntOrNull() ?: 0
            val right = cols[4].toIntOrNull() ?: 0
            val bottom = cols[5].toIntOrNull() ?: 0
            val left = cols[6].toIntOrNull() ?: 0
            val pack = cols[7].toIntOrNull() ?: 0
            val bx = cols[8].toFloatOrNull() ?: 0f
            val by = cols[9].toFloatOrNull() ?: 0f
            val placed = cols[10] == "1"
            val inTray = cols[11] == "1"
            val rotation = cols.getOrNull(12)?.toIntOrNull() ?: 0
            val boxIndex = cols.getOrNull(13)?.toIntOrNull() ?: 0
            val groupId = cols.getOrNull(14)?.toIntOrNull() ?: id
            pieces.add(
                PuzzlePiece(
                    id = id,
                    row = row,
                    col = col,
                    topEdge = top,
                    rightEdge = right,
                    bottomEdge = bottom,
                    leftEdge = left,
                    packIndex = pack,
                    boardX = bx,
                    boardY = by,
                    rotation = rotation,
                    isPlaced = placed,
                    inTray = inTray,
                    boxIndex = boxIndex,
                    groupId = groupId
                )
            )
        }
        if (pieces.isEmpty()) return null
        return SavedPuzzleGame(
            painting = painting,
            difficulty = difficulty,
            theme = theme,
            showGhost = showGhost,
            elapsedSeconds = elapsedSeconds,
            pieces = pieces
        )
    }
}
