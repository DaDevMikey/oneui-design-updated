package dev.oneuiproject.oneui.compose.components

import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.view.ContextThemeWrapper
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.material.oneui.dividerbuttonlayout.DividerButtonLayout
import dev.oneuiproject.oneui.compose.R
import dev.oneuiproject.oneui.compose.theme.LocalOneUiPalette
import dev.oneuiproject.oneui.compose.theme.OneUiTypography
import dev.oneuiproject.oneui.design.R as DesignR

enum class OneUiButtonStyle {
    ContainedPrimary,
    ContainedNeutral,
    ContainedTransparent,
    Outlined,
    Transparent,
    TextColored,
}

/**
 * Pure Samsung One UI 9.5 Compose button supporting every One UI button variant without Material 3 defaults.
 */
@Composable
fun OneUiButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OneUiButtonStyle = OneUiButtonStyle.ContainedPrimary,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val palette = LocalOneUiPalette.current
    val shape = RoundedCornerShape(palette.buttonCornerDp)
    val bgColor = when (style) {
        OneUiButtonStyle.ContainedPrimary -> palette.accent
        OneUiButtonStyle.ContainedNeutral -> palette.surfacePill
        OneUiButtonStyle.ContainedTransparent -> palette.surfaceElevated.copy(alpha = 0.65f)
        OneUiButtonStyle.Outlined,
        OneUiButtonStyle.Transparent,
        OneUiButtonStyle.TextColored,
        -> Color.Transparent
    }
    val fgColor = when (style) {
        OneUiButtonStyle.ContainedPrimary -> palette.onAccent
        OneUiButtonStyle.ContainedNeutral -> palette.textPrimary
        OneUiButtonStyle.ContainedTransparent -> palette.textPrimary
        OneUiButtonStyle.Outlined -> palette.textPrimary
        OneUiButtonStyle.Transparent -> palette.textPrimary
        OneUiButtonStyle.TextColored -> palette.accent
    }
    val border: BorderStroke? = when (style) {
        OneUiButtonStyle.Outlined -> BorderStroke(1.dp, palette.divider)
        OneUiButtonStyle.ContainedPrimary -> remember(palette.isDark) {
            BorderStroke(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.28f),
                        Color.White.copy(alpha = 0.04f),
                    ),
                ),
            )
        }
        OneUiButtonStyle.ContainedNeutral,
        OneUiButtonStyle.ContainedTransparent,
        -> remember(palette.rimStart, palette.rimEnd) {
            BorderStroke(
                1.dp,
                Brush.verticalGradient(listOf(palette.rimStart, palette.rimEnd)),
            )
        }
        else -> null
    }
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(shape)
            .background(bgColor, shape)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(color = fgColor),
                onClick = onClick,
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides fgColor,
            LocalTextStyle provides OneUiTypography.labelLarge.copy(
                color = fgColor,
                fontWeight = FontWeight.SemiBold,
            ),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}

@Composable
fun OneUiContainedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) = OneUiButton(
    onClick = onClick,
    modifier = modifier,
    style = OneUiButtonStyle.ContainedPrimary,
    enabled = enabled,
    contentPadding = contentPadding,
    content = content,
)

@Composable
fun OneUiNeutralButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) = OneUiButton(
    onClick = onClick,
    modifier = modifier,
    style = OneUiButtonStyle.ContainedNeutral,
    enabled = enabled,
    contentPadding = contentPadding,
    content = content,
)

@Composable
fun OneUiOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) = OneUiButton(
    onClick = onClick,
    modifier = modifier,
    style = OneUiButtonStyle.Outlined,
    enabled = enabled,
    contentPadding = contentPadding,
    content = content,
)

@Composable
fun OneUiTransparentButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) = OneUiButton(
    onClick = onClick,
    modifier = modifier,
    style = OneUiButtonStyle.Transparent,
    enabled = enabled,
    contentPadding = contentPadding,
    content = content,
)

@Composable
fun OneUiTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) = OneUiButton(
    onClick = onClick,
    modifier = modifier,
    style = OneUiButtonStyle.TextColored,
    enabled = enabled,
    contentPadding = contentPadding,
    content = content,
)

@Composable
fun OneUiIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = LocalOneUiPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .alpha(if (enabled) 1f else 0.4f)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 24.dp, color = palette.textPrimary),
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/**
 * Pure Samsung One UI 9.5 pill chip (no Material 3 purple tinting).
 */
@Composable
fun OneUiChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalOneUiPalette.current
    val shape = RoundedCornerShape(50)
    val bgColor = if (selected) palette.accentContainer else palette.surfaceElevated
    val fgColor = if (selected) palette.accent else palette.textPrimary
    val borderColor = if (selected) palette.accent else palette.divider
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 36.dp)
            .clip(shape)
            .background(bgColor, shape)
            .border(1.dp, borderColor, shape)
            .alpha(if (enabled) 1f else 0.4f)
            .clickable(
                enabled = enabled,
                role = Role.Checkbox,
                interactionSource = interactionSource,
                indication = ripple(color = fgColor),
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = OneUiTypography.labelLarge.copy(
                color = fgColor,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
        )
    }
}

enum class OneUiSeslButtonStyle {
    Default,
    Colored,
    Transparent,
    Outlined,
    ContainedNeutral,
    ContainedPrimary,
    ContainedTransparent,
}

/**
 * Native SESL9 [AppCompatButton] hosted inside Compose supporting all 7 One UI XML button styles.
 */
@Composable
fun OneUiSeslButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: OneUiSeslButtonStyle = OneUiSeslButtonStyle.ContainedPrimary,
    enabled: Boolean = true,
) {
    val currentOnClick by rememberUpdatedState(onClick)
    AndroidView(
        modifier = modifier,
        factory = { context ->
            val density = context.resources.displayMetrics.density
            val themed = ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9)
            val button = when (style) {
                OneUiSeslButtonStyle.Default -> AppCompatButton(themed)
                OneUiSeslButtonStyle.Colored -> AppCompatButton(
                    ContextThemeWrapper(themed, DesignR.style.OneUI_ButtonStyleColored)
                )
                OneUiSeslButtonStyle.Transparent -> AppCompatButton(
                    themed,
                    null,
                    0,
                ).apply {
                    setBackgroundResource(DesignR.drawable.oui_des_btn_transparent_bg)
                    val padH = (16 * density).toInt()
                    val padV = (9 * density).toInt()
                    setPadding(padH, padV, padH, padV)
                }
                OneUiSeslButtonStyle.Outlined -> AppCompatButton(
                    themed,
                    null,
                    0,
                ).apply {
                    setBackgroundResource(DesignR.drawable.oui_des_btn_outline_bg)
                    minWidth = (196 * density).toInt()
                    minHeight = (36 * density).toInt()
                    val padH = (16.5f * density).toInt()
                    val padV = (9 * density).toInt()
                    setPadding(padH, padV, padH, padV)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                    isAllCaps = false
                    ContextCompat.getColorStateList(themed, DesignR.color.oui_des_btn_outline_text_color_selector)
                        ?.let(::setTextColor)
                }
                OneUiSeslButtonStyle.ContainedNeutral -> AppCompatButton(
                    ContextThemeWrapper(themed, DesignR.style.OneUI_ContainedButtonTheme)
                ).apply {
                    minWidth = (220 * density).toInt()
                    minHeight = (52 * density).toInt()
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                }
                OneUiSeslButtonStyle.ContainedPrimary -> AppCompatButton(
                    ContextThemeWrapper(themed, DesignR.style.OneUI_ContainedPrimaryColorButtonTheme)
                ).apply {
                    minWidth = (220 * density).toInt()
                    minHeight = (52 * density).toInt()
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                }
                OneUiSeslButtonStyle.ContainedTransparent -> AppCompatButton(
                    ContextThemeWrapper(themed, DesignR.style.OneUI_ContainedTransparentButtonTheme)
                ).apply {
                    minWidth = (220 * density).toInt()
                    minHeight = (52 * density).toInt()
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                }
            }
            button.apply {
                gravity = Gravity.CENTER
                textAlignment = View.TEXT_ALIGNMENT_CENTER
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
            }
        },
        update = { button ->
            button.text = text
            button.isEnabled = enabled
            button.setOnClickListener { currentOnClick() }
        },
        onRelease = { it.setOnClickListener(null) },
    )
}

/**
 * Native SESL9 [DividerButtonLayout] horizontal action bar with One UI 9.5 divider and blur support.
 */
@Composable
fun OneUiDividerButtonBar(
    items: List<Pair<String, () -> Unit>>,
    modifier: Modifier = Modifier,
) {
    val currentItems by rememberUpdatedState(items)
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { context ->
            DividerButtonLayout(ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9)).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
                // DividerButtonLayout sits inside Compose AndroidView; disable canvas blur re-entrancy.
                clearBlurInfo(context)
            }
        },
        update = { bar ->
            val barMenu = bar.getMenu()
            val existingTitles = (0 until barMenu.size()).map { barMenu.getItem(it).title?.toString().orEmpty() }
            val expectedTitles = currentItems.map { it.first }
            if (existingTitles != expectedTitles) {
                barMenu.clear()
                expectedTitles.forEachIndexed { index, title ->
                    barMenu.add(0, index, index, title)
                }
            }
            bar.setOnMenuItemClickListener { item ->
                currentItems.getOrNull(item.itemId)?.second?.invoke()
                true
            }
        },
        onRelease = { it.setOnMenuItemClickListener(null) },
    )
}
