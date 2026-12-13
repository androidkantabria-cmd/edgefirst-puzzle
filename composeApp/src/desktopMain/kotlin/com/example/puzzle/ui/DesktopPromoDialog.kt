package com.example.puzzle.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.puzzle.network.openExternalUrl

private data class DesktopPromoCopy(
    val title: String,
    val body: String,
    val goProBtn: String,
    val playWebBtn: String,
    val continueBtn: String
)

private val DesktopPromoCopies = mapOf(
    "es" to DesktopPromoCopy(
        title = "EdgeFirst Puzzle · Escritorio",
        body = "Disfrutas de la versión de escritorio sin anuncios invasivos. También puedes jugar en Web o conectar tu móvil por QR para sincronizar tus puzzles y salas Co-op.",
        goProBtn = "Abrir QR Web",
        playWebBtn = "Jugar en Web",
        continueBtn = "Continuar"
    ),
    "en" to DesktopPromoCopy(
        title = "EdgeFirst Puzzle · Desktop",
        body = "Enjoy the Desktop edition free of intrusive ads. You can also play online on the Web or link your mobile via QR to sync completed puzzles and Co-op rooms.",
        goProBtn = "Open Web QR",
        playWebBtn = "Play Web",
        continueBtn = "Continue"
    ),
    "fr" to DesktopPromoCopy(
        title = "EdgeFirst Puzzle · Bureau",
        body = "Profitez de la version bureau sans publicités intrusives. Jouez également en ligne sur le Web ou connectez votre mobile par QR.",
        goProBtn = "Ouvrir QR Web",
        playWebBtn = "Jouer sur Web",
        continueBtn = "Continuer"
    ),
    "de" to DesktopPromoCopy(
        title = "EdgeFirst Puzzle · Desktop",
        body = "Spiele die Desktop-Version ohne störende Werbung oder spiele online im Browser und verbinde dein Handy per QR-Code.",
        goProBtn = "Web-QR öffnen",
        playWebBtn = "Im Browser spielen",
        continueBtn = "Weiter"
    ),
    "pt" to DesktopPromoCopy(
        title = "EdgeFirst Puzzle · Computador",
        body = "Jogue no computador sem anúncios invasivos ou jogue na Web e conecte seu celular via QR Code.",
        goProBtn = "Abrir QR Web",
        playWebBtn = "Jogar na Web",
        continueBtn = "Continuar"
    ),
    "it" to DesktopPromoCopy(
        title = "EdgeFirst Puzzle · Desktop",
        body = "Gioca su desktop senza pubblicità invasive oppure gioca online sul Web e collega il cellulare tramite QR.",
        goProBtn = "Apri QR Web",
        playWebBtn = "Gioca sul Web",
        continueBtn = "Continua"
    )
)

private val DesktopPromoColors = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF475569)
)

private const val WEB_PLAY_URL = "https://edgefirst.es/play/"
private const val WEB_QR_URL = "https://edgefirst.es/qr.html"

/** Triggers the house-ad prompt on the 1st transition and every 2nd one after that. */
internal fun shouldShowDesktopPromo(triggerCount: Int): Boolean =
    triggerCount > 0 && triggerCount % 2 == 1

/** Non-intrusive Desktop house-ad modal offering Pro upgrade or Web play. */
@Composable
fun DesktopPromoDialog(
    langCode: String,
    onDismiss: () -> Unit
) {
    val copy = DesktopPromoCopies[langCode] ?: DesktopPromoCopies.getValue("en")
    MaterialTheme(colorScheme = DesktopPromoColors) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text(
                    text = copy.title,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = copy.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                openExternalUrl(WEB_PLAY_URL)
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(copy.playWebBtn)
                        }
                        Button(
                            onClick = {
                                openExternalUrl(WEB_QR_URL)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(copy.goProBtn)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(copy.continueBtn)
                }
            }
        )
    }
}
