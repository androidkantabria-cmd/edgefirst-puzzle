package com.example.puzzle.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsTransit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzle.LocalAdPrivacyController
import com.example.puzzle.LocalAndroidGalleryBanner
import com.example.puzzle.LocalDesktopGalleryBanner
import com.example.puzzle.LocalExitApp
import com.example.puzzle.LocalIsDarkTheme
import com.example.puzzle.LocalIsMinorSafeMode
import com.example.puzzle.LocalMobileAdUnlockLauncher
import com.example.puzzle.LocalProStoreController
import com.example.puzzle.LocalRewardedAdLauncher
import com.example.puzzle.data.BugReportRepository
import com.example.puzzle.data.CustomPhotoStore
import com.example.puzzle.data.DailyChallengeInfo
import com.example.puzzle.data.MuseumRepository
import com.example.puzzle.data.OnlineMatchRepository
import com.example.puzzle.data.OnlineRoomState
import com.example.puzzle.data.PaintingCatalog
import com.example.puzzle.data.QrPairSession
import com.example.puzzle.data.SharedPuzzleData
import com.example.puzzle.network.openExternalUrl
import com.example.puzzle.network.shareAppText
import com.example.puzzle.i18n.AppLanguage
import com.example.puzzle.i18n.LocalAppLanguage
import com.example.puzzle.i18n.LocalAppStrings
import com.example.puzzle.model.BoardTheme
import com.example.puzzle.model.CutStyle
import com.example.puzzle.model.DefaultBoardThemes
import com.example.puzzle.model.DefaultDifficulties
import com.example.puzzle.model.DifficultyLevel
import com.example.puzzle.model.MuseumCollection
import com.example.puzzle.model.Painting
import com.example.puzzle.model.WorldCollections
import com.example.puzzle.network.PlatformQrBridge
import com.example.puzzle.network.rememberPhotoPickerLauncher
import com.example.puzzle.storage.GameSaveRepository
import com.example.puzzle.storage.PlatformStorage
import com.example.puzzle.storage.SavedPuzzleGame
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import puzzle.composeapp.generated.resources.Res
import puzzle.composeapp.generated.resources.app_logo_icon
import kotlin.math.abs

@Composable
fun GalleryScreen(
    isPro: Boolean,
    unlockedIds: Set<String>,
    hintsRemaining: Int,
    savedGame: SavedPuzzleGame?,
    soundEnabled: Boolean = true,
    playerDisplayName: String = "Jugador",
    completedIds: Set<String> = emptySet(),
    activePairSession: QrPairSession? = null,
    externalOpenQrSignal: Int = 0,
    externalOpenProSignal: Int = 0,
    onPairSessionUpdated: (QrPairSession) -> Unit = {},
    onGrantHints: (Int) -> Unit = {},
    onChangeLanguage: (AppLanguage) -> Unit = {},
    onToggleSound: (Boolean) -> Unit = {},
    onChangePlayerName: (String) -> Unit = {},
    onActivatePro: () -> Unit,
    onResumeSavedGame: (SavedPuzzleGame) -> Unit,
    onDiscardSavedGame: () -> Unit,
    onStartPuzzle: (Painting, DifficultyLevel, BoardTheme, Boolean, Boolean, CutStyle) -> Unit,
    onStartDailyChallenge: (DailyChallengeInfo, Painting, DifficultyLevel, String) -> Unit = { _, _, _, _ -> },
    onStartSharedPuzzle: (SharedPuzzleData, Painting, DifficultyLevel) -> Unit = { _, _, _ -> },
    onStartOnlineMatch: (OnlineRoomState, Painting, DifficultyLevel, String) -> Unit = { _, _, _, _ -> }
) {
    val strings = LocalAppStrings.current
    val currentLanguage = LocalAppLanguage.current

    var activeTab by remember { mutableIntStateOf(1) } // 0 = Pack Offline, 1 = Galería HD (+1000)
    var selectedMuseum by remember { mutableStateOf<MuseumCollection?>(null) } // null = Explore Collections visual view
    var museumPaintings by remember { mutableStateOf<List<Painting>>(emptyList()) }
    var currentPage by remember { mutableIntStateOf(1) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var isLoadingMuseum by remember { mutableStateOf(false) }
    var museumError by remember { mutableStateOf<String?>(null) }

    val isMinorSafeMode = LocalIsMinorSafeMode.current
    val adPrivacyController = LocalAdPrivacyController.current
    var pendingParentalGate by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var showChangeAgeDialog by remember { mutableStateOf(false) }

    var selectedPainting by remember { mutableStateOf<Painting?>(null) }
    var showProDialog by remember { mutableStateOf(false) }
    var showOnlineDialog by remember { mutableStateOf(false) }
    var showDailyDialog by remember { mutableStateOf(false) }
    var showShareCodeDialog by remember { mutableStateOf(false) }
    var showQrLinkDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showExitAppConfirm by remember { mutableStateOf(false) }
    val exitApp = LocalExitApp.current
    val hasAnyOverlayOpen = selectedPainting != null || showProDialog || showOnlineDialog ||
        showDailyDialog || showShareCodeDialog || showQrLinkDialog || showSettingsDialog ||
        showChangeAgeDialog || pendingParentalGate != null || showExitAppConfirm

    PlatformBackHandler(enabled = PlatformQrBridge.deviceRole == "mobile" && !hasAnyOverlayOpen) {
        if (activeTab == 1 && selectedMuseum != null) {
            selectedMuseum = null
        } else {
            showExitAppConfirm = true
        }
    }

    fun runWithParentalGate(actionTitle: String, action: () -> Unit) {
        if (isMinorSafeMode) {
            pendingParentalGate = actionTitle to action
        } else {
            action()
        }
    }

    fun requestProDialog(actionTitle: String = "EdgeFirst Puzzle Pro") {
        runWithParentalGate(actionTitle) { showProDialog = true }
    }

    fun requestQrLinkDialog() {
        runWithParentalGate("Vincular PC / Móvil (QR)") { showQrLinkDialog = true }
    }

    LaunchedEffect(Unit) {
        if (PlatformQrBridge.consumeAutoOpenQrRequest()) requestQrLinkDialog()
    }

    LaunchedEffect(externalOpenQrSignal) {
        if (externalOpenQrSignal > 0) requestQrLinkDialog()
    }

    LaunchedEffect(externalOpenProSignal) {
        if (externalOpenProSignal > 0 && !isPro) requestProDialog()
    }

    var dailyInfo by remember { mutableStateOf<DailyChallengeInfo?>(null) }
    val (dailyStreak, _) = remember(savedGame, showDailyDialog) { GameSaveRepository.loadDailyStreak() }
    var collectionFilter by remember { mutableIntStateOf(0) }
    var completionFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Pending, 2 = Done
    var offlineKidsOnly by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        dailyInfo = OnlineMatchRepository.fetchDailyChallenge()
    }

    LaunchedEffect(Unit) {
        MuseumRepository.prefetchGalleryWarmup(WorldCollections, maxCollections = WorldCollections.size, thumbsPerCollection = 6)
    }

    LaunchedEffect(museumPaintings) {
        if (museumPaintings.isNotEmpty()) {
            MuseumRepository.prefetchPaintingThumbnails(museumPaintings, limit = 18)
        }
    }

    val photoPicker = rememberPhotoPickerLauncher { bitmap, fileName ->
        val customId = CustomPhotoStore.register(bitmap)
        selectedPainting = Painting(
            id = customId,
            title = fileName.ifBlank { "Mi foto" },
            artist = "Galería / archivo",
            year = "Personalizada",
            museum = "Imagen propia",
            style = "Foto propia",
            description = "Puzzle creado con tu propia imagen.",
            customImageId = customId,
            isUnlockedByDefault = true
        )
    }

    fun openPhotoPickerOrPro() {
        if (isPro) photoPicker.launch() else requestProDialog(strings.photoBtn)
    }

    fun loadMuseum(museum: MuseumCollection) {
        if (museum.isProOnly && !isPro) {
            requestProDialog(strings.collectionName(museum.id, museum.name))
            return
        }
        activeTab = 1
        selectedMuseum = museum
        currentPage = 1
        isLoadingMuseum = true
        museumError = null
        coroutineScope.launch {
            val res = MuseumRepository.fetchMuseumPaintings(museum, page = 1)
            museumPaintings = res
            isLoadingMuseum = false
            if (res.isEmpty()) {
                museumError = "No se pudieron cargar imágenes de ${strings.collectionName(museum.id, museum.name)}."
            }
        }
    }

    fun loadMore() {
        val museum = selectedMuseum ?: return
        if (isLoadingMore) return
        val nextPage = currentPage + 1
        isLoadingMore = true
        coroutineScope.launch {
            val extra = MuseumRepository.fetchMuseumPaintings(museum, page = nextPage)
            if (extra.isNotEmpty()) {
                currentPage = nextPage
                museumPaintings = MuseumRepository.deduplicatePaintings(
                    museumPaintings + extra,
                    collectionId = museum.id,
                    maxPerSubjectStem = 2,
                    enforceGlobalOwnership = false
                )
            }
            isLoadingMore = false
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompactHeader = maxWidth < 680.dp
        val isQrLinked = (activePairSession?.linkedDevices?.size ?: 0) >= 2

        Scaffold(
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .statusBarsPadding()
                                .padding(
                                    horizontal = if (isCompactHeader) 12.dp else 16.dp,
                                    vertical = if (isCompactHeader) 6.dp else 8.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(if (isCompactHeader) 10.dp else 12.dp),
                                shadowElevation = 3.dp,
                                modifier = Modifier.size(if (isCompactHeader) 36.dp else 40.dp)
                            ) {
                                Image(
                                    painter = painterResource(Res.drawable.app_logo_icon),
                                    contentDescription = strings.appTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(Modifier.width(if (isCompactHeader) 10.dp else 12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.appTitle,
                                    fontSize = if (isCompactHeader) 17.sp else 20.sp,
                                    lineHeight = if (isCompactHeader) 19.sp else 22.sp,
                                    letterSpacing = (-0.5).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isPro) strings.proEdition else strings.freeEdition,
                                    style = MaterialTheme.typography.labelSmall,
                                    letterSpacing = 0.2.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (!isCompactHeader) {
                                HeaderActionPill(
                                    icon = Icons.Default.EmojiEvents,
                                    label = strings.dailyBtn,
                                    tint = Color(0xFFD97706),
                                    onClick = { showDailyDialog = true }
                                )
                                Spacer(Modifier.width(4.dp))
                                HeaderActionPill(
                                    icon = Icons.Default.Groups,
                                    label = strings.onlineBtn,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    onClick = { showOnlineDialog = true }
                                )
                                Spacer(Modifier.width(4.dp))
                            }

                            IconButton(
                                onClick = { requestQrLinkDialog() },
                                modifier = Modifier.size(if (isCompactHeader) 32.dp else 36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = "Vincular PC / Móvil (QR)",
                                    tint = if (isQrLinked) Color(0xFF34D399) else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            if (!isCompactHeader) {
                                IconButton(onClick = { showShareCodeDialog = true }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = strings.codeBtn,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { openPhotoPickerOrPro() }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.AddPhotoAlternate,
                                        contentDescription = strings.photoBtn,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { showSettingsDialog = true }, modifier = Modifier.size(36.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = strings.settingsBtn,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            } else {
                                IconButton(onClick = { showSettingsDialog = true }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = strings.settingsBtn,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(4.dp))
                            Surface(
                                onClick = { if (!isPro) requestProDialog() },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isPro) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                                tonalElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (isPro) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (isPro) strings.proBadge else strings.goPro,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPro) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }

                        if (isCompactHeader) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HeaderActionPill(
                                    icon = Icons.Default.EmojiEvents,
                                    label = strings.dailyBtn,
                                    tint = Color(0xFFD97706),
                                    compact = true,
                                    modifier = Modifier.weight(1f),
                                    onClick = { showDailyDialog = true }
                                )
                                HeaderActionPill(
                                    icon = Icons.Default.Groups,
                                    label = strings.onlineBtn,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    compact = true,
                                    modifier = Modifier.weight(1f),
                                    onClick = { showOnlineDialog = true }
                                )
                                HeaderActionPill(
                                    icon = Icons.Default.Share,
                                    label = strings.codeBtn,
                                    tint = MaterialTheme.colorScheme.primary,
                                    compact = true,
                                    modifier = Modifier.weight(1f),
                                    onClick = { showShareCodeDialog = true }
                                )
                                HeaderActionPill(
                                    icon = Icons.Default.AddPhotoAlternate,
                                    label = if (isPro) strings.photoBtn else "${strings.photoBtn} · Pro",
                                    tint = MaterialTheme.colorScheme.primary,
                                    compact = true,
                                    modifier = Modifier.weight(if (isPro) 1f else 1.3f),
                                    onClick = { openPhotoPickerOrPro() }
                                )
                            }
                        }
                    }
                }
            },
        bottomBar = {
            if (!isPro) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LocalDesktopGalleryBanner.current?.invoke(
                        isPro,
                        { requestQrLinkDialog() },
                        { requestProDialog() },
                        onGrantHints
                    )
                    LocalAndroidGalleryBanner.current?.let { renderBanner ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        ) {
                            renderBanner()
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (savedGame != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (isCompactHeader) 12.dp else 16.dp,
                            vertical = if (isCompactHeader) 4.dp else 6.dp
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.savedGameTitle,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${savedGame.painting.title} (${savedGame.placedCount}/${savedGame.totalPieces})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = onDiscardSavedGame) {
                            Text(strings.discardBtn)
                        }
                        Button(onClick = { onResumeSavedGame(savedGame) }) {
                            Text(strings.continueBtn)
                        }
                    }
                }
            }

            val isExploreHome = activeTab == 1 && selectedMuseum == null

            if (activeTab == 1 && !isExploreHome) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            selectedMuseum = null
                            museumPaintings = emptyList()
                            museumError = null
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.backToCollections,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(WorldCollections.take(10), key = { it.id }) { col ->
                            FilterChip(
                                selected = selectedMuseum?.id == col.id,
                                onClick = { loadMuseum(col) },
                                label = { Text(strings.collectionName(col.id, col.name)) }
                            )
                        }
                    }
                }
            }

            if (isExploreHome) {
                val filteredCollections = remember(collectionFilter) {
                    when (collectionFilter) {
                        1 -> WorldCollections.filter { it.id.startsWith("kids_") }
                        2 -> WorldCollections.filter { !it.isProOnly }
                        3 -> WorldCollections.filter {
                            it.id in setOf("nasa_space", "nasa_earth", "wiki_mountains", "wiki_waterfalls", "wiki_beaches", "wiki_aurora", "wiki_forests", "wiki_animals", "wiki_flowers", "wiki_deserts")
                        }
                        4 -> WorldCollections.filter {
                            it.id in setOf("monuments_iconic", "fountains_iconic", "bridges_iconic", "wonders_plazas", "castles_palaces", "wiki_cathedrals", "wiki_skyscrapers", "wiki_japan")
                        }
                        else -> WorldCollections
                    }
                }
                val instantPicks = remember {
                    PaintingCatalog.paintings.filter { !it.id.startsWith("kids_") }
                }
                val kidsOfflinePicks = remember {
                    PaintingCatalog.paintings.filter { it.id.startsWith("kids_") }
                }
                // Modern Explore Home with Daily Challenge Spotlight + Instant Play Strip + 0ms Collection Tiles
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 195.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        DailyChallengeHeroCard(
                            dailyInfo = dailyInfo,
                            streak = dailyStreak,
                            onPlayToday = {
                                val todayKey = dailyInfo?.dateKey?.takeIf { it.length >= 10 }
                                    ?: PlatformStorage.currentLocalDateKey()
                                val resolvedDaily = dailyInfo?.copy(dateKey = todayKey, difficultyId = "36")
                                    ?: DailyChallengeInfo(
                                        dateKey = todayKey,
                                        seed = PaintingCatalog.dailySeedForDate(todayKey),
                                        paintingIndex = 0,
                                        difficultyId = "36"
                                    )
                                val p = PaintingCatalog.dailyPaintingForDate(todayKey)
                                val diff = DefaultDifficulties.first { it.id == "36" }
                                onStartDailyChallenge(resolvedDaily, p, diff, playerDisplayName)
                            },
                            onOpenLeaderboard = { showDailyDialog = true }
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        FeaturedQuickPlayStrip(
                            paintings = instantPicks,
                            completedIds = completedIds,
                            onSelectPainting = { selectedPainting = it }
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        KidsZoneStrip(
                            kidsPaintings = kidsOfflinePicks,
                            completedIds = completedIds,
                            onSelectPainting = { selectedPainting = it },
                            onOpenKidsCollections = {
                                WorldCollections.firstOrNull { it.id == "kids_animals_cute" }?.let { loadMuseum(it) }
                            }
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            ) {
                                Text(
                                    text = strings.exploreCollectionsTitle,
                                    fontSize = 20.sp,
                                    letterSpacing = (-0.4).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (completedIds.isNotEmpty()) {
                                        Surface(
                                            color = Color(0xFF10B981).copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.35f))
                                        ) {
                                            Text(
                                                text = "🏆 ${completedIds.size}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color(0xFF34D399),
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f))
                                    ) {
                                        Text(
                                            text = "${filteredCollections.size} HD",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val filterLabels = listOf(
                                    "All (${WorldCollections.size})",
                                    "🧸 ${strings.kidsFilterLabel}",
                                    "Free",
                                    "Nature & 4K",
                                    "Landmarks"
                                )
                                items(filterLabels.indices.toList(), key = { it }) { idx ->
                                    val selected = collectionFilter == idx
                                    FilterChip(
                                        selected = selected,
                                        onClick = { collectionFilter = idx },
                                        label = {
                                            Text(
                                                text = filterLabels[idx],
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    items(filteredCollections, key = { it.id }) { collection ->
                        val locked = collection.isProOnly && !isPro
                        ModernCollectionCard(
                            collection = collection,
                            localizedName = strings.collectionName(collection.id, collection.name),
                            locked = locked,
                            onClick = { loadMuseum(collection) }
                        )
                    }
                }
            } else {
                val indexedSource = remember(activeTab, museumPaintings, offlineKidsOnly) {
                    if (activeTab == 0) {
                        PaintingCatalog.paintings
                            .mapIndexed { idx, p -> (idx + 1) to p }
                            .filter { (_, p) -> !offlineKidsOnly || p.id.startsWith("kids_") }
                    } else {
                        museumPaintings.mapIndexed { idx, p -> (idx + 1) to p }
                    }
                }
                val doneInListCount = remember(indexedSource, completedIds) {
                    indexedSource.count { (_, p) -> p.id in completedIds }
                }
                val displayedPaintings = remember(indexedSource, completionFilter, completedIds) {
                    when (completionFilter) {
                        1 -> indexedSource.filter { (_, p) -> p.id !in completedIds }
                        2 -> indexedSource.filter { (_, p) -> p.id in completedIds }
                        else -> indexedSource
                    }
                }

                if (activeTab == 1 && isLoadingMuseum) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(strings.loadingGallery, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else if (activeTab == 1 && museumError != null && indexedSource.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = museumError ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = { selectedMuseum?.let { loadMuseum(it) } }) {
                                Text(strings.retryBtn)
                            }
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (indexedSource.isNotEmpty()) {
                            val totalInList = indexedSource.size
                            val pendingInList = (totalInList - doneInListCount).coerceAtLeast(0)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                            ) {
                                Surface(
                                    color = Color(0xFF34D399).copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.42f))
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF34D399),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "$doneInListCount / $totalInList · $pendingInList ${strings.pendingBadge.lowercase()}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF34D399)
                                        )
                                    }
                                }
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    val filterSpecs = listOf(
                                        0 to "${strings.allFilterLabel} ($totalInList)",
                                        1 to "${strings.pendingFilterLabel} ($pendingInList)",
                                        2 to "${strings.doneFilterLabel} ($doneInListCount)"
                                    )
                                    items(filterSpecs, key = { it.first }) { (idx, label) ->
                                        FilterChip(
                                            selected = completionFilter == idx,
                                            onClick = { completionFilter = idx },
                                            label = { Text(label, style = MaterialTheme.typography.labelMedium) }
                                        )
                                    }
                                    if (activeTab == 0) {
                                        item(key = "kids_only") {
                                            FilterChip(
                                                selected = offlineKidsOnly,
                                                onClick = { offlineKidsOnly = !offlineKidsOnly },
                                                label = { Text("🧸 ${strings.kidsFilterLabel}", style = MaterialTheme.typography.labelMedium) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 230.dp),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(displayedPaintings, key = { (_, p) -> p.id }) { (puzzleNumber, painting) ->
                                val isUnlocked = isPro || painting.isUnlockedByDefault || painting.id in unlockedIds
                                val isCompleted = painting.id in completedIds
                                PaintingCard(
                                    painting = painting,
                                    puzzleNumber = puzzleNumber,
                                    isUnlocked = isUnlocked,
                                    isCompleted = isCompleted,
                                    onClick = {
                                        if (isUnlocked) {
                                            selectedPainting = painting
                                        } else {
                                            requestProDialog(painting.title)
                                        }
                                    }
                                )
                            }
                            if (activeTab == 1 && indexedSource.isNotEmpty()) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        OutlinedButton(
                                            onClick = { loadMore() },
                                            enabled = !isLoadingMore
                                        ) {
                                            Text(if (isLoadingMore) strings.loadingMoreBtn else strings.loadMoreBtn)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }

    selectedPainting?.let { painting ->
        PuzzleSetupDialog(
            painting = painting,
            isPro = isPro,
            onRequestPro = {
                selectedPainting = null
                requestProDialog(painting.title)
            },
            onDismiss = { selectedPainting = null },
            onStart = { difficulty, theme, showGhost, enableRotation, cutStyle ->
                selectedPainting = null
                onStartPuzzle(painting, difficulty, theme, showGhost, enableRotation, cutStyle)
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            currentLanguage = currentLanguage,
            soundEnabled = soundEnabled,
            playerName = playerDisplayName,
            birthYear = adPrivacyController?.birthYear,
            isMinorSafeMode = isMinorSafeMode,
            isPrivacyOptionsRequired = adPrivacyController?.isPrivacyOptionsRequired == true,
            onChangeLanguage = onChangeLanguage,
            onToggleSound = onToggleSound,
            onChangePlayerName = onChangePlayerName,
            onRequestChangeBirthYear = {
                runWithParentalGate("Perfil de edad") {
                    showSettingsDialog = false
                    showChangeAgeDialog = true
                }
            },
            onOpenPrivacyOptions = {
                showSettingsDialog = false
                adPrivacyController?.onOpenPrivacyOptions?.invoke()
            },
            onOpenProtectedUrl = { label, url ->
                runWithParentalGate(label) { openExternalUrl(url) }
            },
            onShareApp = {
                runWithParentalGate(strings.shareAppTitle) {
                    shareAppText(strings.appTitle, strings.shareAppMessage)
                }
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showExitAppConfirm) {
        AlertDialog(
            onDismissRequest = { showExitAppConfirm = false },
            title = { Text(strings.exitAppTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.exitAppBody) },
            confirmButton = {
                Button(onClick = { showExitAppConfirm = false }) {
                    Text(strings.cancelBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showExitAppConfirm = false
                    exitApp?.invoke()
                }) {
                    Text(strings.exitBtn, color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }

    if (showChangeAgeDialog) {
        NeutralAgeGateDialog(
            initialBirthYear = adPrivacyController?.birthYear,
            allowDismiss = true,
            onDismiss = { showChangeAgeDialog = false },
            onConfirmBirthYear = { year ->
                showChangeAgeDialog = false
                adPrivacyController?.onUpdateBirthYear?.invoke(year)
            }
        )
    }

    pendingParentalGate?.let { (actionTitle, action) ->
        ParentalGateDialog(
            actionTitle = actionTitle,
            onDismiss = { pendingParentalGate = null },
            onVerified = {
                pendingParentalGate = null
                action()
            }
        )
    }

    if (showDailyDialog) {
        DailyChallengeDialog(
            dailyInfo = dailyInfo,
            streak = dailyStreak,
            defaultPlayerName = playerDisplayName,
            onRefresh = {
                coroutineScope.launch { dailyInfo = OnlineMatchRepository.fetchDailyChallenge() }
            },
            onDismiss = { showDailyDialog = false },
            onStartDaily = { resolvedDaily, painting, diff, pName ->
                showDailyDialog = false
                onChangePlayerName(pName)
                onStartDailyChallenge(resolvedDaily, painting, diff, pName)
            }
        )
    }

    if (showShareCodeDialog) {
        OpenShareCodeDialog(
            onDismiss = { showShareCodeDialog = false },
            onOpenShared = { shared, painting, diff ->
                showShareCodeDialog = false
                onStartSharedPuzzle(shared, painting, diff)
            }
        )
    }

    LaunchedEffect(isPro) {
        if (isPro && showProDialog) {
            showProDialog = false
        }
    }

    if (showProDialog) {
        ProUpgradeDialog(
            onDismiss = { showProDialog = false },
            onActivatePro = {
                showProDialog = false
                onActivatePro()
            }
        )
    }

    if (showOnlineDialog) {
        OnlineCompetitionDialog(
            isPro = isPro,
            defaultPlayerName = playerDisplayName,
            onDismiss = { showOnlineDialog = false },
            onStartMatch = { room, painting, difficulty, pName ->
                showOnlineDialog = false
                onChangePlayerName(pName)
                onStartOnlineMatch(room, painting, difficulty, pName)
            }
        )
    }

    if (showQrLinkDialog) {
        QrLinkDialog(
            activeSession = activePairSession,
            playerName = playerDisplayName,
            isPro = isPro,
            hintsRemaining = hintsRemaining,
            completedIds = completedIds,
            onSessionUpdated = onPairSessionUpdated,
            onDismiss = { showQrLinkDialog = false }
        )
    }
}

@Composable
private fun HeaderActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = tint.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 4.dp else 8.dp,
                vertical = if (compact) 6.dp else 5.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 4.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(if (compact) 14.dp else 16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = if (compact) 11.sp else 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = tint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ShimmerPlaceholder(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition()
    val translateX by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF131D33),
            Color(0xFF213356),
            Color(0xFF131D33)
        ),
        start = Offset(translateX, 0f),
        end = Offset(translateX + 360f, 220f)
    )
    Box(modifier = modifier.background(shimmerBrush))
}

private fun Modifier.horizontalMouseDragScroll(listState: LazyListState): Modifier =
    pointerInput(listState) {
        val touchSlop = viewConfiguration.touchSlop
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (down.type != PointerType.Mouse) return@awaitEachGesture
            var totalDx = 0f
            var totalDy = 0f
            var dragging = false
            while (true) {
                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break
                val delta = change.positionChange()
                totalDx += delta.x
                totalDy += delta.y
                if (!dragging && abs(totalDx) > touchSlop && abs(totalDx) > abs(totalDy)) {
                    dragging = true
                }
                if (dragging && delta.x != 0f) {
                    listState.dispatchRawDelta(-delta.x)
                    change.consume()
                }
            }
        }
    }

@Composable
private fun CarouselScrollControls(
    listState: LazyListState,
    accentColor: Color
) {
    val scope = rememberCoroutineScope()
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val canLeft = listState.canScrollBackward
        val canRight = listState.canScrollForward
        Surface(
            onClick = { if (canLeft) scope.launch { listState.animateScrollBy(-380f) } },
            enabled = canLeft,
            color = if (canLeft) accentColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
            shape = CircleShape,
            border = BorderStroke(
                1.dp,
                if (canLeft) accentColor.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)
            ),
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Scroll left",
                    tint = if (canLeft) Color.White else Color.White.copy(alpha = 0.30f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Surface(
            onClick = { if (canRight) scope.launch { listState.animateScrollBy(380f) } },
            enabled = canRight,
            color = if (canRight) accentColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
            shape = CircleShape,
            border = BorderStroke(
                1.dp,
                if (canRight) accentColor.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f)
            ),
            modifier = Modifier.size(28.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Scroll right",
                    tint = if (canRight) Color.White else Color.White.copy(alpha = 0.30f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FeaturedQuickPlayStrip(
    paintings: List<Painting>,
    completedIds: Set<String>,
    onSelectPainting: (Painting) -> Unit
) {
    val strings = LocalAppStrings.current
    val listState = rememberLazyListState()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = Color(0xFFE8C078),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Instant Play · 0 ms",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CarouselScrollControls(listState = listState, accentColor = Color(0xFFE8C078))
                Surface(
                    color = Color(0xFF34D399).copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "${PaintingCatalog.paintings.count { it.id in completedIds }}/${PaintingCatalog.paintings.size} ✓",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF34D399),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
        LazyRow(
            state = listState,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth().horizontalMouseDragScroll(listState)
        ) {
            items(paintings.mapIndexed { idx, p -> (idx + 1) to p }, key = { (_, p) -> "instant_${p.id}" }) { (num, painting) ->
                val isDone = painting.id in completedIds
                Card(
                    onClick = { onSelectPainting(painting) },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isDone) 1.6.dp else 1.dp,
                        color = if (isDone) Color(0xFF34D399).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.width(188.dp).height(112.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        painting.drawableRes?.let { res ->
                            Image(
                                painter = painterResource(res),
                                contentDescription = painting.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0x18090F1D), Color(0xD8090F1D))
                                    )
                                )
                                .padding(10.dp)
                        ) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.60f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.align(Alignment.TopStart)
                            ) {
                                Text(
                                    text = "#${num.toString().padStart(2, '0')}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFE8C078),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Surface(
                                color = if (isDone) Color(0xFF059669).copy(alpha = 0.92f) else Color.Black.copy(alpha = 0.52f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                if (isDone) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = strings.doneBadge,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = strings.doneBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color(0xFFE8C078),
                                        modifier = Modifier.padding(4.dp).size(14.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                Text(
                                    text = painting.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = painting.style,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFBAE6FD),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KidsZoneStrip(
    kidsPaintings: List<Painting>,
    completedIds: Set<String>,
    onSelectPainting: (Painting) -> Unit,
    onOpenKidsCollections: () -> Unit
) {
    val strings = LocalAppStrings.current
    val listState = rememberLazyListState()
    val kidsDone = kidsPaintings.count { it.id in completedIds }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF1A1736),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFF38BDF8)))
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = Color(0xFFEC4899).copy(alpha = 0.22f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ChildCare,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = strings.kidsSectionTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${strings.kidsAgeTag} · $kidsDone/${kidsPaintings.size} ✓",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFDE68A),
                            maxLines = 1
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CarouselScrollControls(listState = listState, accentColor = Color(0xFFEC4899))
                    Surface(
                        onClick = onOpenKidsCollections,
                        color = Color(0xFFEC4899),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Kids 3+",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            LazyRow(
                state = listState,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().horizontalMouseDragScroll(listState)
            ) {
                items(kidsPaintings.mapIndexed { idx, p -> (idx + 1) to p }, key = { (_, p) -> "kids_${p.id}" }) { (num, painting) ->
                    val isDone = painting.id in completedIds
                    Card(
                        onClick = { onSelectPainting(painting) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (isDone) 1.8.dp else 1.2.dp,
                            color = if (isDone) Color(0xFF34D399) else Color(0xFFF59E0B).copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.width(176.dp).height(114.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            painting.drawableRes?.let { res ->
                                Image(
                                    painter = painterResource(res),
                                    contentDescription = painting.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0x14090F1D), Color(0xDB090F1D))
                                        )
                                    )
                                    .padding(9.dp)
                            ) {
                                Surface(
                                    color = Color(0xFFEC4899).copy(alpha = 0.90f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.align(Alignment.TopStart)
                                ) {
                                    Text(
                                        text = "#${num.toString().padStart(2, '0')} · 3+",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                if (isDone) {
                                    Surface(
                                        color = Color(0xFF059669).copy(alpha = 0.95f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = strings.doneBadge,
                                            tint = Color.White,
                                            modifier = Modifier.padding(4.dp).size(13.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = painting.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.align(Alignment.BottomStart)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyChallengeHeroCard(
    dailyInfo: DailyChallengeInfo?,
    streak: Int,
    onPlayToday: () -> Unit,
    onOpenLeaderboard: () -> Unit
) {
    val strings = LocalAppStrings.current
    val todayDateKey = remember(dailyInfo?.dateKey) {
        dailyInfo?.dateKey?.takeIf { it.length >= 10 } ?: PlatformStorage.currentLocalDateKey()
    }
    val todayPainting = remember(todayDateKey) {
        PaintingCatalog.dailyPaintingForDate(todayDateKey)
    }
    val dailyPiecesLabel = remember {
        val diff = DefaultDifficulties.first { it.id == "36" }
        "${diff.cols * diff.rows} pzs"
    }
    // Translucent directional scrim so today's artwork shines clearly and visibly changes every single day
    val gradient = Brush.horizontalGradient(
        colors = listOf(Color(0xC2091224), Color(0x780B1A33), Color(0x340B1A33))
    )
    Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 8.dp,
        border = BorderStroke(1.2.dp, Color(0xFFE8C078).copy(alpha = 0.50f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            todayPainting.drawableRes?.let { res ->
                Image(
                    painter = painterResource(res),
                    contentDescription = todayPainting.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(gradient)
                    .padding(16.dp)
            ) {
                val isCompact = maxWidth < 520.dp
                val streakBadge: @Composable () -> Unit = {
                    Surface(
                        color = Color(0xFFFBBF24).copy(alpha = 0.22f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "🔥 ${strings.streakLabel}: $streak",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                val trophyBox: @Composable (Int) -> Unit = { boxDp ->
                    Surface(
                        color = Color(0xFFE8C078).copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFE8C078).copy(alpha = 0.45f)),
                        modifier = Modifier.size(boxDp.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size((boxDp * 0.56f).dp)
                            )
                        }
                    }
                }

                if (isCompact) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            trophyBox(44)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = strings.dailyHeroTitle,
                                        fontSize = 15.sp,
                                        letterSpacing = (-0.2).sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    streakBadge()
                                }
                                Text(
                                    text = "${todayPainting.title} · $dailyPiecesLabel · $todayDateKey",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onOpenLeaderboard,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.rankingBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Button(
                                onClick = onPlayToday,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFE8C078),
                                    contentColor = Color(0xFF1F1404)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.playDailyNow, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                            }
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        trophyBox(52)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.dailyHeroTitle,
                                    fontSize = 18.sp,
                                    letterSpacing = (-0.3).sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                streakBadge()
                            }
                            Text(
                                text = "${todayPainting.title} · $dailyPiecesLabel · $todayDateKey",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.94f),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenLeaderboard,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                        ) {
                            Text(strings.rankingBtn)
                        }
                        Button(
                            onClick = onPlayToday,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE8C078),
                                contentColor = Color(0xFF1F1404)
                            )
                        ) {
                            Text(strings.playDailyNow, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

private fun collectionIconFor(id: String): ImageVector = when (id) {
    "monuments_iconic" -> Icons.Default.AccountBalance
    "fountains_iconic" -> Icons.Default.WaterDrop
    "bridges_iconic" -> Icons.Default.Public
    "wonders_plazas" -> Icons.Default.AutoAwesome
    "castles_palaces" -> Icons.Default.Castle
    "wiki_cathedrals" -> Icons.Default.AccountBalance
    "wiki_skyscrapers" -> Icons.Default.Apartment
    "wiki_beaches" -> Icons.Default.BeachAccess
    "wiki_ships" -> Icons.Default.DirectionsBoat
    "wiki_trains" -> Icons.Default.DirectionsTransit
    "wiki_cars" -> Icons.Default.DirectionsCar
    "wiki_mountains" -> Icons.Default.Landscape
    "wiki_waterfalls" -> Icons.Default.WaterDrop
    "nasa_space" -> Icons.Default.Star
    "wiki_maps" -> Icons.Default.Map
    "wiki_animals" -> Icons.Default.Pets
    "wiki_forests" -> Icons.Default.Park
    "wiki_flowers" -> Icons.Default.LocalFlorist
    "kids_animals_cute", "kids_dinos_ocean", "kids_space_trains", "kids_nature_butterflies", "kids_castles_fairy" -> Icons.Default.ChildCare
    else -> Icons.Default.Collections
}

@Composable
private fun ModernCollectionCard(
    collection: MuseumCollection,
    localizedName: String,
    locked: Boolean,
    onClick: () -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(Color(collection.accentStart), Color(collection.accentEnd))
    )
    val fallbackDrawable = remember(collection.id) { PaintingCatalog.collectionFallbackDrawable(collection.id) }
    val preview = collection.previewUrl
    var coverBitmap by remember(preview) {
        mutableStateOf<ImageBitmap?>(MuseumRepository.peekCachedImage(preview, isThumbnail = true))
    }
    if (preview != null && coverBitmap == null) {
        LaunchedEffect(preview) {
            coverBitmap = MuseumRepository.loadCachedImage(preview, isThumbnail = true)
        }
    }
    val remoteAlpha by animateFloatAsState(
        targetValue = if (coverBitmap != null) 1f else 0f,
        animationSpec = tween(durationMillis = 180)
    )
    val badgeBg = when (collection.badge) {
        "TOP" -> Color(0xFF059669)
        "4K" -> Color(0xFF0284C7)
        "NEW" -> Color(0xFFD97706)
        "RETRO" -> Color(0xFFB45309)
        "PRO" -> Color(0xFF9333EA)
        "3+" -> Color(0xFFEC4899)
        else -> Color(0xFF0F172A)
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(collection.accentStart).copy(alpha = 0.72f),
                    Color.White.copy(alpha = 0.22f),
                    Color(collection.accentEnd).copy(alpha = 0.72f)
                )
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
        ) {
            fallbackDrawable?.let { res ->
                Image(
                    painter = painterResource(res),
                    contentDescription = localizedName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            coverBitmap?.let { bmp ->
                Image(
                    bitmap = bmp,
                    contentDescription = localizedName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(remoteAlpha)
                )
            }

            // Editorial vertical scrim so title and badge pop over vivid photos
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x28090F1D),
                                Color(0x45090F1D),
                                Color(0xEB090F1D)
                            )
                        )
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.42f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.26f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = collectionIconFor(collection.id),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Surface(
                        color = badgeBg.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.26f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (locked) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                            }
                            Text(
                                text = collection.badge,
                                style = MaterialTheme.typography.labelSmall,
                                letterSpacing = 0.6.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomStart),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = localizedName,
                        fontSize = 17.sp,
                        letterSpacing = (-0.2).sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = collection.city,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 0.15.sp,
                        color = Color.White.copy(alpha = 0.90f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsDialog(
    currentLanguage: AppLanguage,
    soundEnabled: Boolean,
    playerName: String,
    birthYear: Int?,
    isMinorSafeMode: Boolean,
    isPrivacyOptionsRequired: Boolean,
    onChangeLanguage: (AppLanguage) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onChangePlayerName: (String) -> Unit,
    onRequestChangeBirthYear: () -> Unit,
    onOpenPrivacyOptions: () -> Unit,
    onOpenProtectedUrl: (String, String) -> Unit,
    onShareApp: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    var nameDraft by remember(playerName) { mutableStateOf(playerName) }
    var showFeedbackForm by remember { mutableStateOf(false) }
    var feedbackText by remember { mutableStateOf("") }
    var feedbackSending by remember { mutableStateOf(false) }
    var feedbackStatus by remember { mutableStateOf<String?>(null) }
    var shareCopiedNotice by remember { mutableStateOf(false) }
    var showBugForm by remember { mutableStateOf(false) }
    var bugTitle by remember { mutableStateOf("") }
    var bugDescription by remember { mutableStateOf("") }
    var bugSending by remember { mutableStateOf(false) }
    var bugFeedback by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.settingsTitle, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = strings.languageSectionTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = lang == currentLanguage,
                            onClick = { onChangeLanguage(lang) },
                            leadingIcon = if (lang == currentLanguage) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            label = { Text("${lang.shortTag} · ${lang.nativeName}") }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.soundSectionTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = strings.soundSectionSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = soundEnabled, onCheckedChange = onToggleSound)
                }

                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = {
                        nameDraft = it
                        onChangePlayerName(it)
                    },
                    label = { Text(strings.playerNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showBugForm = !showBugForm },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BugReport,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Reportar fallo / Bug",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = if (showBugForm) "Ocultar" else "Abrir",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (showBugForm) {
                            OutlinedTextField(
                                value = bugTitle,
                                onValueChange = { bugTitle = it },
                                label = { Text("Resumen del fallo") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = bugDescription,
                                onValueChange = { bugDescription = it },
                                label = { Text("Qué ocurrió o dónde falla") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                            bugFeedback?.let { msg ->
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg.startsWith("Enviado")) Color(0xFF16A34A) else MaterialTheme.colorScheme.error
                                )
                            }
                            Button(
                                enabled = !bugSending && (bugTitle.isNotBlank() || bugDescription.isNotBlank()),
                                onClick = {
                                    bugSending = true
                                    bugFeedback = null
                                    scope.launch {
                                        val (ok, err) = BugReportRepository.submitReport(
                                            reportType = "user_bug",
                                            severity = "medium",
                                            title = bugTitle.trim(),
                                            description = bugDescription.trim(),
                                            screen = "settings"
                                        )
                                        bugSending = false
                                        if (ok) {
                                            bugFeedback = "Enviado correctamente al canal de fallos."
                                            bugTitle = ""
                                            bugDescription = ""
                                        } else {
                                            bugFeedback = err ?: "No se pudo enviar."
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (bugSending) "Enviando..." else "Enviar fallo")
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onShareApp()
                                    if (PlatformQrBridge.deviceRole != "mobile") {
                                        shareCopiedNotice = true
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = strings.shareAppTitle,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.shareAppTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = if (shareCopiedNotice) strings.shareCopiedMsg else strings.shareAppSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (shareCopiedNotice) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = strings.rateAppTitle,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.rateAppTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = strings.rateAppSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onOpenProtectedUrl(
                                        strings.ratePlayStoreBtn,
                                        "market://details?id=com.edgefirst.puzzle"
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.ratePlayStoreBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = {
                                    showFeedbackForm = !showFeedbackForm
                                    feedbackStatus = null
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(strings.sendFeedbackBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (showFeedbackForm) {
                            OutlinedTextField(
                                value = feedbackText,
                                onValueChange = { feedbackText = it },
                                label = { Text(strings.feedbackPlaceholder) },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                            feedbackStatus?.let { msg ->
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg == strings.feedbackSentMsg) Color(0xFF16A34A) else MaterialTheme.colorScheme.error
                                )
                            }
                            Button(
                                enabled = !feedbackSending && feedbackText.isNotBlank(),
                                onClick = {
                                    feedbackSending = true
                                    feedbackStatus = null
                                    scope.launch {
                                        val (ok, err) = BugReportRepository.submitReport(
                                            reportType = "user_feedback",
                                            severity = "low",
                                            title = "Opinión / Feedback ($playerName)",
                                            description = feedbackText.trim(),
                                            screen = "settings_feedback"
                                        )
                                        feedbackSending = false
                                        if (ok) {
                                            feedbackStatus = strings.feedbackSentMsg
                                            feedbackText = ""
                                        } else {
                                            feedbackStatus = err ?: "No se pudo enviar."
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (feedbackSending) "..." else strings.sendFeedbackBtn)
                            }
                        }
                    }
                }

                val activeStore = LocalProStoreController.current
                if (!activeStore?.activeLicenseKey.isNullOrBlank()) {
                    val licenseKey = activeStore?.activeLicenseKey.orEmpty()
                    var keyCopied by remember(licenseKey) { mutableStateOf(false) }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Licencia Pro · PC y Mac (Stripe)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = licenseKey,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (!activeStore?.activeEmailMasked.isNullOrBlank()) {
                                Text(
                                    text = "Email: ${activeStore?.activeEmailMasked} · Válida en hasta 3 ordenadores Windows/Mac",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    com.example.puzzle.network.shareAppText("EdgeFirst Puzzle Pro", licenseKey)
                                    keyCopied = true
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (keyCopied) "Clave copiada al portapapeles" else "Copiar clave de licencia")
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Contacto y Privacidad",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "edgefirstpuzzle@proton.me",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable {
                                onOpenProtectedUrl("Contacto (email)", "mailto:edgefirstpuzzle@proton.me")
                            }
                        )
                        Text(
                            text = "Ver política de privacidad (edgefirst.es/privacidad.html)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable {
                                onOpenProtectedUrl("Política de privacidad", "https://edgefirst.es/privacidad.html")
                            }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Edad (+3) y RGPD",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = buildString {
                                append("Año guardado: ${birthYear?.toString() ?: "No definido"} · ")
                                if (isMinorSafeMode) {
                                    append("Modo protegido (<16 años): anuncios G no personalizados, sin chat online y con control parental.")
                                } else {
                                    append("Adulto (16+): anuncios aptos para todos los públicos (G) con consentimiento RGPD.")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onRequestChangeBirthYear,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cambiar año de nacimiento")
                        }
                        if (isPrivacyOptionsRequired) {
                            OutlinedButton(
                                onClick = onOpenPrivacyOptions,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Privacidad de anuncios (RGPD)")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(strings.closeBtn)
            }
        }
    )
}

@Composable
private fun DailyChallengeDialog(
    dailyInfo: DailyChallengeInfo?,
    streak: Int,
    defaultPlayerName: String,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
    onStartDaily: (DailyChallengeInfo, Painting, DifficultyLevel, String) -> Unit
) {
    val strings = LocalAppStrings.current
    var playerName by remember(defaultPlayerName) { mutableStateOf(defaultPlayerName) }
    val todayKey = dailyInfo?.dateKey?.takeIf { it.length >= 10 } ?: PlatformStorage.currentLocalDateKey()
    val resolvedDaily = dailyInfo?.copy(dateKey = todayKey, difficultyId = "36") ?: DailyChallengeInfo(
        dateKey = todayKey,
        seed = PaintingCatalog.dailySeedForDate(todayKey),
        paintingIndex = 0,
        difficultyId = "36"
    )
    val dailyPainting = PaintingCatalog.dailyPaintingForDate(todayKey)
    val dailyDiff = DefaultDifficulties.first { it.id == "36" }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD97706))
                Text(strings.dailyHeroTitle, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${dailyPainting.title} · ${dailyDiff.label} (${resolvedDaily.dateKey})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "🔥 ${strings.streakLabel}: $streak",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = { Text(strings.yourNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.rankingBtn, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    TextButton(onClick = onRefresh) { Text("↻") }
                }
                if (resolvedDaily.leaderboard.isEmpty()) {
                    Text(
                        text = "Sé el primero en registrar un tiempo hoy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    resolvedDaily.leaderboard.take(10).forEachIndexed { idx, entry ->
                        val mins = entry.elapsedSeconds / 60
                        val secs = entry.elapsedSeconds % 60
                        val tStr = "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("#${idx + 1} ${entry.playerName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                            Text(tStr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onStartDaily(resolvedDaily, dailyPainting, dailyDiff, playerName.ifBlank { "Jugador" }) }) {
                Text(strings.playDailyNow)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.closeBtn) }
        }
    )
}

@Composable
private fun OpenShareCodeDialog(
    onDismiss: () -> Unit,
    onOpenShared: (SharedPuzzleData, Painting, DifficultyLevel) -> Unit
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    var codeInput by remember { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Share, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(strings.enterCodeTitle, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = {
                        codeInput = it.uppercase()
                        errorMsg = null
                    },
                    label = { Text(strings.codeBtn) },
                    placeholder = { Text("Ej. K7M2PX") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                errorMsg?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy && codeInput.isNotBlank(),
                onClick = {
                    isBusy = true
                    errorMsg = null
                    scope.launch {
                        val (shared, err) = OnlineMatchRepository.fetchSharedPuzzle(codeInput)
                        isBusy = false
                        if (shared != null) {
                            val painting = Painting(
                                id = "shared_${shared.code}",
                                title = shared.title,
                                artist = shared.artist,
                                year = "Compartido",
                                museum = "Código ${shared.code}",
                                style = CutStyle.fromId(shared.cutStyleId).label,
                                description = "Puzzle compartido mediante código ${shared.code}",
                                thumbnailUrl = shared.imageUrl,
                                imageUrl = shared.imageUrl,
                                isUnlockedByDefault = true
                            )
                            val diff = DefaultDifficulties.firstOrNull { it.id == shared.difficultyId }
                                ?: DifficultyLevel(shared.difficultyId, "${shared.rows * shared.cols} piezas", shared.rows, shared.cols, "Compartido")
                            onOpenShared(shared, painting, diff)
                        } else {
                            errorMsg = err ?: "No encontrado."
                        }
                    }
                }
            ) {
                Text(if (isBusy) "..." else strings.openPuzzleBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.closeBtn) }
        }
    )
}

@Composable
private fun ProUpgradeDialog(
    onDismiss: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onActivatePro: () -> Unit
) {
    val store = LocalProStoreController.current
    val isStripeDesktop = store?.providerName.equals("Stripe", ignoreCase = true)
    val priceText = store?.priceLabel
    val isBusy = store?.isBusy == true
    val buyLabel = when {
        isStripeDesktop && isBusy -> "Procesando..."
        isStripeDesktop -> "Comprar con Stripe · ${priceText?.takeIf { it.isNotBlank() } ?: "9,90 €"}"
        !priceText.isNullOrBlank() -> "Comprar en Google Play · $priceText"
        else -> "Conectar con Google Play"
    }
    var licenseInput by remember { mutableStateOf("") }
    var showLicenseEntry by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = if (isStripeDesktop) "EdgeFirst Puzzle Pro · PC y Mac" else "EdgeFirst Puzzle Pro",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    if (isStripeDesktop) {
                        "Pago único de ${priceText ?: "9,90 €"} (IVA incluido) con Stripe. Licencia de por vida válida para Windows y Mac (hasta 3 ordenadores):"
                    } else {
                        "Desbloquea todas las funciones Pro exclusivamente en Google Play Store:"
                    }
                )
                Text(
                    "• Puzzles grandes de 100 hasta 1.000 piezas (Free incluye hasta 64 piezas)\n" +
                        "• Carga tus propias fotos e imágenes en cualquier puzzle\n" +
                        "• Todos los fondos de tablero\n" +
                        "• Pistas ilimitadas y cero anuncios" +
                        if (isStripeDesktop) "\n• Sin necesidad de vincular móvil tras cada puzzle" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (store?.isStatusError == true) {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(10.dp)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                        }
                        Text(
                            text = store?.statusMessage ?: if (isStripeDesktop) {
                                "Pago único seguro con Stripe (tarjeta, Apple Pay / Google Pay). Activación automática al terminar."
                            } else if (store?.isBillingReady == true) {
                                "Google Play Billing conectado · pago único seguro en Play Store."
                            } else {
                                "Compra única segura gestionada por Google Play Billing."
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (store?.isStatusError == true) {
                                MaterialTheme.colorScheme.onErrorContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            }
                        )
                    }
                }
                if (isStripeDesktop && store?.hasPendingCheckout == true && store.onCheckPendingPayment != null) {
                    Button(
                        enabled = !isBusy,
                        onClick = store.onCheckPendingPayment,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ya he pagado · Verificar ahora")
                    }
                }
                if (store != null && store.supportsLicenseKeyEntry && store.onActivateWithKeyOrEmail != null) {
                    if (!showLicenseEntry) {
                        OutlinedButton(
                            enabled = !isBusy,
                            onClick = { showLicenseEntry = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("¿Ya compraste? Activar con clave o email")
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Activar en este PC o Mac",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                OutlinedTextField(
                                    value = licenseInput,
                                    onValueChange = { licenseInput = it },
                                    singleLine = true,
                                    label = { Text("Clave PUZ-XXXX-XXXX-XXXX o email Stripe") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        enabled = !isBusy && licenseInput.trim().length >= 5,
                                        onClick = { store.onActivateWithKeyOrEmail.invoke(licenseInput.trim()) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Activar licencia")
                                    }
                                    OutlinedButton(
                                        enabled = !isBusy,
                                        onClick = store.onRestorePro
                                    ) {
                                        Text("Comprobar equipo")
                                    }
                                }
                            }
                        }
                    }
                } else if (store != null) {
                    OutlinedButton(
                        enabled = !isBusy,
                        onClick = store.onRestorePro,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Restaurar compra de Play Store")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                onClick = {
                    if (store != null) store.onBuyPro() else onDismiss()
                }
            ) {
                Text(buyLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
private fun PaintingCard(
    painting: Painting,
    puzzleNumber: Int,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val numTag = "#${puzzleNumber.toString().padStart(2, '0')}"
    val thumbUrl = painting.thumbnailUrl
    var remoteBitmap by remember(thumbUrl) {
        mutableStateOf<ImageBitmap?>(MuseumRepository.peekCachedImage(thumbUrl, isThumbnail = true))
    }
    var loadFinished by remember(thumbUrl) { mutableStateOf(remoteBitmap != null) }
    if (painting.drawableRes == null && thumbUrl != null && remoteBitmap == null) {
        LaunchedEffect(thumbUrl) {
            loadFinished = false
            remoteBitmap = MuseumRepository.loadCachedImage(thumbUrl, isThumbnail = true)
            loadFinished = true
        }
    }
    val remoteAlpha by animateFloatAsState(
        targetValue = if (remoteBitmap != null) 1f else 0f,
        animationSpec = tween(durationMillis = 180)
    )

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isCompleted) 1.8.dp else 1.dp,
            color = if (isCompleted) Color(0xFF34D399).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.10f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                when {
                    painting.drawableRes != null -> {
                        Image(
                            painter = painterResource(painting.drawableRes),
                            contentDescription = painting.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    remoteBitmap != null -> {
                        remoteBitmap?.let { bmp ->
                            Image(
                                bitmap = bmp,
                                contentDescription = painting.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().alpha(remoteAlpha)
                            )
                        }
                    }
                    loadFinished -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Collections,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    else -> {
                        ShimmerPlaceholder(modifier = Modifier.fillMaxSize())
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f)),
                                startY = 120f
                            )
                        )
                )
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (isUnlocked) "$numTag · ${painting.style}" else "$numTag · ${painting.style} · PRO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (isCompleted) {
                    Surface(
                        color = Color(0xFF059669).copy(alpha = 0.94f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = strings.doneBadge,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = strings.doneBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
                if (!isUnlocked) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.72f),
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Solo Pro",
                                tint = Color.White
                            )
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = painting.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${painting.artist} · ${painting.year}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = painting.museum,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = when {
                        isCompleted -> Icons.Default.CheckCircle
                        isUnlocked -> Icons.Default.PlayArrow
                        else -> Icons.Default.Lock
                    },
                    contentDescription = if (isCompleted) strings.doneBadge else null,
                    tint = if (isCompleted) Color(0xFF34D399) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PuzzleSetupDialog(
    painting: Painting,
    isPro: Boolean,
    onRequestPro: () -> Unit,
    onDismiss: () -> Unit,
    onStart: (DifficultyLevel, BoardTheme, Boolean, Boolean, CutStyle) -> Unit
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val rewardedLauncher = LocalRewardedAdLauncher.current ?: LocalMobileAdUnlockLauncher.current

    val isKidsPuzzle = remember(painting.id, painting.style, painting.museum) {
        painting.id.startsWith("kids_") || painting.style.contains("3+") || painting.museum.contains("3+")
    }
    var selectedDifficulty by remember(painting.id, isKidsPuzzle) {
        val defaultNormal = if (PlatformQrBridge.deviceRole == "mobile") {
            DefaultDifficulties.first { it.id == "36" }
        } else {
            DefaultDifficulties[3]
        }
        mutableStateOf(if (isKidsPuzzle) DefaultDifficulties[0] else defaultNormal)
    }
    var trialUnlockedDiffId by remember(painting.id) { mutableStateOf<String?>(null) }
    var trialPendingDiff by remember(painting.id) { mutableStateOf<DifficultyLevel?>(null) }
    var trialAdBusy by remember(painting.id) { mutableStateOf(false) }
    var trialAdError by remember(painting.id) { mutableStateOf<String?>(null) }
    val isDarkTheme = LocalIsDarkTheme.current
    var selectedTheme by remember(isDarkTheme) {
        mutableStateOf(if (isDarkTheme) DefaultBoardThemes[0] else DefaultBoardThemes[1])
    }
    var selectedCutStyle by remember { mutableStateOf(CutStyle.CLASSIC) }
    var showGhost by remember(painting.id, isKidsPuzzle) { mutableStateOf(true) }
    var enableRotation by remember(painting.id, isKidsPuzzle) { mutableStateOf(!isKidsPuzzle) }
    var shareStatus by remember { mutableStateOf<String?>(null) }
    var isSharing by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(painting.title, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "${painting.artist} (${painting.year})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isKidsPuzzle) {
                    Surface(
                        color = Color(0xFFEC4899).copy(alpha = 0.20f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFEC4899).copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "🧸 ${strings.kidsAgeTag}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Text(
                    text = painting.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "${strings.difficultyTitle} (${selectedDifficulty.rows}×${selectedDifficulty.cols} · ${selectedDifficulty.recommendedFor})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DefaultDifficulties.forEach { diff ->
                        val locked = diff.isProOnly && !isPro && trialUnlockedDiffId != diff.id
                        FilterChip(
                            selected = diff.id == selectedDifficulty.id,
                            onClick = {
                                if (locked) {
                                    if (rewardedLauncher != null) {
                                        trialPendingDiff = diff
                                        trialAdError = null
                                    } else {
                                        onRequestPro()
                                    }
                                } else {
                                    trialPendingDiff = null
                                    selectedDifficulty = diff
                                }
                            },
                            leadingIcon = if (locked) {
                                {
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else null,
                            label = { Text(diff.label) }
                        )
                    }
                }

                trialPendingDiff?.let { targetDiff ->
                    val isEs = LocalAppLanguage.current == AppLanguage.ES
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isEs) {
                                    "Probar ${targetDiff.label} gratis (1 partida)"
                                } else {
                                    "Try ${targetDiff.label} free (1 game)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEs) {
                                    "Desbloquea este tablero de ${targetDiff.label} para esta partida viendo 1 vídeo breve, o pasa a Pro para siempre."
                                } else {
                                    "Unlock this ${targetDiff.label} board for one game by watching 1 short video, or upgrade to Pro forever."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            trialAdError?.let { err ->
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    enabled = !trialAdBusy,
                                    onClick = {
                                        val launcher = rewardedLauncher ?: return@Button
                                        trialAdBusy = true
                                        trialAdError = null
                                        launcher.showAd(
                                            {
                                                trialAdBusy = false
                                                trialUnlockedDiffId = targetDiff.id
                                                selectedDifficulty = targetDiff
                                                trialPendingDiff = null
                                            },
                                            { err ->
                                                trialAdBusy = false
                                                trialAdError = err
                                            }
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        if (trialAdBusy) {
                                            if (isEs) "Cargando..." else "Loading..."
                                        } else {
                                            if (isEs) "Ver vídeo" else "Watch video"
                                        }
                                    )
                                }
                                OutlinedButton(
                                    enabled = !trialAdBusy,
                                    onClick = {
                                        trialPendingDiff = null
                                        onRequestPro()
                                    }
                                ) {
                                    Text(if (isEs) "Ir a Pro" else "Go Pro")
                                }
                            }
                        }
                    }
                }

                Text(
                    text = strings.cutStyleTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CutStyle.entries.forEach { style ->
                        FilterChip(
                            selected = style == selectedCutStyle,
                            onClick = {
                                selectedCutStyle = style
                                if (style == CutStyle.EXPERT) showGhost = false
                            },
                            label = { Text(strings.cutStyleLabel(style)) }
                        )
                    }
                }

                Text(
                    text = "${strings.boardThemeTitle}: ${selectedTheme.name}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DefaultBoardThemes.forEach { theme ->
                        val isSelected = theme.id == selectedTheme.id
                        val locked = theme.isProOnly && !isPro
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(theme.boardSurfaceColor)
                                .border(
                                    BorderStroke(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else theme.frameColor
                                    ),
                                    shape = CircleShape
                                )
                                .clickable {
                                    if (locked) onRequestPro() else selectedTheme = theme
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (locked) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Pro",
                                    tint = if (theme.isDark) Color.White else Color.Black,
                                    modifier = Modifier.size(14.dp)
                                )
                            } else if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = theme.name,
                                    tint = if (theme.isDark) Color.White else Color.Black,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            strings.ghostGuideTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            strings.ghostGuideSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = showGhost && selectedCutStyle != CutStyle.EXPERT,
                        enabled = selectedCutStyle != CutStyle.EXPERT,
                        onCheckedChange = { showGhost = it }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            strings.rotationTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            strings.rotationSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = enableRotation, onCheckedChange = { enableRotation = it })
                }

                if (!(painting.imageUrl ?: painting.thumbnailUrl).isNullOrBlank()) {
                    OutlinedButton(
                        onClick = {
                            isSharing = true
                            shareStatus = null
                            scope.launch {
                                val (code, err) = OnlineMatchRepository.createSharedPuzzle(painting, selectedDifficulty, selectedCutStyle)
                                isSharing = false
                                if (code != null) {
                                    clipboard.setText(AnnotatedString(code))
                                    shareStatus = "${strings.shareCodeCopiedPrefix} $code"
                                } else {
                                    shareStatus = err
                                }
                            }
                        },
                        enabled = !isSharing,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.shareCodeBtn)
                    }
                    shareStatus?.let {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onStart(selectedDifficulty, selectedTheme, showGhost && selectedCutStyle != CutStyle.EXPERT, enableRotation, selectedCutStyle) }) {
                Text("${strings.playPiecesBtn} (${selectedDifficulty.totalPieces})")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.backBtn)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnlineCompetitionDialog(
    isPro: Boolean,
    defaultPlayerName: String,
    onDismiss: () -> Unit,
    onStartMatch: (OnlineRoomState, Painting, DifficultyLevel, String) -> Unit
) {
    val strings = LocalAppStrings.current
    val isMinorSafeMode = LocalIsMinorSafeMode.current
    val scope = rememberCoroutineScope()
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var playerName by remember(defaultPlayerName) { mutableStateOf(defaultPlayerName) }
    var onlineMode by remember { mutableStateOf("coop") } // "versus" o "coop"
    var chatEnabled by remember(isMinorSafeMode) { mutableStateOf(!isMinorSafeMode) }
    val effectiveChatEnabled = chatEnabled && !isMinorSafeMode
    var roomCodeInput by remember { mutableStateOf("") }
    var selectedPainting by remember { mutableStateOf(PaintingCatalog.paintings.first()) }
    var selectedDifficulty by remember { mutableStateOf(DefaultDifficulties[2]) }
    var createdRoom by remember { mutableStateOf<OnlineRoomState?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    fun resolveRoomPaintingAndDifficulty(room: OnlineRoomState): Pair<Painting, DifficultyLevel> {
        val catalogMatch = PaintingCatalog.paintings.firstOrNull { it.id == room.paintingId }
        val painting = catalogMatch ?: if (room.paintingImageUrl.isNotBlank()) {
            Painting(
                id = room.paintingId.ifBlank { "online_${room.roomCode}" },
                title = room.paintingTitle,
                artist = if (room.mode == "coop") "Cooperativo Online" else "Competición Online",
                year = if (room.mode == "coop") "2-4" else "1 vs 1",
                museum = "Sala ${room.roomCode}",
                style = "Online",
                description = "Partida online",
                thumbnailUrl = room.paintingImageUrl,
                imageUrl = room.paintingImageUrl,
                isUnlockedByDefault = true
            )
        } else {
            PaintingCatalog.paintings.first()
        }
        val diff = DefaultDifficulties.firstOrNull { it.id == room.difficultyId }
            ?: DifficultyLevel(
                id = room.difficultyId,
                label = "${room.totalPieces} piezas",
                rows = room.rows,
                cols = room.cols,
                recommendedFor = "Online"
            )
        return painting to diff
    }

    LaunchedEffect(createdRoom?.roomCode) {
        val waitingRoom = createdRoom ?: return@LaunchedEffect
        while (createdRoom?.roomCode == waitingRoom.roomCode) {
            delay(900)
            val updated = OnlineMatchRepository.fetchRoomState(waitingRoom.roomCode, waitingRoom.role)
            if (updated != null && (updated.guest != null || updated.players.size > 1 || updated.status == "playing")) {
                val (p, d) = resolveRoomPaintingAndDifficulty(updated)
                createdRoom = null
                onStartMatch(updated, p, d, playerName)
                break
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text(strings.onlineTitle, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = onlineMode == "coop",
                        onClick = { onlineMode = "coop"; createdRoom = null },
                        label = { Text(strings.coopTab) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = onlineMode == "versus",
                        onClick = { onlineMode = "versus"; createdRoom = null },
                        label = { Text(strings.versusTab) },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = { Text(strings.yourNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Chat en la sala",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = when {
                                isMinorSafeMode -> "Desactivado en modo protegido (<16 años)"
                                effectiveChatEnabled -> "Activado para hablar durante la partida"
                                else -> "Desactivado (solo tablero)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = effectiveChatEnabled,
                        enabled = !isMinorSafeMode,
                        onCheckedChange = { if (!isMinorSafeMode) chatEnabled = it }
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PaintingCatalog.paintings.take(12), key = { it.id }) { p ->
                        FilterChip(
                            selected = selectedPainting.id == p.id,
                            onClick = { selectedPainting = p },
                            label = { Text(p.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DefaultDifficulties.filter { isPro || !it.isProOnly }.forEach { diff ->
                        FilterChip(
                            selected = selectedDifficulty.id == diff.id,
                            onClick = { selectedDifficulty = diff },
                            label = { Text(diff.label) }
                        )
                    }
                }

                if (onlineMode == "versus") {
                    Button(
                        onClick = {
                            isBusy = true
                            statusMessage = "Buscando rival disponible..."
                            scope.launch {
                                val res = OnlineMatchRepository.findMatch(playerName, selectedPainting, selectedDifficulty, chatEnabled = effectiveChatEnabled)
                                isBusy = false
                                if (res.room != null) {
                                    val (p, d) = resolveRoomPaintingAndDifficulty(res.room)
                                    onStartMatch(res.room, p, d, playerName)
                                } else {
                                    statusMessage = res.error ?: "No se pudo conectar."
                                }
                            }
                        },
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(strings.findRivalBtn)
                    }
                }

                OutlinedButton(
                    onClick = {
                        isBusy = true
                        statusMessage = "Creando sala ${if (onlineMode == "coop") "cooperativa" else "1v1"}..."
                        scope.launch {
                            val res = OnlineMatchRepository.createRoom(
                                playerName = playerName,
                                painting = selectedPainting,
                                difficulty = selectedDifficulty,
                                isPublic = false,
                                mode = onlineMode,
                                chatEnabled = effectiveChatEnabled
                            )
                            isBusy = false
                            if (res.room != null) {
                                createdRoom = res.room
                                statusMessage = "Sala creada: ${res.room.roomCode}"
                            } else {
                                statusMessage = res.error ?: "Error al crear sala."
                            }
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (onlineMode == "coop") strings.createCoopRoomBtn else strings.createPrivateRoomBtn)
                }

                createdRoom?.let { room ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "ID de sala (${if (room.mode == "coop") "Coop 2-4" else "1v1"}): ${room.roomCode}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Esperando al otro jugador: al unirse con esta ID, entrarás automático al tablero.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { clipboard.setText(AnnotatedString(room.roomCode)) }) {
                                    Text("Copiar ID")
                                }
                                Button(onClick = { onStartMatch(room, selectedPainting, selectedDifficulty, playerName) }) {
                                    Text("Entrar al tablero")
                                }
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = roomCodeInput,
                        onValueChange = { roomCodeInput = it.uppercase() },
                        label = { Text("ID de sala") },
                        placeholder = { Text("Ej. PX482A") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            isBusy = true
                            statusMessage = "Uniéndose a ${roomCodeInput.trim().uppercase()}..."
                            scope.launch {
                                val res = OnlineMatchRepository.joinRoom(roomCodeInput, playerName)
                                isBusy = false
                                if (res.room != null) {
                                    val (p, d) = resolveRoomPaintingAndDifficulty(res.room)
                                    onStartMatch(res.room, p, d, playerName)
                                } else {
                                    statusMessage = res.error ?: "Sala no encontrada."
                                }
                            }
                        },
                        enabled = !isBusy && roomCodeInput.isNotBlank()
                    ) {
                        Text(strings.joinBtn)
                    }
                }

                if (isBusy) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(statusMessage ?: "...", style = MaterialTheme.typography.bodySmall)
                    }
                } else if (!statusMessage.isNullOrBlank()) {
                    Text(
                        text = statusMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.closeBtn)
            }
        }
    )
}
