package com.example.puzzle.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.puzzle.i18n.AppLanguage
import com.example.puzzle.i18n.LocalAppLanguage

/**
 * Policy helpers for Google Play Families Policy (Target Audience 3+ / Mixed Audience)
 * and EU/EEA GDPR digital age of consent (16+).
 */
object AgeCompliancePolicy {
    const val CURRENT_YEAR = 2026
    const val MIN_BIRTH_YEAR = 1920
    const val DIGITAL_CONSENT_AGE = 16

    fun isValidBirthYear(year: Int?, currentYear: Int = CURRENT_YEAR): Boolean =
        year != null && year in MIN_BIRTH_YEAR..currentYear

    /**
     * Fails closed to minor-safe mode whenever the age is unknown, out of range,
     * or younger than 16 (highest EU/EEA GDPR digital consent threshold).
     */
    fun isMinorOrUnknown(birthYear: Int?, currentYear: Int = CURRENT_YEAR): Boolean {
        if (birthYear == null || birthYear < MIN_BIRTH_YEAR || birthYear > currentYear) {
            return true
        }
        return (currentYear - birthYear) < DIGITAL_CONSENT_AGE
    }

    data class ParentalChallenge(
        val left: Int,
        val right: Int,
        val expectedAnswer: Int,
        val questionEs: String,
        val questionEn: String
    )

    private val numberWordsEs = mapOf(
        4 to "cuatro",
        5 to "cinco",
        6 to "seis",
        7 to "siete",
        8 to "ocho",
        9 to "nueve"
    )

    private val numberWordsEn = mapOf(
        4 to "four",
        5 to "five",
        6 to "six",
        7 to "seven",
        8 to "eight",
        9 to "nine"
    )

    private val challengePairs = listOf(
        6 to 7,
        7 to 8,
        8 to 9,
        6 to 9,
        7 to 9,
        8 to 6,
        9 to 4,
        7 to 6
    )

    fun generateParentalChallenge(attemptIndex: Int = 0): ParentalChallenge {
        val idx = ((attemptIndex % challengePairs.size) + challengePairs.size) % challengePairs.size
        val (left, right) = challengePairs[idx]
        val wEsL = numberWordsEs[left] ?: left.toString()
        val wEsR = numberWordsEs[right] ?: right.toString()
        val wEnL = numberWordsEn[left] ?: left.toString()
        val wEnR = numberWordsEn[right] ?: right.toString()
        return ParentalChallenge(
            left = left,
            right = right,
            expectedAnswer = left * right,
            questionEs = "¿Cuánto es $wEsL por $wEsR?",
            questionEn = "What is $wEnL times $wEnR?"
        )
    }

    fun verifyParentalAnswer(challenge: ParentalChallenge, rawInput: String): Boolean =
        rawInput.trim().toIntOrNull() == challenge.expectedAnswer
}

private val selectableBirthYears = (2023 downTo 1940).toList()

/**
 * Neutral Age Screen with one single scrollable list of birth years
 * (no pre-selected adult default and no multi-step decade sub-menus).
 */
@Composable
fun NeutralAgeGateDialog(
    initialBirthYear: Int? = null,
    allowDismiss: Boolean = false,
    onDismiss: () -> Unit = {},
    onConfirmBirthYear: (Int) -> Unit
) {
    val isEs = LocalAppLanguage.current == AppLanguage.ES
    var selectedYear by remember(initialBirthYear) {
        mutableStateOf(initialBirthYear?.takeIf { AgeCompliancePolicy.isValidBirthYear(it) })
    }
    val initialScrollIndex = remember(initialBirthYear) {
        val idx = initialBirthYear?.let { selectableBirthYears.indexOf(it) } ?: -1
        if (idx >= 3) idx - 3 else 0
    }
    val gridState = rememberLazyGridState(initialFirstVisibleItemIndex = initialScrollIndex)
    val isValid = AgeCompliancePolicy.isValidBirthYear(selectedYear)

    AlertDialog(
        onDismissRequest = {
            if (allowDismiss) onDismiss()
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isEs) "Año de nacimiento" else "Year of birth",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isEs) {
                        "Selecciona tu año de nacimiento para adaptar la privacidad, el chat online y los anuncios:"
                    } else {
                        "Select your birth year to tailor privacy settings, online chat, and ads:"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        state = gridState,
                        contentPadding = PaddingValues(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    ) {
                        items(selectableBirthYears, key = { it }) { yr ->
                            val isSelected = selectedYear == yr
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedYear = yr }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = yr.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    val yr = selectedYear ?: return@Button
                    onConfirmBirthYear(yr)
                }
            ) {
                Text(
                    if (isEs) {
                        if (selectedYear != null) "Continuar ($selectedYear)" else "Continuar"
                    } else {
                        if (selectedYear != null) "Continue ($selectedYear)" else "Continue"
                    }
                )
            }
        },
        dismissButton = if (allowDismiss) {
            {
                TextButton(onClick = onDismiss) {
                    Text(if (isEs) "Cancelar" else "Cancel")
                }
            }
        } else {
            null
        }
    )
}

/**
 * Cognitive Parental Gate required before minor accounts access IAP/Pro upgrade,
 * QR device linking, external links, or switching out of minor-safe age mode.
 */
@Composable
fun ParentalGateDialog(
    actionTitle: String,
    onDismiss: () -> Unit,
    onVerified: () -> Unit
) {
    val isEs = LocalAppLanguage.current == AppLanguage.ES
    var attempt by remember { mutableIntStateOf(0) }
    val challenge = remember(attempt) { AgeCompliancePolicy.generateParentalChallenge(attempt) }
    var answerInput by remember(attempt) { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isEs) "Control parental" else "Parental gate",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isEs) {
                        "Para continuar hacia \"$actionTitle\", pide a un adulto que resuelva esta operación:"
                    } else {
                        "To continue to \"$actionTitle\", ask an adult to solve this question:"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isEs) challenge.questionEs else challenge.questionEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                OutlinedTextField(
                    value = answerInput,
                    onValueChange = { raw ->
                        answerInput = raw.filter { it.isDigit() }.take(4)
                        errorMsg = null
                    },
                    label = { Text(if (isEs) "Respuesta numérica" else "Numeric answer") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                errorMsg?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = answerInput.isNotBlank(),
                onClick = {
                    if (AgeCompliancePolicy.verifyParentalAnswer(challenge, answerInput)) {
                        onVerified()
                    } else {
                        attempt += 1
                        errorMsg = if (isEs) {
                            "Respuesta incorrecta. Intenta con esta nueva operación."
                        } else {
                            "Incorrect answer. Please try the new question."
                        }
                    }
                }
            ) {
                Text(if (isEs) "Verificar" else "Verify")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEs) "Cancelar" else "Cancel")
            }
        }
    )
}
