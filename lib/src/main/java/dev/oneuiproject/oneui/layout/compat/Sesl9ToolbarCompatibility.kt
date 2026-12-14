package dev.oneuiproject.oneui.layout.compat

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
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.children
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.RecyclerView
import androidx.slidingpanelayout.widget.SlidingPaneLayout
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.appbar.CollapsingToolbarLayout
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.oneui.floatingactioncontainer.FloatingBottomLayout
import com.google.android.material.oneui.floatingactioncontainer.FloatingToolbarLayout
import dev.oneuiproject.oneui.design.R
import java.util.WeakHashMap
import kotlin.math.ceil

/**
 * Bridges One UI Design's [dev.oneuiproject.oneui.layout.ToolbarLayout] /
 * [dev.oneuiproject.oneui.layout.NavDrawerLayout] to SESL9's sibling [FloatingToolbarLayout]
 * contract, native fading edges, and [SlidingPaneLayout] tablet rail insets.
 *
 * Ported from ThatJoshGuy's Twidget SESL9 compatibility layer.
 */
object Sesl9ToolbarCompatibility {

    fun applyDrawerBottomInset(root: View, bottom: Int) {
        val group = root as? ViewGroup ?: return
        val slidingDrawer = descendants(group).filterIsInstance<SlidingPaneLayout>().firstOrNull()
        if (slidingDrawer != null) {
            slidingDrawer.seslSetDrawerMarginBottom(bottom)
        } else {
            group.findViewById<View>(R.id.drawer_panel)?.let { panel ->
                val params = panel.layoutParams as? ViewGroup.MarginLayoutParams
                if (params != null && params.bottomMargin != bottom) {
                    params.bottomMargin = bottom
                    panel.layoutParams = params
                }
            }
        }
    }

    fun applyTopInset(root: View, top: Int): Boolean {
        val group = root as? ViewGroup ?: return false
        val appBar = descendants(group).filterIsInstance<AppBarLayout>().firstOrNull() ?: return false
        appBar.setPadding(appBar.paddingLeft, top, appBar.paddingRight, appBar.paddingBottom)
        val drawerTop = top + group.resources.getDimensionPixelSize(
            androidx.appcompat.R.dimen.sesl_action_bar_top_padding
        )
        val slidingDrawer = descendants(group).filterIsInstance<SlidingPaneLayout>().firstOrNull()
        if (slidingDrawer != null) {
            slidingDrawer.seslSetDrawerMarginTop(drawerTop)
        } else {
            group.findViewById<View>(R.id.drawer_panel)?.let { panel ->
                val params = panel.layoutParams as? ViewGroup.MarginLayoutParams
                if (params != null && params.topMargin != drawerTop) {
                    params.topMargin = drawerTop
                    panel.layoutParams = params
                }
            }
        }
        group.clipToPadding = false
        return true
    }

    fun install(root: ViewGroup) {
        val fadingViews = WeakHashMap<View, Boolean>()
        fun enableNativeFadingEdges() {
            for (view in descendants(root)) {
                if (fadingViews.containsKey(view)) continue
                when (view) {
                    is NestedScrollView -> view.seslSetFadingEdgeEnabled(true)
                    is RecyclerView -> view.seslSetFadingEdgeEnabled(true)
                    else -> continue
                }
                fadingViews[view] = true
                ViewCompat.requestApplyInsets(view)
            }
        }
        enableNativeFadingEdges()
        root.viewTreeObserver.addOnGlobalLayoutListener { enableNativeFadingEdges() }

        val appBars = descendants(root).filterIsInstance<AppBarLayout>().toList()
        for (appBar in appBars) {
            val coordinator = appBar.parent as? CoordinatorLayout ?: continue
            val collapsing = appBar.children.filterIsInstance<CollapsingToolbarLayout>()
                .firstOrNull() ?: continue
            if (coordinator.children.any { it is FloatingToolbarLayout }) continue
            val toolbar = collapsing.children.filterIsInstance<Toolbar>().firstOrNull() ?: continue
            val toolbarHeight = toolbar.layoutParams.height
            val collapsedToolbarHeight = maxOf(appBar.seslGetCollapsedHeight(), toolbarHeight.toFloat())
            val bottomAligned = (toolbar.layoutParams as? FrameLayout.LayoutParams)
                ?.gravity?.and(Gravity.VERTICAL_GRAVITY_MASK) == Gravity.BOTTOM

            val floating = FloatingToolbarLayout(root.context).apply {
                enableScrollTransition(false, true)
                id = View.generateViewId()
                elevation = maxOf(appBar.elevation, 4 * resources.displayMetrics.density)
                enableToolbarItemBackgroundTransition(true)
            }
            coordinator.addView(
                floating,
                CoordinatorLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply {
                    anchorId = appBar.id
                    anchorGravity = (if (bottomAligned) Gravity.BOTTOM else Gravity.TOP) or Gravity.CENTER_HORIZONTAL
                    gravity = (if (bottomAligned) Gravity.TOP else Gravity.BOTTOM) or Gravity.CENTER_HORIZONTAL
                },
            )

            fun moveToolbars() {
                collapsing.children.filterIsInstance<Toolbar>().toList().forEach { bar ->
                    val height = bar.layoutParams.height
                    bar.menu.findItem(R.id.menu_item_am_cancel)?.apply {
                        icon = null
                        setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS or MenuItem.SHOW_AS_ACTION_WITH_TEXT)
                        bar.background = null
                    }
                    if (bar.id == R.id.toolbarlayout_action_mode_toolbar) {
                        bar.viewTreeObserver.addOnPreDrawListener {
                            val cancel = bar.menu.findItem(R.id.menu_item_am_cancel)
                            descendants(bar).filterIsInstance<TextView>()
                                .filter { it.text == cancel?.title }
                                .forEach { label ->
                                    if (label.maxLines != 1) label.setSingleLine(true)
                                    val width = ceil(label.paint.measureText(label.text.toString())).toInt() +
                                        label.compoundPaddingLeft + label.compoundPaddingRight
                                    if (label.layoutParams.width != width) {
                                        label.layoutParams = label.layoutParams.apply { this.width = width }
                                    }
                                }
                            true
                        }
                    }
                    collapsing.removeView(bar)
                    if (height > 0) bar.minimumHeight = maxOf(bar.minimumHeight, height)
                    floating.addView(
                        bar,
                        FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                        ),
                    )
                }
                if (toolbarHeight > 0) collapsing.minimumHeight = toolbarHeight
                val params = floating.layoutParams as CoordinatorLayout.LayoutParams
                if (params.topMargin != appBar.paddingTop) {
                    params.topMargin = appBar.paddingTop
                    floating.layoutParams = params
                }
                val collapsedHeight = collapsedToolbarHeight + appBar.paddingTop
                if (!appBar.isEnabled && appBar.layoutParams.height != collapsedHeight.toInt()) {
                    appBar.seslSetCustomHeight(collapsedHeight.toInt())
                }
                if (appBar.seslGetCollapsedHeight() != collapsedHeight) {
                    appBar.seslSetCollapsedHeight(collapsedHeight)
                    appBar.requestLayout()
                }
            }
            moveToolbars()

            var boundScroll: View? = null
            var selectionWasVisible = false
            floating.viewTreeObserver.addOnPreDrawListener {
                val scroll = descendants(coordinator).firstOrNull {
                    it.isShown && (it is NestedScrollView || it is RecyclerView)
                }
                if (scroll != null && scroll !== boundScroll) {
                    boundScroll = scroll
                    when (scroll) {
                        is NestedScrollView -> floating.setNestedScrollView(scroll)
                        is RecyclerView -> floating.setRecyclerView(scroll)
                    }
                }
                val selectionVisible = floating.children.filterIsInstance<Toolbar>().any {
                    it.id == R.id.toolbarlayout_action_mode_toolbar && it.visibility == View.VISIBLE
                }
                if (selectionVisible != selectionWasVisible) {
                    selectionWasVisible = selectionVisible
                    toolbar.visibility = if (selectionVisible) View.INVISIBLE else View.VISIBLE
                    floating.requestLayout()
                    floating.showFloatingItemBackground(selectionVisible, false)
                }
                true
            }
            collapsing.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> moveToolbars() }
        }
    }

    /**
     * Wraps a bottom bar view (e.g., [com.google.android.material.bottomnavigation.BottomNavigationView]
     * or [com.google.android.material.oneui.dividerbuttonlayout.DividerButtonLayout]) inside SESL9's
     * [FloatingBottomLayout] so it gets native scroll-aware floating projection and blur.
     */
    fun installFloatingBottomBar(
        coordinator: CoordinatorLayout,
        bottomBar: View,
        scrollTarget: View? = null,
        applyNavigationBarInsets: Boolean = false,
    ): FloatingBottomLayout {
        (bottomBar.parent as? ViewGroup)?.removeView(bottomBar)
        val floating = FloatingBottomLayout(coordinator.context).apply {
            enableScrollTransition(false, true)
            showFloatingItemBackground(true, false)
            addView(
                bottomBar,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER,
                ),
            )
            when (scrollTarget) {
                is NestedScrollView -> setNestedScrollView(scrollTarget)
                is RecyclerView -> setRecyclerView(scrollTarget)
            }
        }
        val overlay = FrameLayout(coordinator.context).apply {
            clipChildren = false
            clipToPadding = false
            addView(
                floating,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,
                ),
            )
        }
        if (applyNavigationBarInsets) {
            val baseBottom = ceil(6f * coordinator.resources.displayMetrics.density).toInt()
            ViewCompat.setOnApplyWindowInsetsListener(overlay) { v, insets ->
                val bottom = insets.getInsets(
                    WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout(),
                ).bottom
                v.setPadding(v.paddingLeft, v.paddingTop, v.paddingRight, bottom + baseBottom)
                floating.setWindowBottomInset(bottom)
                insets
            }
        }
        coordinator.addView(
            overlay,
            CoordinatorLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            ),
        )
        return floating
    }

    /**
     * Applies One UI 9.5 floating pill styling to a [BottomNavigationView]:
     * persistent selected-tab highlight pill, vertical-gradient top white inner-glow rim,
     * and native SESL9 canvas blur.
     */
    fun applyFloatingBottomNavStyle(bottomNav: BottomNavigationView, context: Context = bottomNav.context) {
        val isDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        bottomNav.isItemActiveIndicatorEnabled = false
        bottomNav.itemBackground = createNavItemBackground(context, isDark)
        bottomNav.foreground = createNavRimForeground(context, isDark)
        bottomNav.applyBlurInfo(context)
    }

    private fun createNavItemBackground(context: Context, isDark: Boolean): Drawable {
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

    private fun createNavRimForeground(context: Context, isDark: Boolean): Drawable {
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

    private fun descendants(root: ViewGroup): Sequence<View> = sequence {
        for (child in root.children) {
            yield(child)
            if (child is ViewGroup) yieldAll(descendants(child))
        }
    }
}
