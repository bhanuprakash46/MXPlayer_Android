package com.example.mxplayer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = MxCyan,
    secondary = MxCyanDark,
    background = MxBackgroundDark,
    surface = MxSurfaceDark,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = MxOnSurfaceDark,
    onSurface = MxOnSurfaceDark
)

@Composable
fun MXPlayerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}