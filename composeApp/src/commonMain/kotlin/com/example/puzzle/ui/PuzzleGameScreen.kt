package com.example.puzzle.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.puzzle.LocalFullscreenController
import com.example.puzzle.LocalShowInterstitialAd
import com.example.puzzle.data.CustomPhotoStore
import com.example.puzzle.data.MuseumRepository
import com.example.puzzle.engine.JigsawPathGenerator
import com.example.puzzle.engine.PuzzleEngine
import com.example.puzzle.model.BoardTheme
import com.example.puzzle.model.DefaultBoardThemes
import com.example.puzzle.model.DifficultyLevel
import com.example.puzzle.model.Painting
import com.example.puzzle.model.PuzzlePiece
import com.example.puzzle.model.TrayFilter
import com.example.puzzle.storage.SavedPuzzleGame
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.imageResource
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun PuzzleGameScreen(
    painting: Painting,
    difficulty: DifficultyLevel,
    initialTheme: BoardTheme,
    initialShowGhost: Boolean,
    enableRotation: Boolean = true,
    initialPieces: List<PuzzlePiece>? = null,
    initialElapsedSeconds: Int = 0,
    isPro: Boolean = false,
    hintsRemaining: Int,
    onConsumeHint: () -> Boolean,
    onSaveGame: (SavedPuzzleGame) -> Unit,
    onClearSavedGame: () -> Unit,
    onBack: () -> Unit
) {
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
            remoteImage = loaded
            if (loaded == null) remoteFailed = true
        }
    }

    val imageBitmap = localImage ?: customImage ?: remoteImage
    if (imageBitmap == null) {
        Scaffold(
            topBar = {
                val filterRowState = rememberLazyListState()
    val trayRowState = rememberLazyListState()
    val scrollScope = rememberCoroutineScope()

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
    var showGhost by remember { mutableStateOf(initialShowGhost) }
    var showThemeMenu by remember { mutableStateOf(false) }

    val boardWidth = 1000f
    val boardHeight = remember(imageBitmap) {
        (1000f * imageBitmap.height.toFloat() / imageBitmap.width.toFloat()).coerceIn(500f, 1600f)
    }
    val cellW = boardWidth / difficulty.cols
    val cellH = boardHeight / difficulty.rows

    var pieces by remember(painting.id, difficulty.id, initialPieces) {
        mutableStateOf(initialPieces ?: PuzzleEngine.generatePieces(difficulty, enableRotation = enableRotation))
    }

    // Pre-build jigsaw paths once per puzzle configuration for smooth 60fps even with 1000 pieces
    val piecePaths: Map<Int, Path> = remember(pieces.size, difficulty.id, boardHeight) {
        pieces.associate { piece ->
            piece.id to JigsawPathGenerator.buildPiecePath(piece, cellW, cellH)
        }
    }

    var trayFilter by remember { mutableStateOf(TrayFilter.ALL) }
    var selectedPack by remember { mutableIntStateOf(0) }
    var isTrayVisible by remember { mutableStateOf(true) }
    val totalPacks = remember(pieces) {
        (pieces.maxOfOrNull { it.packIndex } ?: 0) + 1
    }

    var showHintProPrompt by remember { mutableStateOf(false) }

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
                    difficulty = difficulty,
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

    // Viewport pan & zoom
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var activeDragPieceId by remember { mutableStateOf<Int?>(null) }
    var selectedPieceId by remember { mutableStateOf<Int?>(null) }
    var longPressPieceId by remember { mutableStateOf<Int?>(null) }
    var dropCounter by remember { mutableIntStateOf(0) }

    // Fit board nicely when canvas size is first measured
    var didInitialFit by remember(painting.id, difficulty.id) { mutableStateOf(false) }
    LaunchedEffect(canvasSize) {
        if (!didInitialFit && canvasSize.width > 0 && canvasSize.height > 0) {
            val fitScale = min(
                (canvasSize.width * 0.98f) / boardWidth,
                (canvasSize.height * 0.98f) / boardHeight
            )
            zoom = fitScale.coerceIn(0.25f, 3.0f)
            panOffset = Offset(
                (canvasSize.width - boardWidth * zoom) / 2f,
                (canvasSize.height - boardHeight * zoom) / 2f
            )
            didInitialFit = true
        }
    }

    fun resetView() {
        if (canvasSize.width > 0 && canvasSize.height > 0) {
            val fitScale = min(
                (canvasSize.width * 0.98f) / boardWidth,
                (canvasSize.height * 0.98f) / boardHeight
            )
            zoom = fitScale.coerceIn(0.25f, 3.0f)
            panOffset = Offset(
                (canvasSize.width - boardWidth * zoom) / 2f,
                (canvasSize.height - boardHeight * zoom) / 2f
            )
        }
    }

    fun bringPieceToBoard(pieceId: Int) {
        val step = dropCounter++
        val offsetAngleX = ((step % 5) - 2) * (cellW * 0.45f)
        val offsetAngleY = (((step / 5) % 3) - 1) * (cellH * 0.45f)
        val centerWorldX = ((canvasSize.width / 2f - panOffset.x) / zoom - cellW / 2f + offsetAngleX)
            .coerceIn(-cellW * 1.5f, boardWidth + cellW * 0.5f)
        val centerWorldY = ((canvasSize.height / 2f - panOffset.y) / zoom - cellH / 2f + offsetAngleY)
            .coerceIn(-cellH * 1.5f, boardHeight + cellH * 0.5f)
        pieces = pieces.map { p ->
            if (p.id == pieceId) {
                p.copy(inTray = false, boardX = centerWorldX, boardY = centerWorldY)
            } else p
        }
        selectedPieceId = pieceId
    }

    fun rotatePiece(pieceId: Int) {
        pieces = pieces.map { p ->
            if (p.id == pieceId && !p.isPlaced) {
                val rotated = p.copy(rotation = (p.rotation + 90) % 360)
                if (PuzzleEngine.shouldSnap(rotated, cellW, cellH)) {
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
    }

    fun returnPieceToTray(pieceId: Int) {
        pieces = pieces.map { p ->
            if (p.id == pieceId && !p.isPlaced) {
                p.copy(inTray = true, boardX = 0f, boardY = 0f)
            } else p
        }
        if (selectedPieceId == pieceId) selectedPieceId = null
        if (longPressPieceId == pieceId) longPressPieceId = null
    }

    fun applyHint() {
        val nextUnplaced = pieces.firstOrNull { !it.isPlaced } ?: return
        pieces = pieces.map { p ->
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
    }

    val showInterstitialAd = LocalShowInterstitialAd.current

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (!isCompleted && pieces.isNotEmpty()) {
                                onSaveGame(
                                    SavedPuzzleGame(
                                        painting = painting,
                                        difficulty = difficulty,
                                        theme = boardTheme,
                                        showGhost = showGhost,
                                        elapsedSeconds = elapsedSeconds,
                                        pieces = pieces
                                    )
                                )
                            }
                            if (!isPro) showInterstitialAd?.invoke()
                            onBack()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = painting.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$placedCount / ${pieces.size} piezas · ${formatTime(elapsedSeconds)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Background theme selector
                        Box {
                            IconButton(onClick = { showThemeMenu = true }) {
                                Icon(Icons.Default.ColorLens, contentDescription = "Fondo")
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

                        // Ghost preview toggle
                        IconButton(onClick = { showGhost = !showGhost }) {
                            Icon(
                                imageVector = if (showGhost) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Guía visual"
                            )
                        }

                        // Hint button (unlimited in Pro, limited in Free)
                        TextButton(onClick = {
                            if (onConsumeHint()) {
                                applyHint()
                            } else {
                                showHintProPrompt = true
                            }
                        }) {
                            Icon(Icons.Default.Lightbulb, contentDescription = "Pista", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(if (isPro) "∞" else "$hintsRemaining", style = MaterialTheme.typography.labelMedium)
                        }

                        LocalFullscreenController.current?.let { fullscreen ->
                            IconButton(onClick = fullscreen.onToggle) {
                                Icon(
                                    imageVector = if (fullscreen.isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                    contentDescription = if (fullscreen.isFullscreen) "Salir de pantalla completa" else "Pantalla completa"
                                )
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { if (pieces.isEmpty()) 0f else placedCount.toFloat() / pieces.size },
                        modifier = Modifier.fillMaxWidth().height(3.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(boardTheme.backgroundColor)
        ) {
            val useSideTray = maxWidth >= 560.dp

            val boardArea: @Composable (Modifier) -> Unit = { boardModifier ->
                val currentPieces by rememberUpdatedState(pieces)
                val currentZoom by rememberUpdatedState(zoom)
                val currentPanOffset by rememberUpdatedState(panOffset)
                val currentCellW by rememberUpdatedState(cellW)
                val currentCellH by rememberUpdatedState(cellH)

                Box(
                    modifier = boardModifier
                        .onSizeChanged { canvasSize = it }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val firstDown = awaitFirstDown(requireUnconsumed = false)
                            val z = currentZoom
                            val pan = currentPanOffset
                            val cW = currentCellW
                            val cH = currentCellH
                            val worldX = (firstDown.position.x - pan.x) / z
                            val worldY = (firstDown.position.y - pan.y) / z

                            val hit = currentPieces.lastOrNull { p ->
                                !p.inTray && !p.isPlaced &&
                                    worldX >= p.boardX - cW * 0.25f &&
                                    worldX <= p.boardX + cW * 1.25f &&
                                    worldY >= p.boardY - cH * 0.25f &&
                                    worldY <= p.boardY + cH * 1.25f
                            }

                            var dragPieceId: Int? = hit?.id
                            if (hit != null) {
                                activeDragPieceId = hit.id
                                selectedPieceId = hit.id
                                pieces = currentPieces.filter { it.id != hit.id } + hit
                            } else {
                                activeDragPieceId = null
                            }

                            var totalDistance = 0f
                            val touchSlop = viewConfiguration.touchSlop
                            var longPressTriggered = false
                            val longPressTimeout = viewConfiguration.longPressTimeoutMillis

                            while (true) {
                                val event = if (dragPieceId != null && totalDistance <= touchSlop) {
                                    withTimeoutOrNull(longPressTimeout) { awaitPointerEvent() }
                                } else {
                                    awaitPointerEvent()
                                }
                                if (event == null) {
                                    // Long-press on piece without dragging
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
                                    dragPieceId = null
                                    activeDragPieceId = null
                                    val gestureZoom = event.calculateZoom()
                                    val gesturePan = event.calculatePan()
                                    val centroid = event.calculateCentroid(useCurrent = false)
                                    val oldZ = currentZoom
                                    val newZ = (oldZ * gestureZoom).coerceIn(0.25f, 4.5f)
                                    val factor = newZ / oldZ
                                    panOffset = centroid - (centroid - currentPanOffset) * factor + gesturePan
                                    zoom = newZ
                                    totalDistance = touchSlop + 1f
                                    event.changes.forEach { it.consume() }
                                } else {
                                    val change = pressedChanges.first()
                                    val delta = change.positionChange()
                                    totalDistance += delta.getDistance()

                                    val activeId = dragPieceId
                                    if (activeId != null) {
                                        if (totalDistance > touchSlop && delta != Offset.Zero) {
                                            val dxWorld = delta.x / currentZoom
                                            val dyWorld = delta.y / currentZoom
                                            pieces = currentPieces.map { p ->
                                                if (p.id == activeId) {
                                                    p.copy(boardX = p.boardX + dxWorld, boardY = p.boardY + dyWorld)
                                                } else p
                                            }
                                        }
                                        change.consume()
                                    } else if (totalDistance > touchSlop && delta != Offset.Zero) {
                                        panOffset = currentPanOffset + delta
                                        change.consume()
                                    }
                                }
                            }

                            val releasedId = dragPieceId
                            activeDragPieceId = null
                            if (!longPressTriggered && releasedId != null) {
                                if (totalDistance <= touchSlop) {
                                    rotatePiece(releasedId)
                                } else {
                                    pieces = currentPieces.map { p ->
                                        if (p.id == releasedId && PuzzleEngine.shouldSnap(p, currentCellW, currentCellH)) {
                                            p.copy(
                                                isPlaced = true,
                                                boardX = p.col * currentCellW,
                                                boardY = p.row * currentCellH
                                            )
                                        } else p
                                    }
                                }
                            } else if (!longPressTriggered && totalDistance <= touchSlop) {
                                selectedPieceId = null
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize().clipToBounds()) {
                    withTransform({
                        translate(left = panOffset.x, top = panOffset.y)
                        scale(scaleX = zoom, scaleY = zoom, pivot = Offset.Zero)
                    }) {
                        // Frame border
                        val framePad = 14f
                        drawRect(
                            color = boardTheme.frameColor,
                            topLeft = Offset(-framePad, -framePad),
                            size = Size(boardWidth + framePad * 2, boardHeight + framePad * 2)
                        )
                        // Board surface
                        drawRect(
                            color = boardTheme.boardSurfaceColor,
                            topLeft = Offset.Zero,
                            size = Size(boardWidth, boardHeight)
                        )

                        // Optional faint ghost image
                        if (showGhost) {
                            drawImage(
                                image = imageBitmap,
                                dstOffset = IntOffset.Zero,
                                dstSize = IntSize(boardWidth.roundToInt(), boardHeight.roundToInt()),
                                alpha = 0.20f
                            )
                        }

                        // Subtle grid lines (for <= 400 pieces so 1000 remains clean)
                        if (pieces.size <= 400) {
                            for (c in 1 until difficulty.cols) {
                                val x = c * cellW
                                drawLine(boardTheme.gridLineColor, Offset(x, 0f), Offset(x, boardHeight), strokeWidth = 1.2f)
                            }
                            for (r in 1 until difficulty.rows) {
                                val y = r * cellH
                                drawLine(boardTheme.gridLineColor, Offset(0f, y), Offset(boardWidth, y), strokeWidth = 1.2f)
                            }
                        }

                        // Draw placed pieces first, then floating unplaced pieces
                        val onBoardPieces = pieces.filter { !it.inTray }
                        val placed = onBoardPieces.filter { it.isPlaced }
                        val floating = onBoardPieces.filter { !it.isPlaced }

                        for (piece in placed) {
                            val path = piecePaths[piece.id] ?: continue
                            withTransform({
                                translate(left = piece.boardX, top = piece.boardY)
                            }) {
                                clipPath(path) {
                                    drawImage(
                                        image = imageBitmap,
                                        dstOffset = IntOffset(
                                            (-piece.col * cellW).roundToInt(),
                                            (-piece.row * cellH).roundToInt()
                                        ),
                                        dstSize = IntSize(boardWidth.roundToInt(), boardHeight.roundToInt())
                                    )
                                }
                                drawPath(
                                    path = path,
                                    color = Color.Black.copy(alpha = 0.25f),
                                    style = Stroke(width = 1.5f)
                                )
                            }
                        }

                        for (piece in floating) {
                            val path = piecePaths[piece.id] ?: continue
                            val isActive = piece.id == activeDragPieceId || piece.id == selectedPieceId
                            withTransform({
                                translate(left = piece.boardX, top = piece.boardY)
                                if (piece.rotation != 0) {
                                    rotate(
                                        degrees = piece.rotation.toFloat(),
                                        pivot = Offset(cellW / 2f, cellH / 2f)
                                    )
                                }
                            }) {
                                clipPath(path) {
                                    drawImage(
                                        image = imageBitmap,
                                        dstOffset = IntOffset(
                                            (-piece.col * cellW).roundToInt(),
                                            (-piece.row * cellH).roundToInt()
                                        ),
                                        dstSize = IntSize(boardWidth.roundToInt(), boardHeight.roundToInt())
                                    )
                                }
                                drawPath(
                                    path = path,
                                    color = if (isActive) Color(0xFFFFD54F) else Color.White.copy(alpha = 0.75f),
                                    style = Stroke(width = if (isActive) 3.5f else 2f)
                                )
                            }
                        }
                    }
                }

                // Zoom controls overlay (handy on Desktop & for 1000-piece puzzles)
                val filterRowState = rememberLazyListState()
    val trayRowState = rememberLazyListState()
    val scrollScope = rememberCoroutineScope()

    Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(24.dp),
                    tonalElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { zoom = (zoom * 0.8f).coerceIn(0.25f, 4.5f) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Alejar", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { resetView() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Centrar", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { zoom = (zoom * 1.25f).coerceIn(0.25f, 4.5f) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Acercar", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Floating Rotate & Save-to-Tray buttons for selected piece
                val selectedFloating = pieces.firstOrNull { it.id == selectedPieceId && !it.inTray && !it.isPlaced }
                if (selectedFloating != null) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { returnPieceToTray(selectedFloating.id) },
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(24.dp),
                            tonalElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDownward,
                                    contentDescription = "Guardar en bandeja",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Guardar",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        Surface(
                            onClick = { rotatePiece(selectedFloating.id) },
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(24.dp),
                            tonalElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.RotateRight,
                                    contentDescription = "Girar 90°",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Girar 90°",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
                if (!isTrayVisible) {
                    Surface(
                        onClick = { isTrayVisible = true },
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(24.dp),
                        tonalElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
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

            if (useSideTray) {
                Row(modifier = Modifier.fillMaxSize()) {
                    boardArea(Modifier.weight(1f).fillMaxHeight())
                    if (isTrayVisible) {
                        PieceTrayPanel(
                            pieces = pieces,
                            trayFilter = trayFilter,
                            selectedPack = selectedPack,
                            totalPacks = totalPacks,
                            piecePaths = piecePaths,
                            imageBitmap = imageBitmap,
                            boardWidth = boardWidth,
                            boardHeight = boardHeight,
                            cellW = cellW,
                            cellH = cellH,
                            isSidePanel = true,
                            onFilterChange = { trayFilter = it },
                            onPackChange = { selectedPack = it },
                            onPickPiece = { pieceId -> bringPieceToBoard(pieceId) },
                            onHideTray = { isTrayVisible = false }
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    boardArea(Modifier.weight(1f).fillMaxWidth())
                    if (isTrayVisible) {
                        PieceTrayPanel(
                            pieces = pieces,
                            trayFilter = trayFilter,
                            selectedPack = selectedPack,
                            totalPacks = totalPacks,
                            piecePaths = piecePaths,
                            imageBitmap = imageBitmap,
                            boardWidth = boardWidth,
                            boardHeight = boardHeight,
                            cellW = cellW,
                            cellH = cellH,
                            isSidePanel = false,
                            onFilterChange = { trayFilter = it },
                            onPackChange = { selectedPack = it },
                            onPickPiece = { pieceId -> bringPieceToBoard(pieceId) },
                            onHideTray = { isTrayVisible = false }
                        )
                    }
                }
            }
        }
    }

    longPressPieceId?.let { targetId ->
        AlertDialog(
            onDismissRequest = { longPressPieceId = null },
            title = { Text("Opciones de pieza") },
            text = { Text("¿Quieres guardar esta pieza de vuelta en la bandeja o girarla?") },
            confirmButton = {
                Button(onClick = { returnPieceToTray(targetId) }) {
                    Text("Guardar en bandeja")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        longPressPieceId = null
                        rotatePiece(targetId)
                    }) {
                        Text("Girar 90°")
                    }
                    TextButton(onClick = { longPressPieceId = null }) {
                        Text("Cancelar")
                    }
                }
            }
        )
    }

    if (showHintProPrompt) {
        AlertDialog(
            onDismissRequest = { showHintProPrompt = false },
            title = { Text("Sin pistas disponibles") },
            text = {
                Text("Has usado tus pistas gratuitas de la versión Free. En la versión Pro tienes pistas ilimitadas.")
            },
            confirmButton = {
                Button(onClick = { showHintProPrompt = false }) {
                    Text("Entendido")
                }
            }
        )
    }

    if (isCompleted) {
        val storyText = painting.story.ifBlank { painting.description }
        AlertDialog(
            onDismissRequest = {},
            title = { Text("¡Obra completada!") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Has completado \"${painting.title}\" (${pieces.size} piezas) en ${formatTime(elapsedSeconds)}.",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "${painting.artist} · ${painting.year} · ${painting.museum}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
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
                Button(onClick = {
                    if (!isPro) showInterstitialAd?.invoke()
                    onBack()
                }) {
                    Text("Elegir otra obra")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    if (!isPro) showInterstitialAd?.invoke()
                    elapsedSeconds = 0
                    pieces = PuzzleEngine.generatePieces(difficulty, enableRotation = enableRotation)
                }) {
                    Text("Jugar de nuevo")
                }
            }
        )
    }
}

@Composable
private fun PieceTrayPanel(
    pieces: List<PuzzlePiece>,
    trayFilter: TrayFilter,
    selectedPack: Int,
    totalPacks: Int,
    piecePaths: Map<Int, Path>,
    imageBitmap: ImageBitmap,
    boardWidth: Float,
    boardHeight: Float,
    cellW: Float,
    cellH: Float,
    isSidePanel: Boolean,
    onFilterChange: (TrayFilter) -> Unit,
    onPackChange: (Int) -> Unit,
    onPickPiece: (Int) -> Unit,
    onHideTray: () -> Unit
) {
    val trayPieces = remember(pieces, trayFilter, selectedPack) {
        pieces.filter { p ->
            p.inTray && when (trayFilter) {
                TrayFilter.ALL -> true
                TrayFilter.EDGES -> p.isEdgePiece
                TrayFilter.PACK -> p.packIndex == selectedPack
            }
        }
    }

    val filterRowState = rememberLazyListState()
    val trayRowState = rememberLazyListState()
    val scrollScope = rememberCoroutineScope()

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        modifier = if (isSidePanel) Modifier.width(212.dp).fillMaxHeight() else Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    state = filterRowState,
                    modifier = Modifier
                        .weight(1f)
                        .horizontalWheelScroll(filterRowState, scrollScope),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = trayFilter == TrayFilter.ALL,
                            onClick = { onFilterChange(TrayFilter.ALL) },
                            label = { Text("Todas (${pieces.count { it.inTray }})") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = trayFilter == TrayFilter.EDGES,
                            onClick = { onFilterChange(TrayFilter.EDGES) },
                            label = { Text("Bordes (${pieces.count { it.inTray && it.isEdgePiece }})") }
                        )
                    }
                    if (totalPacks > 1) {
                        items((0 until totalPacks).toList()) { packIdx ->
                            val remainingInPack = pieces.count { it.inTray && it.packIndex == packIdx }
                            FilterChip(
                                selected = trayFilter == TrayFilter.PACK && selectedPack == packIdx,
                                onClick = {
                                    onFilterChange(TrayFilter.PACK)
                                    onPackChange(packIdx)
                                },
                                label = { Text("Paquete ${packIdx + 1} ($remainingInPack)") }
                            )
                        }
                    }
                }
                IconButton(onClick = onHideTray) {
                    Icon(
                        imageVector = if (isSidePanel) Icons.AutoMirrored.Filled.KeyboardArrowRight else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Ocultar barra de piezas"
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            if (trayPieces.isEmpty()) {
                Box(
                    modifier = if (isSidePanel) Modifier.fillMaxSize().padding(12.dp) else Modifier.fillMaxWidth().height(84.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No quedan fichas en esta vista. ¡Prueba otro paquete o coloca las del tablero!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (isSidePanel) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    gridItems(trayPieces, key = { it.id }) { piece ->
                        TrayPieceItem(
                            piece = piece,
                            path = piecePaths[piece.id],
                            imageBitmap = imageBitmap,
                            boardWidth = boardWidth,
                            boardHeight = boardHeight,
                            cellW = cellW,
                            cellH = cellH,
                            onClick = { onPickPiece(piece.id) }
                        )
                    }
                }
            } else {
                LazyRow(
                    state = trayRowState,
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .height(88.dp)
                        .horizontalWheelScroll(trayRowState, scrollScope)
                ) {
                    items(trayPieces, key = { it.id }) { piece ->
                        TrayPieceItem(
                            piece = piece,
                            path = piecePaths[piece.id],
                            imageBitmap = imageBitmap,
                            boardWidth = boardWidth,
                            boardHeight = boardHeight,
                            cellW = cellW,
                            cellH = cellH,
                            onClick = { onPickPiece(piece.id) }
                        )
                    }
                }
            }
        }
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
    boardWidth: Float,
    boardHeight: Float,
    cellW: Float,
    cellH: Float,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier
            .size(82.dp)
            .clickable(onClick = onClick)
    ) {
        if (path != null) {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                val padFactor = 1.60f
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
                    clipPath(path) {
                        drawImage(
                            image = imageBitmap,
                            dstOffset = IntOffset(
                                (-piece.col * cellW).roundToInt(),
                                (-piece.row * cellH).roundToInt()
                            ),
                            dstSize = IntSize(boardWidth.roundToInt(), boardHeight.roundToInt())
                        )
                    }
                    drawPath(
                        path = path,
                        color = Color.Black.copy(alpha = 0.45f),
                        style = Stroke(width = 2f)
                    )
                }
            }
        }
    }
}

private fun formatTime(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    val mStr = if (mins < 10) "0$mins" else "$mins"
    val sStr = if (secs < 10) "0$secs" else "$secs"
    return "$mStr:$sStr"
}
