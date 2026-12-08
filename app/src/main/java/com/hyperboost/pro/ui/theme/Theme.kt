package com.hyperboost.pro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val HyperCyan = Color(0xFF00E5FF)
val HyperOrange = Color(0xFFFF3D00)
val HyperGreen = Color(0xFF00E676)
val HyperBg = Color(0xFF0A0E17)
val HyperCard = Color(0xFF131A2A)
val HyperCardAlt = Color(0xFF1A2338)

private val DarkPalette = darkColorScheme(
    primary = HyperCyan,
    secondary = HyperOrange,
    tertiary = HyperGreen,
    background = HyperBg,
    surface = HyperCard,
    surfaceVariant = HyperCardAlt,
    onPrimary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun HyperBoostTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkPalette,
        content = content
    )
}
