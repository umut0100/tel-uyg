package com.example.myapp.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Neon Cyberpunk karanlık tema.
 * Dinamik renk kullanılmaz — tutarlı neon deneyim sağlanır.
 */
private val NeonDarkScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = NeonBackground,
    primaryContainer = NeonSurfaceVariant,
    onPrimaryContainer = NeonCyan,
    secondary = NeonGreen,
    onSecondary = NeonBackground,
    secondaryContainer = NeonSurfaceVariant,
    onSecondaryContainer = NeonGreen,
    tertiary = NeonPink,
    onTertiary = NeonBackground,
    tertiaryContainer = NeonSurfaceVariant,
    onTertiaryContainer = NeonPink,
    background = NeonBackground,
    onBackground = TextWhite,
    surface = NeonSurface,
    onSurface = TextWhite,
    surfaceVariant = NeonSurfaceVariant,
    onSurfaceVariant = TextGray,
    error = DangerRed,
    onError = Color.White,
    outline = TextDimmed
)

@Composable
fun MyAppTheme(
    darkTheme: Boolean = true, // Her zaman karanlık tema
    content: @Composable () -> Unit
) {
    val colorScheme = NeonDarkScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = NeonBackground.toArgb()
            window.navigationBarColor = NeonBackground.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
