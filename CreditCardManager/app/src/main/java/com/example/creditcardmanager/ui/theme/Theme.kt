package com.example.creditcardmanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// Black/dark theme like CRED — no dynamic color; always dark.
private val CreditCardDarkColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = Black,
    secondary = Accent,
    onSecondary = Black,
    background = Black,
    onBackground = OnDark,
    surface = DarkGray,
    onSurface = OnDark,
    surfaceVariant = SurfaceDark,
    onSurfaceVariant = OnDarkVariant,
    outline = OnDarkVariant
)

@Composable
fun CreditCardManagerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CreditCardDarkColorScheme,
        typography = Typography,
        content = content
    )
}