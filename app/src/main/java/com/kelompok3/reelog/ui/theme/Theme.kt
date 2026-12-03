package com.kelompok3.reelog.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Peach,
    onPrimary = Charcoal,
    primaryContainer = PeachLight,
    onPrimaryContainer = Charcoal,
    secondary = PeachDark,
    onSecondary = Color.White,
    secondaryContainer = WarmSurfaceVariant,
    onSecondaryContainer = Charcoal,
    tertiary = GoldStar,
    onTertiary = Charcoal,
    background = WarmCream,
    onBackground = Charcoal,
    surface = CardWhite,
    onSurface = Charcoal,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = WarmCream,
    surfaceContainer = WarmSurfaceVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutline,
    error = ErrorCoral,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorCoral
)

private val DarkColorScheme = darkColorScheme(
    primary = Peach,
    onPrimary = Charcoal,
    primaryContainer = Color(0xFF4A2A21),
    onPrimaryContainer = PeachLight,
    secondary = PeachDark,
    onSecondary = Charcoal,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = GoldStar,
    onTertiary = Charcoal,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = Color(0xFFEF7B77),
    onError = Charcoal,
    errorContainer = Color(0xFF4B1E1D),
    onErrorContainer = Color(0xFFFDECEC)
)

@Composable
fun ReelogTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ReelogTypography,
        content = content
    )
}
