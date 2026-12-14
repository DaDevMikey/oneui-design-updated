package dev.oneuiproject.oneui.utils

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.core.content.res.ResourcesCompat
import dev.oneuiproject.oneui.design.R
import dev.oneuiproject.oneui.widget.Separator

/**
 * Shared One UI Sans typography resolver, ported from ThatJoshGuy's Twidget.
 * Uses Samsung's system `sec` font on One UI devices and falls back to the bundled
 * variable `one_ui_sans.ttf` on non-Samsung devices.
 */
object OneUiFonts {
    val hasSystemOneUiSans: Boolean by lazy {
        runCatching {
            Build.VERSION::class.java.getField("SEM_PLATFORM_INT").getInt(null) > 0
        }.getOrDefault(false)
    }

    private var baseTypeface: Typeface? = null
    private val weightedTypefaces = mutableMapOf<Pair<Int, Boolean>, Typeface>()

    fun oneUiSans(context: Context, weight: Int = 400, italic: Boolean = false): Typeface {
        val key = weight.coerceIn(1, 1_000) to italic
        return weightedTypefaces.getOrPut(key) {
            if (hasSystemOneUiSans) {
                val seslTypeface = when {
                    key.first >= 700 -> getBoldFont()
                    key.first >= 600 -> getSemiBoldFont()
                    key.first >= 400 -> getRegularFont()
                    else -> getLightFont()
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    Typeface.create(seslTypeface, key.first, italic)
                } else if (italic) {
                    Typeface.create(seslTypeface, Typeface.ITALIC)
                } else {
                    seslTypeface
                }
            } else {
                val base = baseTypeface ?: (ResourcesCompat.getFont(context, R.font.one_ui_sans)
                    ?: Typeface.DEFAULT).also { baseTypeface = it }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    Typeface.create(base, key.first, italic)
                } else {
                    val style = when {
                        key.first >= 700 && italic -> Typeface.BOLD_ITALIC
                        key.first >= 700 -> Typeface.BOLD
                        italic -> Typeface.ITALIC
                        else -> Typeface.NORMAL
                    }
                    Typeface.create(base, style)
                }
            }
        }
    }

    fun oneUiSansVariable(context: Context): Typeface =
        baseTypeface ?: (ResourcesCompat.getFont(context, R.font.one_ui_sans)
            ?: Typeface.DEFAULT).also { baseTypeface = it }

    @SuppressLint("PrivateApi")
    fun observeWindow(root: View) {
        val tagKey = R.id.tag_oneui_fonts_observer
        if (root.getTag(tagKey) != null) return
        val listener = ViewTreeObserver.OnGlobalLayoutListener { applyTo(root) }
        root.setTag(tagKey, listener)
        root.viewTreeObserver.addOnGlobalLayoutListener(listener)
        root.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(view: View) = Unit
            override fun onViewDetachedFromWindow(view: View) {
                view.viewTreeObserver.removeOnGlobalLayoutListener(listener)
                view.setTag(tagKey, null)
                view.removeOnAttachStateChangeListener(this)
            }
        })
        applyTo(root)
    }

    fun applyTo(view: View) {
        if (view is TextView) {
            val current = view.typeface ?: Typeface.DEFAULT
            val name = runCatching { view.resources.getResourceEntryName(view.id) }.getOrDefault("")
            val isExpandedHeader = name == "collapsing_appbar_extended_title"
            val section = view.tag == "preferencecategory" || view is Separator
            val heading = isExpandedHeader || view.parent is Toolbar || name == "alertTitle"
            val weight = when {
                isExpandedHeader && !hasSystemOneUiSans -> 700
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.P -> current.weight
                section || heading || current.isBold -> 700
                else -> 400
            }
            val desired = oneUiSans(view.context, weight, current.isItalic)
            if (current !== desired) view.typeface = desired
        }
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) applyTo(view.getChildAt(index))
        }
    }
}
