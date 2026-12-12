package com.example.puzzle

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.puzzle.data.DailyChallengeInfo
import com.example.puzzle.data.DeviceSyncRepository
import com.example.puzzle.data.OnlineRoomState
import com.example.puzzle.data.QrPairSession
import com.example.puzzle.data.SharedPuzzleData
import com.example.puzzle.network.PlatformQrBridge
import com.example.puzzle.i18n.AppLanguage
import com.example.puzzle.i18n.LocalAppLanguage
import com.example.puzzle.i18n.LocalAppStrings
import com.example.puzzle.i18n.stringsFor
import com.example.puzzle.model.BoardTheme
import com.example.puzzle.model.CutStyle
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
    val cutStyle: CutStyle = CutStyle.CLASSIC,
    val puzzleSeed: Int? = null,
    val dailyDateKey: String? = null,
    val playerDisplayName: String = "Jugador",
    val initialPieces: List<PuzzlePiece>? = null,
    val initialElapsedSeconds: Int = 0,
    val onlineRoom: OnlineRoomState? = null
)

private val EdgeFirstColorScheme = darkColorScheme(
    primary = Color(0xFFE8C078),
    onPrimary = Color(0xFF1F1404),
    primaryContainer = Color(0xFF1D2E4E),
    onPrimaryContainer = Color(0xFFF7D996),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF062033),
    secondaryContainer = Color(0xFF13334C),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF052E1E),
    background = Color(0xFF0B1120),
    onBackground = Color(0xFFF5F2EB),
    surface = Color(0xFF111A2E),
    onSurface = Color(0xFFF5F2EB),
    surfaceVariant = Color(0xFF1A2742),
    onSurfaceVariant = Color(0xFFA8B5CC),
    outline = Color(0xFF2D3E5E),
    outlineVariant = Color(0xFF23324D)
)

data class FullscreenController(
    val isFullscreen: Boolean,
    val onToggle: () -> Unit
)

val LocalFullscreenController = compositionLocalOf<FullscreenController?> { null }
val LocalShowInterstitialAd = compositionLocalOf<(() -> Unit)?> { null }
val LocalShowQrInterstitialAd = compositionLocalOf<(() -> Unit)?> { null }
val LocalDesktopGalleryBanner = compositionLocalOf<(@Composable (isPro: Boolean, onOpenQr: () -> Unit, onOpenPro: () -> Unit, onGrantHints: (Int) -> Unit) -> Unit)?> { null }

@Composable
fun PuzzleApp(
    externalProSignal: Int = 0,
    externalPairSignal: Int = 0,
    externalOpenQrSignal: Int = 0,
    externalOpenProSignal: Int = 0
) {
    var appLanguage by remember { mutableStateOf(AppLanguage.fromCode(GameSaveRepository.loadLanguageCode())) }
    var soundEnabled by remember { mutableStateOf(GameSaveRepository.loadSoundEnabled()) }
    var savedPlayerName by remember { mutableStateOf(GameSaveRepository.loadPlayerName()) }
    val strings = remember(appLanguage) { stringsFor(appLanguage) }

    CompositionLocalProvider(
        LocalAppLanguage provides appLanguage,
        LocalAppStrings provides strings
    ) {
        MaterialTheme(colorScheme = EdgeFirstColorScheme) {
            val initialProgress = remember { GameSaveRepository.loadPlayerProgress() }
            var unlockedIds by remember { mutableStateOf(initialProgress.unlockedIds) }
            var hintsRemaining by remember { mutableIntStateOf(initialProgress.hintsRemaining) }
            var isPro by remember { mutableStateOf(initialProgress.isPro) }
            var savedGame by remember { mutableStateOf(GameSaveRepository.loadActiveGame()) }
            var activeGame by remember { mutableStateOf<ActiveGameSession?>(null) }
            var completedIds by remember { mutableStateOf(GameSaveRepository.loadCompletedIds()) }
            var activePairSession by remember { mutableStateOf<QrPairSession?>(null) }
            var lastPushedPairState by remember { mutableStateOf<String?>(null) }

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

        fun applyPairSessionState(session: QrPairSession) {
            activePairSession = session
            var progressChanged = false
            if (session.isPro && !isPro) {
                isPro = true
                progressChanged = true
            }
            if (session.hintsRemaining > hintsRemaining) {
                hintsRemaining = session.hintsRemaining
                progressChanged = true
            }
            if (progressChanged) {
                persistProgress()
            }
            val newCompleted = session.completedIds - completedIds
            if (newCompleted.isNotEmpty()) {
                var latest = completedIds
                for (id in newCompleted) {
                    latest = GameSaveRepository.markPuzzleCompleted(id)
                }
                completedIds = latest
            }
            lastPushedPairState = "${session.pairCode}|$isPro|$hintsRemaining|${completedIds.size}|$savedPlayerName"
        }

        val showQrInterstitialAd = LocalShowQrInterstitialAd.current ?: LocalShowInterstitialAd.current

        LaunchedEffect(externalProSignal) {
            if (externalProSignal > 0) {
                isPro = true
                persistProgress(newIsPro = true)
            }
        }

        LaunchedEffect(externalPairSignal) {
            val incoming = PlatformQrBridge.consumePendingIncomingPairCode()
            if (!incoming.isNullOrBlank()) {
                val (synced, _) = DeviceSyncRepository.syncPairSession(
                    pairCode = incoming,
                    deviceRole = PlatformQrBridge.deviceRole,
                    playerName = savedPlayerName,
                    isPro = isPro,
                    hintsRemaining = hintsRemaining,
                    completedIds = completedIds
                )
                if (synced != null) {
                    applyPairSessionState(synced)
                    if (PlatformQrBridge.deviceRole == "mobile" && !isPro) {
                        showQrInterstitialAd?.invoke()
                    }
                }
            }
        }

        LaunchedEffect(activePairSession?.pairCode, isPro, hintsRemaining, completedIds.size, savedPlayerName) {
            val code = activePairSession?.pairCode ?: return@LaunchedEffect
            val sig = "$code|$isPro|$hintsRemaining|${completedIds.size}|$savedPlayerName"
            if (sig == lastPushedPairState) return@LaunchedEffect
            lastPushedPairState = sig
            val (synced, _) = DeviceSyncRepository.syncPairSession(
                pairCode = code,
                deviceRole = PlatformQrBridge.deviceRole,
                playerName = savedPlayerName,
                isPro = isPro,
                hintsRemaining = hintsRemaining,
                completedIds = completedIds
            )
            if (synced != null) {
                applyPairSessionState(synced)
            }
        }

        val currentSession = activeGame
        if (currentSession == null) {
            GalleryScreen(
                isPro = isPro,
                unlockedIds = unlockedIds,
                hintsRemaining = hintsRemaining,
                savedGame = savedGame,
                soundEnabled = soundEnabled,
                playerDisplayName = savedPlayerName,
                completedIds = completedIds,
                activePairSession = activePairSession,
                externalOpenQrSignal = externalOpenQrSignal,
                externalOpenProSignal = externalOpenProSignal,
                onPairSessionUpdated = { session -> applyPairSessionState(session) },
                onGrantHints = { amount ->
                    if (amount > 0) {
                        hintsRemaining += amount
                        persistProgress(newHints = hintsRemaining)
                    }
                },
                onChangeLanguage = { lang ->
                    appLanguage = lang
                    GameSaveRepository.saveLanguageCode(lang.code)
                },
                onToggleSound = { enabled ->
                    soundEnabled = enabled
                    GameSaveRepository.saveSoundEnabled(enabled)
                },
                onChangePlayerName = { newName ->
                    savedPlayerName = newName.ifBlank { "Jugador" }
                    GameSaveRepository.savePlayerName(savedPlayerName)
                },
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
                onStartPuzzle = { painting, difficulty, theme, showGhost, enableRotation, cutStyle ->
                    activeGame = ActiveGameSession(
                        painting = painting,
                        difficulty = difficulty,
                        theme = theme,
                        showGhost = showGhost,
                        enableRotation = enableRotation,
                        cutStyle = cutStyle
                    )
                },
                onStartDailyChallenge = { dailyInfo, painting, difficulty, playerName ->
                    activeGame = ActiveGameSession(
                        painting = painting,
                        difficulty = difficulty,
                        theme = DefaultBoardThemes.first(),
                        showGhost = true,
                        enableRotation = true,
                        cutStyle = CutStyle.CLASSIC,
                        puzzleSeed = dailyInfo.seed,
                        dailyDateKey = dailyInfo.dateKey,
                        playerDisplayName = playerName
                    )
                },
                onStartSharedPuzzle = { shared, painting, difficulty ->
                    activeGame = ActiveGameSession(
                        painting = painting,
                        difficulty = difficulty,
                        theme = DefaultBoardThemes.first(),
                        showGhost = true,
                        enableRotation = true,
                        cutStyle = CutStyle.fromId(shared.cutStyleId),
                        puzzleSeed = shared.seed
                    )
                },
                onStartOnlineMatch = { room, painting, difficulty, playerName ->
                    activeGame = ActiveGameSession(
                        painting = painting,
                        difficulty = difficulty,
                        theme = DefaultBoardThemes.first(),
                        showGhost = true,
                        enableRotation = false,
                        cutStyle = CutStyle.fromId(room.cutStyleId),
                        puzzleSeed = room.seed,
                        playerDisplayName = playerName,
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
                cutStyle = currentSession.cutStyle,
                puzzleSeed = currentSession.puzzleSeed,
                dailyDateKey = currentSession.dailyDateKey,
                playerDisplayName = currentSession.playerDisplayName,
                soundEnabled = soundEnabled,
                initialPieces = currentSession.initialPieces,
                initialElapsedSeconds = currentSession.initialElapsedSeconds,
                onlineRoom = currentSession.onlineRoom,
                isPro = isPro,
                hintsRemaining = hintsRemaining,
                onGrantHints = { amount ->
                    if (amount > 0) {
                        hintsRemaining += amount
                        persistProgress(newHints = hintsRemaining)
                    }
                },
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
                onBack = { activeGame = null },
                onPuzzleCompleted = { paintingId ->
                    completedIds = GameSaveRepository.markPuzzleCompleted(paintingId)
                }
            )
        }
        }
    }
}
