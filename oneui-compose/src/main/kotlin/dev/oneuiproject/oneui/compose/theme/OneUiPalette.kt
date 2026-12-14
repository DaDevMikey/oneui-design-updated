package dev.oneuiproject.oneui.compose.theme

import android.content.Context
import androidx.appcompat.R as SeslR
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

/**
 * One UI 9.5 color and geometry tokens, matching TWidget and Kairo's One UI 9.5 palettes.
 * No Material Design tonal purple surfaces are used anywhere.
 */
@Immutable
data class OneUiPalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfacePill: Color,
    val surfaceGlass: Color,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val divider: Color,
    val rimStart: Color,
    val rimEnd: Color,
    val success: Color,
    val error: Color,
    val glowTop: Color,
    val glowCenter: Color,
    val glowStart: Color,
    val cornerDp: Dp = 22.dp,
    val buttonCornerDp: Dp = 26.dp,
    val dialogCornerDp: Dp = 28.dp,
) {
    fun toMaterialColorScheme(): ColorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accentContainer,
            onPrimaryContainer = onAccentContainer,
            secondary = surfacePill,
            onSecondary = textPrimary,
            secondaryContainer = surfacePill,
            onSecondaryContainer = textPrimary,
            tertiary = accent,
            onTertiary = onAccent,
            tertiaryContainer = surfaceElevated,
            onTertiaryContainer = textPrimary,
            background = bg,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = textSecondary,
            surfaceContainerLowest = bg,
            surfaceContainerLow = surface,
            surfaceContainer = surface,
            surfaceContainerHigh = surfacePill,
            surfaceContainerHighest = surfaceElevated,
            outline = divider,
            outlineVariant = divider,
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accentContainer,
            onPrimaryContainer = onAccentContainer,
            secondary = surfacePill,
            onSecondary = textPrimary,
            secondaryContainer = surfacePill,
            onSecondaryContainer = textPrimary,
            tertiary = accent,
            onTertiary = onAccent,
            tertiaryContainer = surfaceElevated,
            onTertiaryContainer = textPrimary,
            background = bg,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = surfaceElevated,
            onSurfaceVariant = textSecondary,
            surfaceContainerLowest = surface,
            surfaceContainerLow = bg,
            surfaceContainer = surface,
            surfaceContainerHigh = surfacePill,
            surfaceContainerHighest = surfaceElevated,
            outline = divider,
            outlineVariant = divider,
        )
    }

    companion object {
        val Dark = OneUiPalette(
            isDark = true,
            bg = Color(0xFF010102),
            surface = Color(0xFF17171A),
            surfaceElevated = Color(0xFF252528),
            surfacePill = Color(0xFF303033),
            surfaceGlass = Color(0xCC222226),
            accent = Color(0xFF387AFF),
            onAccent = Color.White,
            accentContainer = Color(0x2E387AFF),
            onAccentContainer = Color(0xFFB5D4FF),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFA3A3A7),
            divider = Color(0xFF3A3A3D),
            rimStart = Color.White.copy(alpha = 0.14f),
            rimEnd = Color.White.copy(alpha = 0.02f),
            success = Color(0xFF67C582),
            error = Color(0xFFFF6B6B),
            glowTop = Color(0xFF00233F),
            glowCenter = Color(0xFF081928),
            glowStart = Color(0xFF101012),
        )

        val Light = OneUiPalette(
            isDark = false,
            bg = Color(0xFFF1F1F3),
            surface = Color(0xFFFCFCFF),
            surfaceElevated = Color(0xFFEAEAEA),
            surfacePill = Color(0xFFE5E5E9),
            surfaceGlass = Color(0xD9F6F6F8),
            accent = Color(0xFF0381FE),
            onAccent = Color.White,
            accentContainer = Color(0x260381FE),
            onAccentContainer = Color(0xFF00408F),
            textPrimary = Color(0xFF010102),
            textSecondary = Color(0xFF848487),
            divider = Color(0xFFE4E4E6),
            rimStart = Color.White.copy(alpha = 0.80f),
            rimEnd = Color.Black.copy(alpha = 0.06f),
            success = Color(0xFF3B9B55),
            error = Color(0xFFE53935),
            glowTop = Color(0xFF8DCCFF),
            glowCenter = Color(0xFFBFDEF9),
            glowStart = Color(0xFFF1F1F3),
        )

        /**
         * Resolves Samsung's SESL system/wallpaper accent (`sesl_primary_color_dark` /
         * `sesl_primary_color_light`) when available, falling back to the default One UI palette.
         */
        fun resolve(context: Context, darkTheme: Boolean): OneUiPalette {
            val base = if (darkTheme) Dark else Light
            val resId = if (darkTheme) {
                SeslR.color.sesl_primary_color_dark
            } else {
                SeslR.color.sesl_primary_color_light
            }
            val resolvedAccent = runCatching { Color(ContextCompat.getColor(context, resId)) }
                .getOrNull()
                ?: return base
            return base.copy(
                accent = resolvedAccent,
                accentContainer = resolvedAccent.copy(alpha = if (darkTheme) 0.18f else 0.15f),
            )
        }
    }
}

val LocalOneUiPalette = staticCompositionLocalOf { OneUiPalette.Dark }
