package dev.oneuiproject.oneui.compose.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Draws One UI 9.5's subtle 1dp inner-glow rim stroke around rounded surfaces and frosted
 * floating containers, matching Twidget's static SESL surface rim and Kairo's card outlines.
 */
@Composable
fun Modifier.oneUiSurfaceRim(radius: Dp = LocalOneUiPalette.current.cornerDp): Modifier {
    val palette = LocalOneUiPalette.current
    return drawWithContent {
        drawContent()
        val width = 1.dp.toPx()
        if (size.width > width && size.height > width) {
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(palette.rimStart, palette.rimEnd)),
                topLeft = Offset(width / 2, width / 2),
                size = Size(size.width - width, size.height - width),
                cornerRadius = CornerRadius((radius.toPx() - width / 2).coerceAtLeast(0f)),
                style = Stroke(width),
            )
        }
    }
}
