package dev.oneuiproject.oneui.compose.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import dev.oneuiproject.oneui.compose.theme.LocalOneUiPalette
import dev.oneuiproject.oneui.compose.theme.OneUiTypography

/**
 * One UI 9.5 tabular-numeral display value text matching TWidget's `CardValueTextView`.
 */
@Composable
fun OneUiValueText(
    value: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 36.sp,
    color: Color = LocalOneUiPalette.current.textPrimary,
    style: TextStyle = OneUiTypography.displaySmall,
) {
    Text(
        text = value,
        modifier = modifier,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        color = color,
        style = style.copy(
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
        ),
    )
}
