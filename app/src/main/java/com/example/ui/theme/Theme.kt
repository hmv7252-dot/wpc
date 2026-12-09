package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val IndustrialLightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = PureWhite,
    primaryContainer = IceBlueContainer,
    onPrimaryContainer = BlueprintNavy,
    secondary = BlueprintNavy,
    onSecondary = PureWhite,
    secondaryContainer = IceBlueSubtle,
    onSecondaryContainer = BlueprintNavy,
    tertiary = CobaltLight,
    onTertiary = PureWhite,
    background = CanvasWhite,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = IceBlueSubtle,
    onSurfaceVariant = SlateSecondary,
    outline = TableGridBorder,
    outlineVariant = TableGridBorder,
    error = SignalRed,
    onError = PureWhite,
    errorContainer = SignalRedContainer,
    onErrorContainer = SignalRed
)

private val IndustrialShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun WpcSheetCalcTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = IndustrialLightColorScheme,
        typography = AppTypography,
        shapes = IndustrialShapes,
        content = content
    )
}
