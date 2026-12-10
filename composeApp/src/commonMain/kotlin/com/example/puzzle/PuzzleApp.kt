package com.example.puzzle

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.puzzle.data.OnlineRoomState
import com.example.puzzle.model.BoardTheme
import com.example.puzzle.model.DefaultBoardThemes
import com.example.puzzle.model.DifficultyLevel
import com.example.puzzle.model.Painting
import com.example.puzzle.model.PuzzlePiece
import com.example.puzzle.storage.GameSaveRepository
import com.example.puzzle.storage.PlayerProgress
import com.example.puzzle.storage.SavedPuzzleGame
import com.example.puzzle.ui.GalleryScreen
import com.example.puzzle.ui.PuzzleGameScreen

private data class ActiveGameSession(
    val painting: Painting,
    val difficulty: DifficultyLevel,
    val theme: BoardTheme,
    val showGhost: Boolean,
    val enableRotation: Boolean = true,
    val initialPieces: List<PuzzlePiece>? = null,
    val initialElapsedSeconds: Int = 0,
    val onlineRoom: OnlineRoomState? = null
)

private val PanoraMixColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFF0D9488),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = Color(0xFFD97706),
    background = Color(0xFFF3F6FB),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE6EDF6),
    onSurfaceVariant = Color(0xFF475569)
)

data class FullscreenController(
    val isFullscreen: Boolean,
    val onToggle: () -> Unit
)

val LocalFullscreenController = compositionLocalOf<FullscreenController?> { null }
val LocalShowInterstitialAd = compositionLocalOf<(() -> Unit)?> { null }

@Composable
fun PuzzleApp(externalProSignal: Int = 0) {
    MaterialTheme(colorScheme = PanoraMixColorScheme) {
        val initialProgress = remember { GameSaveRepository.loadPlayerProgress() }
        var unlockedIds by remember { mutableStateOf(initialProgress.unlockedIds) }
        var hintsRemaining by remember { mutableIntStateOf(initialProgress.hintsRemaining) }
        var isPro by remember { mutableStateOf(initialProgress.isPro) }
        var savedGame by remember { mutableStateOf(GameSaveRepository.loadActiveGame()) }
        var activeGame by remember { mutableStateOf<ActiveGameSession?>(null) }

        LaunchedEffect(externalProSignal) {
            if (externalProSignal > 0) {
                isPro = true
            }
        }

        fun persistProgress(
            newHints: Int = hintsRemaining,
            newUnlocked: Set<String> = unlockedIds,
            newIsPro: Boolean = isPro
        ) {
            GameSaveRepository.savePlayerProgress(
                PlayerProgress(
                    hintsRemaining = newHints,
                    unlockedIds = newUnlocked,
                    isPro = newIsPro
                )
            )
        }

        val currentSession = activeGame
        if (currentSession == null) {
            GalleryScreen(
                isPro = isPro,
                unlockedIds = unlockedIds,
                hintsRemaining = hintsRemaining,
                savedGame = savedGame,
                onActivatePro = {
                    isPro = true
                    persistProgress(newIsPro = true)
                },
                onResumeSavedGame = { saved ->
                    activeGame = ActiveGameSession(
                        painting = saved.painting,
                        difficulty = saved.difficulty,
                        theme = saved.theme,
                        showGhost = saved.showGhost,
                        initialPieces = saved.pieces,
                        initialElapsedSeconds = saved.elapsedSeconds
                    )
                },
                onDiscardSavedGame = {
                    GameSaveRepository.clearActiveGame()
                    savedGame = null
                },
                onStartPuzzle = { painting, difficulty, theme, showGhost, enableRotation ->
                    activeGame = ActiveGameSession(painting, difficulty, theme, showGhost, enableRotation)
                },
                onStartOnlineMatch = { room, painting, difficulty ->
                    activeGame = ActiveGameSession(
                        painting = painting,
                        difficulty = difficulty,
                        theme = DefaultBoardThemes.first(),
                        showGhost = true,
                        enableRotation = false,
                        onlineRoom = room
                    )
                }
            )
        } else {
            PuzzleGameScreen(
                painting = currentSession.painting,
                difficulty = currentSession.difficulty,
                initialTheme = currentSession.theme,
                initialShowGhost = currentSession.showGhost,
                enableRotation = currentSession.enableRotation,
                initialPieces = currentSession.initialPieces,
                initialElapsedSeconds = currentSession.initialElapsedSeconds,
                onlineRoom = currentSession.onlineRoom,
                isPro = isPro,
                hintsRemaining = hintsRemaining,
                onConsumeHint = {
                    if (isPro) {
                        true
                    } else if (hintsRemaining > 0) {
                        hintsRemaining--
                        persistProgress(newHints = hintsRemaining)
                        true
                    } else {
                        false
                    }
                },
                onSaveGame = { saved ->
                    GameSaveRepository.saveActiveGame(saved)
                    savedGame = saved
                },
                onClearSavedGame = {
                    GameSaveRepository.clearActiveGame()
                    savedGame = null
                },
                onBack = { activeGame = null }
            )
        }
    }
}
