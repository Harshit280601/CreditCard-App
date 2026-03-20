package com.example.creditcardmanager.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.creditcardmanager.data.Card

/**
 * Single card row: CardBackground + RevealableCardContent. Setting one revealed field clears the other two (one-at-a-time rule).
 */
@Composable
fun CardListItem(
    card: Card,
    revealedField: RevealedField,
    isSessionValid: Boolean,
    onRevealRequest: (RevealedField) -> Unit,
    onCopyNumber: ((String) -> Unit)? = null,
    onCopyCvv: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    CardBackground(network = card.network, modifier = modifier.fillMaxWidth()) {
        RevealableCardContent(
            card = card,
            revealedField = revealedField,
            isSessionValid = isSessionValid,
            onRevealRequest = onRevealRequest,
            onCopyNumber = onCopyNumber,
            onCopyCvv = onCopyCvv
        )
    }
}
