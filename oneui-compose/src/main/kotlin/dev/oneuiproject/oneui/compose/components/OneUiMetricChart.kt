package dev.oneuiproject.oneui.compose.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.oneuiproject.oneui.compose.theme.LocalOneUiPalette
import dev.oneuiproject.oneui.compose.theme.OneUiTypography

data class OneUiChartPoint(
    val label: String,
    val value: Float,
)

/**
 * One UI 9.5 rounded-cap gradient bar + area/trend-line chart matching TWidget's `MetricChartView`,
 * with subtle grid lines and tap-to-highlight bar selection.
 */
@Composable
fun OneUiMetricChart(
    points: List<OneUiChartPoint>,
    modifier: Modifier = Modifier,
    height: Dp = 152.dp,
    accentColor: Color = LocalOneUiPalette.current.accent,
    onPointSelected: ((Int, OneUiChartPoint) -> Unit)? = null,
) {
    val palette = LocalOneUiPalette.current
    val maxVal = remember(points) { (points.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1e-4f) }
    val barBrush = remember(accentColor) {
        Brush.verticalGradient(
            colors = listOf(accentColor, accentColor.copy(alpha = 0.25f)),
        )
    }
    val areaBrush = remember(accentColor) {
        Brush.verticalGradient(
            colors = listOf(accentColor.copy(alpha = 0.16f), Color.Transparent),
        )
    }
    var selectedIndex by remember(points) { mutableIntStateOf(-1) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .pointerInput(points) {
                    detectTapGestures { tap ->
                        if (points.isEmpty()) return@detectTapGestures
                        val slot = size.width.toFloat() / points.size
                        val idx = (tap.x / slot).toInt().coerceIn(0, points.lastIndex)
                        selectedIndex = if (selectedIndex == idx) -1 else idx
                        if (selectedIndex >= 0) {
                            onPointSelected?.invoke(selectedIndex, points[selectedIndex])
                        }
                    }
                },
        ) {
            if (points.isEmpty()) return@Canvas
            val count = points.size
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.44f).coerceAtMost(24.dp.toPx())
            val corner = CornerRadius(barWidth / 2f, barWidth / 2f)
            val topPad = 10.dp.toPx()
            val chartHeight = (size.height - topPad).coerceAtLeast(1f)

            // Subtle horizontal grid lines
            val gridColor = palette.divider.copy(alpha = 0.42f)
            for (step in 1..3) {
                val y = topPad + chartHeight * (step / 4f)
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            val linePath = Path()
            val areaPath = Path()

            points.forEachIndexed { idx, pt ->
                val norm = (pt.value / maxVal).coerceIn(0f, 1f)
                val barHeight = (norm * chartHeight).coerceAtLeast(4.dp.toPx())
                val centerX = idx * slotWidth + slotWidth / 2f
                val topY = size.height - barHeight

                val isSelected = idx == selectedIndex
                drawRoundRect(
                    brush = barBrush,
                    topLeft = Offset(centerX - barWidth / 2f, topY),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner,
                    alpha = if (selectedIndex >= 0 && !isSelected) 0.45f else 1f,
                )

                if (idx == 0) {
                    linePath.moveTo(centerX, topY)
                    areaPath.moveTo(centerX, size.height)
                    areaPath.lineTo(centerX, topY)
                } else {
                    linePath.lineTo(centerX, topY)
                    areaPath.lineTo(centerX, topY)
                }
                if (idx == points.lastIndex) {
                    areaPath.lineTo(centerX, size.height)
                    areaPath.close()
                }
            }

            if (count > 1) {
                drawPath(path = areaPath, brush = areaBrush)
                drawPath(
                    path = linePath,
                    color = palette.textSecondary.copy(alpha = 0.48f),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }

            if (selectedIndex in points.indices) {
                val pt = points[selectedIndex]
                val norm = (pt.value / maxVal).coerceIn(0f, 1f)
                val barHeight = (norm * chartHeight).coerceAtLeast(4.dp.toPx())
                val centerX = selectedIndex * slotWidth + slotWidth / 2f
                val topY = size.height - barHeight
                drawCircle(
                    color = palette.surface,
                    radius = 5.dp.toPx(),
                    center = Offset(centerX, topY),
                )
                drawCircle(
                    color = accentColor,
                    radius = 5.dp.toPx(),
                    center = Offset(centerX, topY),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        }

        if (points.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                points.forEachIndexed { idx, pt ->
                    Text(
                        text = pt.label,
                        style = OneUiTypography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (idx == selectedIndex) palette.accent else palette.textSecondary,
                    )
                }
            }
        }
    }
}
