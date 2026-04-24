package com.rfc.manager.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val GreenDark    = Color(0xFF1B4332)
val GreenMedium  = Color(0xFF2D6A4F)
val GreenLight   = Color(0xFF40916C)
val GreenSoft    = Color(0xFFD8F3DC)
val Cream        = Color(0xFFFFFBF0)
val CreamDark    = Color(0xFFF0EAD6)
val Slate        = Color(0xFF495057)
val SlateLight   = Color(0xFF868E96)
val ErrorRed     = Color(0xFFBA2D0B)

val RFCColorScheme = lightColorScheme(
    primary             = GreenMedium,
    onPrimary           = Cream,
    primaryContainer    = GreenLight,
    onPrimaryContainer  = Cream,
    secondary           = GreenDark,
    onSecondary         = Cream,
    secondaryContainer  = GreenSoft,
    onSecondaryContainer = GreenDark,
    tertiary            = GreenLight,
    background          = Cream,
    onBackground        = GreenDark,
    surface             = Color.White,
    onSurface           = GreenDark,
    surfaceVariant      = CreamDark,
    onSurfaceVariant    = Slate,
    outline             = GreenMedium.copy(alpha = 0.35f),
    error               = ErrorRed
)

@Composable
fun RFCManagerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RFCColorScheme,
        content = content
    )
}
