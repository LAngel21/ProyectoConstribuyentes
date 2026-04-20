package com.rfc.manager.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Paleta azul marino / dorado ────────────────────────────────────────────
val NavyDark    = Color(0xFF0A1628)
val NavyMedium  = Color(0xFF112240)
val NavyLight   = Color(0xFF1D3461)
val Gold        = Color(0xFFD4AF37)
val GoldLight   = Color(0xFFEDD87A)
val GoldDark    = Color(0xFFA8872A)
val OffWhite    = Color(0xFFF5F5F0)
val LightGray   = Color(0xFFE8E8E0)
val ErrorRed    = Color(0xFFCF4646)

val RFCColorScheme = lightColorScheme(
    primary          = NavyMedium,
    onPrimary        = Gold,
    primaryContainer = NavyLight,
    onPrimaryContainer = GoldLight,
    secondary        = Gold,
    onSecondary      = NavyDark,
    secondaryContainer = GoldLight,
    onSecondaryContainer = NavyDark,
    tertiary         = GoldDark,
    background       = OffWhite,
    onBackground     = NavyDark,
    surface          = Color.White,
    onSurface        = NavyDark,
    surfaceVariant   = LightGray,
    onSurfaceVariant = NavyLight,
    outline          = NavyLight.copy(alpha = 0.4f),
    error            = ErrorRed
)

@Composable
fun RFCManagerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RFCColorScheme,
        content = content
    )
}
