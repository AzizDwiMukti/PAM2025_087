package com.example.toko_kita.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,

    background = Background,
    surface = Surface,
    onSurface = OnSurface,

    error = Error,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,

    outline = Outline
)

@Composable
fun Toko_kitaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content
    )
}
