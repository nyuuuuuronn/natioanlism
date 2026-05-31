package com.example.eibunsaku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EibunsakuColorScheme = darkColorScheme(
    primary = Amber500,
    onPrimary = Stone950,
    secondary = Amber400,
    onSecondary = Stone950,
    background = Stone950,
    onBackground = Stone100,
    surface = Stone900,
    onSurface = Stone100,
    surfaceVariant = Stone800,
    onSurfaceVariant = Stone400,
    outline = Stone700,
    error = Rose500,
    onError = Stone100,
)

@Composable
fun EibunsakuTheme(
    // The app is dark-only for the first version (spec 14), so we ignore the system setting.
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = EibunsakuColorScheme,
        typography = Typography,
        content = content,
    )
}
