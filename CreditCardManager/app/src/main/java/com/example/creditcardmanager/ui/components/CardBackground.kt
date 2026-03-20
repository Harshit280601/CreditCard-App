package com.example.creditcardmanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.creditcardmanager.ui.theme.MastercardOrange
import com.example.creditcardmanager.ui.theme.MastercardRed
import com.example.creditcardmanager.ui.theme.RuPayGreen
import com.example.creditcardmanager.ui.theme.RuPayTeal
import com.example.creditcardmanager.ui.theme.UnknownGray
import com.example.creditcardmanager.ui.theme.UnknownGrayLight
import com.example.creditcardmanager.ui.theme.VisaBlue
import com.example.creditcardmanager.ui.theme.VisaBlueLight

/**
 * One gradient per network. Used as background for each card in the list.
 */
@Composable
fun CardBackground(
    network: String?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    val colors = when (network?.lowercase()) {
        "visa" -> listOf(VisaBlue, VisaBlueLight)
        "mastercard" -> listOf(MastercardRed, MastercardOrange)
        "rupay" -> listOf(RuPayGreen, RuPayTeal)
        else -> listOf(UnknownGray, UnknownGrayLight)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(colors))
    ) {
        content()
    }
}
