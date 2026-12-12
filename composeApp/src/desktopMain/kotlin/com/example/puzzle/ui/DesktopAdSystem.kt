package com.example.puzzle.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.puzzle.data.DesktopAdConfigRepository
import com.example.puzzle.data.DesktopRemoteAd
import com.example.puzzle.data.GumroadConfig
import com.example.puzzle.network.openExternalUrl
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun desktopAccentColor(accent: String): Color = when (accent.lowercase()) {
    "cyan" -> Color(0xFF38BDF8)
    "emerald" -> Color(0xFF34D399)
    "amber" -> Color(0xFFF59E0B)
    else -> Color(0xFFE8C078)
}

@Composable
fun DesktopGalleryAdBanner(
    ads: List<DesktopRemoteAd>,
    onOpenQr: () -> Unit,
    onOpenPro: () -> Unit,
    onWatchRewarded: (DesktopRemoteAd) -> Unit
) {
    val bannerPool = remember(ads) {
        ads.filter { it.placement == "banner" || it.placement == "both" }
            .ifEmpty { DesktopAdConfigRepository.fallbackAds }
    }
    var adIndex by remember(bannerPool.size) { mutableIntStateOf(0) }
    val currentAd = bannerPool[adIndex % bannerPool.size]
    val accentColor = desktopAccentColor(currentAd.accent)
    val scope = rememberCoroutineScope()

    LaunchedEffect(bannerPool.size) {
        while (bannerPool.size > 1) {
            delay(18_000)
            adIndex = (adIndex + 1) % bannerPool.size
        }
    }

    LaunchedEffect(currentAd.id) {
        DesktopAdConfigRepository.trackAdEvent(currentAd.id, "banner", "impression")
    }

    val rewardedCandidate = remember(ads) {
        ads.firstOrNull { it.rewardHints > 0 } ?: DesktopAdConfigRepository.fallbackAds.first { it.rewardHints > 0 }
    }

    Surface(
        color = Color(0xFF101B33),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
            ) {
                Text(
                    text = currentAd.badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = currentAd.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF8FAFC),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (currentAd.subtitle.isNotBlank()) {
                    Text(
                        text = currentAd.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB4C3DC),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedButton(
                onClick = { onWatchRewarded(rewardedCandidate) },
                border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text("+${rewardedCandidate.rewardHints} Pistas", color = Color(0xFF34D399))
            }

            Button(
                onClick = {
                    scope.launch {
                        DesktopAdConfigRepository.trackAdEvent(currentAd.id, "banner", "click")
                    }
                    when (currentAd.targetUrl) {
                        "app://open-qr" -> onOpenQr()
                        else -> openExternalUrl(currentAd.targetUrl)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color(0xFF0F172A)
                )
            ) {
                Icon(
                    imageVector = if (currentAd.targetUrl == "app://open-qr") Icons.Default.QrCode2 else Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(currentAd.cta, fontWeight = FontWeight.Bold)
            }

            TextButton(onClick = onOpenPro) {
                Text("Quitar anuncios", color = Color(0xFFE8C078))
            }
        }
    }
}

@Composable
fun DesktopVisualAdModal(
    ad: DesktopRemoteAd,
    isRewarded: Boolean,
    onOpenQr: () -> Unit,
    onOpenPro: () -> Unit,
    onRewardGranted: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val accentColor = desktopAccentColor(ad.accent)
    val totalSeconds = remember(ad.id, isRewarded) {
        if (isRewarded) ad.countdownSec.coerceAtLeast(4) else ad.countdownSec.coerceIn(0, 5)
    }
    var secondsLeft by remember(ad.id, isRewarded) { mutableIntStateOf(totalSeconds) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(ad.id, isRewarded) {
        DesktopAdConfigRepository.trackAdEvent(
            ad.id,
            if (isRewarded) "rewarded" else "interstitial",
            "impression"
        )
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    AlertDialog(
        onDismissRequest = {
            if (!isRewarded || secondsLeft == 0) onDismiss()
        },
        containerColor = Color(0xFF111A2E),
        titleContentColor = Color(0xFFF8FAFC),
        textContentColor = Color(0xFFD5DFEF),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = if (isRewarded) "RECOMPENSA +${ad.rewardHints} PISTAS" else ad.badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = ad.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFF8FAFC)
                )
                Text(
                    text = ad.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1)
                )
                if (totalSeconds > 0) {
                    val progress = ((totalSeconds - secondsLeft).toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        LinearProgressIndicator(
                            progress = { progress },
                            color = accentColor,
                            trackColor = Color(0xFF1E293B),
                            modifier = Modifier.fillMaxWidth().height(6.dp)
                        )
                        Text(
                            text = if (secondsLeft > 0) {
                                if (isRewarded) "Recompensa lista en ${secondsLeft}s..." else "Puedes continuar en ${secondsLeft}s..."
                            } else {
                                if (isRewarded) "¡Recompensa desbloqueada! Pulsa Reclamar." else "Listo para continuar."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (secondsLeft == 0) Color(0xFF34D399) else Color(0xFF94A3B8)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                DesktopAdConfigRepository.trackAdEvent(
                                    ad.id,
                                    if (isRewarded) "rewarded" else "interstitial",
                                    "click"
                                )
                            }
                            if (ad.targetUrl == "app://open-qr") onOpenQr() else openExternalUrl(ad.targetUrl)
                            if (isRewarded && secondsLeft == 0 && ad.rewardHints > 0) {
                                scope.launch {
                                    DesktopAdConfigRepository.trackAdEvent(ad.id, "rewarded", "reward")
                                }
                                onRewardGranted(ad.rewardHints)
                            }
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentColor,
                            contentColor = Color(0xFF0F172A)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(ad.cta, fontWeight = FontWeight.Bold)
                    }
                    if (ad.id != "pro_gumroad") {
                        OutlinedButton(
                            onClick = {
                                if (GumroadConfig.isProConfigured) onOpenPro() else openExternalUrl(GumroadConfig.PRO_URL)
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hazte Pro")
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isRewarded) {
                Button(
                    enabled = secondsLeft == 0,
                    onClick = {
                        scope.launch {
                            DesktopAdConfigRepository.trackAdEvent(ad.id, "rewarded", "reward")
                        }
                        onRewardGranted(ad.rewardHints.coerceAtLeast(1))
                        onDismiss()
                    }
                ) {
                    Text(if (secondsLeft > 0) "Espera ${secondsLeft}s" else "Reclamar +${ad.rewardHints} pistas")
                }
            } else {
                TextButton(
                    enabled = secondsLeft == 0,
                    onClick = onDismiss
                ) {
                    Text(if (secondsLeft > 0) "Continuar (${secondsLeft}s)" else "Continuar gratis")
                }
            }
        }
    )
}
