package dev.oneuiproject.oneui.compose.components

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.view.ContextThemeWrapper
import androidx.appcompat.widget.PopupMenu
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.SemBlurCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import dev.oneuiproject.oneui.compose.R
import dev.oneuiproject.oneui.compose.theme.LocalOneUiPalette
import dev.oneuiproject.oneui.compose.theme.OneUiTypography
import dev.oneuiproject.oneui.design.R as DesignR
import kotlin.math.ceil

@Stable
class OneUiTopPillController internal constructor(
    private val container: FrameLayout,
    private val pillTextView: TextView,
) {
    fun update(visible: Boolean, title: String) {
        if (pillTextView.text.toString() != title) {
            pillTextView.text = title
        }
        val targetVis = if (visible) View.VISIBLE else View.GONE
        if (container.visibility != targetVis) {
            container.visibility = targetVis
        }
    }

    fun setHostEnabled(enabled: Boolean) {
        if (!enabled) {
            container.visibility = View.GONE
        }
    }
}

val LocalOneUiTopPillController = compositionLocalOf<OneUiTopPillController?> { null }

internal fun installTopBlurPill(
    coordinator: androidx.coordinatorlayout.widget.CoordinatorLayout,
): OneUiTopPillController {
    val context = coordinator.context
    val isDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val density = context.resources.displayMetrics.density
    val padH = ceil(18f * density).toInt()
    val padV = ceil(10f * density).toInt()
    val marginH = ceil(16f * density).toInt()
    val marginV = ceil(8f * density).toInt()
    val cornerPx = 999f

    val pillView = TextView(context).apply {
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        setTextColor(if (isDark) AndroidColor.WHITE else 0xFF010102.toInt())
        typeface = ResourcesCompat.getFont(context, DesignR.font.one_ui_sans)
        setPadding(padH, padV, padH, padV)
        applyOneUiCanvasBlur(this, isDark, cornerPx)
    }

    val container = FrameLayout(context).apply {
        visibility = View.GONE
        clipChildren = false
        clipToPadding = false
        addView(
            pillView,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.START or Gravity.TOP,
            ),
        )
    }

    ViewCompat.setOnApplyWindowInsetsListener(container) { v, insets ->
        val top = insets.getInsets(
            WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.displayCutout(),
        ).top
        v.setPadding(marginH, top + marginV, marginH, 0)
        insets
    }

    coordinator.addView(
        container,
        androidx.coordinatorlayout.widget.CoordinatorLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply {
            gravity = Gravity.TOP
        },
    )

    return OneUiTopPillController(container, pillView)
}

internal fun applyOneUiCanvasBlur(view: View, isDark: Boolean, cornerRadiusPx: Float) {
    val fallbackBg = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = cornerRadiusPx
        setColor(if (isDark) 0xCC222226.toInt() else 0xD9F6F6F8.toInt())
        setStroke(
            ceil(view.resources.displayMetrics.density).toInt(),
            if (isDark) 0x24FFFFFF else 0x18000000,
        )
    }
    view.background = fallbackBg
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
        val colorCurve = if (isDark) {
            SemBlurCompat.BLUR_UI_MEDIUM_ULTRA_THICK_DARK
        } else {
            SemBlurCompat.BLUR_UI_MEDIUM_ULTRA_THICK_LIGHT
        }
        val blurColor = if (isDark) 0x991E1E22.toInt() else 0xB3F6F6F8.toInt()
        SemBlurCompat.setBlurEffectPreset(
            view,
            SemBlurCompat.BLUR_MODE_CANVAS,
            colorCurve,
            blurColor,
            cornerRadiusPx,
        )
    }
}

/**
 * One UI 9.5 scrollable scaffold with:
 * - Expandable header with One-Handed pull-down reachability (title grows & centers)
 * - Floating blurred title pill when scrolled down
 * - Status bar top gradient fade (underneath the status bar) and bottom scroll fade
 */
@Composable
fun OneUiCollapsingScaffold(
    title: String,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    menuItems: List<OneUiMenuItem> = emptyList(),
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalOneUiPalette.current
    val density = LocalDensity.current
    val topPillController = LocalOneUiTopPillController.current

    val maxPullPx = remember(density) { with(density) { 112.dp.toPx() } }
    val latchThresholdPx = remember(density) { with(density) { 44.dp.toPx() } }
    val collapseRangePx = remember(density) { with(density) { 76.dp.toPx() } }

    var pullOffsetPx by remember { mutableFloatStateOf(0f) }
    var isOneHandedExpanded by remember { mutableStateOf(false) }

    val canScrollBackward by remember(scrollState) { derivedStateOf { scrollState.canScrollBackward } }
    val canScrollForward by remember(scrollState) { derivedStateOf { scrollState.canScrollForward } }
    val isCollapsed by remember(scrollState, collapseRangePx) {
        derivedStateOf { scrollState.value > collapseRangePx * 0.55f }
    }

    val targetExtraOffsetPx = when {
        canScrollBackward -> 0f
        pullOffsetPx > 0f -> pullOffsetPx
        isOneHandedExpanded -> maxPullPx * 0.85f
        else -> 0f
    }
    val animatedExtraOffsetPx by animateFloatAsState(
        targetValue = targetExtraOffsetPx,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.82f),
        label = "oneHandedHeaderOffset",
    )
    val oneHandedFraction = (animatedExtraOffsetPx / maxPullPx).coerceIn(0f, 1f)

    if (topPillController != null) {
        topPillController.update(visible = isCollapsed, title = title)
        DisposableEffect(topPillController) {
            onDispose { topPillController.update(visible = false, title = title) }
        }
    }

    val nestedScrollConnection = remember(scrollState, maxPullPx, latchThresholdPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && (pullOffsetPx > 0f || isOneHandedExpanded)) {
                    if (isOneHandedExpanded && pullOffsetPx == 0f) {
                        isOneHandedExpanded = false
                    }
                    val consumed = available.y.coerceAtLeast(-pullOffsetPx)
                    pullOffsetPx = (pullOffsetPx + consumed).coerceAtLeast(0f)
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0f && scrollState.value == 0) {
                    val delta = available.y * 0.55f
                    pullOffsetPx = (pullOffsetPx + delta).coerceIn(0f, maxPullPx)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (pullOffsetPx >= latchThresholdPx) {
                    isOneHandedExpanded = true
                }
                pullOffsetPx = 0f
                return Velocity.Zero
            }
        }
    }

    val topScrimBrush = remember(palette.bg) {
        Brush.verticalGradient(
            0f to palette.bg,
            0.48f to palette.bg.copy(alpha = 0.92f),
            0.78f to palette.bg.copy(alpha = 0.55f),
            1f to Color.Transparent,
        )
    }
    val bottomScrimBrush = remember(palette.bg) {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                palette.bg.copy(alpha = 0.72f),
                palette.bg,
            ),
        )
    }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg)
            .nestedScroll(nestedScrollConnection),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val baseHeaderHeight = 88.dp
            val extraHeaderHeight = with(density) { animatedExtraOffsetPx.toDp() }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(baseHeaderHeight + extraHeaderHeight)
                    .padding(horizontal = 4.dp)
                    .graphicsLayer {
                        val fraction = (scrollState.value / collapseRangePx).coerceIn(0f, 1f)
                        alpha = 1f - (fraction * 1.15f).coerceIn(0f, 1f)
                    },
            ) {
                val titleFontSize = lerp(32.sp, 42.sp, oneHandedFraction)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(bottom = lerp(12.dp, 28.dp, oneHandedFraction)),
                    horizontalArrangement = if (oneHandedFraction > 0.35f) Arrangement.Center else Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = OneUiTypography.headlineLarge.copy(
                            fontSize = titleFontSize,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = palette.textPrimary,
                    )
                    if (oneHandedFraction <= 0.35f && (headerAction != null || menuItems.isNotEmpty())) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            headerAction?.invoke()
                            if (menuItems.isNotEmpty()) {
                                OneUiOverflowMenuButton(menuItems = menuItems)
                            }
                        }
                    }
                }
            }

            content()
        }

        // Top status bar shadow / fade directly under the status bar icons
        AnimatedVisibility(
            visible = canScrollBackward,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(statusBarTop + 44.dp)
                    .background(topScrimBrush),
            )
        }

        // Fallback Compose pill when not hosted inside setOneUiFloatingContent
        if (topPillController == null) {
            AnimatedVisibility(
                visible = isCollapsed,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                OneUiSurface(
                    shape = RoundedCornerShape(50),
                    color = palette.surfaceGlass,
                ) {
                    Text(
                        text = title,
                        style = OneUiTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    )
                }
            }
        }

        if (headerAction != null || menuItems.isNotEmpty()) {
            AnimatedVisibility(
                visible = isCollapsed,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                OneUiSurface(
                    shape = RoundedCornerShape(50),
                    color = palette.surfaceGlass,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        headerAction?.invoke()
                        if (menuItems.isNotEmpty()) {
                            OneUiOverflowMenuButton(menuItems = menuItems)
                        }
                    }
                }
            }
        }

        // Bottom scroll shadow / fade when page extends below viewport
        AnimatedVisibility(
            visible = canScrollForward,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .background(bottomScrimBrush),
            )
        }
    }
}

@Composable
private fun OneUiOverflowMenuButton(
    menuItems: List<OneUiMenuItem>,
) {
    val palette = LocalOneUiPalette.current
    val hostView = LocalView.current
    val context = LocalContext.current
    var anchorView by remember { mutableStateOf<View?>(null) }

    Box {
        AndroidView(
            modifier = Modifier.width(1.dp).height(1.dp).align(Alignment.TopEnd),
            factory = { View(it) },
            update = { anchorView = it },
        )
        OneUiIconButton(
            onClick = {
                val anchor = anchorView ?: hostView
                val themed = ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9)
                PopupMenu(themed, anchor).apply {
                    menuItems.forEachIndexed { idx, item ->
                        menu.add(0, idx, idx, item.title)
                    }
                    setOnMenuItemClickListener { clicked ->
                        menuItems.getOrNull(clicked.itemId)?.onClick?.invoke()
                        true
                    }
                    show()
                }
            },
        ) {
            OneUiIcon(
                Icons.Rounded.MoreVert,
                contentDescription = "More options",
                tint = palette.textPrimary,
            )
        }
    }
}
