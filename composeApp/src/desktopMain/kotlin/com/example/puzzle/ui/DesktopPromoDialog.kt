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
import com.example.puzzle.data.GumroadConfig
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
        title = "EdgeFirst Puzzle · Edición Free",
        body = "Disfrutas de la versión de escritorio sin anuncios invasivos de terceros. Desbloquea Pro (7,90 € pago único) para jugar hasta 1000 piezas, pistas ilimitadas y los 5 tableros, o apoya el proyecto jugando en Web.",
        goProBtn = "Hazte Pro (7,90 €)",
        playWebBtn = "Jugar en Web",
        continueBtn = "Seguir gratis"
    ),
    "en" to DesktopPromoCopy(
        title = "EdgeFirst Puzzle · Free Edition",
        body = "You are playing on Desktop without intrusive third-party adware. Unlock Pro (€7.90 one-time) for 100–1000 pieces, unlimited hints & all 5 boards, or play the ad-supported Web edition online.",
        goProBtn = "Go Pro (€7.90)",
        playWebBtn = "Play Web",
        continueBtn = "Continue Free"
    ),
    "fr" to DesktopPromoCopy(
        title = "EdgeFirst Puzzle · Version Gratuite",
        body = "Profitez de la version bureau sans publicités intrusives. Passez à Pro (7,90 € paiement unique) pour débloquer jusqu'à 1000 pièces et tous les plateaux, ou jouez en ligne sur le Web.",
        goProBtn = "Passer Pro (7,90 €)",
        playWebBtn = "Jouer sur Web",
        continueBtn = "Continuer"
    ),
    "de" to DesktopPromoCopy(
        title = "EdgeFirst Puzzle · Free Edition",
        body = "Spiele die Desktop-Version ohne störende Drittanbieter-Werbung. Schalte Pro (7,90 € einmalig) für bis zu 1000 Teile und alle Boards frei oder spiele die Web-Version im Browser.",
        goProBtn = "Pro holen (7,90 €)",
        playWebBtn = "Im Browser spielen",
        continueBtn = "Weiter"
    ),
    "pt" to DesktopPromoCopy(
        title = "EdgeFirst Puzzle · Versão Grátis",
        body = "Jogue no computador sem anúncios invasivos. Desbloqueie a edição Pro (7,90 € pagamento único) para até 1000 peças e todos os tabuleiros, ou jogue a versão Web no navegador.",
        goProBtn = "Virar Pro (7,90 €)",
        playWebBtn = "Jogar na Web",
        continueBtn = "Continuar grátis"
    ),
    "it" to DesktopPromoCopy(
        title = "EdgeFirst Puzzle · Versione Free",
        body = "Gioca su desktop senza pubblicità invasive. Sblocca la versione Pro (7,90 € una tantum) per puzzle fino a 1000 pezzi e tutti i tavoli, oppure gioca online sul Web.",
        goProBtn = "Passa a Pro (7,90 €)",
        playWebBtn = "Gioca sul Web",
        continueBtn = "Continua gratis"
    )
)

private val DesktopPromoColors = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF475569)
)

private const val WEB_PLAY_URL = "https://androidkantabria-cmd.github.io/edgefirst-puzzle/play/"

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
                        if (GumroadConfig.isProConfigured) {
                            Button(
                                onClick = {
                                    openExternalUrl(GumroadConfig.PRO_URL)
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
