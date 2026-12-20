package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val CubeRacerColorScheme = darkColorScheme(
    primary = NeonBlueBright,
    onPrimary = TextPrimary,
    primaryContainer = NeonNavyMid,
    onPrimaryContainer = NeonCyanGlow,
    secondary = ArcadeOrange,
    onSecondary = NeonNavyDeep,
    secondaryContainer = ArcadeOrangeDark,
    onSecondaryContainer = ArcadeOrangeLight,
    tertiary = ArcadeGreen,
    onTertiary = NeonNavyDeep,
    background = NeonNavyDeep,
    onBackground = TextPrimary,
    surface = NeonNavyPanel,
    onSurface = TextPrimary,
    surfaceVariant = NeonNavyMid,
    onSurfaceVariant = TextSecondary,
    error = LaserRed,
    onError = TextPrimary,
    outline = NeonCyan
)

val ArcadeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = CubeRacerColorScheme,
        typography = Typography,
        shapes = ArcadeShapes,
        content = content
    )
}
