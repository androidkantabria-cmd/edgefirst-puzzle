package com.example.puzzle.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.puzzle.data.CustomPhotoStore
import com.example.puzzle.data.GumroadConfig
import com.example.puzzle.data.MuseumRepository
import com.example.puzzle.data.OnlineMatchRepository
import com.example.puzzle.data.OnlineRoomState
import com.example.puzzle.data.PaintingCatalog
import com.example.puzzle.model.BoardTheme
import com.example.puzzle.model.DefaultBoardThemes
import com.example.puzzle.model.DefaultDifficulties
import com.example.puzzle.model.DifficultyLevel
import com.example.puzzle.model.MuseumCollection
import com.example.puzzle.model.Painting
import com.example.puzzle.model.WorldCollections
import com.example.puzzle.network.openExternalUrl
import com.example.puzzle.network.rememberPhotoPickerLauncher
import com.example.puzzle.storage.GameSaveRepository
import com.example.puzzle.storage.SavedPuzzleGame
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun GalleryScreen(
    isPro: Boolean,
    unlockedIds: Set<String>,
    hintsRemaining: Int,
    savedGame: SavedPuzzleGame?,
    onActivatePro: () -> Unit,
    onResumeSavedGame: (SavedPuzzleGame) -> Unit,
    onDiscardSavedGame: () -> Unit,
    onStartPuzzle: (Painting, DifficultyLevel, BoardTheme, Boolean, Boolean) -> Unit,
    onStartOnlineMatch: (OnlineRoomState, Painting, DifficultyLevel) -> Unit = { _, _, _ -> }
) {
    var activeTab by remember { mutableIntStateOf(1) } // 0 = Pack Offline, 1 = Galería HD (+1000)
    var selectedMuseum by remember { mutableStateOf<MuseumCollection?>(WorldCollections.getOrNull(2) ?: WorldCollections.first()) }
    var searchQuery by remember { mutableStateOf("") }
    var museumPaintings by remember { mutableStateOf<List<Painting>>(emptyList()) }
    var currentPage by remember { mutableIntStateOf(1) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var isLoadingMuseum by remember { mutableStateOf(false) }
    var museumError by remember { mutableStateOf<String?>(null) }

    var selectedPainting by remember { mutableStateOf<Painting?>(null) }
    var showProDialog by remember { mutableStateOf(false) }
    var showCoffeeDialog by remember { mutableStateOf(false) }
    var showOnlineDialog by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val photoPicker = rememberPhotoPickerLauncher { bitmap, fileName ->
        val customId = CustomPhotoStore.register(bitmap)
        selectedPainting = Painting(
            id = customId,
            title = fileName.ifBlank { "Mi foto" },
            artist = "Tu galería / archivo",
            year = "Personalizada",
            museum = "Imagen propia",
            style = "Foto propia",
            description = "Puzzle creado con tu propia imagen.",
            customImageId = customId,
            isUnlockedByDefault = true
        )
    }

    fun loadMuseum(museum: MuseumCollection) {
        if (museum.isProOnly && !isPro) {
            showProDialog = true
            return
        }
        selectedMuseum = museum
        currentPage = 1
        isLoadingMuseum = true
        museumError = null
        coroutineScope.launch {
            val res = MuseumRepository.fetchMuseumPaintings(museum, page = 1)
            museumPaintings = res
            isLoadingMuseum = false
            if (res.isEmpty()) {
                museumError = "No se pudieron cargar imágenes de ${museum.name}. Verifica tu conexión."
            }
        }
    }

    fun runSearch() {
        val q = searchQuery.trim()
        if (q.isEmpty()) return
        activeTab = 1
        selectedMuseum = null
        currentPage = 1
        isLoadingMuseum = true
        museumError = null
        coroutineScope.launch {
            val res = MuseumRepository.searchPaintings(q, page = 1)
            museumPaintings = res
            isLoadingMuseum = false
            if (res.isEmpty()) {
                museumError = "No se encontraron imágenes para \"$q\"."
            }
        }
    }

    fun loadMore() {
        if (isLoadingMore) return
        val nextPage = currentPage + 1
        isLoadingMore = true
        coroutineScope.launch {
            val extra = selectedMuseum?.let { MuseumRepository.fetchMuseumPaintings(it, page = nextPage) }
                ?: MuseumRepository.searchPaintings(searchQuery.trim(), page = nextPage)
            if (extra.isNotEmpty()) {
                currentPage = nextPage
                museumPaintings = (museumPaintings + extra).distinctBy { it.id }
            }
            isLoadingMore = false
        }
    }

    LaunchedEffect(activeTab) {
        if (activeTab == 1 && museumPaintings.isEmpty() && !isLoadingMuseum) {
            selectedMuseum?.let { loadMuseum(it) }
        }
    }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Extension,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PanoraMix Puzzle",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPro) "Edición Pro · Sin anuncios" else "Versión Free · Con anuncios",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { showOnlineDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = "Competición Online 1v1",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(onClick = { photoPicker.launch() }) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Elegir foto propia",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = { showCoffeeDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.LocalCafe,
                                contentDescription = "Invítame a un café",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Surface(
                            onClick = { if (!isPro) showProDialog = true },
                            shape = RoundedCornerShape(20.dp),
                            color = if (isPro) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer,
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (isPro) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isPro) "PRO" else "Hazte Pro",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPro) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    PrimaryTabRow(selectedTabIndex = activeTab) {
                        Tab(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            text = { Text("Pack Offline") }
                        )
                        Tab(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            text = { Text("Galería HD (+1000)") }
                        )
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
            if (savedGame != null && activeTab == 0) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Partida guardada",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${savedGame.painting.title} (${savedGame.placedCount}/${savedGame.totalPieces} piezas)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(onClick = onDiscardSavedGame) {
                            Text("Descartar")
                        }
                        Button(onClick = { onResumeSavedGame(savedGame) }) {
                            Text("Continuar")
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text("Buscar paisajes, playas, rascacielos, coches, barcos, mapas...")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { runSearch() }) {
                    Icon(Icons.Default.Search, contentDescription = "Buscar")
                }
            }

            if (activeTab == 1) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(WorldCollections, key = { it.id }) { museum ->
                            val locked = museum.isProOnly && !isPro
                            FilterChip(
                                selected = selectedMuseum?.id == museum.id,
                                onClick = { loadMuseum(museum) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (locked) Icons.Default.Lock else Icons.Default.Collections,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text("${museum.name} · ${museum.city}") }
                            )
                        }
                    }

                    val famousTopics = remember {
                        listOf(
                            "Nebulosa NASA", "Paisaje 16:9", "Rascacielos", "Playas",
                            "Islas", "Barcos", "Coches", "Motos",
                            "Montañas", "Valles", "Mapas", "Atardecer",
                            "Bosques", "Océano", "Auroras", "Animales",
                            "Castillos", "Cómics Clásicos", "París", "Tokio",
                            "Flores", "Planetas"
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(famousTopics) { topic ->
                            FilterChip(
                                selected = selectedMuseum == null && searchQuery.equals(topic, ignoreCase = true),
                                onClick = {
                                    searchQuery = topic
                                    runSearch()
                                },
                                label = { Text(topic) }
                            )
                        }
                    }
                }
            }

            val localFiltered = remember(searchQuery) {
                val q = searchQuery.trim().lowercase()
                if (q.isEmpty()) PaintingCatalog.paintings
                else PaintingCatalog.paintings.filter { p ->
                    p.title.lowercase().contains(q) ||
                        p.artist.lowercase().contains(q) ||
                        p.museum.lowercase().contains(q) ||
                        p.style.lowercase().contains(q)
                }
            }
            val displayedPaintings = if (activeTab == 0) localFiltered else museumPaintings

            if (activeTab == 1 && isLoadingMuseum) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Cargando galería HD...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else if (activeTab == 1 && museumError != null && displayedPaintings.isEmpty()) {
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
                        Button(onClick = { selectedMuseum?.let { loadMuseum(it) } ?: runSearch() }) {
                            Text("Reintentar")
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 240.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(displayedPaintings, key = { it.id }) { painting ->
                        val isUnlocked = isPro || painting.isUnlockedByDefault || painting.id in unlockedIds
                        PaintingCard(
                            painting = painting,
                            isUnlocked = isUnlocked,
                            onClick = {
                                if (isUnlocked) {
                                    selectedPainting = painting
                                } else {
                                    showProDialog = true
                                }
                            }
                        )
                    }
                    if (activeTab == 1 && displayedPaintings.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                OutlinedButton(
                                    onClick = { loadMore() },
                                    enabled = !isLoadingMore
                                ) {
                                    Text(if (isLoadingMore) "Cargando más imágenes..." else "Cargar más imágenes (+50)")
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
                showProDialog = true
            },
            onDismiss = { selectedPainting = null },
            onStart = { difficulty, theme, showGhost, enableRotation ->
                selectedPainting = null
                onStartPuzzle(painting, difficulty, theme, showGhost, enableRotation)
            }
        )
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

    if (showCoffeeDialog) {
        CoffeeSupportDialog(onDismiss = { showCoffeeDialog = false })
    }

    if (showOnlineDialog) {
        OnlineCompetitionDialog(
            isPro = isPro,
            onDismiss = { showOnlineDialog = false },
            onStartMatch = { room, painting, difficulty ->
                showOnlineDialog = false
                onStartOnlineMatch(room, painting, difficulty)
            }
        )
    }
}

@Composable
private fun CoffeeSupportDialog(onDismiss: () -> Unit) {
    var configNotice by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.LocalCafe, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Invítame a un café", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Si disfrutas armando puzzles en PanoraMix Puzzle, puedes apoyar el proyecto " +
                        "invitándome a un café de forma segura a través de Gumroad."
                )
                Button(
                    onClick = {
                        if (GumroadConfig.isCoffeeConfigured) {
                            openExternalUrl(GumroadConfig.COFFEE_URL)
                            onDismiss()
                        } else {
                            configNotice = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Invitar a un café en Gumroad ☕")
                }
                if (configNotice) {
                    Text(
                        "Configura tu enlace de Gumroad en GumroadConfig.COFFEE_URL.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
private fun ProUpgradeDialog(
    onDismiss: () -> Unit,
    onActivatePro: () -> Unit
) {
    var licenseInput by remember { mutableStateOf("") }
    var codeError by remember { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }
    var gatewayNotice by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current

    fun verifyAndActivate(code: String) {
        if (isVerifying || code.isBlank()) return
        isVerifying = true
        codeError = false
        scope.launch {
            val ok = GameSaveRepository.verifyProCodeOrGumroad(code)
            isVerifying = false
            if (ok) onActivatePro() else codeError = true
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Museo Puzzle Pro", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Desbloquea la experiencia completa sin anuncios ni suscripciones:")
                Text(
                    "• Puzzles grandes de 100 hasta 1000 piezas\n" +
                        "• Todos los museos del mundo y buscador libre\n" +
                        "• Obras especiales (Klimt, Velázquez) y todos los fondos\n" +
                        "• Pistas ilimitadas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        if (GumroadConfig.isProConfigured) {
                            openExternalUrl(GumroadConfig.PRO_URL)
                        } else {
                            gatewayNotice = "Configura tu enlace de producto en GumroadConfig.PRO_URL."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Comprar en Gumroad (7,90 €)")
                }
                gatewayNotice?.let { msg ->
                    Text(
                        msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedTextField(
                    value = licenseInput,
                    onValueChange = { newVal ->
                        licenseInput = newVal
                        codeError = false
                        val trimmed = newVal.trim()
                        if (trimmed.length >= 30 && trimmed.count { it == '-' } == 3) {
                            verifyAndActivate(trimmed)
                        }
                    },
                    label = { Text("Código de licencia, Gumroad o regalo") },
                    placeholder = { Text("Pega tu clave de Gumroad o código") },
                    trailingIcon = {
                        TextButton(onClick = {
                            val clip = clipboardManager.getText()?.text?.trim().orEmpty()
                            if (clip.isNotEmpty()) {
                                licenseInput = clip
                                verifyAndActivate(clip)
                            }
                        }) {
                            Text("Pegar")
                        }
                    },
                    isError = codeError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (codeError) {
                    Text(
                        "Código no válido. Introduce tu clave de licencia de Gumroad.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isVerifying,
                onClick = { verifyAndActivate(licenseInput) }
            ) {
                Text(if (isVerifying) "Verificando..." else "Activar código")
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
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    var remoteBitmap by remember(painting.thumbnailUrl) { mutableStateOf<ImageBitmap?>(null) }
    var loadFinished by remember(painting.thumbnailUrl) { mutableStateOf(false) }
    val thumbUrl = painting.thumbnailUrl
    if (painting.drawableRes == null && thumbUrl != null) {
        LaunchedEffect(thumbUrl) {
            loadFinished = false
            remoteBitmap = MuseumRepository.loadCachedImage(thumbUrl)
            loadFinished = true
        }
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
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
                                modifier = Modifier.fillMaxSize()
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
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
                        }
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
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (isUnlocked) painting.style else "${painting.style} · PRO",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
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
                    imageVector = if (isUnlocked) Icons.Default.PlayArrow else Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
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
    onStart: (DifficultyLevel, BoardTheme, Boolean, Boolean) -> Unit
) {
    var selectedDifficulty by remember { mutableStateOf(DefaultDifficulties[2]) }
    var selectedTheme by remember { mutableStateOf(DefaultBoardThemes[0]) }
    var showGhost by remember { mutableStateOf(true) }
    var enableRotation by remember { mutableStateOf(true) }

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
                Text(
                    text = painting.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Dificultad (${selectedDifficulty.rows}×${selectedDifficulty.cols} · ${selectedDifficulty.recommendedFor})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DefaultDifficulties.forEach { diff ->
                        val locked = diff.isProOnly && !isPro
                        FilterChip(
                            selected = diff.id == selectedDifficulty.id,
                            onClick = {
                                if (locked) onRequestPro() else selectedDifficulty = diff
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

                Text(
                    text = "Fondo del tablero: ${selectedTheme.name}",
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
                            "Guía visual de fondo",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Muestra la pintura tenue como referencia",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = showGhost, onCheckedChange = { showGhost = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Rotación de piezas (90°)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Toca una pieza en el tablero para girarla",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = enableRotation, onCheckedChange = { enableRotation = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = { onStart(selectedDifficulty, selectedTheme, showGhost, enableRotation) }) {
                Text("Jugar (${selectedDifficulty.totalPieces} piezas)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Volver")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnlineCompetitionDialog(
    isPro: Boolean,
    onDismiss: () -> Unit,
    onStartMatch: (OnlineRoomState, Painting, DifficultyLevel) -> Unit
) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var playerName by remember { mutableStateOf("Jugador") }
    var roomCodeInput by remember { mutableStateOf("") }
    var selectedPainting by remember { mutableStateOf(PaintingCatalog.paintings.first()) }
    var selectedDifficulty by remember { mutableStateOf(DefaultDifficulties[2]) } // 16 piezas
    var createdRoom by remember { mutableStateOf<OnlineRoomState?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    fun resolveRoomPaintingAndDifficulty(room: OnlineRoomState): Pair<Painting, DifficultyLevel> {
        val catalogMatch = PaintingCatalog.paintings.firstOrNull { it.id == room.paintingId }
        val painting = catalogMatch ?: if (room.paintingImageUrl.isNotBlank()) {
            Painting(
                id = room.paintingId.ifBlank { "online_${room.roomCode}" },
                title = room.paintingTitle,
                artist = "Competición Online",
                year = "1 vs 1",
                museum = "Sala ${room.roomCode}",
                style = "Online",
                description = "Partida online 1 vs 1",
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
                recommendedFor = "Online 1v1"
            )
        return painting to diff
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Public, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Text("Competición Online 1 vs 1", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it },
                    label = { Text("Tu nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Puzzle para la carrera:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PaintingCatalog.paintings.take(12), key = { it.id }) { p ->
                        FilterChip(
                            selected = selectedPainting.id == p.id,
                            onClick = { selectedPainting = p },
                            label = { Text(p.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }

                Text("Piezas:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DefaultDifficulties.filter { isPro || !it.isProOnly }.take(6).forEach { diff ->
                        FilterChip(
                            selected = selectedDifficulty.id == diff.id,
                            onClick = { selectedDifficulty = diff },
                            label = { Text(diff.label) }
                        )
                    }
                }

                Button(
                    onClick = {
                        isBusy = true
                        statusMessage = "Buscando rival disponible..."
                        scope.launch {
                            val res = OnlineMatchRepository.findMatch(playerName, selectedPainting, selectedDifficulty)
                            isBusy = false
                            if (res.room != null) {
                                val (p, d) = resolveRoomPaintingAndDifficulty(res.room)
                                onStartMatch(res.room, p, d)
                            } else {
                                statusMessage = res.error ?: "No se pudo conectar con el servidor online."
                            }
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("⚡ Buscar rival automático")
                }

                OutlinedButton(
                    onClick = {
                        isBusy = true
                        statusMessage = "Creando sala privada..."
                        scope.launch {
                            val res = OnlineMatchRepository.createRoom(playerName, selectedPainting, selectedDifficulty, isPublic = false)
                            isBusy = false
                            if (res.room != null) {
                                createdRoom = res.room
                                statusMessage = "Sala creada: ${res.room.roomCode}. Comparte este ID con tu rival."
                            } else {
                                statusMessage = res.error ?: "Error al crear sala."
                            }
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Crear sala privada con ID")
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
                                text = "ID de tu sala: ${room.roomCode}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { clipboard.setText(AnnotatedString(room.roomCode)) }) {
                                    Text("Copiar ID")
                                }
                                Button(onClick = { onStartMatch(room, selectedPainting, selectedDifficulty) }) {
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
                        label = { Text("ID de sala del rival") },
                        placeholder = { Text("Ej. PX482A") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            isBusy = true
                            statusMessage = "Uniéndose a sala ${roomCodeInput.trim().uppercase()}..."
                            scope.launch {
                                val res = OnlineMatchRepository.joinRoom(roomCodeInput, playerName)
                                isBusy = false
                                if (res.room != null) {
                                    val (p, d) = resolveRoomPaintingAndDifficulty(res.room)
                                    onStartMatch(res.room, p, d)
                                } else {
                                    statusMessage = res.error ?: "Sala no encontrada."
                                }
                            }
                        },
                        enabled = !isBusy && roomCodeInput.isNotBlank()
                    ) {
                        Text("Unirse")
                    }
                }

                if (isBusy) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text(statusMessage ?: "Conectando...", style = MaterialTheme.typography.bodySmall)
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
                Text("Cerrar")
            }
        }
    )
}
