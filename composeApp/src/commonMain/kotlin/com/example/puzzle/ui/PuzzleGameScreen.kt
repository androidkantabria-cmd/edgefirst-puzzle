package com.example.puzzle.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzle.LocalFullscreenController
import com.example.puzzle.LocalIsMinorSafeMode
import com.example.puzzle.LocalIsTvMode
import com.example.puzzle.LocalMobileAdUnlockLauncher
import com.example.puzzle.LocalRewardedAdLauncher
import com.example.puzzle.LocalShowInterstitialAd
import com.example.puzzle.LocalShowQrInterstitialAd
import com.example.puzzle.audio.PlatformSound
import com.example.puzzle.data.CustomPhotoStore
import com.example.puzzle.data.DailyScoreResult
import com.example.puzzle.data.DeviceSyncRepository
import com.example.puzzle.data.MuseumRepository
import com.example.puzzle.data.QrPairSession
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import com.example.puzzle.data.OnlineChatMessage
import com.example.puzzle.data.OnlineMatchRepository
import com.example.puzzle.data.OnlineRoomState
import com.example.puzzle.engine.JigsawPathGenerator
import com.example.puzzle.engine.PuzzleEngine
import com.example.puzzle.i18n.AppLanguage
import com.example.puzzle.i18n.LocalAppLanguage
import com.example.puzzle.i18n.LocalAppStrings
import com.example.puzzle.model.BoardTheme
import com.example.puzzle.model.CutStyle
import com.example.puzzle.model.DefaultBoardThemes
import com.example.puzzle.model.DifficultyLevel
import com.example.puzzle.model.Painting
import com.example.puzzle.model.PuzzlePiece
import com.example.puzzle.model.TrayFilter
import com.example.puzzle.network.PlatformQrBridge
import com.example.puzzle.storage.GameSaveRepository
import com.example.puzzle.storage.SavedPuzzleGame
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.imageResource
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun PuzzleGameScreen(
    painting: Painting,
    difficulty: DifficultyLevel,
    initialTheme: BoardTheme,
    initialShowGhost: Boolean,
    enableRotation: Boolean = true,
    cutStyle: CutStyle = CutStyle.CLASSIC,
    puzzleSeed: Int? = null,
    dailyDateKey: String? = null,
    playerDisplayName: String = "Jugador",
    soundEnabled: Boolean = true,
    initialPieces: List<PuzzlePiece>? = null,
    initialElapsedSeconds: Int = 0,
    onlineRoom: OnlineRoomState? = null,
    isPro: Boolean = false,
    hintsRemaining: Int,
    completedIds: Set<String> = emptySet(),
    activePairSession: QrPairSession? = null,
    onPairSessionUpdated: (QrPairSession) -> Unit = {},
    onConsumeHint: () -> Boolean,
    onGrantHints: (Int) -> Unit = {},
    onSaveGame: (SavedPuzzleGame) -> Unit,
    onClearSavedGame: () -> Unit,
    onBack: () -> Unit,
    onPuzzleCompleted: (String) -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val localImage: ImageBitmap? = painting.drawableRes?.let { imageResource(it) }
    val customImage: ImageBitmap? = remember(painting.customImageId) {
        CustomPhotoStore.get(painting.customImageId)
    }
    var remoteImage by remember(painting.imageUrl) { mutableStateOf<ImageBitmap?>(null) }
    var remoteFailed by remember(painting.imageUrl) { mutableStateOf(false) }

    if (localImage == null && customImage == null && painting.imageUrl != null) {
        LaunchedEffect(painting.imageUrl) {
            remoteFailed = false
            val loaded = MuseumRepository.loadCachedImage(painting.imageUrl)
                ?: painting.thumbnailUrl?.let { MuseumRepository.loadCachedImage(it) }
            remoteImage = loaded
            if (loaded == null) remoteFailed = true
        }
    }

    val imageBitmap = localImage ?: customImage ?: remoteImage
    if (imageBitmap == null) {
        Scaffold(
            topBar = {
                Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                        Text(painting.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        ) { pad ->
            Box(
                modifier = Modifier.fillMaxSize().padding(pad),
                contentAlignment = Alignment.Center
            ) {
                if (remoteFailed) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("No se pudo descargar la obra del museo.")
                        Button(onClick = onBack) { Text("Volver") }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator()
                        Text("Cargando obra en alta calidad...")
                    }
                }
            }
        }
        return
    }
    var boardTheme by remember { mutableStateOf(initialTheme) }
    var showGhost by remember(cutStyle) { mutableStateOf(if (cutStyle == CutStyle.EXPERT) false else initialShowGhost) }
    var hidePiecesOnBoard by remember { mutableStateOf(false) }
    var showThemeMenu by remember { mutableStateOf(false) }
    var showGroupsMenu by remember { mutableStateOf(false) }
    var showReferenceLid by remember { mutableStateOf(false) }
    var lidSizeLevel by remember { mutableIntStateOf(1) }
    var lidOffset by remember { mutableStateOf(Offset(20f, 70f)) }
    var isMagnifierOn by remember { mutableStateOf(false) }
    var magnifierPointerInContainer by remember { mutableStateOf<Offset?>(null) }
    var statusToast by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(statusToast) {
        if (statusToast != null) {
            delay(2200)
            statusToast = null
        }
    }

    // Viewport pan & zoom:
    // - Android phone landscape: board aspect matches full screen edge-to-edge using centered crop
    //   (no stretching, fitStretch = 1f) + adaptive square grid so pieces are 1:1 classic squares.
    // - Portrait / Desktop / TV: natural artwork aspect ratio + adaptive square grid.
    val isTvMode = LocalIsTvMode.current
    val isAndroidPhone = PlatformQrBridge.deviceRole == "mobile" && !isTvMode
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val boardWidth = 1000f
    val naturalBoardHeight = remember(imageBitmap) {
        (1000f * imageBitmap.height.toFloat() / imageBitmap.width.toFloat()).coerceIn(500f, 1500f)
    }
    // Board geometry is computed ONCE per puzzle from the first measured viewport (and again only on
    // rotation while the puzzle is untouched), so toggling bars/tray/insets never deforms pieces mid-game.
    var lockedBoardHeight by remember(painting.id, difficulty.id, puzzleSeed, initialPieces) { mutableStateOf<Float?>(null) }
    var lockedLandscape by remember(painting.id, difficulty.id, puzzleSeed, initialPieces) { mutableStateOf<Boolean?>(null) }
    fun desiredBoardHeight(size: IntSize): Float {
        val naturalH = naturalBoardHeight
        val isPhoneLandscape = isAndroidPhone && size.width > size.height && size.height > 0
        return if (isPhoneLandscape && onlineRoom == null) {
            val fullScreenH = (1000f * size.height.toFloat() / size.width.toFloat()).coerceIn(380f, 1000f)
            if (initialPieces != null && initialPieces.isNotEmpty()) {
                val savedR = (initialPieces.maxOf { it.row } + 1).coerceAtLeast(1)
                val savedC = (initialPieces.maxOf { it.col } + 1).coerceAtLeast(1)
                val savedAspect = savedC.toFloat() / savedR.toFloat()
                val fullAspect = 1000f / fullScreenH
                val naturalAspect = 1000f / naturalH
                // Keep saved portrait puzzles faithful; expand landscape-adapted saves full-screen edge-to-edge
                if (kotlin.math.abs(kotlin.math.ln(savedAspect / fullAspect)) <=
                    kotlin.math.abs(kotlin.math.ln(savedAspect / naturalAspect))
                ) fullScreenH else naturalH
            } else {
                fullScreenH
            }
        } else {
            naturalH
        }
    }
    val boardHeight = lockedBoardHeight ?: naturalBoardHeight
    // Preserve exact saved/online grid; adapt new local puzzles to board aspect ratio so pieces stay square (cellW ≈ cellH)
    val effectiveDifficulty = remember(difficulty, boardWidth, boardHeight, initialPieces, onlineRoom?.roomCode) {
        when {
            initialPieces != null && initialPieces.isNotEmpty() -> {
                val r = (initialPieces.maxOf { it.row } + 1).coerceAtLeast(1)
                val c = (initialPieces.maxOf { it.col } + 1).coerceAtLeast(1)
                if (r == difficulty.rows && c == difficulty.cols) difficulty
                else difficulty.copy(label = "${r * c} piezas", rows = r, cols = c)
            }
            onlineRoom != null -> difficulty
            else -> PuzzleEngine.adaptDifficultyForAspect(difficulty, boardWidth, boardHeight)
        }
    }
    val (cropSrcOffset, cropSrcSize) = remember(imageBitmap, boardWidth, boardHeight) {
        val targetRatio = boardWidth / boardHeight
        val imgW = imageBitmap.width.toFloat()
        val imgH = imageBitmap.height.toFloat()
        val imgRatio = imgW / imgH
        if (imgRatio > targetRatio) {
            val sw = (imgH * targetRatio).roundToInt().coerceIn(1, imageBitmap.width)
            val sx = ((imageBitmap.width - sw) / 2).coerceAtLeast(0)
            IntOffset(sx, 0) to IntSize(sw, imageBitmap.height)
        } else {
            val sh = (imgW / targetRatio).roundToInt().coerceIn(1, imageBitmap.height)
            val sy = ((imageBitmap.height - sh) / 2).coerceAtLeast(0)
            IntOffset(0, sy) to IntSize(imageBitmap.width, sh)
        }
    }
    val cellW = boardWidth / effectiveDifficulty.cols
    val cellH = boardHeight / effectiveDifficulty.rows

    fun clampBoardX(x: Float, cW: Float = cellW): Float = x.coerceIn(0f, (boardWidth - cW).coerceAtLeast(0f))
    fun clampBoardY(y: Float, cH: Float = cellH): Float = y.coerceIn(0f, (boardHeight - cH).coerceAtLeast(0f))

    fun clampFloatingList(list: List<PuzzlePiece>): List<PuzzlePiece> {
        val maxXAllowed = (boardWidth - cellW).coerceAtLeast(0f)
        val maxYAllowed = (boardHeight - cellH).coerceAtLeast(0f)
        val groupShifts = mutableMapOf<Int, Pair<Float, Float>>()
        list.asSequence()
            .filter { !it.inTray && !it.isPlaced }
            .groupBy { it.groupId }
            .forEach { (gid, grp) ->
                val minX = grp.minOf { it.boardX }
                val maxX = grp.maxOf { it.boardX }
                val minY = grp.minOf { it.boardY }
                val maxY = grp.maxOf { it.boardY }
                val shiftX = when {
                    minX < 0f -> -minX
                    maxX > maxXAllowed -> maxXAllowed - maxX
                    else -> 0f
                }
                val shiftY = when {
                    minY < 0f -> -minY
                    maxY > maxYAllowed -> maxYAllowed - maxY
                    else -> 0f
                }
                if (shiftX != 0f || shiftY != 0f) {
                    groupShifts[gid] = shiftX to shiftY
                }
            }
        return list.map { p ->
            if (!p.inTray && !p.isPlaced) {
                val (sx, sy) = groupShifts[p.groupId] ?: (0f to 0f)
                p.copy(
                    boardX = clampBoardX(p.boardX + sx),
                    boardY = clampBoardY(p.boardY + sy)
                )
            } else p
        }
    }

    fun moveClusterClamped(
        list: List<PuzzlePiece>,
        clusterIds: Set<Int>,
        dx: Float,
        dy: Float,
        cW: Float = cellW,
        cH: Float = cellH
    ): List<PuzzlePiece> {
        val moving = list.filter { it.id in clusterIds && !it.inTray && !it.isPlaced }
        if (moving.isEmpty()) return list
        val minX = moving.minOf { it.boardX }
        val maxX = moving.maxOf { it.boardX }
        val minY = moving.minOf { it.boardY }
        val maxY = moving.maxOf { it.boardY }
        val maxAllowedX = (boardWidth - cW).coerceAtLeast(0f)
        val maxAllowedY = (boardHeight - cH).coerceAtLeast(0f)
        val loDx = -minX
        val hiDx = maxAllowedX - maxX
        val loDy = -minY
        val hiDy = maxAllowedY - maxY
        val safeDx = if (loDx <= hiDx) dx.coerceIn(loDx, hiDx) else dx.coerceIn(hiDx, loDx)
        val safeDy = if (loDy <= hiDy) dy.coerceIn(loDy, hiDy) else dy.coerceIn(hiDy, loDy)
        return list.map { p ->
            if (p.id in clusterIds && !p.inTray && !p.isPlaced) {
                p.copy(
                    boardX = clampBoardX(p.boardX + safeDx, cW),
                    boardY = clampBoardY(p.boardY + safeDy, cH)
                )
            } else p
        }
    }

    val isKidsEasyMode = remember(painting.id, painting.style, painting.museum) {
        painting.id.startsWith("kids_") || painting.style.contains("3+") || painting.museum.contains("3+")
    }
    val snapTolerance = if (isKidsEasyMode) 0.42f else 0.28f

    var pieces by remember(painting.id, difficulty.id, puzzleSeed, initialPieces) {
        mutableStateOf(
            if (initialPieces != null) {
                clampFloatingList(PuzzleEngine.normalizeBoxes(initialPieces))
            } else {
                val generated = PuzzleEngine.generatePieces(
                    effectiveDifficulty,
                    enableRotation = enableRotation,
                    seed = puzzleSeed ?: kotlin.random.Random.nextInt()
                )
                if (isKidsEasyMode && generated.size <= 16) {
                    val colsGrid = kotlin.math.ceil(kotlin.math.sqrt(generated.size.toDouble() * (boardWidth / boardHeight))).toInt().coerceAtLeast(2)
                    val rowsGrid = kotlin.math.ceil(generated.size.toDouble() / colsGrid).toInt().coerceAtLeast(1)
                    val usableW = (boardWidth - cellW * 1.3f).coerceAtLeast(cellW)
                    val usableH = (boardHeight - cellH * 1.5f).coerceAtLeast(cellH)
                    generated.mapIndexed { idx, p ->
                        val c = idx % colsGrid
                        val r = idx / colsGrid
                        val xFrac = if (colsGrid <= 1) 0.5f else c.toFloat() / (colsGrid - 1)
                        val yFrac = if (rowsGrid <= 1) 0.45f else r.toFloat() / (rowsGrid - 1)
                        val sx = clampBoardX(cellW * 0.25f + usableW * xFrac)
                        val sy = clampBoardY(cellH * 0.25f + usableH * yFrac)
                        p.copy(inTray = false, rotation = if (enableRotation) p.rotation else 0, boardX = sx, boardY = sy)
                    }
                } else {
                    generated
                }
            }
        )
    }

    // Pre-build jigsaw paths once per puzzle configuration for smooth 60fps even with 1000 pieces
    val piecePaths: Map<Int, Path> = remember(pieces.size, effectiveDifficulty.id, effectiveDifficulty.rows, effectiveDifficulty.cols, boardHeight, cutStyle) {
        pieces.associate { piece ->
            piece.id to JigsawPathGenerator.buildPiecePath(piece, cellW, cellH, cutStyle)
        }
    }

    val placementHistory = remember(painting.id, difficulty.id, puzzleSeed) { mutableStateListOf<Int>() }
    var edgeFrameCelebrated by remember(painting.id, difficulty.id, puzzleSeed) { mutableStateOf(false) }

    fun isPuzzleUntouched(): Boolean = if (isKidsEasyMode) {
        placementHistory.isEmpty() && pieces.none { it.isPlaced }
    } else {
        placementHistory.isEmpty() && pieces.none { it.isPlaced || !it.inTray }
    }

    // Lock board geometry on first measure; re-lock on rotation only while nothing has been played yet.
    LaunchedEffect(canvasSize) {
        if (canvasSize.width <= 0 || canvasSize.height <= 0) return@LaunchedEffect
        val land = canvasSize.width > canvasSize.height
        val current = lockedBoardHeight
        if (current == null) {
            lockedBoardHeight = desiredBoardHeight(canvasSize)
            lockedLandscape = land
        } else if (land != lockedLandscape && initialPieces == null && isPuzzleUntouched()) {
            lockedBoardHeight = desiredBoardHeight(canvasSize)
            lockedLandscape = land
        }
    }

    // If a new local puzzle composed on frame 1 before canvasSize was measured (IntSize.Zero),
    // re-adapt pieces once to the full-screen landscape square grid before the player starts placing.
    LaunchedEffect(effectiveDifficulty.rows, effectiveDifficulty.cols, boardHeight, isAndroidPhone) {
        if (initialPieces != null || onlineRoom != null || !isAndroidPhone) return@LaunchedEffect
        if (canvasSize.width <= 0 || canvasSize.height <= 0) return@LaunchedEffect
        val curRows = (pieces.maxOfOrNull { it.row } ?: -1) + 1
        val curCols = (pieces.maxOfOrNull { it.col } ?: -1) + 1
        if (isPuzzleUntouched() && (curRows != effectiveDifficulty.rows || curCols != effectiveDifficulty.cols)) {
            val generated = PuzzleEngine.generatePieces(
                effectiveDifficulty,
                enableRotation = enableRotation,
                seed = puzzleSeed ?: kotlin.random.Random.nextInt()
            )
            pieces = if (isKidsEasyMode && generated.size <= 16) {
                val colsGrid = kotlin.math.ceil(kotlin.math.sqrt(generated.size.toDouble() * (boardWidth / boardHeight))).toInt().coerceAtLeast(2)
                val rowsGrid = kotlin.math.ceil(generated.size.toDouble() / colsGrid).toInt().coerceAtLeast(1)
                val usableW = (boardWidth - cellW * 1.3f).coerceAtLeast(cellW)
                val usableH = (boardHeight - cellH * 1.5f).coerceAtLeast(cellH)
                generated.mapIndexed { idx, p ->
                    val c = idx % colsGrid
                    val r = idx / colsGrid
                    val xFrac = if (colsGrid <= 1) 0.5f else c.toFloat() / (colsGrid - 1)
                    val yFrac = if (rowsGrid <= 1) 0.45f else r.toFloat() / (rowsGrid - 1)
                    val sx = clampBoardX(cellW * 0.25f + usableW * xFrac)
                    val sy = clampBoardY(cellH * 0.25f + usableH * yFrac)
                    p.copy(inTray = false, rotation = if (enableRotation) p.rotation else 0, boardX = sx, boardY = sy)
                }
            } else {
                generated
            }
        }
    }

    fun recordPlacedHistory(updated: List<PuzzlePiece>) {
        val newly = updated.filter { it.isPlaced && it.id !in placementHistory }.map { it.id }
        if (newly.isNotEmpty()) {
            placementHistory.addAll(newly)
        }
        if (!edgeFrameCelebrated) {
            val edges = updated.filter { it.isEdgePiece }
            if (edges.isNotEmpty() && edges.all { it.isPlaced }) {
                edgeFrameCelebrated = true
                if (soundEnabled) PlatformSound.playEdgeFrameDone()
            }
        }
    }

    var trayFilter by remember { mutableStateOf(TrayFilter.ALL) }
    var selectedPack by remember { mutableIntStateOf(0) }
    var selectedBox by remember { mutableIntStateOf(1) }
    var isTrayVisible by remember { mutableStateOf(false) }
    var pendingBoxChoice by remember { mutableStateOf<Pair<TrayFilter, Int>?>(null) }
    var openTrayOffset by remember { mutableStateOf(Offset.Zero) }
    var dockOffset by remember { mutableStateOf(Offset.Zero) }
    var menuBarOffset by remember { mutableStateOf(Offset.Zero) }
    var zoomBarOffset by remember { mutableStateOf(Offset.Zero) }
    var onlineBarOffset by remember(onlineRoom?.roomCode) { mutableStateOf(Offset.Zero) }
    var dockBounds by remember { mutableStateOf<Rect?>(null) }
    var menuBarBounds by remember { mutableStateOf<Rect?>(null) }
    var zoomBarBounds by remember { mutableStateOf<Rect?>(null) }
    var lidBounds by remember { mutableStateOf<Rect?>(null) }
    val openTrayItemBounds = remember { mutableStateMapOf<Int, Rect>() }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var isTrayWindowSelectMode by remember { mutableStateOf(false) }
    var selectedTrayPieceIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var isGroupSelectMode by remember { mutableStateOf(false) }
    var selectedGroupIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var selectionRectStart by remember { mutableStateOf<Offset?>(null) }
    var selectionRectEnd by remember { mutableStateOf<Offset?>(null) }
    val totalPacks = remember(pieces) {
        (pieces.maxOfOrNull { it.packIndex } ?: 0) + 1
    }

    var showHintProPrompt by remember { mutableStateOf(false) }
    var hintAdBusy by remember { mutableStateOf(false) }
    var hintAdError by remember { mutableStateOf<String?>(null) }
    val rewardedHintLauncher = LocalRewardedAdLauncher.current ?: LocalMobileAdUnlockLauncher.current

    var elapsedSeconds by remember(painting.id, difficulty.id, initialPieces) {
        mutableIntStateOf(initialElapsedSeconds)
    }
    val placedCount = remember(pieces) { pieces.count { it.isPlaced } }
    val isCompleted = placedCount == pieces.size && pieces.isNotEmpty()

    LaunchedEffect(pieces, boardTheme, showGhost, isCompleted) {
        if (painting.customImageId != null) return@LaunchedEffect
        if (isCompleted) {
            onClearSavedGame()
        } else if (pieces.isNotEmpty()) {
            onSaveGame(
                SavedPuzzleGame(
                    painting = painting,
                    difficulty = effectiveDifficulty,
                    theme = boardTheme,
                    showGhost = showGhost,
                    elapsedSeconds = elapsedSeconds,
                    pieces = pieces
                )
            )
        }
    }

    LaunchedEffect(isCompleted, painting.id, difficulty.id) {
        while (!isCompleted) {
            delay(1000)
            elapsedSeconds++
        }
    }

    var zoom by remember { mutableFloatStateOf(1f) }
    var boardStretchX by remember { mutableFloatStateOf(1f) }
    val zoomX = zoom * boardStretchX
    val zoomY = zoom
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var activeDragPieceId by remember { mutableStateOf<Int?>(null) }
    var selectedPieceId by remember { mutableStateOf<Int?>(null) }
    var longPressPieceId by remember { mutableStateOf<Int?>(null) }
    var dropCounter by remember { mutableIntStateOf(0) }
    var snapFlashPieceId by remember { mutableStateOf<Int?>(null) }
    val snapFlashProgress = remember { Animatable(1f) }
    val effectScope = rememberCoroutineScope()
    var dailyScoreResult by remember(dailyDateKey) { mutableStateOf<DailyScoreResult?>(null) }
    var localDailyStreak by remember(dailyDateKey) { mutableIntStateOf(0) }

    fun triggerSnapFeedback(pieceId: Int) {
        if (soundEnabled) PlatformSound.playSnap()
        snapFlashPieceId = pieceId
        effectScope.launch {
            snapFlashProgress.snapTo(0f)
            snapFlashProgress.animateTo(1f, animationSpec = tween(durationMillis = 420))
            if (snapFlashPieceId == pieceId) {
                snapFlashPieceId = null
            }
        }
    }

    fun sortAllBoxesByColor() {
        val sorted = runCatching {
            PuzzleEngine.sortBoxesByColor(
                pieces = pieces,
                pixelMap = imageBitmap.toPixelMap(),
                cropOffsetX = cropSrcOffset.x,
                cropOffsetY = cropSrcOffset.y,
                cropW = cropSrcSize.width,
                cropH = cropSrcSize.height,
                cols = effectiveDifficulty.cols,
                rows = effectiveDifficulty.rows
            )
        }.getOrNull()
        if (sorted != null) {
            pieces = sorted
            if (soundEnabled) PlatformSound.playDropInBox()
            statusToast = strings.sortedByColorMsg
        }
    }

    var completionAdShown by remember(painting.id, difficulty.id, puzzleSeed) { mutableStateOf(false) }
    val showInterstitialAd = LocalShowInterstitialAd.current
    val showBlockingAd = LocalShowQrInterstitialAd.current ?: showInterstitialAd
    val requiresPhoneAdUnlock = PlatformQrBridge.deviceRole != "mobile" && !isPro
    var phoneUnlockPending by remember(painting.id, difficulty.id, puzzleSeed) { mutableStateOf(false) }
    var phoneUnlockSession by remember(painting.id, difficulty.id, puzzleSeed) { mutableStateOf<QrPairSession?>(activePairSession) }
    var phoneUnlockExpectedToken by remember(painting.id, difficulty.id, puzzleSeed) { mutableStateOf("") }
    var phoneUnlockInitialUpdatedAt by remember(painting.id, difficulty.id, puzzleSeed) { mutableStateOf(0L) }
    var phoneUnlockError by remember(painting.id, difficulty.id, puzzleSeed) { mutableStateOf<String?>(null) }
    var phoneUnlockRequestTrigger by remember(painting.id, difficulty.id, puzzleSeed) { mutableIntStateOf(0) }

    LaunchedEffect(isCompleted) {
        if (isCompleted) {
            if (!isPro && !completionAdShown) {
                completionAdShown = true
                if (requiresPhoneAdUnlock) {
                    phoneUnlockPending = true
                    phoneUnlockRequestTrigger += 1
                } else {
                    showBlockingAd?.invoke()
                }
            }
            onPuzzleCompleted(painting.id)
            if (soundEnabled) PlatformSound.playComplete()
            if (dailyDateKey != null) {
                localDailyStreak = GameSaveRepository.recordDailyCompletion(dailyDateKey)
                dailyScoreResult = OnlineMatchRepository.submitDailyScore(
                    dateKey = dailyDateKey,
                    playerName = playerDisplayName,
                    elapsedSeconds = elapsedSeconds,
                    pieces = pieces.size
                )
            }
        }
    }

    LaunchedEffect(isCompleted, phoneUnlockRequestTrigger) {
        if (!isCompleted || !requiresPhoneAdUnlock || phoneUnlockRequestTrigger == 0) return@LaunchedEffect
        phoneUnlockError = null
        val (gateSession, err) = DeviceSyncRepository.requestDesktopAdUnlock(
            existingPairCode = phoneUnlockSession?.pairCode ?: activePairSession?.pairCode,
            deviceRole = PlatformQrBridge.deviceRole,
            playerName = playerDisplayName,
            isPro = isPro,
            hintsRemaining = hintsRemaining,
            completedIds = completedIds + painting.id,
            puzzleTitle = painting.title
        )
        if (gateSession != null) {
            phoneUnlockSession = gateSession
            if (gateSession.isPro || gateSession.adGateToken.isBlank()) {
                phoneUnlockPending = false
                GameSaveRepository.clearPendingDesktopAdGate()
            } else {
                phoneUnlockExpectedToken = gateSession.adGateToken
                phoneUnlockInitialUpdatedAt = gateSession.adGateUpdatedAt
                GameSaveRepository.savePendingDesktopAdGate(gateSession.pairCode, painting.title)
            }
            onPairSessionUpdated(gateSession)
        } else {
            phoneUnlockError = err ?: "No se pudo conectar para desbloquear en tu teléfono."
        }
    }

    LaunchedEffect(isCompleted, phoneUnlockPending, phoneUnlockSession?.pairCode, isPro) {
        if (!isCompleted || !requiresPhoneAdUnlock || !phoneUnlockPending) return@LaunchedEffect
        if (isPro) {
            phoneUnlockPending = false
            GameSaveRepository.clearPendingDesktopAdGate()
            return@LaunchedEffect
        }
        val code = phoneUnlockSession?.pairCode ?: return@LaunchedEffect
        while (phoneUnlockPending && !isPro) {
            val (latest, err) = DeviceSyncRepository.fetchPairSession(code)
            if (latest != null) {
                phoneUnlockSession = latest
                phoneUnlockError = null
                onPairSessionUpdated(latest)
                val clearedByToken = phoneUnlockExpectedToken.isNotBlank() &&
                    latest.adGateToken.isBlank() &&
                    (latest.adGateClearedToken == phoneUnlockExpectedToken || latest.adGateUpdatedAt > phoneUnlockInitialUpdatedAt)
                if (latest.isPro || clearedByToken) {
                    phoneUnlockPending = false
                    GameSaveRepository.clearPendingDesktopAdGate()
                    break
                }
            } else if (err != null) {
                phoneUnlockError = err
            }
            delay(1200L)
        }
    }

    var liveOnlineRoom by remember(onlineRoom?.roomCode) { mutableStateOf(onlineRoom) }
    var showRoomChat by remember(onlineRoom?.roomCode) { mutableStateOf(false) }
    var chatDraft by remember(onlineRoom?.roomCode) { mutableStateOf("") }
    var chatBlockTick by remember(onlineRoom?.roomCode) { mutableIntStateOf(0) }
    var isSendingChat by remember(onlineRoom?.roomCode) { mutableStateOf(false) }
    var seenChatCount by remember(onlineRoom?.roomCode) {
        mutableIntStateOf(onlineRoom?.chatMessages?.size ?: 0)
    }
    var syncedCoopPlaced by remember(onlineRoom?.roomCode) {
        mutableStateOf(onlineRoom?.placedPieceIds ?: emptySet())
    }
    LaunchedEffect(showRoomChat, liveOnlineRoom?.chatMessages?.size) {
        if (showRoomChat) {
            seenChatCount = liveOnlineRoom?.chatMessages?.size ?: seenChatCount
        }
    }

    fun applyCoopRemoteState(updated: OnlineRoomState) {
        liveOnlineRoom = updated
        if (updated.placedPieceIds.isNotEmpty()) {
            val missingLocally = updated.placedPieceIds.filter { id ->
                pieces.any { it.id == id && !it.isPlaced }
            }.toSet()
            if (missingLocally.isNotEmpty()) {
                val snappedList = pieces.map { p ->
                    if (p.id in missingLocally) {
                        p.copy(
                            inTray = false,
                            isPlaced = true,
                            rotation = 0,
                            boardX = p.col * cellW,
                            boardY = p.row * cellH
                        )
                    } else p
                }
                pieces = snappedList
                recordPlacedHistory(snappedList)
                if (soundEnabled) PlatformSound.playSnap()
            }
            syncedCoopPlaced = updated.placedPieceIds
        }
    }

    if (onlineRoom != null) {
        if (onlineRoom.mode == "coop") {
            LaunchedEffect(onlineRoom.roomCode, placedCount) {
                val localPlacedIds = pieces.filter { it.isPlaced }.map { it.id }.toSet()
                val newlyPlaced = localPlacedIds - syncedCoopPlaced
                val dragPiece = pieces.firstOrNull { it.id == activeDragPieceId }
                val updated = OnlineMatchRepository.syncCoopRoom(
                    roomCode = onlineRoom.roomCode,
                    playerId = onlineRoom.myPlayerId,
                    playerName = playerDisplayName,
                    newlyPlacedIds = newlyPlaced,
                    activePieceId = dragPiece?.id,
                    activeX = dragPiece?.boardX ?: 0f,
                    activeY = dragPiece?.boardY ?: 0f
                )
                if (updated != null) {
                    applyCoopRemoteState(updated)
                }
            }

            LaunchedEffect(onlineRoom.roomCode, showRoomChat) {
                if (showRoomChat) {
                    val fresh = OnlineMatchRepository.fetchRoomState(onlineRoom.roomCode, onlineRoom.role)
                    if (fresh != null) {
                        applyCoopRemoteState(fresh)
                    }
                }
            }

            LaunchedEffect(onlineRoom.roomCode) {
                while (liveOnlineRoom?.status != "finished") {
                    delay(if (showRoomChat) 800 else 1500)
                    val dragPiece = pieces.firstOrNull { it.id == activeDragPieceId }
                    val localPlacedIds = pieces.filter { it.isPlaced }.map { it.id }.toSet()
                    val newlyPlaced = localPlacedIds - syncedCoopPlaced
                    val updated = OnlineMatchRepository.syncCoopRoom(
                        roomCode = onlineRoom.roomCode,
                        playerId = onlineRoom.myPlayerId,
                        playerName = playerDisplayName,
                        newlyPlacedIds = newlyPlaced,
                        activePieceId = dragPiece?.id,
                        activeX = dragPiece?.boardX ?: 0f,
                        activeY = dragPiece?.boardY ?: 0f
                    )
                    if (updated != null) {
                        applyCoopRemoteState(updated)
                    }
                }
            }
        } else {
            LaunchedEffect(onlineRoom.roomCode, placedCount, isCompleted) {
                val updated = OnlineMatchRepository.sendProgress(
                    roomCode = onlineRoom.roomCode,
                    role = onlineRoom.role,
                    placedCount = placedCount,
                    elapsedSeconds = elapsedSeconds,
                    completed = isCompleted
                )
                if (updated != null) {
                    liveOnlineRoom = updated
                }
            }

            LaunchedEffect(onlineRoom.roomCode, showRoomChat) {
                if (showRoomChat) {
                    val fresh = OnlineMatchRepository.fetchRoomState(onlineRoom.roomCode, onlineRoom.role)
                    if (fresh != null) {
                        liveOnlineRoom = fresh
                    }
                }
            }

            LaunchedEffect(onlineRoom.roomCode) {
                while (liveOnlineRoom?.status != "finished") {
                    delay(if (showRoomChat) 800 else 2500)
                    val updated = OnlineMatchRepository.fetchRoomState(onlineRoom.roomCode, onlineRoom.role)
                    if (updated != null) {
                        liveOnlineRoom = updated
                    }
                }
            }
        }
    }

    // Auto-rescale board edge-to-edge cleanly whenever canvasSize changes, window resizes, or orientation flips
    var userCustomizedView by remember(painting.id, difficulty.id) { mutableStateOf(false) }
    var lastOrientationLandscape by remember { mutableStateOf<Boolean?>(null) }
    var lastViewportSize by remember { mutableStateOf(IntSize.Zero) }
    var viewResetAnimJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    val density = LocalDensity.current

    fun computeFittedView(size: IntSize): Triple<Float, Float, Offset> {
        if (size.width <= 0 || size.height <= 0) return Triple(1f, 1f, Offset.Zero)
        val isLandscape = size.width > size.height
        val padX = if (isAndroidPhone) 0f else with(density) { (if (isLandscape) 24.dp else 16.dp).toPx() }
            .coerceIn(24f, size.width * 0.10f)
        val padTop = if (isAndroidPhone) 0f else with(density) { (if (isLandscape) 28.dp else 32.dp).toPx() }
            .coerceIn(36f, size.height * 0.14f)
        val padBottom = if (isAndroidPhone) 0f else with(density) { (if (isLandscape) 22.dp else 24.dp).toPx() }
            .coerceIn(24f, size.height * 0.12f)
        val usableW = (size.width.toFloat() - padX * 2f).coerceAtLeast(120f)
        val usableH = (size.height.toFloat() - padTop - padBottom).coerceAtLeast(120f)
        val fitZ: Float
        val fitStretch: Float
        if (isAndroidPhone) {
            // Keep zoomX == zoomY (no horizontal stretch) so square pieces stay 1:1 square in both portrait & landscape
            fitStretch = 1f
            fitZ = min(usableW / boardWidth, usableH / boardHeight).coerceIn(0.15f, 4.5f)
        } else if (isLandscape) {
            val scaleY = (usableH / boardHeight).coerceIn(0.20f, 4.5f)
            val naturalW = boardWidth * scaleY
            fitStretch = 1f
            fitZ = if (naturalW <= usableW) {
                scaleY
            } else {
                min(usableW / boardWidth, usableH / boardHeight).coerceIn(0.20f, 4.5f)
            }
        } else {
            fitStretch = 1f
            fitZ = min(usableW / boardWidth, usableH / boardHeight)
                .coerceIn(0.20f, 4.5f)
        }
        val activeZoomX = fitZ * fitStretch
        val activeZoomY = fitZ
        val fitPan = Offset(
            padX + (usableW - boardWidth * activeZoomX) / 2f,
            padTop + (usableH - boardHeight * activeZoomY) / 2f
        )
        return Triple(fitZ, fitStretch, fitPan)
    }

    fun clampPanToViewport(rawPan: Offset, activeZoomX: Float, activeZoomY: Float, size: IntSize): Offset {
        if (size.width <= 0 || size.height <= 0) return rawPan
        val (_, _, fitPan) = computeFittedView(size)
        val bw = boardWidth * activeZoomX
        val bh = boardHeight * activeZoomY
        val margin = if (isAndroidPhone) 0f else 48f
        val clampedX = if (bw + margin * 2f <= size.width) {
            fitPan.x
        } else {
            rawPan.x.coerceIn(size.width - bw - margin, margin)
        }
        val clampedY = if (bh + margin * 2f <= size.height) {
            fitPan.y
        } else {
            rawPan.y.coerceIn(size.height - bh - margin, margin)
        }
        return Offset(clampedX, clampedY)
    }

    fun fitBoardToViewport(size: IntSize) {
        if (size.width <= 0 || size.height <= 0) return
        viewResetAnimJob?.cancel()
        val (fitZ, fitStretch, fitPan) = computeFittedView(size)
        zoom = fitZ
        boardStretchX = fitStretch
        panOffset = fitPan
    }

    fun animateReturnToOriginalView() {
        val size = canvasSize
        if (size.width <= 0 || size.height <= 0) return
        val (targetZ, targetStretch, targetPan) = computeFittedView(size)
        val startZ = zoom
        val startStretch = boardStretchX
        val startPan = panOffset
        userCustomizedView = false
        viewResetAnimJob?.cancel()
        viewResetAnimJob = effectScope.launch {
            val steps = 12
            for (i in 1..steps) {
                val t = i.toFloat() / steps.toFloat()
                val ease = 1f - (1f - t) * (1f - t)
                zoom = startZ + (targetZ - startZ) * ease
                boardStretchX = startStretch + (targetStretch - startStretch) * ease
                panOffset = Offset(
                    startPan.x + (targetPan.x - startPan.x) * ease,
                    startPan.y + (targetPan.y - startPan.y) * ease
                )
                delay(14L)
            }
            zoom = targetZ
            boardStretchX = targetStretch
            panOffset = targetPan
        }
    }

    fun handleViewportResize(newSize: IntSize) {
        if (newSize.width <= 0 || newSize.height <= 0) return
        val prev = lastViewportSize
        if (prev == newSize) return
        val isLandscapeNow = newSize.width > newSize.height
        val orientationChanged = lastOrientationLandscape != null && lastOrientationLandscape != isLandscapeNow
        lastOrientationLandscape = isLandscapeNow
        lastViewportSize = newSize
        if (orientationChanged || !userCustomizedView || prev.width <= 0 || prev.height <= 0) {
            if (orientationChanged) {
                userCustomizedView = false
                zoomBarOffset = Offset.Zero
                menuBarOffset = Offset.Zero
                dockOffset = Offset.Zero
                openTrayOffset = Offset.Zero
                lidOffset = Offset(20f, 70f)
            }
            fitBoardToViewport(newSize)
        } else {
            val scaleFactor = min(
                newSize.width.toFloat() / prev.width.toFloat(),
                newSize.height.toFloat() / prev.height.toFloat()
            )
            val oldZoomY = zoom.coerceAtLeast(0.05f)
            val oldZoomX = (oldZoomY * boardStretchX).coerceAtLeast(0.05f)
            val newZoom = (oldZoomY * scaleFactor).coerceIn(0.20f, 4.5f)
            val newZoomX = newZoom * boardStretchX
            val oldCenter = Offset(prev.width / 2f, prev.height / 2f)
            val worldCenterX = (oldCenter.x - panOffset.x) / oldZoomX
            val worldCenterY = (oldCenter.y - panOffset.y) / oldZoomY
            zoom = newZoom
            panOffset = Offset(
                newSize.width / 2f - worldCenterX * newZoomX,
                newSize.height / 2f - worldCenterY * newZoom
            )
        }
    }

    LaunchedEffect(canvasSize, boardHeight) {
        if (canvasSize.width > 0 && canvasSize.height > 0 && !userCustomizedView) {
            fitBoardToViewport(canvasSize)
        }
    }

    fun resetView() {
        userCustomizedView = false
        fitBoardToViewport(canvasSize)
    }

    fun bringPiecesToBoard(pieceIds: Set<Int>) {
        if (pieceIds.isEmpty()) return
        val idsList = pieceIds.toList()
        val colsCount = kotlin.math.ceil(kotlin.math.sqrt(idsList.size.toDouble())).toInt().coerceAtLeast(1)
        val centerX = (canvasSize.width / 2f - panOffset.x) / zoomX - cellW / 2f
        val centerY = (canvasSize.height / 2f - panOffset.y) / zoomY - cellH / 2f
        val idToIdx = idsList.withIndex().associate { (idx, id) -> id to idx }
        pieces = pieces.map { p ->
            val idx = idToIdx[p.id]
            if (idx != null) {
                val c = idx % colsCount
                val r = idx / colsCount
                val bx = clampBoardX(centerX + (c - (colsCount - 1) / 2f) * cellW * 0.92f)
                val by = clampBoardY(centerY + r * cellH * 0.92f)
                p.copy(inTray = false, boardX = bx, boardY = by, groupId = p.id)
            } else p
        }
        selectedTrayPieceIds = selectedTrayPieceIds - pieceIds
        selectedPieceId = idsList.lastOrNull()
    }

    fun bringPieceToBoard(pieceId: Int) {
        val step = dropCounter++
        val offsetAngleX = ((step % 5) - 2) * (cellW * 0.45f)
        val offsetAngleY = (((step / 5) % 3) - 1) * (cellH * 0.45f)
        val centerWorldX = clampBoardX((canvasSize.width / 2f - panOffset.x) / zoomX - cellW / 2f + offsetAngleX)
        val centerWorldY = clampBoardY((canvasSize.height / 2f - panOffset.y) / zoomY - cellH / 2f + offsetAngleY)
        pieces = pieces.map { p ->
            if (p.id == pieceId) {
                p.copy(inTray = false, boardX = centerWorldX, boardY = centerWorldY)
            } else p
        }
        selectedPieceId = pieceId
    }

    fun rotatePiece(pieceId: Int) {
        if (!enableRotation) return
        val updated = pieces.map { p ->
            if (p.id == pieceId && !p.isPlaced) {
                val rotated = p.copy(rotation = (p.rotation + 90) % 360)
                if (PuzzleEngine.shouldSnap(rotated, cellW, cellH, snapTolerance)) {
                    triggerSnapFeedback(pieceId)
                    rotated.copy(
                        isPlaced = true,
                        boardX = rotated.col * cellW,
                        boardY = rotated.row * cellH
                    )
                } else {
                    rotated
                }
            } else p
        }
        pieces = updated
        recordPlacedHistory(updated)
    }

    fun clusterIdsFor(pieceId: Int, list: List<PuzzlePiece>): Set<Int> {
        val target = list.firstOrNull { it.id == pieceId && !it.inTray && !it.isPlaced } ?: return setOf(pieceId)
        val group = list.filter { !it.inTray && !it.isPlaced && it.groupId == target.groupId }.map { it.id }.toSet()
        return if (group.isEmpty()) setOf(pieceId) else group
    }

    fun returnPieceToTray(pieceId: Int, targetBox: Int? = null) {
        if (soundEnabled) PlatformSound.playDropInBox()
        pieces = pieces.map { p ->
            if (p.id == pieceId && !p.isPlaced) {
                p.copy(inTray = true, boardX = 0f, boardY = 0f, boxIndex = targetBox ?: p.boxIndex, groupId = p.id)
            } else p
        }
        if (selectedPieceId == pieceId) selectedPieceId = null
        if (longPressPieceId == pieceId) longPressPieceId = null
    }

    fun moveIdsToBox(targetIds: Set<Int>, targetBox: Int) {
        if (targetIds.isEmpty()) return
        if (soundEnabled) PlatformSound.playDropInBox()
        pieces = pieces.map { p ->
            if (p.id in targetIds && !p.isPlaced) {
                p.copy(inTray = true, boardX = 0f, boardY = 0f, boxIndex = targetBox, groupId = p.id)
            } else p
        }
        selectedGroupIds = selectedGroupIds - targetIds
        if (selectedPieceId in targetIds) selectedPieceId = null
        if (longPressPieceId in targetIds) longPressPieceId = null
    }

    fun scatterGroupToBoard(
        filter: TrayFilter = trayFilter,
        packIdx: Int = selectedPack,
        boxIdx: Int = selectedBox
    ) {
        val matchingIds = pieces.filter { p ->
            p.inTray && when (filter) {
                TrayFilter.ALL -> true
                TrayFilter.EDGES -> p.boxIndex == 0
                TrayFilter.PACK -> p.packIndex == packIdx
                TrayFilter.BOX -> p.boxIndex == boxIdx
            }
        }.map { it.id }
        if (matchingIds.isEmpty()) return

        val colsGrid = kotlin.math.ceil(kotlin.math.sqrt(matchingIds.size.toDouble() * (boardWidth / boardHeight))).toInt().coerceAtLeast(2)
        val rowsGrid = kotlin.math.ceil(matchingIds.size.toDouble() / colsGrid).toInt().coerceAtLeast(1)
        val usableW = (boardWidth - cellW * 1.4f).coerceAtLeast(cellW)
        val usableH = (boardHeight - cellH * 1.8f).coerceAtLeast(cellH)
        val idToSlot = matchingIds.withIndex().associate { (idx, id) -> id to idx }

        pieces = pieces.map { p ->
            val slot = idToSlot[p.id]
            if (slot != null) {
                val c = slot % colsGrid
                val r = slot / colsGrid
                val xFrac = if (colsGrid <= 1) 0.5f else c.toFloat() / (colsGrid - 1)
                val yFrac = if (rowsGrid <= 1) 0.45f else r.toFloat() / (rowsGrid - 1)
                val jitterX = ((slot % 3) - 1) * cellW * 0.14f
                val jitterY = (((slot / 3) % 3) - 1) * cellH * 0.12f
                val sx = clampBoardX(cellW * 0.35f + usableW * xFrac + jitterX)
                val sy = clampBoardY(cellH * 0.35f + usableH * yFrac + jitterY)
                p.copy(inTray = false, boardX = sx, boardY = sy)
            } else p
        }
        isTrayVisible = false
        if (selectedPieceId in idToSlot) selectedPieceId = null
    }

    fun scatterActiveGroupToBoard() = scatterGroupToBoard(trayFilter, selectedPack, selectedBox)

    fun applyHint() {
        val nextUnplaced = pieces.firstOrNull { !it.isPlaced } ?: return
        triggerSnapFeedback(nextUnplaced.id)
        val updated = pieces.map { p ->
            if (p.id == nextUnplaced.id) {
                p.copy(
                    inTray = false,
                    rotation = 0,
                    isPlaced = true,
                    boardX = p.col * cellW,
                    boardY = p.row * cellH
                )
            } else p
        }
        pieces = updated
        recordPlacedHistory(updated)
    }

    fun triggerHintOrPrompt() {
        if (onConsumeHint()) {
            applyHint()
        } else {
            hintAdBusy = false
            hintAdError = null
            showHintProPrompt = true
        }
    }

    var showExitConfirm by remember { mutableStateOf(false) }

    fun performExitPuzzle() {
        showExitConfirm = false
        if (!isCompleted && pieces.isNotEmpty()) {
            onSaveGame(
                SavedPuzzleGame(
                    painting = painting,
                    difficulty = effectiveDifficulty,
                    theme = boardTheme,
                    showGhost = showGhost,
                    elapsedSeconds = elapsedSeconds,
                    pieces = pieces
                )
            )
        }
        if (!isPro && !completionAdShown) showBlockingAd?.invoke()
        onBack()
    }

    fun exitPuzzle() {
        if (!isCompleted && pieces.isNotEmpty()) {
            showExitConfirm = true
        } else {
            performExitPuzzle()
        }
    }

    PlatformBackHandler(enabled = true) {
        if (showExitConfirm) {
            showExitConfirm = false
        } else {
            exitPuzzle()
        }
    }

    val fullscreenController = LocalFullscreenController.current
    androidx.compose.runtime.DisposableEffect(isTvMode) {
        if (PlatformQrBridge.deviceRole == "mobile" && !isTvMode) {
            fullscreenController?.onSetFullscreen?.invoke(true)
        }
        onDispose {
            if (PlatformQrBridge.deviceRole == "mobile" && !isTvMode) {
                fullscreenController?.onSetFullscreen?.invoke(false)
            }
        }
    }
    LaunchedEffect(fullscreenController?.isFullscreen) {
        if (canvasSize.width > 0 && canvasSize.height > 0 && !userCustomizedView) {
            fitBoardToViewport(canvasSize)
        }
    }
    var tvGrabbedPiece by remember(painting.id, difficulty.id) { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown || isCompleted || pendingBoxChoice != null || showHintProPrompt) {
                    return@onPreviewKeyEvent false
                }
                when (keyEvent.key) {
                    Key.F, Key.F11 -> {
                        fullscreenController?.onToggle?.invoke()
                        true
                    }
                    Key.R, Key.MediaPlayPause, Key.Menu -> {
                        val targetId = selectedPieceId ?: pieces.firstOrNull { !it.inTray && !it.isPlaced }?.id
                        if (targetId != null && enableRotation) {
                            selectedPieceId = targetId
                            rotatePiece(targetId)
                            true
                        } else false
                    }
                    Key.Enter, Key.NumPadEnter, Key.DirectionCenter, Key.Spacebar -> {
                        val cur = pieces.firstOrNull { it.id == selectedPieceId && !it.inTray && !it.isPlaced }
                        if (cur == null) {
                            val nextBoard = pieces.firstOrNull { !it.inTray && !it.isPlaced }
                            if (nextBoard != null) {
                                selectedPieceId = nextBoard.id
                                tvGrabbedPiece = true
                                true
                            } else if (isTvMode) {
                                scatterActiveGroupToBoard()
                                true
                            } else false
                        } else if (!tvGrabbedPiece) {
                            tvGrabbedPiece = true
                            true
                        } else {
                            tvGrabbedPiece = false
                            val cluster = clusterIdsFor(cur.id, pieces)
                            val (merged, flashedIds) = PuzzleEngine.snapAndMergeGroups(
                                pieces = pieces,
                                movedIds = cluster,
                                cellW = cellW,
                                cellH = cellH,
                                toleranceFraction = snapTolerance
                            )
                            pieces = merged
                            if (flashedIds.isNotEmpty()) {
                                triggerSnapFeedback(cur.id)
                            }
                            recordPlacedHistory(merged)
                            true
                        }
                    }
                    Key.DirectionLeft, Key.DirectionRight, Key.DirectionUp, Key.DirectionDown -> {
                        val cur = pieces.firstOrNull { it.id == selectedPieceId && !it.inTray && !it.isPlaced }
                        if (!tvGrabbedPiece || cur == null) {
                            false
                        } else {
                            val stepX = when (keyEvent.key) {
                                Key.DirectionLeft -> -cellW * 0.25f
                                Key.DirectionRight -> cellW * 0.25f
                                else -> 0f
                            }
                            val stepY = when (keyEvent.key) {
                                Key.DirectionUp -> -cellH * 0.25f
                                Key.DirectionDown -> cellH * 0.25f
                                else -> 0f
                            }
                            val cluster = clusterIdsFor(cur.id, pieces)
                            val moved = moveClusterClamped(pieces, cluster, stepX, stepY)
                            val (mergedRaw, flashedIds) = PuzzleEngine.snapAndMergeGroups(
                                pieces = moved,
                                movedIds = cluster,
                                cellW = cellW,
                                cellH = cellH,
                                toleranceFraction = snapTolerance
                            )
                            val merged = clampFloatingList(mergedRaw)
                            pieces = merged
                            if (flashedIds.isNotEmpty()) {
                                tvGrabbedPiece = false
                                triggerSnapFeedback(cur.id)
                            }
                            recordPlacedHistory(merged)
                            true
                        }
                    }
                    else -> false
                }
            }
    ) {
        val rootMaxWidth = maxWidth
        val useSideTray = rootMaxWidth >= 560.dp || isTvMode
        val isCompactViewport = (rootMaxWidth < 920.dp || maxHeight < 520.dp) && !isTvMode
        val allowMultiSelect = PlatformQrBridge.deviceRole != "mobile"
        var showAndroidBars by remember { mutableStateOf(!isAndroidPhone) }

        val dragLiftScale by animateFloatAsState(
            targetValue = if (activeDragPieceId != null) 1.085f else 1f,
            animationSpec = spring(dampingRatio = 0.56f, stiffness = 460f),
            label = "dragLiftScale"
        )
        val selectedLiftScale by animateFloatAsState(
            targetValue = if (selectedPieceId != null && activeDragPieceId == null) 1.045f else 1f,
            animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
            label = "selectedLiftScale"
        )
        val hasActivePiece = activeDragPieceId != null || selectedPieceId != null || selectedGroupIds.isNotEmpty()
        val selectionPulse = if (hasActivePiece) {
            val infiniteTransition = rememberInfiniteTransition(label = "pieceSelectionPulse")
            val pulse by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulseVal"
            )
            pulse
        } else {
            0f
        }
        val barsVisible = !isAndroidPhone || showAndroidBars
        var showTopBarOnDesktop by remember { mutableStateOf(false) }

        Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (!useSideTray && barsVisible) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { exitPuzzle() },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                Text(
                                    text = painting.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$placedCount / ${pieces.size} · ${formatTime(elapsedSeconds)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            LocalFullscreenController.current?.let { fullscreen ->
                                IconButton(
                                    onClick = fullscreen.onToggle,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = if (fullscreen.isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                        contentDescription = if (fullscreen.isFullscreen) "Salir de pantalla completa" else "Pantalla completa",
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = { triggerHintOrPrompt() },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.60f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Lightbulb,
                                        contentDescription = "Pista",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (isPro) "∞" else "$hintsRemaining",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                onClick = { sortAllBoxesByColor() },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Palette,
                                        contentDescription = strings.sortColorLabel,
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = strings.sortColorLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.secondary,
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                onClick = { showReferenceLid = !showReferenceLid },
                                shape = RoundedCornerShape(16.dp),
                                color = if (showReferenceLid) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                border = BorderStroke(
                                    1.dp,
                                    if (showReferenceLid) MaterialTheme.colorScheme.primary else Color(0xFF334155)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.PhotoLibrary,
                                        contentDescription = strings.lidLabel,
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = strings.lidLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }

                            Box {
                                Surface(
                                    onClick = { showThemeMenu = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, Color(0xFF334155))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ColorLens,
                                            contentDescription = "Fondo",
                                            modifier = Modifier.size(15.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Fondo",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1
                                        )
                                    }
                                }
                                DropdownMenu(
                                    expanded = showThemeMenu,
                                    onDismissRequest = { showThemeMenu = false }
                                ) {
                                    DefaultBoardThemes.forEach { theme ->
                                        DropdownMenuItem(
                                            text = { Text(theme.name) },
                                            onClick = {
                                                boardTheme = theme
                                                showThemeMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            Surface(
                                onClick = { showGhost = !showGhost },
                                shape = RoundedCornerShape(16.dp),
                                color = if (showGhost) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                border = BorderStroke(
                                    1.dp,
                                    if (showGhost) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else Color(0xFF334155)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showGhost) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Guía visual",
                                        modifier = Modifier.size(15.dp),
                                        tint = if (showGhost) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Guía",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (showGhost) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                onClick = { hidePiecesOnBoard = !hidePiecesOnBoard },
                                shape = RoundedCornerShape(16.dp),
                                color = if (hidePiecesOnBoard) Color(0xFFF59E0B).copy(alpha = 0.24f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                border = BorderStroke(
                                    1.dp,
                                    if (hidePiecesOnBoard) Color(0xFFF59E0B) else Color(0xFF334155)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (hidePiecesOnBoard) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Ocultar fichas",
                                        modifier = Modifier.size(15.dp),
                                        tint = if (hidePiecesOnBoard) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (hidePiecesOnBoard) "Sueltas" else "Ocultar",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (hidePiecesOnBoard) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                onClick = { scatterActiveGroupToBoard() },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, Color(0xFF334155))
                            ) {
                                Text(
                                    text = "Echar piezas",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { if (pieces.isEmpty()) 0f else placedCount.toFloat() / pieces.size },
                            modifier = Modifier.fillMaxWidth().height(3.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        var containerRootPos by remember { mutableStateOf(Offset.Zero) }
        var boardRootPos by remember { mutableStateOf(Offset.Zero) }
        var trayDragPiece by remember { mutableStateOf<PuzzlePiece?>(null) }
        var trayDragPieces by remember { mutableStateOf<List<PuzzlePiece>>(emptyList()) }
        var trayDragRootPos by remember { mutableStateOf(Offset.Zero) }
        val boxBounds = remember { mutableStateMapOf<Int, Rect>() }
        var openTrayBounds by remember { mutableStateOf<Rect?>(null) }
        var hoveredBoxNum by remember { mutableStateOf<Int?>(null) }
        var isHoveringOpenTray by remember { mutableStateOf(false) }

        LaunchedEffect(isTrayVisible, trayFilter, selectedBox) {
            openTrayItemBounds.clear()
            if (!isTrayVisible) {
                openTrayBounds = null
                isHoveringOpenTray = false
                isTrayWindowSelectMode = false
            }
            selectedTrayPieceIds = emptySet()
        }
        LaunchedEffect(showReferenceLid) {
            if (!showReferenceLid) lidBounds = null
        }
        LaunchedEffect(barsVisible) {
            if (!barsVisible) {
                showRoomChat = false
                menuBarBounds = null
                dockBounds = null
                openTrayBounds = null
                boxBounds.clear()
                hoveredBoxNum = null
                isHoveringOpenTray = false
            }
        }

        val currentRootTrayVisible by rememberUpdatedState(isTrayVisible)
        val currentRootOpenTrayBounds by rememberUpdatedState(openTrayBounds)
        val currentRootDockBounds by rememberUpdatedState(dockBounds)
        val currentRootMenuBarBounds by rememberUpdatedState(menuBarBounds)
        val currentRootZoomBarBounds by rememberUpdatedState(zoomBarBounds)
        val currentRootContainerPos by rememberUpdatedState(containerRootPos)
        val currentRootPendingChoice by rememberUpdatedState(pendingBoxChoice)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(if (isAndroidPhone) boardTheme.boardSurfaceColor else boardTheme.backgroundColor)
                .onSizeChanged { containerSize = it }
                .onGloballyPositioned { containerRootPos = it.positionInRoot() }
                .pointerInput(isMagnifierOn) {
                    if (!isMagnifierOn) {
                        magnifierPointerInContainer = null
                        return@pointerInput
                    }
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val firstChange = event.changes.firstOrNull()
                            if (event.type == PointerEventType.Exit) {
                                magnifierPointerInContainer = null
                            } else if (firstChange != null) {
                                if (firstChange.type == PointerType.Mouse || firstChange.pressed) {
                                    magnifierPointerInContainer = firstChange.position
                                } else if (event.type == PointerEventType.Release) {
                                    magnifierPointerInContainer = null
                                }
                            }
                        }
                    }
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        val slop = viewConfiguration.touchSlop
                        while (true) {
                            val downEvent = awaitPointerEvent(PointerEventPass.Initial)
                            if (downEvent.type != PointerEventType.Press) continue
                            val down = downEvent.changes.firstOrNull { it.pressed } ?: continue
                            if (!currentRootTrayVisible || currentRootPendingChoice != null) continue
                            val startPos = down.position
                            var endPos = startPos
                            var maxDist = 0f
                            var releaseObserved = false
                            while (true) {
                                val ev = awaitPointerEvent(PointerEventPass.Initial)
                                val ch = ev.changes.firstOrNull { it.id == down.id } ?: ev.changes.firstOrNull() ?: break
                                val dist = (ch.position - startPos).getDistance()
                                if (dist > maxDist) maxDist = dist
                                endPos = ch.position
                                if (!ch.pressed) {
                                    releaseObserved = ev.type == PointerEventType.Release || !ch.pressed
                                    break
                                }
                            }
                            if (releaseObserved && maxDist <= slop && currentRootTrayVisible) {
                                val tapRoot = currentRootContainerPos + endPos
                                val inOpenTray = currentRootOpenTrayBounds?.contains(tapRoot) == true
                                val inDock = currentRootDockBounds?.contains(tapRoot) == true
                                val inMenuBar = currentRootMenuBarBounds?.contains(tapRoot) == true
                                val inZoomBar = currentRootZoomBarBounds?.contains(tapRoot) == true
                                if (!inOpenTray && !inDock && !inMenuBar && !inZoomBar) {
                                    isTrayVisible = false
                                    isTrayWindowSelectMode = false
                                }
                            }
                        }
                    }
                }
        ) {
            val boardArea: @Composable (Modifier) -> Unit = { boardModifier ->
                val currentPieces by rememberUpdatedState(pieces)
                val currentZoomX by rememberUpdatedState(zoomX)
                val currentZoomY by rememberUpdatedState(zoomY)
                val currentPanOffset by rememberUpdatedState(panOffset)
                val currentCellW by rememberUpdatedState(cellW)
                val currentCellH by rememberUpdatedState(cellH)
                val currentGroupSelectMode by rememberUpdatedState(isGroupSelectMode)
                val currentSelectedGroup by rememberUpdatedState(selectedGroupIds)
                val currentBoardRootPos by rememberUpdatedState(boardRootPos)
                val currentHoveredBox by rememberUpdatedState(hoveredBoxNum)
                val currentTrayVisible by rememberUpdatedState(isTrayVisible)
                val currentTrayFilter by rememberUpdatedState(trayFilter)
                val currentSelectedBox by rememberUpdatedState(selectedBox)
                val currentOpenTrayBounds by rememberUpdatedState(openTrayBounds)
                val currentMagnifierOn by rememberUpdatedState(isMagnifierOn)
                val currentHideLoose by rememberUpdatedState(hidePiecesOnBoard)
                val currentAllowMultiSelect by rememberUpdatedState(allowMultiSelect)

                fun resolveDropTarget(pointerRoot: Offset, isDraggedEdgePiece: Boolean = false): Pair<Int?, Boolean> {
                    if (currentTrayVisible && currentOpenTrayBounds?.contains(pointerRoot) == true) {
                        val openTarget = when (currentTrayFilter) {
                            TrayFilter.EDGES -> 0
                            TrayFilter.BOX -> currentSelectedBox.coerceIn(1, 5)
                            else -> if (isDraggedEdgePiece) 0 else currentSelectedBox.coerceIn(1, 5)
                        }
                        return openTarget to true
                    }
                    return null to false
                }

                Box(
                    modifier = boardModifier
                        .onGloballyPositioned { boardRootPos = it.positionInRoot() }
                        .onSizeChanged { newSize ->
                            canvasSize = newSize
                            handleViewportResize(newSize)
                        }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val firstDown = awaitFirstDown(requireUnconsumed = false)
                            val zX = currentZoomX
                            val zY = currentZoomY
                            val pan = currentPanOffset
                            val cW = currentCellW
                            val cH = currentCellH
                            val worldX = (firstDown.position.x - pan.x) / zX
                            val worldY = (firstDown.position.y - pan.y) / zY

                            val hit = if (currentHideLoose) null else currentPieces.lastOrNull { p ->
                                !p.inTray && !p.isPlaced &&
                                    worldX >= p.boardX - cW * 0.25f &&
                                    worldX <= p.boardX + cW * 1.25f &&
                                    worldY >= p.boardY - cH * 0.25f &&
                                    worldY <= p.boardY + cH * 1.25f
                            }

                            var dragPieceId: Int? = hit?.id
                            var isDrawingGroupBox = false
                            if (hit != null) {
                                if (soundEnabled) PlatformSound.playPick()
                                activeDragPieceId = hit.id
                                selectedPieceId = hit.id
                                if (hit.id !in currentSelectedGroup && !currentGroupSelectMode) {
                                    selectedGroupIds = emptySet()
                                }
                                pieces = currentPieces.filter { it.id != hit.id } + hit
                            } else {
                                activeDragPieceId = null
                                if (currentAllowMultiSelect && !currentMagnifierOn) {
                                    isDrawingGroupBox = true
                                    selectionRectStart = firstDown.position
                                    selectionRectEnd = firstDown.position
                                }
                            }
                            if (currentMagnifierOn) {
                                magnifierPointerInContainer = (currentBoardRootPos - currentRootContainerPos) + firstDown.position
                            }

                            var totalDistance = 0f
                            val touchSlop = viewConfiguration.touchSlop
                            var longPressTriggered = false
                            val longPressTimeout = viewConfiguration.longPressTimeoutMillis
                            var lastPointerPos = firstDown.position
                            var lastPointerType = firstDown.type
                            var didTwoFingerPanOrZoom = false

                            while (true) {
                                val event = if (!currentMagnifierOn && dragPieceId != null && totalDistance <= touchSlop) {
                                    withTimeoutOrNull(longPressTimeout) { awaitPointerEvent() }
                                } else {
                                    awaitPointerEvent()
                                }
                                if (event == null) {
                                    // Long-press on piece without dragging (disabled while magnifier is ON)
                                    longPressTriggered = true
                                    longPressPieceId = dragPieceId
                                    dragPieceId = null
                                    activeDragPieceId = null
                                    break
                                }
                                val pressedChanges = event.changes.filter { it.pressed }
                                if (pressedChanges.isEmpty()) break

                                if (pressedChanges.size >= 2) {
                                    // Two-finger pinch-to-zoom & pan
                                    viewResetAnimJob?.cancel()
                                    dragPieceId = null
                                    activeDragPieceId = null
                                    isDrawingGroupBox = false
                                    selectionRectStart = null
                                    selectionRectEnd = null
                                    didTwoFingerPanOrZoom = true
                                    userCustomizedView = true
                                    val gestureZoom = event.calculateZoom()
                                    val gesturePan = event.calculatePan()
                                    val centroid = event.calculateCentroid(useCurrent = false)
                                    val oldZ = zoom
                                    val minZoom = if (isAndroidPhone) computeFittedView(canvasSize).first else 0.25f
                                    val newZ = (oldZ * gestureZoom).coerceIn(minZoom, 4.5f)
                                    val factor = newZ / oldZ
                                    val rawPan = centroid - (centroid - panOffset) * factor + gesturePan
                                    panOffset = if (isAndroidPhone) {
                                        clampPanToViewport(rawPan, newZ * boardStretchX, newZ, canvasSize)
                                    } else {
                                        rawPan
                                    }
                                    zoom = newZ
                                    totalDistance = touchSlop + 1f
                                    event.changes.forEach { it.consume() }
                                } else {
                                    val change = pressedChanges.first()
                                    lastPointerPos = change.position
                                    lastPointerType = change.type
                                    if (currentMagnifierOn) {
                                        magnifierPointerInContainer = (currentBoardRootPos - currentRootContainerPos) + change.position
                                    }
                                    val delta = change.positionChange()
                                    totalDistance += delta.getDistance()

                                    val activeId = dragPieceId
                                    if (activeId != null) {
                                        if (totalDistance > touchSlop && delta != Offset.Zero) {
                                            val dxWorld = delta.x / currentZoomX
                                            val dyWorld = delta.y / currentZoomY
                                            val cluster = clusterIdsFor(activeId, currentPieces)
                                            val movingGroup = if (activeId in currentSelectedGroup) {
                                                currentSelectedGroup + cluster
                                            } else {
                                                cluster
                                            }
                                            pieces = moveClusterClamped(currentPieces, movingGroup, dxWorld, dyWorld, cW, cH)
                                            val pointerRoot = currentBoardRootPos + change.position
                                            val draggedIsEdge = currentPieces.firstOrNull { it.id == activeId }?.isEdgePiece == true
                                            val (dropTarget, inOpenTray) = resolveDropTarget(pointerRoot, draggedIsEdge)
                                            hoveredBoxNum = dropTarget
                                            isHoveringOpenTray = inOpenTray
                                        }
                                        change.consume()
                                    } else if (isDrawingGroupBox) {
                                        selectionRectEnd = change.position
                                        change.consume()
                                    } else if (totalDistance > touchSlop && delta != Offset.Zero) {
                                        // Fondo fijo al arrastrar con un dedo (sin desplazar el tablero)
                                        change.consume()
                                    }
                                }
                            }

                            if (didTwoFingerPanOrZoom) {
                                val (fitZ, _, _) = computeFittedView(canvasSize)
                                if (zoom <= fitZ * 1.08f) {
                                    animateReturnToOriginalView()
                                } else {
                                    panOffset = clampPanToViewport(
                                        panOffset,
                                        zoom * boardStretchX,
                                        zoom,
                                        canvasSize
                                    )
                                }
                            }

                            val releasedId = dragPieceId
                            activeDragPieceId = null
                            if (!currentMagnifierOn || lastPointerType != PointerType.Mouse) {
                                magnifierPointerInContainer = null
                            }
                            if (isDrawingGroupBox) {
                                val s = selectionRectStart
                                val e = selectionRectEnd
                                selectionRectStart = null
                                selectionRectEnd = null
                                if (s != null && e != null && totalDistance > touchSlop) {
                                    val minX = (min(s.x, e.x) - currentPanOffset.x) / currentZoomX
                                    val maxX = (kotlin.math.max(s.x, e.x) - currentPanOffset.x) / currentZoomX
                                    val minY = (min(s.y, e.y) - currentPanOffset.y) / currentZoomY
                                    val maxY = (kotlin.math.max(s.y, e.y) - currentPanOffset.y) / currentZoomY
                                    selectedGroupIds = currentPieces.filter { p ->
                                        !p.inTray && !p.isPlaced &&
                                            p.boardX + currentCellW > minX && p.boardX < maxX &&
                                            p.boardY + currentCellH > minY && p.boardY < maxY
                                    }.map { it.id }.toSet()
                                    isGroupSelectMode = false
                                } else {
                                    selectedGroupIds = emptySet()
                                }
                            } else if (!longPressTriggered && releasedId != null) {
                                val cluster = clusterIdsFor(releasedId, currentPieces)
                                val movedIds = if (releasedId in currentSelectedGroup) {
                                    currentSelectedGroup + cluster
                                } else {
                                    cluster
                                }
                                val releasedIsEdge = currentPieces.firstOrNull { it.id == releasedId }?.isEdgePiece == true
                                val (recalcDrop, _) = resolveDropTarget(currentBoardRootPos + lastPointerPos, releasedIsEdge)
                                val dropBox = recalcDrop ?: currentHoveredBox
                                hoveredBoxNum = null
                                isHoveringOpenTray = false
                                if (totalDistance <= touchSlop) {
                                    if (cluster.size == 1 && enableRotation) {
                                        rotatePiece(releasedId)
                                    }
                                } else if (dropBox != null) {
                                    moveIdsToBox(movedIds, dropBox)
                                } else {
                                    val (mergedRaw, flashedIds) = PuzzleEngine.snapAndMergeGroups(
                                        pieces = currentPieces,
                                        movedIds = movedIds,
                                        cellW = currentCellW,
                                        cellH = currentCellH,
                                        toleranceFraction = snapTolerance
                                    )
                                    val merged = clampFloatingList(mergedRaw)
                                    pieces = merged
                                    recordPlacedHistory(merged)
                                    if (flashedIds.isNotEmpty()) {
                                        val firstId = flashedIds.first()
                                        if (merged.any { it.id == firstId && it.isPlaced }) {
                                            triggerSnapFeedback(firstId)
                                        } else {
                                            if (soundEnabled) PlatformSound.playGroupMerge()
                                            snapFlashPieceId = firstId
                                        }
                                        val placedIds = merged.filter { it.isPlaced }.map { it.id }.toSet()
                                        if (placedIds.isNotEmpty()) {
                                            selectedGroupIds = selectedGroupIds - placedIds
                                        }
                                    }
                                }
                            } else if (!longPressTriggered && totalDistance <= touchSlop) {
                                hoveredBoxNum = null
                                isHoveringOpenTray = false
                                selectedPieceId = null
                                selectedGroupIds = emptySet()
                            } else {
                                hoveredBoxNum = null
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize().clipToBounds()) {
                    withTransform({
                        translate(left = panOffset.x, top = panOffset.y)
                        scale(scaleX = zoomX, scaleY = zoomY, pivot = Offset.Zero)
                    }) {
                        // Gallery board drop shadow & layered museum frame (omitted on Android phone for clean full-screen fit)
                        if (!isAndroidPhone) {
                            val framePad = 16f
                            drawRect(
                                color = Color.Black.copy(alpha = 0.42f),
                                topLeft = Offset(-framePad + 10f, -framePad + 14f),
                                size = Size(boardWidth + framePad * 2, boardHeight + framePad * 2)
                            )
                            drawRect(
                                color = boardTheme.frameColor,
                                topLeft = Offset(-framePad, -framePad),
                                size = Size(boardWidth + framePad * 2, boardHeight + framePad * 2)
                            )
                            drawRect(
                                color = Color(0xFFD8B168).copy(alpha = 0.42f),
                                topLeft = Offset(-4f, -4f),
                                size = Size(boardWidth + 8f, boardHeight + 8f),
                                style = Stroke(width = 2.5f)
                            )
                        }
                        // Board surface
                        drawRect(
                            color = boardTheme.boardSurfaceColor,
                            topLeft = Offset.Zero,
                            size = Size(boardWidth, boardHeight)
                        )
                        if (isAndroidPhone && canvasSize.width <= canvasSize.height) {
                            drawRect(
                                color = Color(0xFF94A3B8).copy(alpha = 0.30f),
                                topLeft = Offset.Zero,
                                size = Size(boardWidth, boardHeight),
                                style = Stroke(width = 1.8f)
                            )
                        }

                        // Optional faint ghost image
                        if (showGhost) {
                            drawImage(
                                image = imageBitmap,
                                srcOffset = cropSrcOffset,
                                srcSize = cropSrcSize,
                                dstOffset = IntOffset.Zero,
                                dstSize = IntSize(boardWidth.roundToInt(), boardHeight.roundToInt()),
                                alpha = 0.28f
                            )
                        }

                        // Subtle grid lines (hidden in Expert mode & for > 400 pieces)
                        if (cutStyle != CutStyle.EXPERT && pieces.size <= 400) {
                            for (c in 1 until effectiveDifficulty.cols) {
                                val x = c * cellW
                                drawLine(boardTheme.gridLineColor, Offset(x, 0f), Offset(x, boardHeight), strokeWidth = 1.2f)
                            }
                            for (r in 1 until effectiveDifficulty.rows) {
                                val y = r * cellH
                                drawLine(boardTheme.gridLineColor, Offset(0f, y), Offset(boardWidth, y), strokeWidth = 1.2f)
                            }
                        }

                        // Draw placed pieces first, then floating unplaced pieces (loose pieces hidden when eye toggle is ON)
                        val onBoardPieces = pieces.filter { !it.inTray }
                        val placed = onBoardPieces.filter { it.isPlaced }
                        val floating = if (hidePiecesOnBoard) emptyList() else onBoardPieces.filter { !it.isPlaced }

                        for (piece in placed) {
                            val path = piecePaths[piece.id] ?: continue
                            withTransform({
                                translate(left = piece.boardX, top = piece.boardY)
                            }) {
                                drawRealisticJigsawPiece(
                                    piece = piece,
                                    path = path,
                                    imageBitmap = imageBitmap,
                                    cropSrcOffset = cropSrcOffset,
                                    cropSrcSize = cropSrcSize,
                                    boardWidth = boardWidth,
                                    boardHeight = boardHeight,
                                    cellW = cellW,
                                    cellH = cellH,
                                    isPlaced = true,
                                    isActive = false
                                )
                                if (piece.id == snapFlashPieceId && snapFlashProgress.value < 1f) {
                                    val t = snapFlashProgress.value
                                    val alpha = 1f - t
                                    drawPath(
                                        path = path,
                                        color = Color(0xFFFFE082).copy(alpha = alpha * 0.28f)
                                    )
                                    drawPath(
                                        path = path,
                                        color = Color(0xFFFFD54F).copy(alpha = alpha * 0.90f),
                                        style = Stroke(width = 3f + t * 10f)
                                    )
                                }
                            }
                        }

                        val draggedClusterIds = activeDragPieceId?.let { activeId ->
                            val cluster = clusterIdsFor(activeId, pieces)
                            if (activeId in selectedGroupIds) selectedGroupIds + cluster else cluster
                        } ?: emptySet()

                        for (piece in floating) {
                            if (activeDragPieceId != null && piece.id in draggedClusterIds) continue
                            val path = piecePaths[piece.id] ?: continue
                            val isActive = piece.id == selectedPieceId || piece.id in selectedGroupIds
                            val liftY = if (isActive) -3.2f * (0.65f + 0.35f * selectionPulse) else 0f
                            val activeScale = if (isActive) selectedLiftScale else 1f
                            withTransform({
                                translate(left = piece.boardX, top = piece.boardY + liftY)
                                if (activeScale != 1f) {
                                    scale(
                                        scaleX = activeScale,
                                        scaleY = activeScale,
                                        pivot = Offset(cellW / 2f, cellH / 2f)
                                    )
                                }
                                if (piece.rotation != 0) {
                                    rotate(
                                        degrees = piece.rotation.toFloat(),
                                        pivot = Offset(cellW / 2f, cellH / 2f)
                                    )
                                }
                            }) {
                                drawRealisticJigsawPiece(
                                    piece = piece,
                                    path = path,
                                    imageBitmap = imageBitmap,
                                    cropSrcOffset = cropSrcOffset,
                                    cropSrcSize = cropSrcSize,
                                    boardWidth = boardWidth,
                                    boardHeight = boardHeight,
                                    cellW = cellW,
                                    cellH = cellH,
                                    isPlaced = false,
                                    isActive = isActive,
                                    selectionPulse = if (isActive) selectionPulse else 0f
                                )
                            }
                        }

                        // Remote cooperative teammates live activity rings
                        if (liveOnlineRoom?.mode == "coop") {
                            val myId = liveOnlineRoom?.myPlayerId ?: "host"
                            liveOnlineRoom?.players?.filter { it.id != myId && it.activePieceId != null }?.forEach { mate ->
                                val ringColor = parseCoopHexColor(mate.colorHex)
                                drawCircle(
                                    color = ringColor.copy(alpha = 0.85f),
                                    radius = min(cellW, cellH) * 0.42f,
                                    center = Offset(mate.activeX + cellW / 2f, mate.activeY + cellH / 2f),
                                    style = Stroke(width = 3.5f)
                                )
                            }
                        }
                    }

                    // Selection rectangle overlay when selecting a group of pieces
                    val selStart = selectionRectStart
                    val selEnd = selectionRectEnd
                    if (allowMultiSelect && selStart != null && selEnd != null) {
                        val left = min(selStart.x, selEnd.x)
                        val top = min(selStart.y, selEnd.y)
                        val rectW = abs(selEnd.x - selStart.x)
                        val rectH = abs(selEnd.y - selStart.y)
                        drawRect(
                            color = Color(0xFFFFD54F).copy(alpha = 0.16f),
                            topLeft = Offset(left, top),
                            size = Size(rectW, rectH)
                        )
                        drawRect(
                            color = Color(0xFFFFD54F),
                            topLeft = Offset(left, top),
                            size = Size(rectW, rectH),
                            style = Stroke(width = 2.5f)
                        )
                    }
                }

                // Draggable Zoom & Magnifier controls overlay (always visible so zoom & lupa stay handy)
                var zoomBarSize by remember { mutableStateOf(IntSize.Zero) }
                var zoomBarCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .safeDrawingPadding()
                        .padding(10.dp)
                        .offset { IntOffset(zoomBarOffset.x.roundToInt(), zoomBarOffset.y.roundToInt()) }
                        .onSizeChanged { zoomBarSize = it }
                        .onGloballyPositioned {
                            zoomBarCoords = it
                            zoomBarBounds = it.boundsInRoot()
                        }
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                val touchSlop = viewConfiguration.touchSlop
                                val startRoot = zoomBarCoords?.localToRoot(down.position) ?: down.position
                                var prevRoot = startRoot
                                var draggingBar = false

                                while (true) {
                                    val ev = awaitPointerEvent(pass = PointerEventPass.Initial)
                                    val ptr = ev.changes.firstOrNull { it.id == down.id }
                                        ?: ev.changes.firstOrNull()
                                        ?: break
                                    val currRoot = zoomBarCoords?.localToRoot(ptr.position) ?: ptr.position
                                    if (!ptr.pressed) {
                                        if (draggingBar) ptr.consume()
                                        break
                                    }
                                    if (!draggingBar) {
                                        if ((currRoot - startRoot).getDistance() > touchSlop * 0.75f) {
                                            draggingBar = true
                                            prevRoot = currRoot
                                            ptr.consume()
                                        }
                                    } else {
                                        ptr.consume()
                                        val delta = currRoot - prevRoot
                                        prevRoot = currRoot
                                        val minLeft = -((canvasSize.width - zoomBarSize.width - 20).coerceAtLeast(0)).toFloat()
                                        val maxDown = ((canvasSize.height - zoomBarSize.height - 20).coerceAtLeast(0)).toFloat()
                                        zoomBarOffset = Offset(
                                            x = (zoomBarOffset.x + delta.x).coerceIn(minLeft, 0f),
                                            y = (zoomBarOffset.y + delta.y).coerceIn(0f, maxDown)
                                        )
                                    }
                                }
                            }
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DragIndicator,
                            contentDescription = strings.dragBoxHint,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        IconButton(
                            onClick = {
                                val (fitZ, _, _) = computeFittedView(canvasSize)
                                val newZ = (zoom * 0.8f).coerceIn(0.25f, 4.5f)
                                if (newZ <= fitZ * 1.08f) {
                                    animateReturnToOriginalView()
                                } else {
                                    userCustomizedView = true
                                    val center = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
                                    val factor = newZ / zoom.coerceAtLeast(0.05f)
                                    val rawPan = center - (center - panOffset) * factor
                                    zoom = newZ
                                    panOffset = clampPanToViewport(rawPan, newZ * boardStretchX, newZ, canvasSize)
                                }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Alejar", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { animateReturnToOriginalView() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Centrar", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { hidePiecesOnBoard = !hidePiecesOnBoard },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (hidePiecesOnBoard) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (hidePiecesOnBoard) "Mostrar piezas sueltas" else "Ocultar piezas sueltas",
                                tint = if (hidePiecesOnBoard) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                val next = !isMagnifierOn
                                isMagnifierOn = next
                                if (!next) magnifierPointerInContainer = null
                                longPressPieceId = null
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Default.ZoomIn,
                                contentDescription = strings.magnifierLabel,
                                tint = if (isMagnifierOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                viewResetAnimJob?.cancel()
                                userCustomizedView = true
                                val newZ = (zoom * 1.25f).coerceIn(0.25f, 4.5f)
                                val center = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
                                val factor = newZ / zoom.coerceAtLeast(0.05f)
                                val rawPan = center - (center - panOffset) * factor
                                zoom = newZ
                                panOffset = clampPanToViewport(rawPan, newZ * boardStretchX, newZ, canvasSize)
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Acercar", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (!useSideTray && !isTrayVisible && barsVisible) {
                    Surface(
                        onClick = { isTrayVisible = true },
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(24.dp),
                        tonalElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .navigationBarsPadding()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = "Mostrar piezas",
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Piezas (${pieces.count { it.inTray }})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            }

            fun finishTrayDrag() {
                val draggedList = trayDragPieces.ifEmpty { trayDragPiece?.let { listOf(it) } ?: emptyList() }
                if (draggedList.isEmpty()) {
                    trayDragPiece = null
                    trayDragPieces = emptyList()
                    return
                }
                val draggedIds = draggedList.map { it.id }.toSet()
                if (isTrayVisible && openTrayBounds?.contains(trayDragRootPos) == true) {
                    trayDragPiece = null
                    trayDragPieces = emptyList()
                    return
                }
                val localInBoard = trayDragRootPos - boardRootPos
                val baseWorldX = clampBoardX((localInBoard.x - panOffset.x) / zoomX - cellW / 2f)
                val baseWorldY = clampBoardY((localInBoard.y - panOffset.y) / zoomY - cellH / 2f)
                val colsGrid = kotlin.math.ceil(kotlin.math.sqrt(draggedList.size.toDouble())).toInt().coerceAtLeast(1)
                val idToSlot = draggedList.withIndex().associate { (idx, p) -> p.id to idx }
                val updated = pieces.map { p ->
                    val slot = idToSlot[p.id]
                    if (slot != null) {
                        val c = slot % colsGrid
                        val r = slot / colsGrid
                        val wx = clampBoardX(baseWorldX + (c - (colsGrid - 1) / 2f) * cellW * 0.90f)
                        val wy = clampBoardY(baseWorldY + r * cellH * 0.90f)
                        p.copy(inTray = false, boardX = wx, boardY = wy, groupId = p.id)
                    } else p
                }
                val (mergedRaw, flashedIds) = if (draggedList.size == 1) {
                    PuzzleEngine.snapAndMergeGroups(
                        pieces = updated,
                        movedIds = draggedIds,
                        cellW = cellW,
                        cellH = cellH,
                        toleranceFraction = snapTolerance
                    )
                } else {
                    updated to emptySet()
                }
                val merged = clampFloatingList(mergedRaw)
                pieces = merged
                if (flashedIds.isNotEmpty()) {
                    triggerSnapFeedback(draggedList.first().id)
                }
                selectedTrayPieceIds = selectedTrayPieceIds - draggedIds
                if (allowMultiSelect && draggedIds.size > 1) {
                    selectedGroupIds = draggedIds
                }
                selectedPieceId = draggedList.last().id
                trayDragPiece = null
                trayDragPieces = emptyList()
            }

            if (useSideTray) {
                // Clean full-screen table on Desktop/PC (no fixed right panel, optional hideable top bar) + compact bottom-right dock & popup
                Box(modifier = Modifier.fillMaxSize()) {
                    boardArea(Modifier.fillMaxSize())

                    fun clampMenuBarDelta(delta: Offset) {
                        val maxRight = (containerSize.width - 200).coerceAtLeast(140).toFloat()
                        val maxDown = (containerSize.height - 72).coerceAtLeast(140).toFloat()
                        menuBarOffset = Offset(
                            x = (menuBarOffset.x + delta.x).coerceIn(0f, maxRight),
                            y = (menuBarOffset.y + delta.y).coerceIn(0f, maxDown)
                        )
                    }

                    // Draggable top-left Menu bar (compact pill or expanded toolbar)
                    if (barsVisible) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .safeDrawingPadding()
                            .padding(8.dp)
                            .offset { IntOffset(menuBarOffset.x.roundToInt(), menuBarOffset.y.roundToInt()) }
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            shadowElevation = if (showTopBarOnDesktop) 8.dp else 4.dp,
                            modifier = Modifier
                                .onGloballyPositioned { menuBarBounds = it.boundsInRoot() }
                                .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    clampMenuBarDelta(dragAmount)
                                }
                            }
                        ) {
                            if (!showTopBarOnDesktop) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DragIndicator,
                                        contentDescription = strings.dragBoxHint,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Volver",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { exitPuzzle() }
                                    )
                                    Text(
                                        text = "$placedCount/${pieces.size} · ${formatTime(elapsedSeconds)}",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = strings.lidLabel,
                                        color = if (showReferenceLid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .clickable { showReferenceLid = !showReferenceLid }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier
                                            .clickable { sortAllBoxesByColor() }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Palette,
                                            contentDescription = strings.sortColorLabel,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = strings.sortColorLabel,
                                            color = MaterialTheme.colorScheme.secondary,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    LocalFullscreenController.current?.let { fullscreen ->
                                        Icon(
                                            imageVector = if (fullscreen.isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                            contentDescription = if (fullscreen.isFullscreen) "Salir de pantalla completa" else "Pantalla completa",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable(onClick = fullscreen.onToggle)
                                                .padding(2.dp)
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier
                                            .clickable { showTopBarOnDesktop = true }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Menú",
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            } else {
                                Column(modifier = Modifier.widthIn(max = 980.dp)) {
                                    FlowRow(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.DragIndicator,
                                                contentDescription = strings.dragBoxHint,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            IconButton(onClick = { exitPuzzle() }, modifier = Modifier.size(30.dp)) {
                                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", modifier = Modifier.size(17.dp))
                                            }
                                            Column(modifier = Modifier.widthIn(max = 180.dp).padding(end = 6.dp)) {
                                                Text(
                                                    text = painting.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "$placedCount / ${pieces.size} · ${formatTime(elapsedSeconds)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        TrayGroupPill(
                                            label = "Bordes (${pieces.count { it.inTray && it.isEdgePiece }})",
                                            selected = trayFilter == TrayFilter.EDGES,
                                            onClick = { trayFilter = TrayFilter.EDGES }
                                        )
                                        TrayGroupPill(
                                            label = "Todas (${pieces.count { it.inTray }})",
                                            selected = trayFilter == TrayFilter.ALL,
                                            onClick = { trayFilter = TrayFilter.ALL }
                                        )
                                        TrayGroupPill(
                                            label = "Echar al tablero",
                                            selected = true,
                                            onClick = { scatterActiveGroupToBoard() }
                                        )
                                        if (totalPacks > 1) {
                                            Box {
                                                TrayGroupPill(
                                                    label = if (trayFilter == TrayFilter.PACK) "Paq. ${selectedPack + 1} ▾" else "Paquetes ▾",
                                                    selected = trayFilter == TrayFilter.PACK,
                                                    onClick = { showGroupsMenu = true }
                                                )
                                                DropdownMenu(
                                                    expanded = showGroupsMenu,
                                                    onDismissRequest = { showGroupsMenu = false }
                                                ) {
                                                    for (packIdx in 0 until totalPacks) {
                                                        val remainingInPack = pieces.count { it.inTray && it.packIndex == packIdx }
                                                        DropdownMenuItem(
                                                            text = { Text("Paquete ${packIdx + 1} ($remainingInPack)") },
                                                            onClick = {
                                                                trayFilter = TrayFilter.PACK
                                                                selectedPack = packIdx
                                                                showGroupsMenu = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Surface(
                                            onClick = { sortAllBoxesByColor() },
                                            shape = RoundedCornerShape(18.dp),
                                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Default.Palette, contentDescription = strings.sortColorLabel, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.secondary)
                                                Text(strings.sortColorLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                                            }
                                        }
                                        Surface(
                                            onClick = { showReferenceLid = !showReferenceLid },
                                            shape = RoundedCornerShape(18.dp),
                                            color = if (showReferenceLid) MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                            border = BorderStroke(1.dp, if (showReferenceLid) MaterialTheme.colorScheme.primary else Color(0xFFCBD5E1))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Default.PhotoLibrary, contentDescription = strings.lidLabel, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                                Text(strings.lidLabel, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                        Box {
                                            Surface(
                                                onClick = { showThemeMenu = true },
                                                shape = RoundedCornerShape(18.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                                border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                                            ) {
                                                Box(modifier = Modifier.padding(6.dp)) {
                                                    Icon(Icons.Default.ColorLens, contentDescription = "Fondo", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                                }
                                            }
                                            DropdownMenu(
                                                expanded = showThemeMenu,
                                                onDismissRequest = { showThemeMenu = false }
                                            ) {
                                                DefaultBoardThemes.forEach { theme ->
                                                    DropdownMenuItem(
                                                        text = { Text(theme.name) },
                                                        onClick = {
                                                            boardTheme = theme
                                                            showThemeMenu = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        Surface(
                                            onClick = { showGhost = !showGhost },
                                            shape = RoundedCornerShape(18.dp),
                                            color = if (showGhost) MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                            border = BorderStroke(1.dp, if (showGhost) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else Color(0xFFCBD5E1))
                                        ) {
                                            Box(modifier = Modifier.padding(6.dp)) {
                                                Icon(
                                                    imageVector = if (showGhost) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                    contentDescription = "Guía visual",
                                                    modifier = Modifier.size(16.dp),
                                                    tint = if (showGhost) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = { hidePiecesOnBoard = !hidePiecesOnBoard },
                                            shape = RoundedCornerShape(18.dp),
                                            color = if (hidePiecesOnBoard) Color(0xFFF59E0B).copy(alpha = 0.24f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                            border = BorderStroke(1.dp, if (hidePiecesOnBoard) Color(0xFFF59E0B) else Color(0xFFCBD5E1))
                                        ) {
                                            Box(modifier = Modifier.padding(6.dp)) {
                                                Icon(
                                                    imageVector = if (hidePiecesOnBoard) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = "Ocultar fichas",
                                                    modifier = Modifier.size(16.dp),
                                                    tint = if (hidePiecesOnBoard) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = { triggerHintOrPrompt() },
                                            shape = RoundedCornerShape(18.dp),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(Icons.Default.Lightbulb, contentDescription = "Pista", modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                                Text(if (isPro) "∞" else "$hintsRemaining", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                        LocalFullscreenController.current?.let { fullscreen ->
                                            Surface(
                                                onClick = fullscreen.onToggle,
                                                shape = RoundedCornerShape(18.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                                border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                                            ) {
                                                Box(modifier = Modifier.padding(6.dp)) {
                                                    Icon(
                                                        imageVector = if (fullscreen.isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                                        contentDescription = if (fullscreen.isFullscreen) "Salir de pantalla completa" else "Pantalla completa",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Surface(
                                            onClick = { showTopBarOnDesktop = false },
                                            shape = RoundedCornerShape(18.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                            border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = "Ocultar",
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.KeyboardArrowUp,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { if (pieces.isEmpty()) 0f else placedCount.toFloat() / pieces.size },
                                        modifier = Modifier.fillMaxWidth().height(2.5.dp)
                                    )
                                }
                            }
                        }
                    }
                    }

                    fun clampTrayDelta(delta: Offset) {
                        val maxLeft = -(containerSize.width - 220).coerceAtLeast(160).toFloat()
                        val maxUp = -(containerSize.height - 180).coerceAtLeast(160).toFloat()
                        openTrayOffset = Offset(
                            x = (openTrayOffset.x + delta.x).coerceIn(maxLeft, 0f),
                            y = (openTrayOffset.y + delta.y).coerceIn(maxUp, 44f)
                        )
                    }

                    fun clampDockDelta(delta: Offset) {
                        val maxLeft = -(containerSize.width - 140).coerceAtLeast(160).toFloat()
                        val maxUp = -(containerSize.height - 80).coerceAtLeast(160).toFloat()
                        dockOffset = Offset(
                            x = (dockOffset.x + delta.x).coerceIn(maxLeft, 0f),
                            y = (dockOffset.y + delta.y).coerceIn(maxUp, 0f)
                        )
                    }

                    // Compact bottom-right BrainsBreaker-style draggable boxes bar (1..5 + Bordes) & group-move dock
                    val dockScrollState = rememberScrollState()
                    if (barsVisible) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .safeDrawingPadding()
                            .padding(if (isCompactViewport) 6.dp else 10.dp)
                            .offset { IntOffset(dockOffset.x.roundToInt(), dockOffset.y.roundToInt()) }
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            shape = RoundedCornerShape(if (isCompactViewport) 10.dp else 14.dp),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .widthIn(max = (rootMaxWidth - 20.dp).coerceAtLeast(180.dp))
                                .onGloballyPositioned { dockBounds = it.boundsInRoot() }
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        clampDockDelta(dragAmount)
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(dockScrollState)
                                    .padding(
                                        horizontal = if (isCompactViewport) 5.dp else 8.dp,
                                        vertical = if (isCompactViewport) 3.dp else 6.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(if (isCompactViewport) 3.dp else 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DragIndicator,
                                    contentDescription = strings.dragBoxHint,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(if (isCompactViewport) 12.dp else 16.dp)
                                )
                                val edgeInTrayCount = pieces.count { it.inTray && it.boxIndex == 0 }
                                val allInTrayCount = pieces.count { it.inTray }
                                val saveTargetIds = if (allowMultiSelect && selectedGroupIds.size > 1) selectedGroupIds else emptySet()
                                if (allowMultiSelect) {
                                    TrayGroupPill(
                                        label = when {
                                            isCompactViewport && selectedGroupIds.size > 1 -> "G(${selectedGroupIds.size})"
                                            isCompactViewport -> "Grp"
                                            selectedGroupIds.size > 1 -> "Grupo (${selectedGroupIds.size})"
                                            isGroupSelectMode -> strings.dragGroupLabel
                                            else -> strings.groupLabel
                                        },
                                        selected = isGroupSelectMode || selectedGroupIds.size > 1,
                                        compact = isCompactViewport,
                                        onClick = { isGroupSelectMode = !isGroupSelectMode }
                                    )
                                }
                                TrayGroupPill(
                                    label = when {
                                        isCompactViewport && edgeInTrayCount > 0 -> "${strings.edgesLabel}·$edgeInTrayCount"
                                        isCompactViewport -> strings.edgesLabel
                                        edgeInTrayCount > 0 -> "${strings.edgesLabel} ($edgeInTrayCount)"
                                        else -> strings.edgesLabel
                                    },
                                    selected = isTrayVisible && trayFilter == TrayFilter.EDGES,
                                    isDropHovered = hoveredBoxNum == 0,
                                    compact = isCompactViewport,
                                    modifier = Modifier.onGloballyPositioned { boxBounds[0] = it.boundsInRoot() },
                                    onClick = {
                                        if (saveTargetIds.isNotEmpty()) {
                                            moveIdsToBox(saveTargetIds, 0)
                                        } else if (isTrayVisible && trayFilter == TrayFilter.EDGES && edgeInTrayCount == 0) {
                                            isTrayVisible = false
                                        } else {
                                            trayFilter = TrayFilter.EDGES
                                            isTrayVisible = true
                                            if (edgeInTrayCount > 0) {
                                                pendingBoxChoice = TrayFilter.EDGES to 0
                                            }
                                        }
                                    }
                                )
                                TrayGroupPill(
                                    label = when {
                                        isCompactViewport && allInTrayCount > 0 -> "Ver·$allInTrayCount"
                                        isCompactViewport -> "Ver"
                                        allInTrayCount > 0 -> "${strings.viewAllLabel} ($allInTrayCount)"
                                        else -> strings.boxesLabel
                                    },
                                    selected = isTrayVisible,
                                    compact = isCompactViewport,
                                    onClick = { isTrayVisible = !isTrayVisible }
                                )
                                if (saveTargetIds.isNotEmpty()) {
                                    Text(
                                        text = if (isCompactViewport) "→" else "Guardar→",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = if (isCompactViewport) 10.sp else 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                for (boxNum in 1..5) {
                                    val boxCount = pieces.count { it.inTray && it.boxIndex == boxNum }
                                    val isSel = isTrayVisible && trayFilter == TrayFilter.BOX && selectedBox == boxNum
                                    val isDropHovered = hoveredBoxNum == boxNum
                                    Surface(
                                        onClick = {
                                            if (saveTargetIds.isNotEmpty()) {
                                                moveIdsToBox(saveTargetIds, boxNum)
                                            } else if (isSel && boxCount == 0) {
                                                isTrayVisible = false
                                            } else {
                                                selectedBox = boxNum
                                                trayFilter = TrayFilter.BOX
                                                isTrayVisible = true
                                                if (boxCount > 0) {
                                                    pendingBoxChoice = TrayFilter.BOX to boxNum
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(if (isCompactViewport) 6.dp else 8.dp),
                                        color = when {
                                            isDropHovered -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                                            isSel -> MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f)
                                        },
                                        border = BorderStroke(
                                            if (isDropHovered) 2.dp else 1.dp,
                                            when {
                                                isDropHovered -> MaterialTheme.colorScheme.secondary
                                                isSel -> MaterialTheme.colorScheme.primary
                                                else -> Color(0xFFCBD5E1)
                                            }
                                        ),
                                        modifier = Modifier.onGloballyPositioned { boxBounds[boxNum] = it.boundsInRoot() }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(if (isCompactViewport) 1.dp else 2.dp),
                                            modifier = Modifier.padding(
                                                horizontal = if (isCompactViewport) 5.dp else 7.dp,
                                                vertical = if (isCompactViewport) 3.dp else 5.dp
                                            )
                                        ) {
                                            Text(
                                                text = "$boxNum",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = if (isCompactViewport) 10.sp else 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (boxCount > 0) {
                                                Text(
                                                    text = "·$boxCount",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = if (isCompactViewport) 10.sp else 11.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                                if (isAndroidPhone) {
                                    Surface(
                                        onClick = {
                                            showAndroidBars = false
                                            isTrayVisible = false
                                        },
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp)) {
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowDown,
                                                contentDescription = "Ocultar barras",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }

                    // Floating, freely draggable opened box overlay
                    if (isTrayVisible && barsVisible) {
                        PieceTrayPanel(
                            pieces = pieces,
                            trayFilter = trayFilter,
                            selectedPack = selectedPack,
                            selectedBox = selectedBox,
                            totalPacks = totalPacks,
                            piecePaths = piecePaths,
                            imageBitmap = imageBitmap,
                            cropSrcOffset = cropSrcOffset,
                            cropSrcSize = cropSrcSize,
                            boardWidth = boardWidth,
                            boardHeight = boardHeight,
                            cellW = cellW,
                            cellH = cellH,
                            isSidePanel = true,
                            compact = isCompactViewport,
                            allowMultiSelect = allowMultiSelect,
                            isDropHovered = isHoveringOpenTray,
                            selectedTrayPieceIds = selectedTrayPieceIds,
                            isWindowSelectMode = isTrayWindowSelectMode,
                            externalItemBounds = openTrayItemBounds,
                            onSelectedTrayPieceIdsChange = { selectedTrayPieceIds = it },
                            onWindowSelectModeChange = { isTrayWindowSelectMode = it },
                            onReleaseSelectedTrayPieces = { bringPiecesToBoard(selectedTrayPieceIds) },
                            panelModifier = Modifier
                                .align(Alignment.BottomEnd)
                                .safeDrawingPadding()
                                .padding(
                                    end = if (isCompactViewport) 6.dp else 10.dp,
                                    bottom = if (isCompactViewport) 38.dp else 58.dp
                                )
                                .offset { IntOffset(openTrayOffset.x.roundToInt(), openTrayOffset.y.roundToInt()) }
                                .onGloballyPositioned { openTrayBounds = it.boundsInRoot() },
                            onPanelDrag = { delta -> clampTrayDelta(delta) },
                            onFilterChange = { trayFilter = it },
                            onPackChange = { selectedPack = it },
                            onBoxChange = { selectedBox = it },
                            onScatterGroup = { scatterActiveGroupToBoard() },
                            onPickPiece = { pieceId -> bringPieceToBoard(pieceId) },
                            onTrayDragStart = { piece, rootPos ->
                                val groupToDrag = if (allowMultiSelect && piece.id in selectedTrayPieceIds && selectedTrayPieceIds.size > 1) {
                                    pieces.filter { it.inTray && it.id in selectedTrayPieceIds }
                                } else {
                                    listOf(piece)
                                }
                                trayDragPieces = groupToDrag
                                trayDragPiece = piece
                                trayDragRootPos = rootPos
                            },
                            onTrayDragMove = { rootPos -> trayDragRootPos = rootPos },
                            onTrayDragEnd = { finishTrayDrag() },
                            onTrayDragCancel = {
                                trayDragPiece = null
                                trayDragPieces = emptyList()
                            },
                            onHideTray = {
                                isTrayVisible = false
                                if (isAndroidPhone) showAndroidBars = false
                            }
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    boardArea(Modifier.weight(1f).fillMaxWidth())
                    if (isTrayVisible && barsVisible) {
                        PieceTrayPanel(
                            pieces = pieces,
                            trayFilter = trayFilter,
                            selectedPack = selectedPack,
                            selectedBox = selectedBox,
                            totalPacks = totalPacks,
                            piecePaths = piecePaths,
                            imageBitmap = imageBitmap,
                            cropSrcOffset = cropSrcOffset,
                            cropSrcSize = cropSrcSize,
                            boardWidth = boardWidth,
                            boardHeight = boardHeight,
                            cellW = cellW,
                            cellH = cellH,
                            isSidePanel = false,
                            compact = isCompactViewport,
                            allowMultiSelect = allowMultiSelect,
                            isDropHovered = isHoveringOpenTray,
                            panelModifier = Modifier
                                .navigationBarsPadding()
                                .onGloballyPositioned { openTrayBounds = it.boundsInRoot() },
                            onFilterChange = { trayFilter = it },
                            onPackChange = { selectedPack = it },
                            onBoxChange = { selectedBox = it },
                            onScatterGroup = { scatterActiveGroupToBoard() },
                            onPickPiece = { pieceId -> bringPieceToBoard(pieceId) },
                            onTrayDragStart = { piece, rootPos ->
                                trayDragPieces = listOf(piece)
                                trayDragPiece = piece
                                trayDragRootPos = rootPos
                            },
                            onTrayDragMove = { rootPos -> trayDragRootPos = rootPos },
                            onTrayDragEnd = { finishTrayDrag() },
                            onTrayDragCancel = {
                                trayDragPiece = null
                                trayDragPieces = emptyList()
                            },
                            onHideTray = {
                                isTrayVisible = false
                                if (isAndroidPhone) showAndroidBars = false
                            }
                        )
                    }
                }
            }

            if (isAndroidPhone && (!showAndroidBars || (!useSideTray && !isTrayVisible))) {
                val inTrayCount = pieces.count { it.inTray }
                val expanding = !showAndroidBars
                Surface(
                    onClick = {
                        if (expanding) {
                            showAndroidBars = true
                            if (!useSideTray) isTrayVisible = true
                        } else {
                            showAndroidBars = false
                            isTrayVisible = false
                        }
                    },
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1).copy(alpha = 0.75f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .safeDrawingPadding()
                        .padding(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = if (expanding) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (expanding) "Mostrar barras" else "Ocultar barras",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        if (expanding && inTrayCount > 0) {
                            Text(
                                text = "$inTrayCount",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            statusToast?.let { msg ->
                Surface(
                    color = Color(0xFF0F172A).copy(alpha = 0.90f),
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 56.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            if (barsVisible) liveOnlineRoom?.let { room ->
                val opp = room.opponent
                val winnerText = when {
                    room.winner == "coop" -> "🤝 ¡Puzzle completado en equipo!"
                    room.winner != null && room.winner == room.role -> "🏆 ¡Has ganado!"
                    room.winner != null -> "🏁 Ganó ${opp?.name ?: "el rival"}"
                    else -> null
                }
                val unreadChat = (room.chatMessages.size - seenChatCount).coerceAtLeast(0)
                @Suppress("UNUSED_VARIABLE") val chatBlockTickRead = chatBlockTick
                val visibleChat = OnlineMatchRepository.visibleChatMessages(room)
                val onlineHudTopInset = if (useSideTray || !barsVisible) Modifier.statusBarsPadding() else Modifier
                val onlineHudTopPad = if (useSideTray && barsVisible) 54.dp else if (!barsVisible) 56.dp else 6.dp
                fun submitChatMessage(preset: String? = null) {
                    val textToSend = (preset ?: chatDraft).trim()
                    if (textToSend.isEmpty() || isSendingChat) return
                    if (room.isPublic && textToSend !in OnlineMatchRepository.PUBLIC_QUICK_PHRASES) return
                    val optimistic = OnlineChatMessage(
                        id = "local_${elapsedSeconds}_${room.chatMessages.size}",
                        senderId = room.myPlayerId,
                        senderName = playerDisplayName.ifBlank { "Jugador" },
                        text = textToSend,
                        ts = 0L
                    )
                    liveOnlineRoom = room.copy(chatMessages = room.chatMessages + optimistic)
                    seenChatCount = room.chatMessages.size + 1
                    if (preset == null) chatDraft = ""
                    isSendingChat = true
                    effectScope.launch {
                        val updated = OnlineMatchRepository.sendChatMessage(
                            roomCode = room.roomCode,
                            senderId = room.myPlayerId,
                            senderName = playerDisplayName,
                            text = textToSend
                        )
                        isSendingChat = false
                        if (updated != null) {
                            liveOnlineRoom = updated
                            seenChatCount = updated.chatMessages.size
                        } else {
                            liveOnlineRoom = room
                            if (preset == null && chatDraft.isBlank()) chatDraft = textToSend
                        }
                    }
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .then(onlineHudTopInset)
                        .padding(top = onlineHudTopPad, start = 10.dp, end = 10.dp)
                        .offset { IntOffset(onlineBarOffset.x.roundToInt(), onlineBarOffset.y.roundToInt()) }
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val maxHoriz = ((containerSize.width - 140).coerceAtLeast(80) / 2f)
                                val minUp = if (useSideTray || !barsVisible) -80f else 0f
                                val maxDown = (containerSize.height - 160).coerceAtLeast(180).toFloat()
                                onlineBarOffset = Offset(
                                    x = (onlineBarOffset.x + dragAmount.x).coerceIn(-maxHoriz, maxHoriz),
                                    y = (onlineBarOffset.y + dragAmount.y).coerceIn(minUp, maxDown)
                                )
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DragIndicator,
                                contentDescription = strings.dragBoxHint,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (room.mode == "coop") "🤝 Sala ${room.roomCode}" else "Sala ${room.roomCode}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = if (winnerText != null) {
                                    winnerText
                                } else if (room.mode == "coop") {
                                    val names = room.players.joinToString(" · ") { "${it.name} (${it.placedCount})" }
                                    "${placedCount}/${pieces.size} · ${names.ifBlank { strings.waitingPlayersLabel }}"
                                } else if (opp == null) {
                                    "Esperando rival..."
                                } else {
                                    "Tú $placedCount/${pieces.size} · ${opp.name} ${opp.placedCount}/${room.totalPieces}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (room.chatEnabled && !LocalIsMinorSafeMode.current) {
                                Surface(
                                    onClick = { showRoomChat = !showRoomChat },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (showRoomChat || unreadChat > 0) {
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.24f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                                    },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = if (unreadChat > 0) "💬 Chat ($unreadChat)" else "💬 Chat",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (room.chatEnabled && !LocalIsMinorSafeMode.current && showRoomChat) {
                        val chatScroll = rememberScrollState()
                        LaunchedEffect(visibleChat.size) {
                            chatScroll.animateScrollTo(chatScroll.maxValue)
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 10.dp,
                            modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Chat de sala ${room.roomCode}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    IconButton(
                                        onClick = { showRoomChat = false },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Cerrar chat",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp, max = 160.dp)
                                        .verticalScroll(chatScroll),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (visibleChat.isEmpty()) {
                                        Text(
                                            text = if (room.isPublic) "Partida pública: solo frases rápidas. ¡Saluda!" else "Sin mensajes aún. ¡Saluda al equipo!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        visibleChat.forEach { msg ->
                                            val isMine = msg.senderId == room.myPlayerId
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isMine) {
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = "${msg.senderName}: ${msg.text}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 5.dp)
                                                    )
                                                    if (!isMine) {
                                                        Text(
                                                            text = "🚩",
                                                            modifier = Modifier
                                                                .clickable {
                                                                    OnlineMatchRepository.reportChatMessage(room, msg)
                                                                    chatBlockTick++
                                                                }
                                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                                        )
                                                        Text(
                                                            text = "🚫",
                                                            modifier = Modifier
                                                                .clickable {
                                                                    OnlineMatchRepository.blockChatSender(room.roomCode, msg.senderId)
                                                                    chatBlockTick++
                                                                }
                                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (room.isPublic) {
                                    Text(
                                        text = "🚩 Denunciar · 🚫 Bloquear",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OnlineMatchRepository.PUBLIC_QUICK_PHRASES.forEach { phrase ->
                                            Surface(
                                                onClick = { submitChatMessage(phrase) },
                                                enabled = !isSendingChat,
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                                            ) {
                                                Text(
                                                    text = phrase,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                } else Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = chatDraft,
                                        onValueChange = { if (it.length <= 220) chatDraft = it },
                                        placeholder = { Text("Escribe un mensaje...") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                        keyboardActions = KeyboardActions(onSend = { submitChatMessage() }),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        enabled = !isSendingChat && chatDraft.isNotBlank(),
                                        onClick = { submitChatMessage() }
                                    ) {
                                        Text("Enviar")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showReferenceLid) {
                val lidWidthDp = when (lidSizeLevel) {
                    0 -> 175.dp
                    2 -> 320.dp
                    else -> 240.dp
                }
                val aspect = (boardWidth / boardHeight).coerceIn(0.6f, 2.2f)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .offset { IntOffset(lidOffset.x.roundToInt(), lidOffset.y.roundToInt()) }
                        .width(lidWidthDp)
                        .onGloballyPositioned { lidBounds = it.boundsInRoot() }
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                lidOffset += dragAmount
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.openLidHint,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                listOf("S", "M", "L").forEachIndexed { idx, tag ->
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (lidSizeLevel == idx) FontWeight.Bold else FontWeight.Normal,
                                        color = if (lidSizeLevel == idx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier
                                            .clickable { lidSizeLevel = idx }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = strings.closeBtn,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { showReferenceLid = false }
                                )
                            }
                        }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(lidWidthDp / aspect)
                                .clip(RoundedCornerShape(8.dp))
                        ) {
                            drawImage(
                                image = imageBitmap,
                                srcOffset = cropSrcOffset,
                                srcSize = cropSrcSize,
                                dstOffset = IntOffset.Zero,
                                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
                            )
                        }
                    }
                }
            }

            hoveredBoxNum?.let { targetBox ->
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(10.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .then(if (useSideTray || !barsVisible) Modifier.safeDrawingPadding() else Modifier)
                        .padding(top = if (liveOnlineRoom != null) 48.dp else 12.dp)
                ) {
                    Text(
                        text = if (targetBox == 0) strings.dropInEdges else "${strings.dropInBox} $targetBox",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            activeDragPieceId?.let { activeId ->
                val boardOriginInContainer = boardRootPos - containerRootPos
                val activeCluster = clusterIdsFor(activeId, pieces)
                val movingIds = if (activeId in selectedGroupIds) selectedGroupIds + activeCluster else activeCluster
                val movingPieces = pieces.filter { !it.inTray && !it.isPlaced && it.id in movingIds }
                if (movingPieces.isNotEmpty()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        withTransform({
                            translate(
                                left = boardOriginInContainer.x + panOffset.x,
                                top = boardOriginInContainer.y + panOffset.y
                            )
                            scale(scaleX = zoomX, scaleY = zoomY, pivot = Offset.Zero)
                        }) {
                            for (piece in movingPieces) {
                                val path = piecePaths[piece.id] ?: continue
                                withTransform({
                                    translate(left = piece.boardX, top = piece.boardY - 6.5f)
                                    scale(
                                        scaleX = dragLiftScale,
                                        scaleY = dragLiftScale,
                                        pivot = Offset(cellW / 2f, cellH / 2f)
                                    )
                                    if (piece.rotation != 0) {
                                        rotate(
                                            degrees = piece.rotation.toFloat(),
                                            pivot = Offset(cellW / 2f, cellH / 2f)
                                        )
                                    }
                                }) {
                                    drawRealisticJigsawPiece(
                                        piece = piece,
                                        path = path,
                                        imageBitmap = imageBitmap,
                                        cropSrcOffset = cropSrcOffset,
                                        cropSrcSize = cropSrcSize,
                                        boardWidth = boardWidth,
                                        boardHeight = boardHeight,
                                        cellW = cellW,
                                        cellH = cellH,
                                        isPlaced = false,
                                        isActive = true,
                                        isDragging = true,
                                        selectionPulse = selectionPulse
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val activeTrayDrag = trayDragPieces.ifEmpty { trayDragPiece?.let { listOf(it) } ?: emptyList() }
            if (activeTrayDrag.isNotEmpty()) {
                val localOverlay = trayDragRootPos - containerRootPos
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val previewScale = zoom.coerceIn(0.45f, 2.2f)
                    val colsGrid = kotlin.math.ceil(kotlin.math.sqrt(activeTrayDrag.size.toDouble())).toInt().coerceAtLeast(1)
                    for ((idx, dragged) in activeTrayDrag.withIndex()) {
                        val path = piecePaths[dragged.id] ?: continue
                        val c = idx % colsGrid
                        val r = idx / colsGrid
                        val shiftX = (c - (colsGrid - 1) / 2f) * cellW * previewScale * 0.90f
                        val shiftY = r * cellH * previewScale * 0.90f
                        withTransform({
                            translate(
                                left = localOverlay.x - (cellW * previewScale) / 2f + shiftX,
                                top = localOverlay.y - (cellH * previewScale) / 2f + shiftY
                            )
                            scale(scaleX = previewScale, scaleY = previewScale, pivot = Offset.Zero)
                            if (dragged.rotation != 0) {
                                rotate(
                                    degrees = dragged.rotation.toFloat(),
                                    pivot = Offset(cellW / 2f, cellH / 2f)
                                )
                            }
                        }) {
                            drawRealisticJigsawPiece(
                                piece = dragged,
                                path = path,
                                imageBitmap = imageBitmap,
                                cropSrcOffset = cropSrcOffset,
                                cropSrcSize = cropSrcSize,
                                boardWidth = boardWidth,
                                boardHeight = boardHeight,
                                cellW = cellW,
                                cellH = cellH,
                                isPlaced = false,
                                isActive = true
                            )
                        }
                    }
                }
            }

            // Instant circular Magnifier Lens overlay at top Z-order over ALL pieces (board, dragged, tray boxes & reference lid)
            val magPtr = magnifierPointerInContainer
            if (isMagnifierOn && magPtr != null) {
                val density = LocalDensity.current
                val lensDp = 176.dp
                val lensPx = with(density) { lensDp.toPx() }
                val maxW = (containerSize.width - lensPx - 8f).coerceAtLeast(8f)
                val maxH = (containerSize.height - lensPx - 8f).coerceAtLeast(8f)
                val preferLeft = magPtr.x - lensPx - 26f
                val preferTop = magPtr.y - lensPx - 26f
                val lensLeft = (if (preferLeft >= 8f) preferLeft else (magPtr.x + 26f)).coerceIn(8f, maxW)
                val lensTop = (if (preferTop >= 8f) preferTop else (magPtr.y + 26f)).coerceIn(8f, maxH)
                val magRootPos = containerRootPos + magPtr
                val trayHoverActive = isTrayVisible && openTrayBounds?.contains(magRootPos) == true
                val lidHoverActive = !trayHoverActive && showReferenceLid && lidBounds?.contains(magRootPos) == true
                val boardOriginInContainer = boardRootPos - containerRootPos
                val magScale = maxOf(zoom * 2.6f, 2.2f)
                val magScaleX = magScale * boardStretchX
                val worldPx = (magPtr.x - boardOriginInContainer.x - panOffset.x) / zoomX
                val worldPy = (magPtr.y - boardOriginInContainer.y - panOffset.y) / zoomY
                val piecePadPx = with(density) { 1.dp.toPx() }
                val lidPadPx = with(density) { 6.dp.toPx() }
                val lidHeaderPx = with(density) { 26.dp.toPx() }
                val ringWidthPx = with(density) { 3.dp.toPx() }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(lensLeft.roundToInt(), lensTop.roundToInt()) }
                        .size(lensDp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val radius = min(cx, cy) - 2f
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.28f),
                            radius = radius + 2f,
                            center = Offset(cx, cy + 3f)
                        )
                        val circlePath = Path().apply {
                            addOval(Rect(cx - radius, cy - radius, cx + radius, cy + radius))
                        }
                        clipPath(circlePath) {
                            when {
                                trayHoverActive -> {
                                    val trayZoom = 2.5f
                                    drawRect(boardTheme.boardSurfaceColor)
                                    val piecesById = pieces.associateBy { it.id }
                                    val lensReach = (radius / trayZoom) + 140f
                                    withTransform({
                                        translate(left = cx - magPtr.x * trayZoom, top = cy - magPtr.y * trayZoom)
                                        scale(scaleX = trayZoom, scaleY = trayZoom, pivot = Offset.Zero)
                                    }) {
                                        for ((pieceId, rectRoot) in openTrayItemBounds) {
                                            val piece = piecesById[pieceId] ?: continue
                                            if (!piece.inTray) continue
                                            if (openTrayBounds?.overlaps(rectRoot) != true) continue
                                            val itemLeft = rectRoot.left - containerRootPos.x
                                            val itemTop = rectRoot.top - containerRootPos.y
                                            val itemCenterX = itemLeft + rectRoot.width / 2f
                                            val itemCenterY = itemTop + rectRoot.height / 2f
                                            if (abs(itemCenterX - magPtr.x) > lensReach || abs(itemCenterY - magPtr.y) > lensReach) {
                                                continue
                                            }
                                            val path = piecePaths[pieceId] ?: continue
                                            val canvasW = (rectRoot.width - piecePadPx * 2f).coerceAtLeast(1f)
                                            val canvasH = (rectRoot.height - piecePadPx * 2f).coerceAtLeast(1f)
                                            val itemScale = min(
                                                canvasW / (cellW * 1.44f),
                                                canvasH / (cellH * 1.44f)
                                            )
                                            val offX = itemLeft + piecePadPx + (canvasW - cellW * itemScale) / 2f
                                            val offY = itemTop + piecePadPx + (canvasH - cellH * itemScale) / 2f
                                            withTransform({
                                                translate(left = offX, top = offY)
                                                scale(scaleX = itemScale, scaleY = itemScale, pivot = Offset.Zero)
                                                if (piece.rotation != 0) {
                                                    rotate(
                                                        degrees = piece.rotation.toFloat(),
                                                        pivot = Offset(cellW / 2f, cellH / 2f)
                                                    )
                                                }
                                            }) {
                                                drawRealisticJigsawPiece(
                                                    piece = piece,
                                                    path = path,
                                                    imageBitmap = imageBitmap,
                                                    cropSrcOffset = cropSrcOffset,
                                                    cropSrcSize = cropSrcSize,
                                                    boardWidth = boardWidth,
                                                    boardHeight = boardHeight,
                                                    cellW = cellW,
                                                    cellH = cellH,
                                                    isPlaced = false,
                                                    isActive = piece.id in selectedTrayPieceIds,
                                                    useHighQuality = true
                                                )
                                            }
                                        }
                                    }
                                }
                                lidHoverActive -> {
                                    val lid = lidBounds
                                    drawRect(boardTheme.boardSurfaceColor)
                                    if (lid != null) {
                                        val lidZoom = 2.5f
                                        val imgLeft = (lid.left - containerRootPos.x) + lidPadPx
                                        val imgTop = (lid.top - containerRootPos.y) + lidHeaderPx
                                        val imgW = (lid.width - lidPadPx * 2f).coerceAtLeast(1f)
                                        val imgH = (lid.height - lidHeaderPx - lidPadPx).coerceAtLeast(1f)
                                        withTransform({
                                            translate(left = cx - magPtr.x * lidZoom, top = cy - magPtr.y * lidZoom)
                                            scale(scaleX = lidZoom, scaleY = lidZoom, pivot = Offset.Zero)
                                        }) {
                                            drawImage(
                                                image = imageBitmap,
                                                srcOffset = cropSrcOffset,
                                                srcSize = cropSrcSize,
                                                dstOffset = IntOffset(imgLeft.roundToInt(), imgTop.roundToInt()),
                                                dstSize = IntSize(imgW.roundToInt(), imgH.roundToInt()),
                                                filterQuality = FilterQuality.Medium
                                            )
                                        }
                                    }
                                }
                                else -> {
                                    drawRect(boardTheme.backgroundColor)
                                    withTransform({
                                        translate(left = cx - worldPx * magScaleX, top = cy - worldPy * magScale)
                                        scale(scaleX = magScaleX, scaleY = magScale, pivot = Offset.Zero)
                                    }) {
                                        val framePad = 16f
                                        drawRect(
                                            color = boardTheme.frameColor,
                                            topLeft = Offset(-framePad, -framePad),
                                            size = Size(boardWidth + framePad * 2, boardHeight + framePad * 2)
                                        )
                                        drawRect(boardTheme.boardSurfaceColor, Offset.Zero, Size(boardWidth, boardHeight))
                                        if (showGhost && cutStyle != CutStyle.EXPERT) {
                                            drawImage(
                                                image = imageBitmap,
                                                srcOffset = cropSrcOffset,
                                                srcSize = cropSrcSize,
                                                dstOffset = IntOffset.Zero,
                                                dstSize = IntSize(boardWidth.roundToInt(), boardHeight.roundToInt()),
                                                alpha = 0.28f,
                                                filterQuality = FilterQuality.Medium
                                            )
                                        }
                                        if (cutStyle != CutStyle.EXPERT && pieces.size <= 400) {
                                            for (c in 1 until effectiveDifficulty.cols) {
                                                val x = c * cellW
                                                drawLine(boardTheme.gridLineColor, Offset(x, 0f), Offset(x, boardHeight), strokeWidth = 1.2f)
                                            }
                                            for (r in 1 until effectiveDifficulty.rows) {
                                                val y = r * cellH
                                                drawLine(boardTheme.gridLineColor, Offset(0f, y), Offset(boardWidth, y), strokeWidth = 1.2f)
                                            }
                                        }
                                        val halfSpanWorld = (radius / magScale) + hypot(cellW, cellH) * 0.95f
                                        pieces.asSequence()
                                            .filter {
                                                !it.inTray &&
                                                    (!hidePiecesOnBoard || it.isPlaced) &&
                                                    abs(it.boardX + cellW / 2f - worldPx) <= halfSpanWorld &&
                                                    abs(it.boardY + cellH / 2f - worldPy) <= halfSpanWorld
                                            }
                                            .sortedWith(compareBy<PuzzlePiece> { !it.isPlaced }.thenBy { it.id == activeDragPieceId })
                                            .forEach { p ->
                                                val path = piecePaths[p.id] ?: return@forEach
                                                withTransform({
                                                    translate(left = p.boardX, top = p.boardY)
                                                    if (p.rotation != 0) rotate(p.rotation.toFloat(), Offset(cellW / 2f, cellH / 2f))
                                                }) {
                                                    drawRealisticJigsawPiece(
                                                        piece = p,
                                                        path = path,
                                                        imageBitmap = imageBitmap,
                                                        cropSrcOffset = cropSrcOffset,
                                                        cropSrcSize = cropSrcSize,
                                                        boardWidth = boardWidth,
                                                        boardHeight = boardHeight,
                                                        cellW = cellW,
                                                        cellH = cellH,
                                                        isPlaced = p.isPlaced,
                                                        isActive = p.id == activeDragPieceId || p.id == selectedPieceId || p.id in selectedGroupIds,
                                                        useHighQuality = true
                                                    )
                                                }
                                            }
                                    }
                                    if (activeTrayDrag.isNotEmpty()) {
                                        val dragInBoard = trayDragRootPos - boardRootPos
                                        val dragWorldX = (dragInBoard.x - panOffset.x) / zoomX - cellW / 2f
                                        val dragWorldY = (dragInBoard.y - panOffset.y) / zoomY - cellH / 2f
                                        val colsGrid = kotlin.math.ceil(kotlin.math.sqrt(activeTrayDrag.size.toDouble())).toInt().coerceAtLeast(1)
                                        withTransform({
                                            translate(left = cx - worldPx * magScaleX, top = cy - worldPy * magScale)
                                            scale(scaleX = magScaleX, scaleY = magScale, pivot = Offset.Zero)
                                        }) {
                                            for ((idx, dragged) in activeTrayDrag.withIndex()) {
                                                val path = piecePaths[dragged.id] ?: continue
                                                val c = idx % colsGrid
                                                val r = idx / colsGrid
                                                val wx = dragWorldX + (c - (colsGrid - 1) / 2f) * cellW * 0.90f
                                                val wy = dragWorldY + r * cellH * 0.90f
                                                withTransform({
                                                    translate(left = wx, top = wy)
                                                    if (dragged.rotation != 0) {
                                                        rotate(
                                                            degrees = dragged.rotation.toFloat(),
                                                            pivot = Offset(cellW / 2f, cellH / 2f)
                                                        )
                                                    }
                                                }) {
                                                    drawRealisticJigsawPiece(
                                                        piece = dragged,
                                                        path = path,
                                                        imageBitmap = imageBitmap,
                                                        cropSrcOffset = cropSrcOffset,
                                                        cropSrcSize = cropSrcSize,
                                                        boardWidth = boardWidth,
                                                        boardHeight = boardHeight,
                                                        cellW = cellW,
                                                        cellH = cellH,
                                                        isPlaced = false,
                                                        isActive = true,
                                                        useHighQuality = true
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        drawCircle(
                            color = Color(0xFF38BDF8),
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Stroke(width = ringWidthPx)
                        )
                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = 0.65f),
                            radius = with(density) { 2.5.dp.toPx() },
                            center = Offset(cx, cy)
                        )
                    }
                }
            }
        }
    }
    }

    longPressPieceId?.let { targetId ->
        AlertDialog(
            onDismissRequest = { longPressPieceId = null },
            title = { Text("Guardar o girar ficha") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Elige una caja (1–5) para guardarla por grupos, o devuélvela a Bordes:")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (boxNum in 1..5) {
                            Surface(
                                onClick = { returnPieceToTray(targetId, targetBox = boxNum) },
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "$boxNum",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { returnPieceToTray(targetId, targetBox = 0) }) {
                    Text("Bordes")
                }
            },
            dismissButton = {
                Row {
                    if (enableRotation) {
                        TextButton(onClick = {
                            longPressPieceId = null
                            rotatePiece(targetId)
                        }) {
                            Text("Girar 90°")
                        }
                    }
                    TextButton(onClick = { longPressPieceId = null }) {
                        Text("Cancelar")
                    }
                }
            }
        )
    }

    pendingBoxChoice?.let { (choiceFilter, choiceBoxNum) ->
        val boxTitle = if (choiceFilter == TrayFilter.EDGES) strings.edgesLabel else "Caja $choiceBoxNum"
        val countInBox = pieces.count { p ->
            p.inTray && if (choiceFilter == TrayFilter.EDGES) p.boxIndex == 0 else p.boxIndex == choiceBoxNum
        }
        AlertDialog(
            onDismissRequest = { pendingBoxChoice = null },
            title = { Text("$boxTitle ($countInBox) · ${strings.boxOpenQuestionTitle}") },
            text = { Text(strings.boxOpenQuestionBody) },
            confirmButton = {
                Button(onClick = { pendingBoxChoice = null }) {
                    Text(strings.oneByOneBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingBoxChoice = null
                    scatterGroupToBoard(choiceFilter, boxIdx = choiceBoxNum.coerceIn(1, 5))
                }) {
                    Text(strings.dumpAllBtn)
                }
            }
        )
    }

    if (showHintProPrompt) {
        val isEs = LocalAppLanguage.current == AppLanguage.ES
        val canWatchForHints = rewardedHintLauncher != null || showBlockingAd != null
        AlertDialog(
            onDismissRequest = {
                if (!hintAdBusy) showHintProPrompt = false
            },
            title = { Text(if (isEs) "Sin pistas disponibles" else "Out of hints") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (canWatchForHints) {
                            if (isEs) {
                                "Has usado tus 3 pistas gratuitas. Mira un vídeo breve para recargar +3 pistas gratis (sin interrumpir tu partida) o pásate a Pro para pistas ilimitadas."
                            } else {
                                "You used your 3 free hints. Watch a short video to recharge +3 free hints, or upgrade to Pro for unlimited hints."
                            }
                        } else {
                            if (isEs) {
                                "Has usado tus pistas gratuitas de la versión Free. En la versión Pro tienes pistas ilimitadas."
                            } else {
                                "You used your free hints. Upgrade to Pro for unlimited hints."
                            }
                        }
                    )
                    hintAdError?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                if (canWatchForHints) {
                    Button(
                        enabled = !hintAdBusy,
                        onClick = {
                            val launcher = rewardedHintLauncher
                            if (launcher != null) {
                                hintAdBusy = true
                                hintAdError = null
                                launcher.showAd(
                                    {
                                        hintAdBusy = false
                                        showHintProPrompt = false
                                        onGrantHints(3)
                                    },
                                    { err ->
                                        hintAdBusy = false
                                        hintAdError = err
                                    }
                                )
                            } else {
                                showHintProPrompt = false
                                showBlockingAd?.invoke()
                                onGrantHints(3)
                            }
                        }
                    ) {
                        Text(
                            if (hintAdBusy) {
                                if (isEs) "Cargando vídeo..." else "Loading video..."
                            } else {
                                if (isEs) "Ver vídeo (+3 pistas)" else "Watch video (+3 hints)"
                            }
                        )
                    }
                } else {
                    Button(onClick = { showHintProPrompt = false }) {
                        Text(if (isEs) "Entendido" else "OK")
                    }
                }
            },
            dismissButton = if (canWatchForHints) {
                {
                    TextButton(
                        enabled = !hintAdBusy,
                        onClick = { showHintProPrompt = false }
                    ) {
                        Text(if (isEs) "Cerrar" else "Close")
                    }
                }
            } else {
                null
            }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text(strings.exitPuzzleTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.exitPuzzleBody) },
            confirmButton = {
                Button(onClick = { showExitConfirm = false }) {
                    Text(strings.stayPlayingBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { performExitPuzzle() }) {
                    Text(strings.exitBtn, color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }

    if (isCompleted) {
        val storyText = painting.story.ifBlank { painting.description }
        var showTimelapse by remember { mutableStateOf(false) }
        val orderIds = remember(pieces.size) {
            if (placementHistory.isNotEmpty()) placementHistory.toList() else pieces.map { it.id }
        }
        var timelapseCount by remember { mutableIntStateOf(orderIds.size) }

        LaunchedEffect(showTimelapse) {
            if (showTimelapse) {
                timelapseCount = 0
                val delayMs = (4200L / orderIds.size.coerceAtLeast(1)).coerceIn(15L, 140L)
                for (i in 1..orderIds.size) {
                    delay(delayMs)
                    timelapseCount = i
                }
            }
        }

        val lockButtonsForPhoneAd = requiresPhoneAdUnlock && phoneUnlockPending && !isPro
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(
                    if (lockButtonsForPhoneAd) {
                        "🔒 ${strings.completedTitle}"
                    } else {
                        strings.completedTitle
                    }
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (requiresPhoneAdUnlock) {
                        DesktopPhoneUnlockCard(
                            session = phoneUnlockSession ?: activePairSession,
                            puzzleTitle = painting.title,
                            isPro = isPro,
                            unlocked = !phoneUnlockPending,
                            errorMessage = phoneUnlockError,
                            onRequestNewQr = {
                                phoneUnlockSession = null
                                phoneUnlockRequestTrigger += 1
                            }
                        )
                    }
                    Text(
                        "Has completado \"${painting.title}\" (${pieces.size} piezas) en ${formatTime(elapsedSeconds)}.",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "${painting.artist} · ${painting.year} · ${painting.museum}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (dailyDateKey != null) {
                        Surface(
                            color = Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "🏆 ${strings.dailyHeroTitle} · 🔥 ${strings.streakLabel}: $localDailyStreak",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E)
                                )
                                dailyScoreResult?.rank?.let { r ->
                                    Text(
                                        text = "Puesto mundial hoy: #$r",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF78350F)
                                    )
                                }
                                dailyScoreResult?.leaderboard?.take(5)?.forEachIndexed { idx, entry ->
                                    Text(
                                        text = "#${idx + 1} ${entry.playerName} — ${formatTime(entry.elapsedSeconds)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF78350F)
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(onClick = { showTimelapse = !showTimelapse }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(strings.watchTimelapseBtn)
                        }
                    }

                    if (showTimelapse) {
                        val shownSet = remember(timelapseCount, orderIds) {
                            orderIds.take(timelapseCount).toSet()
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = boardTheme.boardSurfaceColor,
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(175.dp)
                                    .padding(6.dp)
                            ) {
                                val s = min(size.width / boardWidth, size.height / boardHeight)
                                val ox = (size.width - boardWidth * s) / 2f
                                val oy = (size.height - boardHeight * s) / 2f
                                withTransform({
                                    translate(left = ox, top = oy)
                                    scale(scaleX = s, scaleY = s, pivot = Offset.Zero)
                                }) {
                                    drawRect(boardTheme.frameColor.copy(alpha = 0.35f), Offset.Zero, Size(boardWidth, boardHeight))
                                    for (p in pieces) {
                                        if (p.id !in shownSet) continue
                                        val path = piecePaths[p.id] ?: continue
                                        withTransform({
                                            translate(left = p.col * cellW, top = p.row * cellH)
                                        }) {
                                            clipPath(path) {
                                                drawImage(
                                                    image = imageBitmap,
                                                    srcOffset = cropSrcOffset,
                                                    srcSize = cropSrcSize,
                                                    dstOffset = IntOffset((-p.col * cellW).roundToInt(), (-p.row * cellH).roundToInt()),
                                                    dstSize = IntSize(boardWidth.roundToInt(), boardHeight.roundToInt())
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (storyText.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Historia de la obra (${painting.style})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = storyText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !lockButtonsForPhoneAd,
                    onClick = {
                        if (lockButtonsForPhoneAd) return@Button
                        if (!isPro) showInterstitialAd?.invoke()
                        onBack()
                    }
                ) {
                    Text(if (lockButtonsForPhoneAd) "Ver anuncio para desbloquear" else strings.chooseAnotherBtn)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !lockButtonsForPhoneAd,
                    onClick = {
                        if (lockButtonsForPhoneAd) return@TextButton
                        if (!isPro) showInterstitialAd?.invoke()
                        elapsedSeconds = 0
                        placementHistory.clear()
                        edgeFrameCelebrated = false
                        pieces = PuzzleEngine.generatePieces(
                            difficulty,
                            enableRotation = enableRotation,
                            seed = puzzleSeed ?: kotlin.random.Random.nextInt()
                        )
                    }
                ) {
                    Text(strings.playAgainBtn)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PieceTrayPanel(
    pieces: List<PuzzlePiece>,
    trayFilter: TrayFilter,
    selectedPack: Int,
    selectedBox: Int,
    totalPacks: Int,
    piecePaths: Map<Int, Path>,
    imageBitmap: ImageBitmap,
    cropSrcOffset: IntOffset,
    cropSrcSize: IntSize,
    boardWidth: Float,
    boardHeight: Float,
    cellW: Float,
    cellH: Float,
    isSidePanel: Boolean,
    compact: Boolean = false,
    allowMultiSelect: Boolean = true,
    isDropHovered: Boolean = false,
    selectedTrayPieceIds: Set<Int> = emptySet(),
    isWindowSelectMode: Boolean = false,
    externalItemBounds: MutableMap<Int, Rect>? = null,
    onSelectedTrayPieceIdsChange: (Set<Int>) -> Unit = {},
    onWindowSelectModeChange: (Boolean) -> Unit = {},
    onReleaseSelectedTrayPieces: () -> Unit = {},
    panelModifier: Modifier = Modifier,
    onPanelDrag: (Offset) -> Unit = {},
    onFilterChange: (TrayFilter) -> Unit,
    onPackChange: (Int) -> Unit,
    onBoxChange: (Int) -> Unit,
    onScatterGroup: () -> Unit,
    onPickPiece: (Int) -> Unit,
    onTrayDragStart: (PuzzlePiece, Offset) -> Unit,
    onTrayDragMove: (Offset) -> Unit,
    onTrayDragEnd: () -> Unit,
    onTrayDragCancel: () -> Unit,
    onHideTray: () -> Unit
) {
    val trayPieces = remember(pieces, trayFilter, selectedPack, selectedBox) {
        pieces.filter { p ->
            p.inTray && when (trayFilter) {
                TrayFilter.ALL -> true
                TrayFilter.EDGES -> p.boxIndex == 0
                TrayFilter.PACK -> p.packIndex == selectedPack
                TrayFilter.BOX -> p.boxIndex == selectedBox
            }
        }
    }

    val filterRowState = rememberLazyListState()
    val trayRowState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    val scrollScope = rememberCoroutineScope()

    val currentOnPanelDrag by rememberUpdatedState(onPanelDrag)
    val strings = LocalAppStrings.current

    Surface(
        color = if (isDropHovered) MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
            else MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shape = if (isSidePanel) RoundedCornerShape(16.dp) else RoundedCornerShape(0.dp),
        tonalElevation = 8.dp,
        shadowElevation = if (isSidePanel) 12.dp else 0.dp,
        border = BorderStroke(
            width = if (isDropHovered) 2.5.dp else 1.2.dp,
            color = if (isDropHovered) MaterialTheme.colorScheme.secondary else Color(0xFF94A3B8)
        ),
        modifier = panelModifier.then(
            when {
                isSidePanel && compact -> Modifier.widthIn(min = 200.dp, max = 270.dp).heightIn(max = 176.dp)
                isSidePanel -> Modifier.widthIn(min = 280.dp, max = 420.dp).heightIn(max = 220.dp)
                else -> Modifier.fillMaxWidth()
            }
        )
    ) {
        Column(modifier = Modifier.padding(vertical = if (compact) 3.dp else if (isSidePanel) 6.dp else 4.dp)) {
            if (isSidePanel) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                currentOnPanelDrag(dragAmount)
                            }
                        }
                        .padding(horizontal = if (compact) 6.dp else 10.dp, vertical = if (compact) 1.dp else 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DragIndicator,
                        contentDescription = strings.dragBoxHint,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(if (compact) 14.dp else 18.dp)
                    )
                    if (trayPieces.isNotEmpty()) {
                        TrayGroupPill(
                            label = strings.dumpAllBtn,
                            selected = false,
                            compact = compact,
                            onClick = onScatterGroup
                        )
                    }
                    Text(
                        text = when (trayFilter) {
                            TrayFilter.ALL -> "${strings.viewAllLabel} (${trayPieces.size})"
                            TrayFilter.EDGES -> "${strings.edgesLabel} (${trayPieces.size})"
                            TrayFilter.PACK -> "Paquete ${selectedPack + 1} (${trayPieces.size})"
                            TrayFilter.BOX -> "Caja $selectedBox (${trayPieces.size})"
                        },
                        style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (trayPieces.isNotEmpty() && allowMultiSelect) {
                        TrayGroupPill(
                            label = if (isWindowSelectMode) "Ventana ✓" else "Ventana",
                            selected = isWindowSelectMode,
                            compact = compact,
                            onClick = { onWindowSelectModeChange(!isWindowSelectMode) }
                        )
                        if (selectedTrayPieceIds.isNotEmpty()) {
                            TrayGroupPill(
                                label = "Sacar (${selectedTrayPieceIds.size})",
                                selected = true,
                                compact = compact,
                                onClick = onReleaseSelectedTrayPieces
                            )
                        }
                    }
                    IconButton(
                        onClick = onHideTray,
                        modifier = Modifier.size(if (compact) 22.dp else 28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = strings.closeBoxDesc
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 6.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LazyRow(
                        state = filterRowState,
                        modifier = Modifier
                            .weight(1f)
                            .horizontalWheelScroll(filterRowState, scrollScope),
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (trayPieces.isNotEmpty()) {
                            item {
                                TrayGroupPill(
                                    label = strings.dumpAllBtn,
                                    selected = false,
                                    compact = compact,
                                    onClick = onScatterGroup
                                )
                            }
                        }
                        item {
                            TrayGroupPill(
                                label = if (compact) "Ver (${pieces.count { it.inTray }})" else "Todas (${pieces.count { it.inTray }})",
                                selected = trayFilter == TrayFilter.ALL,
                                compact = compact,
                                onClick = { onFilterChange(TrayFilter.ALL) }
                            )
                        }
                        item {
                            val ec = pieces.count { it.inTray && it.boxIndex == 0 }
                            TrayGroupPill(
                                label = if (compact) "${strings.edgesLabel}·$ec" else "${strings.edgesLabel} ($ec)",
                                selected = trayFilter == TrayFilter.EDGES,
                                compact = compact,
                                onClick = { onFilterChange(TrayFilter.EDGES) }
                            )
                        }
                        if (totalPacks > 1) {
                            items((0 until totalPacks).toList()) { packIdx ->
                                val remainingInPack = pieces.count { it.inTray && it.packIndex == packIdx }
                                TrayGroupPill(
                                    label = "P${packIdx + 1} ($remainingInPack)",
                                    selected = trayFilter == TrayFilter.PACK && selectedPack == packIdx,
                                    compact = compact,
                                    onClick = {
                                        onFilterChange(TrayFilter.PACK)
                                        onPackChange(packIdx)
                                    }
                                )
                            }
                        }
                        items((1..5).toList()) { boxNum ->
                            val boxCount = pieces.count { it.inTray && it.boxIndex == boxNum }
                            TrayGroupPill(
                                label = when {
                                    compact && boxCount > 0 -> "$boxNum·$boxCount"
                                    compact -> "$boxNum"
                                    boxCount > 0 -> "Caja $boxNum ($boxCount)"
                                    else -> "Caja $boxNum"
                                },
                                selected = trayFilter == TrayFilter.BOX && selectedBox == boxNum,
                                compact = compact,
                                onClick = {
                                    onBoxChange(boxNum)
                                    onFilterChange(TrayFilter.BOX)
                                }
                            )
                        }
                    }
                    IconButton(onClick = onHideTray, modifier = Modifier.size(if (compact) 24.dp else 30.dp)) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Ocultar barra de piezas",
                            modifier = Modifier.size(if (compact) 16.dp else 20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(if (isSidePanel) 5.dp else 3.dp))

            if (trayPieces.isEmpty()) {
                val emptyBoxName = when (trayFilter) {
                    TrayFilter.EDGES -> "Bordes"
                    TrayFilter.BOX -> "la Caja $selectedBox"
                    TrayFilter.ALL -> "las cajas"
                    TrayFilter.PACK -> "este paquete"
                }
                Box(
                    modifier = if (isSidePanel) Modifier.fillMaxSize().padding(12.dp) else Modifier.fillMaxWidth().height(42.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isDropHovered) {
                            "Suelta aquí para guardar en $emptyBoxName"
                        } else {
                            "Caja vacía — arrastra fichas del tablero aquí para guardarlas en $emptyBoxName"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDropHovered) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (isSidePanel) {
                val trayItemBounds = externalItemBounds ?: remember { mutableStateMapOf<Int, Rect>() }
                var gridRootPos by remember { mutableStateOf(Offset.Zero) }
                var traySelStart by remember { mutableStateOf<Offset?>(null) }
                var traySelEnd by remember { mutableStateOf<Offset?>(null) }
                val visibleTrayIds = remember(trayPieces) { trayPieces.map { it.id }.toSet() }
                val currentWindowSelect by rememberUpdatedState(isWindowSelectMode)
                val currentVisibleIds by rememberUpdatedState(visibleTrayIds)
                val currentAllowTrayMultiSelect by rememberUpdatedState(allowMultiSelect)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onGloballyPositioned { gridRootPos = it.positionInRoot() }
                        .pointerInput(allowMultiSelect, isWindowSelectMode, trayPieces) {
                            awaitPointerEventScope {
                                val slop = viewConfiguration.touchSlop
                                while (true) {
                                    val downEvent = awaitPointerEvent(PointerEventPass.Initial)
                                    val downChange = downEvent.changes.firstOrNull {
                                        downEvent.type == PointerEventType.Press && it.pressed
                                    } ?: continue
                                    if (!currentAllowTrayMultiSelect) {
                                        continue
                                    }
                                    if (!currentWindowSelect && downChange.type != PointerType.Mouse) {
                                        continue
                                    }

                                    val startLocal = downChange.position
                                    val startRoot = gridRootPos + startLocal
                                    val hitCore = if (currentWindowSelect) {
                                        null
                                    } else {
                                        trayItemBounds.entries.firstOrNull { (id, r) ->
                                            id in currentVisibleIds && r.deflate(r.width * 0.22f).contains(startRoot)
                                        }
                                    }
                                    if (!currentWindowSelect && hitCore != null) {
                                        continue
                                    }

                                    var endLocal = startLocal
                                    var drawingMarquee = currentWindowSelect
                                    if (currentWindowSelect) {
                                        traySelStart = startLocal
                                        traySelEnd = startLocal
                                        downChange.consume()
                                    }

                                    while (true) {
                                        val moveEvent = awaitPointerEvent(PointerEventPass.Initial)
                                        val ptr = moveEvent.changes.firstOrNull { it.id == downChange.id }
                                            ?: moveEvent.changes.firstOrNull()
                                            ?: break
                                        if (!ptr.pressed) {
                                            if (drawingMarquee) ptr.consume()
                                            break
                                        }
                                        endLocal = ptr.position
                                        val dist = (endLocal - startLocal).getDistance()
                                        if (!drawingMarquee && dist > slop) {
                                            drawingMarquee = true
                                            traySelStart = startLocal
                                        }
                                        if (drawingMarquee) {
                                            ptr.consume()
                                            traySelEnd = endLocal
                                            val rMinX = min(startLocal.x, endLocal.x) + gridRootPos.x
                                            val rMaxX = kotlin.math.max(startLocal.x, endLocal.x) + gridRootPos.x
                                            val rMinY = min(startLocal.y, endLocal.y) + gridRootPos.y
                                            val rMaxY = kotlin.math.max(startLocal.y, endLocal.y) + gridRootPos.y
                                            val selRoot = Rect(rMinX, rMinY, rMaxX, rMaxY)
                                            onSelectedTrayPieceIdsChange(
                                                trayItemBounds.entries
                                                    .filter { (id, b) -> id in currentVisibleIds && b.overlaps(selRoot) }
                                                    .map { it.key }
                                                    .toSet()
                                            )
                                        }
                                    }

                                    if (drawingMarquee) {
                                        traySelStart = null
                                        traySelEnd = null
                                        if (currentWindowSelect) onWindowSelectModeChange(false)
                                    } else if (currentWindowSelect) {
                                        onSelectedTrayPieceIdsChange(emptySet())
                                    }
                                }
                            }
                        }
                ) {
                    val showVertScrollbar = gridState.canScrollForward || gridState.canScrollBackward
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Adaptive(minSize = if (compact) 42.dp else 58.dp),
                        contentPadding = PaddingValues(
                            start = if (compact) 6.dp else 8.dp,
                            end = if (showVertScrollbar) 12.dp else if (compact) 6.dp else 8.dp,
                            top = if (compact) 4.dp else 6.dp,
                            bottom = if (compact) 4.dp else 6.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp),
                        verticalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        gridItems(trayPieces, key = { it.id }) { piece ->
                            TrayPieceItem(
                                piece = piece,
                                path = piecePaths[piece.id],
                                imageBitmap = imageBitmap,
                                cropSrcOffset = cropSrcOffset,
                                cropSrcSize = cropSrcSize,
                                boardWidth = boardWidth,
                                boardHeight = boardHeight,
                                cellW = cellW,
                                cellH = cellH,
                                isSidePanel = true,
                                compact = compact,
                                allowAnyDragDirection = trayPieces.size <= 12,
                                isSelected = allowMultiSelect && piece.id in selectedTrayPieceIds,
                                blockDrag = allowMultiSelect && isWindowSelectMode,
                                onBoundsChanged = { bounds -> trayItemBounds[piece.id] = bounds },
                                onDisposeBounds = { trayItemBounds.remove(piece.id) },
                                onClick = {
                                    if (allowMultiSelect && selectedTrayPieceIds.isNotEmpty()) {
                                        onSelectedTrayPieceIdsChange(
                                            if (piece.id in selectedTrayPieceIds) selectedTrayPieceIds - piece.id
                                            else selectedTrayPieceIds + piece.id
                                        )
                                    } else {
                                        onPickPiece(piece.id)
                                    }
                                },
                                onDragStart = { rootPos -> onTrayDragStart(piece, rootPos) },
                                onDragMove = onTrayDragMove,
                                onDragEnd = onTrayDragEnd,
                                onDragCancel = onTrayDragCancel
                            )
                        }
                    }

                    if (showVertScrollbar) {
                        val layoutInfo = gridState.layoutInfo
                        val totalItems = layoutInfo.totalItemsCount.coerceAtLeast(1)
                        val visibleItems = layoutInfo.visibleItemsInfo.size.coerceAtLeast(1)
                        val firstIdx = gridState.firstVisibleItemIndex.coerceIn(0, (totalItems - 1).coerceAtLeast(0))
                        val thumbFrac = (visibleItems.toFloat() / totalItems.toFloat()).coerceIn(0.18f, 0.92f)
                        val maxStartFrac = (1f - thumbFrac).coerceAtLeast(0.001f)
                        val scrollFrac = if (totalItems > visibleItems) {
                            (firstIdx.toFloat() / (totalItems - visibleItems).toFloat()).coerceIn(0f, 1f) * maxStartFrac
                        } else 0f
                        Canvas(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .width(6.dp)
                                .padding(vertical = 4.dp, horizontal = 1.dp)
                        ) {
                            drawRoundRect(
                                color = Color(0xFF94A3B8).copy(alpha = 0.25f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
                            )
                            val thumbH = size.height * thumbFrac
                            val thumbY = size.height * scrollFrac
                            drawRoundRect(
                                color = Color(0xFF0284C7).copy(alpha = 0.72f),
                                topLeft = Offset(0f, thumbY),
                                size = Size(size.width, thumbH),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
                            )
                        }
                    }

                    val sStart = traySelStart
                    val sEnd = traySelEnd
                    if (sStart != null && sEnd != null) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val left = min(sStart.x, sEnd.x)
                            val top = min(sStart.y, sEnd.y)
                            val rectW = abs(sEnd.x - sStart.x)
                            val rectH = abs(sEnd.y - sStart.y)
                            drawRect(
                                color = Color(0xFF0EA5E9).copy(alpha = 0.22f),
                                topLeft = Offset(left, top),
                                size = Size(rectW, rectH)
                            )
                            drawRect(
                                color = Color(0xFF0284C7),
                                topLeft = Offset(left, top),
                                size = Size(rectW, rectH),
                                style = Stroke(width = 2.2f)
                            )
                        }
                    }
                }
            } else {
                LazyRow(
                    state = trayRowState,
                    contentPadding = PaddingValues(horizontal = if (compact) 6.dp else 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 4.dp),
                    modifier = Modifier
                        .height(if (compact) 42.dp else 52.dp)
                        .horizontalWheelScroll(trayRowState, scrollScope)
                ) {
                    items(trayPieces, key = { it.id }) { piece ->
                        TrayPieceItem(
                            piece = piece,
                            path = piecePaths[piece.id],
                            imageBitmap = imageBitmap,
                            cropSrcOffset = cropSrcOffset,
                            cropSrcSize = cropSrcSize,
                            boardWidth = boardWidth,
                            boardHeight = boardHeight,
                            cellW = cellW,
                            cellH = cellH,
                            isSidePanel = false,
                            compact = compact,
                            allowAnyDragDirection = false,
                            onBoundsChanged = { bounds -> externalItemBounds?.set(piece.id, bounds) },
                            onDisposeBounds = { externalItemBounds?.remove(piece.id) },
                            onClick = { onPickPiece(piece.id) },
                            onDragStart = { rootPos -> onTrayDragStart(piece, rootPos) },
                            onDragMove = onTrayDragMove,
                            onDragEnd = onTrayDragEnd,
                            onDragCancel = onTrayDragCancel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrayGroupPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDropHovered: Boolean = false,
    compact: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(if (compact) 6.dp else 8.dp),
        color = when {
            isDropHovered -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
            selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
        },
        border = BorderStroke(
            width = if (isDropHovered) 2.dp else 1.dp,
            color = when {
                isDropHovered -> MaterialTheme.colorScheme.secondary
                selected -> MaterialTheme.colorScheme.primary
                else -> Color(0xFFCBD5E1)
            }
        ),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = if (compact) 10.sp else 11.sp,
            fontWeight = if (selected || isDropHovered) FontWeight.Bold else FontWeight.Medium,
            color = when {
                isDropHovered -> MaterialTheme.colorScheme.secondary
                selected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            },
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
                horizontal = if (compact) 5.dp else 8.dp,
                vertical = if (compact) 3.dp else 5.dp
            )
        )
    }
}

private fun Modifier.horizontalWheelScroll(
    listState: LazyListState,
    scope: CoroutineScope
): Modifier = pointerInput(listState) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            if (event.type == PointerEventType.Scroll) {
                val delta = event.changes.firstOrNull()?.scrollDelta ?: Offset.Zero
                val move = (if (delta.y != 0f) delta.y else delta.x) * 56f
                if (move != 0f) {
                    scope.launch { listState.scrollBy(move) }
                    event.changes.forEach { it.consume() }
                }
            }
        }
    }
}

@Composable
private fun TrayPieceItem(
    piece: PuzzlePiece,
    path: Path?,
    imageBitmap: ImageBitmap,
    cropSrcOffset: IntOffset,
    cropSrcSize: IntSize,
    boardWidth: Float,
    boardHeight: Float,
    cellW: Float,
    cellH: Float,
    isSidePanel: Boolean,
    compact: Boolean = false,
    allowAnyDragDirection: Boolean = false,
    isSelected: Boolean = false,
    blockDrag: Boolean = false,
    onBoundsChanged: (Rect) -> Unit = {},
    onDisposeBounds: () -> Unit = {},
    onClick: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit
) {
    var itemRootPos by remember { mutableStateOf(Offset.Zero) }
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)
    val currentAllowAnyDrag by rememberUpdatedState(allowAnyDragDirection)
    val currentBlockDrag by rememberUpdatedState(blockDrag)
    val currentOnDisposeBounds by rememberUpdatedState(onDisposeBounds)

    DisposableEffect(piece.id) {
        onDispose { currentOnDisposeBounds() }
    }

    Box(
        modifier = Modifier
            .size(
                when {
                    isSidePanel && compact -> 42.dp
                    isSidePanel -> 58.dp
                    compact -> 40.dp
                    else -> 48.dp
                }
            )
            .clip(RoundedCornerShape(if (compact) 8.dp else 10.dp))
            .background(if (isSelected) Color(0xFF0EA5E9).copy(alpha = 0.20f) else Color.Transparent)
            .onGloballyPositioned {
                itemRootPos = it.positionInRoot()
                onBoundsChanged(it.boundsInRoot())
            }
            .pointerInput(piece.id, isSidePanel) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (currentBlockDrag) return@awaitEachGesture
                    val isTouchInput = down.type != PointerType.Mouse
                    val touchSlop = viewConfiguration.touchSlop
                    var totalDx = 0f
                    var totalDy = 0f
                    var draggingOut = false
                    var cancelled = false

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                            ?: event.changes.firstOrNull()
                            ?: break
                        if (!change.pressed) {
                            break
                        }
                        if (change.isConsumed && !draggingOut) {
                            cancelled = true
                            break
                        }
                        val delta = change.positionChange()
                        totalDx += delta.x
                        totalDy += delta.y

                        if (!draggingOut) {
                            val dist = abs(totalDx) + abs(totalDy)
                            if (dist > touchSlop) {
                                val towardsBoard = if (isSidePanel) {
                                    if (isTouchInput) {
                                        abs(totalDx) > abs(totalDy) * 1.15f
                                    } else {
                                        currentAllowAnyDrag || totalDy < 0f || abs(totalDx) > abs(totalDy) * 0.60f
                                    }
                                } else {
                                    totalDy < 0f && abs(totalDy) > abs(totalDx) * 0.85f
                                }
                                if (towardsBoard) {
                                    draggingOut = true
                                    change.consume()
                                    currentOnDragStart(itemRootPos + change.position)
                                } else {
                                    cancelled = true
                                    break
                                }
                            }
                        } else {
                            change.consume()
                            currentOnDragMove(itemRootPos + change.position)
                        }
                    }

                    if (draggingOut) {
                        currentOnDragEnd()
                    } else if (!cancelled && (abs(totalDx) + abs(totalDy)) <= touchSlop) {
                        currentOnClick()
                    } else {
                        currentOnDragCancel()
                    }
                }
            }
    ) {
        if (path != null) {
            Canvas(modifier = Modifier.fillMaxSize().padding(1.dp)) {
                val padFactor = 1.44f
                val scale = min(
                    size.width / (cellW * padFactor),
                    size.height / (cellH * padFactor)
                )
                val offsetX = (size.width - cellW * scale) / 2f
                val offsetY = (size.height - cellH * scale) / 2f
                withTransform({
                    translate(left = offsetX, top = offsetY)
                    scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
                    if (piece.rotation != 0) {
                        rotate(
                            degrees = piece.rotation.toFloat(),
                            pivot = Offset(cellW / 2f, cellH / 2f)
                        )
                    }
                }) {
                    drawRealisticJigsawPiece(
                        piece = piece,
                        path = path,
                        imageBitmap = imageBitmap,
                        cropSrcOffset = cropSrcOffset,
                        cropSrcSize = cropSrcSize,
                        boardWidth = boardWidth,
                        boardHeight = boardHeight,
                        cellW = cellW,
                        cellH = cellH,
                        isPlaced = false,
                        isActive = isSelected
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawRealisticJigsawPiece(
    piece: PuzzlePiece,
    path: Path,
    imageBitmap: ImageBitmap,
    cropSrcOffset: IntOffset,
    cropSrcSize: IntSize,
    boardWidth: Float,
    boardHeight: Float,
    cellW: Float,
    cellH: Float,
    isPlaced: Boolean,
    isActive: Boolean,
    useHighQuality: Boolean = false,
    isDragging: Boolean = false,
    selectionPulse: Float = 0f
) {
    val unit = min(cellW, cellH).coerceAtLeast(16f)

    // 1. Sombra 3D realista con elevación extra al seleccionar o arrastrar + grosor de cartón
    if (!isPlaced) {
        val baseShadow = unit * when {
            isDragging -> 0.115f
            isActive -> 0.080f
            else -> 0.052f
        }
        // Sombra ambiental difusa
        withTransform({
            translate(left = baseShadow * 1.25f, top = baseShadow * 1.35f)
        }) {
            drawPath(
                path = path,
                color = Color.Black.copy(alpha = if (isDragging) 0.18f else if (isActive) 0.15f else 0.12f)
            )
        }
        // Sombra proyectada principal
        withTransform({
            translate(left = baseShadow * 0.72f, top = baseShadow * 0.85f)
        }) {
            drawPath(
                path = path,
                color = Color.Black.copy(alpha = if (isDragging) 0.34f else if (isActive) 0.28f else 0.24f)
            )
        }
        // Grosor físico del borde de cartón 3D (extruded rim)
        val thickness = (unit * 0.028f).coerceIn(1.8f, 3.6f)
        withTransform({
            translate(left = thickness * 0.85f, top = thickness)
        }) {
            drawPath(
                path = path,
                color = Color(0xFF1E293B).copy(alpha = 0.78f)
            )
        }
    }

    // 2. Imagen recortada + biselado 3D interior (luz arriba-izquierda, sombra abajo-derecha) y brillo sutil
    clipPath(path) {
        drawImage(
            image = imageBitmap,
            srcOffset = cropSrcOffset,
            srcSize = cropSrcSize,
            dstOffset = IntOffset(
                (-piece.col * cellW).roundToInt(),
                (-piece.row * cellH).roundToInt()
            ),
            dstSize = IntSize(boardWidth.roundToInt(), boardHeight.roundToInt()),
            filterQuality = if (useHighQuality) FilterQuality.Medium else FilterQuality.Low
        )

        val bevelShift = (unit * if (isPlaced) 0.014f else 0.022f).coerceIn(1.1f, 2.8f)
        val bevelStroke = (unit * if (isPlaced) 0.020f else 0.036f).coerceIn(1.4f, 4.0f)

        // Bisel iluminado superior-izquierdo
        withTransform({
            translate(left = bevelShift, top = bevelShift)
        }) {
            drawPath(
                path = path,
                color = Color.White.copy(alpha = if (isPlaced) 0.16f else if (isActive) 0.56f else 0.44f),
                style = Stroke(width = bevelStroke)
            )
        }
        // Bisel sombreado inferior-derecho
        withTransform({
            translate(left = -bevelShift, top = -bevelShift)
        }) {
            drawPath(
                path = path,
                color = Color.Black.copy(alpha = if (isPlaced) 0.20f else 0.40f),
                style = Stroke(width = bevelStroke)
            )
        }
        // Brillo diagonal satinado sutil para sensación de pieza física
        if (!isPlaced) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDragging) 0.16f else 0.10f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.10f)
                    ),
                    start = Offset(-cellW * 0.2f, -cellH * 0.2f),
                    end = Offset(cellW * 1.2f, cellH * 1.2f)
                ),
                topLeft = Offset(-cellW * 0.35f, -cellH * 0.35f),
                size = Size(cellW * 1.7f, cellH * 1.7f)
            )
        }
    }

    // 3. Contorno fino + halo animado en ficha seleccionada o arrastrada
    if (isActive) {
        val pulse = selectionPulse.coerceIn(0f, 1f)
        val glowWidth = (unit * (0.045f + 0.025f * pulse)).coerceIn(3.2f, 7.0f)
        val coreWidth = (unit * 0.024f).coerceIn(1.8f, 3.2f)
        // Halo exterior suave pulsante
        drawPath(
            path = path,
            color = Color(0xFF38BDF8).copy(alpha = 0.32f + 0.34f * pulse),
            style = Stroke(width = glowWidth)
        )
        // Borde principal luminoso
        drawPath(
            path = path,
            color = if (isDragging) Color(0xFFFDE047).copy(alpha = 0.95f) else Color(0xFF7DD3FC).copy(alpha = 0.95f),
            style = Stroke(width = coreWidth)
        )
    } else if (!isPlaced) {
        drawPath(
            path = path,
            color = Color.Black.copy(alpha = 0.36f),
            style = Stroke(width = 1.2f)
        )
        drawPath(
            path = path,
            color = Color.White.copy(alpha = 0.34f),
            style = Stroke(width = 0.75f)
        )
    }
}

private fun parseCoopHexColor(hex: String): Color {
    val clean = hex.trim().removePrefix("#")
    val value = clean.toLongOrNull(16) ?: return Color(0xFF0EA5E9)
    return if (clean.length <= 6) Color((0xFF000000L or value)) else Color(value)
}

private fun formatTime(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    val mStr = if (mins < 10) "0$mins" else "$mins"
    val sStr = if (secs < 10) "0$secs" else "$secs"
    return "$mStr:$sStr"
}
