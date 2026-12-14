package dev.oneuiproject.oneui.compose.components

import android.app.Activity
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.StateListDrawable
import android.util.StateSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.view.ContextThemeWrapper
import androidx.appcompat.widget.PopupMenu
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.oneui.floatingactioncontainer.FloatingBottomLayout
import com.google.android.material.snackbar.Snackbar
import dev.oneuiproject.oneui.compose.R
import dev.oneuiproject.oneui.compose.theme.LocalOneUiPalette
import dev.oneuiproject.oneui.compose.theme.OneUiTypography
import dev.oneuiproject.oneui.compose.theme.oneUiSurfaceRim
import dev.oneuiproject.oneui.layout.compat.Sesl9ToolbarCompatibility

data class OneUiNavItem(
    val id: Int,
    val title: String,
    @param:DrawableRes val iconRes: Int,
    @param:DrawableRes val selectedIconRes: Int = iconRes,
)

private fun createOneUiNavItemBackground(context: Context, isDark: Boolean): Drawable {
    val density = context.resources.displayMetrics.density
    val inset = (4 * density).toInt()
    val pillColor = if (isDark) 0x24FFFFFF else 0x14000000
    val rippleColor = if (isDark) 0x33FFFFFF else 0x1F000000

    val selectedPill = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = 999f
        setColor(pillColor)
    }
    val stateList = StateListDrawable().apply {
        addState(intArrayOf(android.R.attr.state_selected), InsetDrawable(selectedPill, inset, inset, inset, inset))
        addState(intArrayOf(android.R.attr.state_checked), InsetDrawable(selectedPill, inset, inset, inset, inset))
        addState(StateSet.WILD_CARD, GradientDrawable().apply { setColor(AndroidColor.TRANSPARENT) })
    }
    val mask = InsetDrawable(
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 999f
            setColor(AndroidColor.WHITE)
        },
        inset,
        inset,
        inset,
        inset,
    )
    return RippleDrawable(ColorStateList.valueOf(rippleColor), stateList, mask)
}

private fun createOneUiBottomNavRimForeground(context: Context, isDark: Boolean): Drawable {
    val density = context.resources.displayMetrics.density
    val strokePx = 1f * density
    val topColor = if (isDark) 0x29FFFFFF else 0x55FFFFFF
    val bottomColor = if (isDark) 0x05FFFFFF else 0x08FFFFFF
    return object : Drawable() {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
        }
        private val rect = RectF()

        override fun onBoundsChange(bounds: android.graphics.Rect) {
            super.onBoundsChange(bounds)
            val half = strokePx / 2f
            rect.set(
                bounds.left + half,
                bounds.top + half,
                bounds.right - half,
                bounds.bottom - half,
            )
            paint.shader = LinearGradient(
                0f,
                rect.top,
                0f,
                rect.bottom,
                topColor,
                bottomColor,
                Shader.TileMode.CLAMP,
            )
        }

        override fun draw(canvas: Canvas) {
            val radius = rect.height() / 2f
            canvas.drawRoundRect(rect, radius, radius, paint)
        }

        override fun setAlpha(alpha: Int) {
            paint.alpha = alpha
        }

        override fun setColorFilter(colorFilter: ColorFilter?) {
            paint.colorFilter = colorFilter
        }

        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }
}

private fun updateOneUiNavIcons(
    bottomNav: BottomNavigationView,
    items: List<OneUiNavItem>,
    selectedId: Int,
) {
    items.forEach { item ->
        bottomNav.menu.findItem(item.id)?.setIcon(
            if (item.id == selectedId) item.selectedIconRes else item.iconRes,
        )
    }
}

data class OneUiMenuItem(
    val title: String,
    val onClick: () -> Unit,
)

/**
 * Hosts a Compose screen inside an Android [CoordinatorLayout] alongside a sibling SESL9
 * [FloatingBottomLayout] + blurred [BottomNavigationView] (`seslBottomBarApplyBlur = true`,
 * `BLUR_MODE_CANVAS`) overlay.
 *
 * Hosting the blurred [BottomNavigationView] as a sibling View above [ComposeView] ensures
 * `ComposeView`'s `RenderNode` finishes before `View.drawBlurEffect()` captures `DecorView`,
 * giving genuine One UI 9.5 live frosted glass blur over scrolling Compose content.
 */
fun ComponentActivity.setOneUiFloatingContent(
    items: List<OneUiNavItem>,
    selectedItemId: State<Int>,
    onSelectItem: (Int) -> Unit,
    floatingOverlayEnabled: State<Boolean>? = null,
    content: @Composable () -> Unit,
): BottomNavigationView {
    val isDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
        Configuration.UI_MODE_NIGHT_YES
    val coordinator = CoordinatorLayout(this).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
    }
    val bottomNav = LayoutInflater.from(this)
        .inflate(R.layout.oneui_compose_floating_bottom_nav, coordinator, false) as BottomNavigationView
    items.forEachIndexed { idx, item ->
        bottomNav.menu.add(Menu.NONE, item.id, idx, item.title)
            .setIcon(if (item.id == selectedItemId.value) item.selectedIconRes else item.iconRes)
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
    }
    bottomNav.selectedItemId = selectedItemId.value
    bottomNav.isItemActiveIndicatorEnabled = false
    bottomNav.itemBackground = createOneUiNavItemBackground(this, isDark)
    bottomNav.foreground = createOneUiBottomNavRimForeground(this, isDark)
    bottomNav.applyBlurInfo(this)
    bottomNav.setOnItemSelectedListener { menuItem ->
        onSelectItem(menuItem.itemId)
        true
    }

    val topPillController = installTopBlurPill(coordinator)

    val composeView = ComposeView(this).apply {
        layoutParams = CoordinatorLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        setContent {
            val activeId = selectedItemId.value
            val overlayEnabled = floatingOverlayEnabled?.value ?: true
            val composeDark = isSystemInDarkTheme()
            LaunchedEffect(composeDark) {
                bottomNav.itemBackground = createOneUiNavItemBackground(this@setOneUiFloatingContent, composeDark)
                bottomNav.foreground = createOneUiBottomNavRimForeground(this@setOneUiFloatingContent, composeDark)
            }
            LaunchedEffect(activeId) {
                if (bottomNav.selectedItemId != activeId) {
                    bottomNav.selectedItemId = activeId
                }
                updateOneUiNavIcons(bottomNav, items, activeId)
            }
            LaunchedEffect(overlayEnabled) {
                val floatingHost = (bottomNav.parent as? View) ?: bottomNav
                floatingHost.visibility = if (overlayEnabled) View.VISIBLE else View.GONE
                topPillController.setHostEnabled(overlayEnabled)
            }
            CompositionLocalProvider(
                LocalOneUiTopPillController provides if (overlayEnabled) topPillController else null,
            ) {
                content()
            }
        }
    }
    coordinator.addView(composeView)
    Sesl9ToolbarCompatibility.installFloatingBottomBar(
        coordinator = coordinator,
        bottomBar = bottomNav,
        applyNavigationBarInsets = true,
    )
    if (floatingOverlayEnabled?.value == false) {
        ((bottomNav.parent as? View) ?: bottomNav).visibility = View.GONE
        topPillController.setHostEnabled(false)
    }
    setContentView(coordinator)
    return bottomNav
}

/**
 * Pure Compose inline [BottomNavigationView] host wrapped in SESL9 [FloatingBottomLayout].
 * Uses One UI 9.5's styled pill chrome without `BLUR_MODE_CANVAS` so it is safe inside
 * `AndroidComposeView`. For live frosted blur over Compose content, use [setOneUiFloatingContent].
 */
@Composable
fun OneUiFloatingBottomNav(
    items: List<OneUiNavItem>,
    selectedItemId: Int,
    onSelectItem: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnSelect by rememberUpdatedState(onSelectItem)

    AndroidView(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        factory = { context ->
            val themed = ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9)
            val bottomNav = LayoutInflater.from(themed)
                .inflate(R.layout.oneui_compose_floating_bottom_nav, null, false) as BottomNavigationView
            bottomNav.clearBlurInfo(themed)
            FloatingBottomLayout(themed).apply {
                enableScrollTransition(false, true)
                showFloatingItemBackground(true, false)
                addView(
                    bottomNav,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER,
                    ),
                )
            }
        },
        update = { floating ->
            val bottomNav = floating.findViewById<BottomNavigationView>(R.id.oneui_compose_bottom_nav)
            val existingIds = (0 until bottomNav.menu.size()).map { bottomNav.menu.getItem(it).itemId }
            val expectedIds = items.map { it.id }
            if (existingIds != expectedIds) {
                bottomNav.menu.clear()
                items.forEachIndexed { idx, item ->
                    bottomNav.menu.add(Menu.NONE, item.id, idx, item.title)
                        .setIcon(item.iconRes)
                        .setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
                }
            }
            bottomNav.setOnItemSelectedListener(null)
            if (bottomNav.selectedItemId != selectedItemId) {
                bottomNav.selectedItemId = selectedItemId
            }
            bottomNav.setOnItemSelectedListener { menuItem ->
                currentOnSelect(menuItem.itemId)
                true
            }
        },
        onRelease = { floating ->
            floating.findViewById<BottomNavigationView>(R.id.oneui_compose_bottom_nav)
                ?.setOnItemSelectedListener(null)
        },
    )
}

/**
 * Pure One UI 9.5 top bar with optional back navigation, action buttons, and native SESL [PopupMenu].
 */
@Composable
fun OneUiTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    menuItems: List<OneUiMenuItem> = emptyList(),
    actions: @Composable RowScope.() -> Unit = {},
) {
    val palette = LocalOneUiPalette.current
    val hostView = LocalView.current
    val context = LocalContext.current
    var anchorView by remember { mutableStateOf<View?>(null) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            OneUiIconButton(onClick = onBack) {
                OneUiIcon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = palette.textPrimary,
                )
            }
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = if (onBack == null) 12.dp else 4.dp)) {
            Text(
                text = title,
                style = OneUiTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = OneUiTypography.bodySmall,
                    color = palette.textSecondary,
                )
            }
        }
        actions()
        if (menuItems.isNotEmpty()) {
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
                    OneUiIcon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = palette.textPrimary)
                }
            }
        }
    }
}

/**
 * Pure One UI 9.5 Compose AlertDialog (28dp corners, One UI surface & action buttons, zero Material 3).
 */
@Composable
fun OneUiAlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val palette = LocalOneUiPalette.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                )
                .padding(horizontal = 16.dp, vertical = 24.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            OneUiSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                shape = RoundedCornerShape(palette.dialogCornerDp),
                color = palette.surface,
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = title,
                        style = OneUiTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = message,
                        style = OneUiTypography.bodyMedium,
                        color = palette.textSecondary,
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (dismissLabel != null) {
                            OneUiTransparentButton(
                                onClick = { (onDismiss ?: onDismissRequest)() },
                                modifier = Modifier.weight(1f),
                            ) { Text(dismissLabel) }
                        }
                        OneUiContainedButton(
                            onClick = onConfirm,
                            modifier = Modifier.weight(1f),
                        ) { Text(confirmLabel) }
                    }
                }
            }
        }
    }
}

/**
 * Launches a native SESL9 [AlertDialog] styled with One UI 9.5 dialog chrome.
 */
fun showOneUiSeslAlertDialog(
    context: Context,
    title: CharSequence,
    message: CharSequence,
    positiveText: CharSequence = "OK",
    onPositive: (() -> Unit)? = null,
    negativeText: CharSequence? = "Cancel",
    onNegative: (() -> Unit)? = null,
) {
    AlertDialog.Builder(ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9))
        .setTitle(title)
        .setMessage(message)
        .setPositiveButton(positiveText) { _, _ -> onPositive?.invoke() }
        .apply {
            if (negativeText != null) {
                setNegativeButton(negativeText) { _, _ -> onNegative?.invoke() }
            }
        }
        .show()
}

/**
 * Shows a native SESL9 One UI suggestion pill Snackbar (`Snackbar.SESL_SNACKBAR_TYPE_SUGGESTION`).
 */
fun showOneUiSnackbar(
    activity: Activity,
    message: CharSequence,
    anchor: View? = null,
    actionText: CharSequence? = null,
    onAction: (() -> Unit)? = null,
): Snackbar {
    val root = activity.findViewById<View>(android.R.id.content)
    return Snackbar.seslMake(
        root,
        message,
        Snackbar.LENGTH_LONG,
        Snackbar.SESL_SNACKBAR_TYPE_SUGGESTION,
    ).apply {
        anchor?.takeIf { it.isShown }?.let {
            setAnchorView(it)
            setAnchorViewLayoutListenerEnabled(true)
        }
        if (actionText != null && onAction != null) {
            setAction(actionText) { onAction() }
        }
        show()
    }
}

/**
 * Pure One UI 9.5 modal bottom sheet with 28dp top corners, drag pill handle, and inner-glow rim.
 */
@Composable
fun OneUiBottomSheet(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalOneUiPalette.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(palette.surface, shape)
                    .oneUiSurfaceRim(28.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    )
                    .navigationBarsPadding()
                    .padding(top = 12.dp, bottom = 24.dp),
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.divider),
                )
                Spacer(Modifier.height(16.dp))
                content()
            }
        }
    }
}
