package dev.oneuiproject.oneui.compose.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Root theme for One UI 9.5 Compose applications.
 * Supplies Samsung One UI 9.5 palettes (resolving SESL device/wallpaper accent when available),
 * variable One UI Sans typography, 22dp/26dp/28dp One UI geometry, and transparent edge-to-edge
 * system bar appearance.
 */
@Composable
fun OneUiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    palette: OneUiPalette? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val resolvedPalette = palette ?: remember(context, darkTheme) {
        OneUiPalette.resolve(context, darkTheme)
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !resolvedPalette.isDark
                isAppearanceLightNavigationBars = !resolvedPalette.isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalOneUiPalette provides resolvedPalette,
        LocalContentColor provides resolvedPalette.textPrimary,
        LocalTextStyle provides OneUiTypography.bodyLarge,
    ) {
        MaterialTheme(
            colorScheme = resolvedPalette.toMaterialColorScheme(),
            typography = OneUiTypography,
            shapes = OneUiShapes,
            content = content,
        )
    }
}
