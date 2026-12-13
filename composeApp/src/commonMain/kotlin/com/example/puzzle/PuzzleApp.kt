package com.example.puzzle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import puzzle.composeapp.generated.resources.Res
import puzzle.composeapp.generated.resources.app_logo_icon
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

data class ProStoreController(
    val priceLabel: String? = null,
    val isBillingReady: Boolean = false,
    val statusMessage: String? = null,
    val onBuyPro: () -> Unit,
    val onRestorePro: () -> Unit
)

val LocalFullscreenController = compositionLocalOf<FullscreenController?> { null }
val LocalProStoreController = compositionLocalOf<ProStoreController?> { null }
val LocalIsTvMode = compositionLocalOf { false }
val LocalShowInterstitialAd = compositionLocalOf<(() -> Unit)?> { null }
val LocalShowQrInterstitialAd = compositionLocalOf<(() -> Unit)?> { null }
val LocalDesktopGalleryBanner = compositionLocalOf<(@Composable (isPro: Boolean, onOpenQr: () -> Unit, onOpenPro: () -> Unit, onGrantHints: (Int) -> Unit) -> Unit)?> { null }

@Composable
fun PuzzleApp(
    externalProSignal: Int = 0,
    externalPairSignal: Int = 0,
    externalOpenQrSignal: Int = 0,
    externalOpenProSignal: Int = 0,
    showSplash: Boolean = false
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

        var splashVisible by remember { mutableStateOf(showSplash && externalPairSignal == 0) }
        LaunchedEffect(splashVisible) {
            if (splashVisible) {
                delay(1150L)
                splashVisible = false
            }
        }

        val currentSession = activeGame
        Box(modifier = Modifier.fillMaxSize()) {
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
        AnimatedVisibility(
            visible = splashVisible,
            exit = fadeOut(animationSpec = tween(durationMillis = 360))
        ) {
            EdgeFirstSplashOverlay(
                appTitle = strings.appTitle,
                onDismiss = { splashVisible = false }
            )
        }
        }
        }
    }
}

@Composable
private fun EdgeFirstSplashOverlay(
    appTitle: String,
    onDismiss: () -> Unit
) {
    val logoScale = remember { Animatable(0.76f) }
    val textAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
        )
        textAlpha.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 420)
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1E3A8A),
                        Color(0xFF0E1E46),
                        Color(0xFF070D1F)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(34.dp),
                shadowElevation = 20.dp,
                border = BorderStroke(2.dp, Color(0xFFFDE68A).copy(alpha = 0.55f)),
                modifier = Modifier
                    .size(152.dp)
                    .scale(logoScale.value)
            ) {
                Image(
                    painter = painterResource(Res.drawable.app_logo_icon),
                    contentDescription = appTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(26.dp))
            Text(
                text = appTitle,
                fontSize = 31.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                color = Color(0xFFFFF3C4),
                modifier = Modifier.alpha(textAlpha.value)
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(3.dp)
                    .alpha(textAlpha.value)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFBBF24), Color(0xFF38BDF8))
                        ),
                        shape = RoundedCornerShape(2.dp)
                    )
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "ART & KIDS JIGSAW STUDIO",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.2.sp,
                color = Color(0xFF93C5FD),
                modifier = Modifier.alpha(textAlpha.value)
            )
        }
    }
}
