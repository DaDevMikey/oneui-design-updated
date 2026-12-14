package dev.oneuiproject.oneui.compose.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.oneuiproject.oneui.compose.theme.LocalOneUiPalette
import dev.oneuiproject.oneui.compose.theme.OneUiTypography

/**
 * Top-center radial color-to-background glow matching One UI 9.5 onboarding and hero screens
 * (accent glow at top-center, deepening smoothly to [background] around the sides and bottom).
 */
@Composable
fun Modifier.oneUiRadialGlow(
    glowColor: Color = LocalOneUiPalette.current.accent.copy(alpha = 0.28f),
    background: Color = LocalOneUiPalette.current.bg,
): Modifier = this.drawBehind {
    drawRect(color = background)
    val radius = maxOf(size.width, size.height) * 0.85f
    if (radius > 0f) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(glowColor, background.copy(alpha = 0f)),
                center = Offset(size.width * 0.5f, 0f),
                radius = radius,
            ),
        )
    }
}

/**
 * Full One UI 9.5 hero/onboarding backdrop using [OneUiPalette.glowTop], [OneUiPalette.glowCenter],
 * and [OneUiPalette.glowStart] fading smoothly into the theme background around the sides and bottom.
 */
@Composable
fun Modifier.oneUiHeroGradient(): Modifier {
    val palette = LocalOneUiPalette.current
    return this.drawBehind {
        drawRect(color = palette.bg)
        val radius = maxOf(size.width, size.height) * 0.92f
        if (radius > 0f) {
            drawRect(
                brush = Brush.radialGradient(
                    0f to palette.glowTop,
                    0.45f to palette.glowCenter,
                    0.85f to palette.glowStart,
                    1f to palette.bg,
                    center = Offset(size.width * 0.5f, 0f),
                    radius = radius,
                ),
            )
        }
    }
}

@Composable
fun oneUiCornerShape(stockRadius: Dp): RoundedCornerShape {
    val palette = LocalOneUiPalette.current
    val radius = if (stockRadius in 12.dp..24.dp) palette.cornerDp else stockRadius
    return RoundedCornerShape(radius)
}

@Composable
fun OneUiSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(LocalOneUiPalette.current.cornerDp),
    color: Color = LocalOneUiPalette.current.surface,
    contentColor: Color = LocalOneUiPalette.current.textPrimary,
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    val palette = LocalOneUiPalette.current
    val outline = if (border == null && shape != RectangleShape) {
        remember(palette.rimStart, palette.rimEnd) {
            BorderStroke(1.dp, Brush.verticalGradient(listOf(palette.rimStart, palette.rimEnd)))
        }
    } else {
        border
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(color, shape)
            .then(if (outline != null) Modifier.border(outline, shape) else Modifier),
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

/**
 * One UI 9.5 focus-block card (22dp corners with subtle inner-glow rim).
 */
@Composable
fun OneUiCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = LocalOneUiPalette.current.cornerDp,
    containerColor: Color = LocalOneUiPalette.current.surface,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    OneUiSurface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .oneUiCardHoldFeedback(interactionSource)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = onClick,
                        )
                } else {
                    Modifier
                },
            ),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            content = content,
        )
    }
}

/**
 * One UI section subheader matching `dev.oneuiproject.oneui.widget.Separator`.
 */
@Composable
fun OneUiSeparator(
    title: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalOneUiPalette.current
    Text(
        text = title,
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        style = OneUiTypography.labelLarge.copy(
            color = palette.textSecondary,
            fontWeight = FontWeight.SemiBold,
        ),
    )
}

@Composable
fun OneUiDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(LocalOneUiPalette.current.divider),
    )
}

/**
 * One UI round icon badge with subtle top inner-glow rim, matching One UI Settings & Quick Share.
 */
@Composable
fun OneUiCircleIcon(
    @DrawableRes iconRes: Int,
    containerColor: Color,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    contentDescription: String? = null,
) {
    val rimBrush = remember {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.04f)),
        )
    }
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(containerColor, CircleShape)
            .border(BorderStroke(1.dp, rimBrush), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * One UI squircle icon tile matching TWidget's `settings_icon_*` & One UI 9.5 icon badges.
 */
@Composable
fun OneUiSquircleIcon(
    @DrawableRes iconRes: Int,
    containerColor: Color,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    contentDescription: String? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    val rimBrush = remember {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.04f)),
        )
    }
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(shape)
            .background(containerColor, shape)
            .border(BorderStroke(1.dp, rimBrush), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * Standard One UI list item row with optional leading icon, subtitle, divider, and trailing control.
 */
@Composable
fun OneUiListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    showBottomDivider: Boolean = false,
    onClick: (() -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalOneUiPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                Box(modifier = Modifier.padding(end = 14.dp)) {
                    leading()
                }
            }
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = OneUiTypography.titleMedium, color = palette.textPrimary)
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = OneUiTypography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
            }
            trailing?.invoke()
        }
        if (showBottomDivider) OneUiDivider()
    }
}

/**
 * Dismissible One UI 9.5 tips card matching `TipsCard` / `TipsCardPreference`.
 */
@Composable
fun OneUiTipsCard(
    title: String,
    summary: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val palette = LocalOneUiPalette.current
    OneUiCard(
        modifier = modifier,
        containerColor = palette.surfaceElevated,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = OneUiTypography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text(summary, style = OneUiTypography.bodySmall, color = palette.textSecondary)
            }
            if (onDismiss != null) {
                OneUiIconButton(onClick = onDismiss) {
                    OneUiIcon(Icons.Rounded.Close, contentDescription = "Dismiss tip", tint = palette.textSecondary)
                }
            }
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(8.dp))
            OneUiTextButton(
                onClick = onAction,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(actionLabel)
            }
        }
    }
}
