package com.imagecapture.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CameraAccent,
    onPrimary = CameraOnDark,
    background = CameraBlack,
    onBackground = CameraOnDark,
    surface = CameraSurface,
    onSurface = CameraOnDark,
    surfaceVariant = CameraSurface,
    onSurfaceVariant = CameraMutedGray,
)

private val LightColorScheme = lightColorScheme(
    primary = CameraAccent,
    background = CameraBlack,
    onBackground = CameraOnDark,
    surface = CameraSurface,
    onSurface = CameraOnDark,
)

/**
 * Root Material 3 theme for the application.
 *
 * The camera experience is designed for a dark, immersive surface, so the dark scheme
 * is used by default regardless of the system setting unless [darkTheme] is overridden.
 *
 * @param darkTheme Whether to use the dark color scheme. Defaults to the system setting.
 * @param content The composable content that should be themed.
 */
@Composable
fun ImageCaptureTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = CameraTypography,
        content = content,
    )
}
