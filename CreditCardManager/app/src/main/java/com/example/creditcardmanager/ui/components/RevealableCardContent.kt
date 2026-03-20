package com.example.creditcardmanager.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.creditcardmanager.data.Card

/** Only one of number/CVV/expiry visible at a time; last 4 digits of number always visible when masked. */

private fun formatCardType(network: String?): String? = when (network?.lowercase()) {
    "visa" -> "Visa"
    "mastercard" -> "Mastercard"
    "rupay" -> "RuPay"
    else -> null
}

enum class RevealedField { None, Number, Cvv, Expiry }

fun maskNumber(number: String): String {
    val digits = number.replace(" ", "").filter { it.isDigit() }
    if (digits.length < 4) return "•••• •••• •••• ••••"
    val last4 = digits.takeLast(4)
    return "•••• •••• •••• $last4"
}

@Composable
fun RevealableCardContent(
    card: Card,
    revealedField: RevealedField,
    isSessionValid: Boolean,
    onRevealRequest: (RevealedField) -> Unit,
    onCopyNumber: ((String) -> Unit)? = null,
    onCopyCvv: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val cardType = formatCardType(card.network)
    Column(modifier = modifier.padding(16.dp)) {
        if (cardType != null) {
            Text(
                text = cardType,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        card.nickname?.let { nick ->
            Text(
                text = nick,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = when {
                    revealedField == RevealedField.Number && isSessionValid -> card.number.chunked(4).joinToString(" ")
                    else -> maskNumber(card.number)
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onRevealRequest(RevealedField.Number)
                }
            ) {
                Text(if (revealedField == RevealedField.Number) "Hide" else "Show number", color = MaterialTheme.colorScheme.onSurface)
            }
            if (isSessionValid && onCopyNumber != null) {
                TextButton(onClick = { onCopyNumber(card.number) }) {
                    Text("Copy", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (revealedField == RevealedField.Expiry && isSessionValid) card.expiry else "••/••",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onRevealRequest(RevealedField.Expiry)
            }) {
                Text(if (revealedField == RevealedField.Expiry) "Hide" else "Show expiry", color = MaterialTheme.colorScheme.onSurface)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (revealedField == RevealedField.Cvv && isSessionValid) card.cvv else "•••",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onRevealRequest(RevealedField.Cvv)
            }) {
                Text(if (revealedField == RevealedField.Cvv) "Hide" else "Show CVV", color = MaterialTheme.colorScheme.onSurface)
            }
            if (isSessionValid && onCopyCvv != null) {
                TextButton(onClick = { onCopyCvv(card.cvv) }) {
                    Text("Copy", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = card.holderName,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
        )
    }
}
