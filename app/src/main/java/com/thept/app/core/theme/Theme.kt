package com.thept.app.core.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ThePTColorScheme = lightColorScheme(
    primary = NeonLime,
    onPrimary = TextOnAccent,
    primaryContainer = NeonLime.copy(alpha = 0.12f),
    onPrimaryContainer = NeonLimeVariant,

    secondary = ElectricBlue,
    onSecondary = TextOnAccent,
    secondaryContainer = ElectricBlue.copy(alpha = 0.14f),
    onSecondaryContainer = ElectricBlueVariant,

    tertiary = WarmAmber,
    onTertiary = TextOnAccent,
    tertiaryContainer = WarmAmber.copy(alpha = 0.14f),
    onTertiaryContainer = WarmAmberVariant,

    background = DarkBackground,
    onBackground = TextPrimary,

    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondary,

    error = ErrorCoral,
    onError = TextOnAccent,
    errorContainer = ErrorCoral.copy(alpha = 0.2f),
    onErrorContainer = ErrorCoral,

    outline = GlassBorder,
    outlineVariant = GlassHighlight,

    inverseSurface = TextPrimary,
    inverseOnSurface = DarkBackground,
    inversePrimary = NeonLimeVariant,

    surfaceTint = NeonLime
)

@Composable
fun ThePTTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = ThePTColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = DarkBackground.toArgb()
            window.navigationBarColor = DarkBackground.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = true
                isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ThePTTypography,
        shapes = ThePTShapes,
        content = content
    )
}
