package com.example.puzzle.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.puzzle.LocalProStoreController
import com.example.puzzle.LocalShowInterstitialAd
import com.example.puzzle.LocalShowQrInterstitialAd
import com.example.puzzle.data.DeviceSyncRepository
import com.example.puzzle.data.QrCodeEncoder
import com.example.puzzle.data.QrPairSession
import com.example.puzzle.network.PlatformQrBridge
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun QrCodeImage(
    content: String,
    modifier: Modifier = Modifier
) {
    val matrix = remember(content) {
        runCatching { QrCodeEncoder.encode(content) }.getOrNull()
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        if (matrix == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("QR", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold)
            }
        } else {
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val total = matrix.size
                val cell = minOf(size.width, size.height) / total
                val offsetX = (size.width - cell * total) / 2f
                val offsetY = (size.height - cell * total) / 2f
                val darkColor = Color(0xFF0B1120)
                for (r in 0 until total) {
                    for (c in 0 until total) {
                        if (matrix.isDark(r, c)) {
                            drawRect(
                                color = darkColor,
                                topLeft = Offset(offsetX + c * cell, offsetY + r * cell),
                                size = Size(cell + 0.35f, cell + 0.35f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DesktopPhoneUnlockCard(
    session: QrPairSession?,
    puzzleTitle: String,
    isPro: Boolean,
    unlocked: Boolean,
    errorMessage: String?,
    onRequestNewQr: () -> Unit
) {
    if (unlocked && !isPro) {
        Surface(
            color = Color(0xFF064E3B).copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF34D399))
        ) {
            Text(
                text = "✅ Anuncio completado en tu teléfono. Ya puedes continuar en Escritorio.",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFD1FAE5),
                modifier = Modifier.fillMaxWidth().padding(10.dp)
            )
        }
        return
    }
    if (unlocked) return

    val mobileLinked = session?.linkedDevices?.any { it == "mobile" } == true
    Surface(
        color = Color(0xFF1E293B),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, Color(0xFFF59E0B))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "🔒 Ver anuncio para desbloquear",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFCD34D),
                textAlign = TextAlign.Center
            )
            Text(
                text = if (puzzleTitle.isNotBlank()) {
                    "Ver anuncio para desbloquear: abre EdgeFirst Puzzle en tu teléfono Android tras completar \"$puzzleTitle\"."
                } else {
                    "Ver anuncio para desbloquear: abre EdgeFirst Puzzle en tu teléfono Android y mira el anuncio para continuar en Escritorio."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            if (session != null) {
                if (!mobileLinked) {
                    QrCodeImage(
                        content = session.qrUri,
                        modifier = Modifier.size(144.dp)
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = if (mobileLinked) {
                            "Móvil vinculado: ${session.pairCode}"
                        } else {
                            "Código QR: ${session.pairCode}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = if (mobileLinked) {
                        "⏳ Esperando confirmación del anuncio en tu móvil vinculado..."
                    } else {
                        "Abre EdgeFirst Puzzle en Android → icono QR → escanea o introduce ${session.pairCode}."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = errorMessage ?: "Conectando con tu teléfono...",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFCA5A5),
                    textAlign = TextAlign.Center
                )
            }
            if (errorMessage != null || session == null) {
                OutlinedButton(onClick = onRequestNewQr) {
                    Text("Generar / reintentar código")
                }
            }
            val proStore = LocalProStoreController.current
            if (proStore != null && proStore.providerName.equals("Stripe", ignoreCase = true) && !isPro) {
                Button(
                    enabled = !proStore.isBusy,
                    onClick = proStore.onBuyPro,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (proStore.isBusy) {
                            "Conectando con Stripe..."
                        } else {
                            "Quitar anuncios · Premium ${proStore.priceLabel ?: "9,90 €"} (Stripe)"
                        }
                    )
                }
                if (proStore.hasPendingCheckout && proStore.onCheckPendingPayment != null) {
                    OutlinedButton(
                        enabled = !proStore.isBusy,
                        onClick = proStore.onCheckPendingPayment,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ya he pagado · Verificar ahora")
                    }
                }
                proStore.statusMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (proStore.isStatusError) Color(0xFFFCA5A5) else Color(0xFFFDE68A),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun QrLinkDialog(
    activeSession: QrPairSession?,
    playerName: String,
    isPro: Boolean,
    hintsRemaining: Int,
    completedIds: Set<String>,
    onSessionUpdated: (QrPairSession) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val showQrInterstitialAd = LocalShowQrInterstitialAd.current ?: LocalShowInterstitialAd.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var modeTab by remember {
        mutableIntStateOf(if (PlatformQrBridge.deviceRole == "mobile" && activeSession == null) 1 else 0)
    }
    var isBusy by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var codeInput by remember { mutableStateOf(activeSession?.pairCode.orEmpty()) }
    var copiedNotice by remember { mutableStateOf(false) }
    var qrAdTriggeredForCode by remember {
        mutableStateOf(
            if (activeSession?.linkedDevices?.any { it != PlatformQrBridge.deviceRole } == true) {
                activeSession.pairCode
            } else {
                null
            }
        )
    }

    fun maybeShowAndroidQrAd(session: QrPairSession) {
        if (PlatformQrBridge.deviceRole != "mobile") return
        if (isPro || session.isPro) return
        if (session.adGateToken.isNotBlank()) {
            qrAdTriggeredForCode = session.pairCode
            return
        }
        val hasDesktop = session.linkedDevices.any { it != "mobile" }
        if (hasDesktop && qrAdTriggeredForCode != session.pairCode) {
            qrAdTriggeredForCode = session.pairCode
            showQrInterstitialAd?.invoke()
        }
    }

    fun createNewSession() {
        if (isBusy) return
        isBusy = true
        errorMsg = null
        statusMsg = null
        scope.launch {
            val (created, err) = DeviceSyncRepository.createPairSession(
                deviceRole = PlatformQrBridge.deviceRole,
                playerName = playerName,
                isPro = isPro,
                hintsRemaining = hintsRemaining,
                completedIds = completedIds
            )
            isBusy = false
            if (created != null) {
                onSessionUpdated(created)
                codeInput = created.pairCode
                statusMsg = "QR listo. Escanéalo desde Android o introduce ${created.pairCode}."
            } else {
                errorMsg = err ?: "No se pudo generar el QR."
            }
        }
    }

    fun syncWithCode(rawCode: String) {
        val clean = DeviceSyncRepository.extractPairCodeFromInput(rawCode)
        if (clean == null) {
            errorMsg = "Introduce un código QR válido (ej. K7M2PX)."
            return
        }
        if (isBusy) return
        isBusy = true
        errorMsg = null
        statusMsg = null
        scope.launch {
            val (synced, err) = DeviceSyncRepository.syncPairSession(
                pairCode = clean,
                deviceRole = PlatformQrBridge.deviceRole,
                playerName = playerName,
                isPro = isPro,
                hintsRemaining = hintsRemaining,
                completedIds = completedIds
            )
            isBusy = false
            if (synced != null) {
                onSessionUpdated(synced)
                codeInput = synced.pairCode
                statusMsg = "Vinculado correctamente (${synced.linkedDevices.joinToString(" + ")})."
                maybeShowAndroidQrAd(synced)
            } else {
                errorMsg = err ?: "No se pudo vincular el código $clean."
            }
        }
    }

    fun triggerCameraScan() {
        errorMsg = null
        PlatformQrBridge.launchQrScanner { scanned ->
            if (!scanned.isNullOrBlank()) {
                val parsed = DeviceSyncRepository.extractPairCodeFromInput(scanned) ?: scanned
                codeInput = parsed
                syncWithCode(parsed)
            } else {
                errorMsg = "Escaneo cancelado o sin código QR."
            }
        }
    }

    LaunchedEffect(modeTab, activeSession?.pairCode) {
        if (modeTab == 0 && activeSession == null) {
            createNewSession()
        }
    }

    LaunchedEffect(activeSession?.pairCode) {
        val code = activeSession?.pairCode ?: return@LaunchedEffect
        while (true) {
            delay(3000)
            val (latest, _) = DeviceSyncRepository.fetchPairSession(code)
            if (latest != null) {
                onSessionUpdated(latest)
                maybeShowAndroidQrAd(latest)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Text("Vincular PC ↔ Android (QR)", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Conecta tu móvil Android con el PC estilo WhatsApp Web para sincronizar progreso, pistas y licencia Pro al instante.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    val tabPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    if (modeTab == 0) {
                        Button(onClick = { modeTab = 0 }, contentPadding = tabPadding, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Mi QR", fontSize = 12.sp, softWrap = false, maxLines = 1)
                        }
                        OutlinedButton(onClick = { modeTab = 1 }, contentPadding = tabPadding, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Escanear", fontSize = 12.sp, softWrap = false, maxLines = 1)
                        }
                    } else {
                        OutlinedButton(onClick = { modeTab = 0 }, contentPadding = tabPadding, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Mi QR", fontSize = 12.sp, softWrap = false, maxLines = 1)
                        }
                        Button(
                            onClick = {
                                modeTab = 1
                                if (PlatformQrBridge.canScanQrWithCamera) {
                                    triggerCameraScan()
                                }
                            },
                            contentPadding = tabPadding,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Escanear", fontSize = 12.sp, softWrap = false, maxLines = 1)
                        }
                    }
                }

                if (modeTab == 0) {
                    if (activeSession != null) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            QrCodeImage(
                                content = activeSession.qrUri,
                                modifier = Modifier.size(204.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        "Código de vínculo",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        activeSession.pairCode,
                                        fontSize = 20.sp,
                                        letterSpacing = 3.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = {
                                        clipboard.setText(AnnotatedString(activeSession.pairCode))
                                        copiedNotice = true
                                    }) {
                                        Text(if (copiedNotice) "Copiado" else "Copiar")
                                    }
                                    OutlinedButton(onClick = { createNewSession() }) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Nuevo QR", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    } else if (isBusy) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        Button(onClick = { createNewSession() }, modifier = Modifier.fillMaxWidth()) {
                            Text("Generar código QR")
                        }
                    }
                } else {
                    if (PlatformQrBridge.canScanQrWithCamera) {
                        Button(
                            onClick = { triggerCameraScan() },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Escanear QR del PC con cámara")
                        }
                    }

                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = {
                            codeInput = it.uppercase()
                            errorMsg = null
                        },
                        label = { Text("Código QR o enlace (ej. K7M2PX)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        enabled = !isBusy && codeInput.isNotBlank(),
                        onClick = { syncWithCode(codeInput) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isBusy) "Vinculando..." else "Conectar y sincronizar")
                    }
                }

                activeSession?.let { session ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (session.linkedDevices.size >= 2) {
                            Color(0xFF064E3B).copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (session.linkedDevices.size >= 2) Color(0xFF34D399) else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (session.linkedDevices.size >= 2) Icons.Default.CheckCircle else Icons.Default.Devices,
                                    contentDescription = null,
                                    tint = if (session.linkedDevices.size >= 2) Color(0xFF34D399) else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (session.linkedDevices.size >= 2) {
                                        "Conectado: ${session.linkedDevices.joinToString(" + ")}"
                                    } else {
                                        "Esperando otro dispositivo (${session.linkedDevices.joinToString()})"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Completados: ${session.completedIds.size} · Pistas: ${session.hintsRemaining} · ${if (session.isPro) "PRO activo" else "Edición Free"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }

                statusMsg?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = Color(0xFF34D399))
                }
                errorMsg?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            if (activeSession != null) {
                Button(
                    enabled = !isBusy,
                    onClick = { syncWithCode(activeSession.pairCode) }
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sincronizar ahora")
                }
            } else {
                TextButton(onClick = onDismiss) { Text("Cerrar") }
            }
        },
        dismissButton = {
            if (activeSession != null) {
                TextButton(onClick = onDismiss) { Text("Cerrar") }
            }
        }
    )
}
