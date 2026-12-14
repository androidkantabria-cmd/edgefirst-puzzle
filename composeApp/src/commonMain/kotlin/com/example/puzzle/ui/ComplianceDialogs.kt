package com.example.puzzle.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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

private data class BirthDecadeOption(
    val id: String,
    val label: String,
    val years: List<Int>
)

private val birthDecadeOptions = listOf(
    BirthDecadeOption("2020s", "2020 – 2026", (2026 downTo 2020).toList()),
    BirthDecadeOption("2010s", "2010 – 2019", (2019 downTo 2010).toList()),
    BirthDecadeOption("2000s", "2000 – 2009", (2009 downTo 2000).toList()),
    BirthDecadeOption("1990s", "1990 – 1999", (1999 downTo 1990).toList()),
    BirthDecadeOption("1980s", "1980 – 1989", (1989 downTo 1980).toList()),
    BirthDecadeOption("1970s", "1970 – 1979", (1979 downTo 1970).toList()),
    BirthDecadeOption("1960s", "1960 – 1969", (1969 downTo 1960).toList()),
    BirthDecadeOption("older", "< 1960", (1959 downTo 1940).toList())
)

/**
 * Neutral Age Screen with no pre-selected adult default and neutral wording.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NeutralAgeGateDialog(
    initialBirthYear: Int? = null,
    allowDismiss: Boolean = false,
    onDismiss: () -> Unit = {},
    onConfirmBirthYear: (Int) -> Unit
) {
    val isEs = LocalAppLanguage.current == AppLanguage.ES
    var yearInput by remember(initialBirthYear) {
        mutableStateOf(initialBirthYear?.toString().orEmpty())
    }
    var selectedDecadeId by remember(initialBirthYear) {
        mutableStateOf(
            initialBirthYear?.let { yr ->
                birthDecadeOptions.firstOrNull { yr in it.years }?.id
            }
        )
    }
    val parsedYear = yearInput.trim().toIntOrNull()
    val isValid = AgeCompliancePolicy.isValidBirthYear(parsedYear)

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
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isEs) {
                        "Indica tu año de nacimiento para adaptar la privacidad, el chat online y los anuncios adecuados para cada edad."
                    } else {
                        "Select your birth year to tailor privacy settings, online chat, and age-appropriate experience."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = yearInput,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(4)
                        yearInput = digits
                        val yr = digits.toIntOrNull()
                        if (yr != null) {
                            selectedDecadeId = birthDecadeOptions.firstOrNull { yr in it.years }?.id
                        }
                    },
                    label = {
                        Text(if (isEs) "Año (ej. 1995 o 2016)" else "Year (e.g. 1995 or 2016)")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = if (isEs) "O elige un tramo:" else "Or pick a range:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    birthDecadeOptions.forEach { decade ->
                        FilterChip(
                            selected = selectedDecadeId == decade.id,
                            onClick = { selectedDecadeId = decade.id },
                            label = { Text(decade.label) }
                        )
                    }
                }

                val activeDecade = birthDecadeOptions.firstOrNull { it.id == selectedDecadeId }
                if (activeDecade != null) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeDecade.years.forEach { yr ->
                            FilterChip(
                                selected = parsedYear == yr,
                                onClick = { yearInput = yr.toString() },
                                label = { Text(yr.toString()) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = isValid,
                onClick = {
                    val yr = parsedYear ?: return@Button
                    onConfirmBirthYear(yr)
                }
            ) {
                Text(if (isEs) "Continuar" else "Continue")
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
