package dev.oneuiproject.oneui.ktx

import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import dev.oneuiproject.oneui.design.R

/**
 * Applies One UI Sans typography to SESL9 [RecyclerView]'s internal fast-scroller overlay labels
 * (`mPrimaryText` and `mSecondaryText`), matching TWidget's `SeslFastScrollerTypography`.
 */
fun RecyclerView.applyOneUiFastScrollerTypography() {
    val scroller = runCatching {
        RecyclerView::class.java.getDeclaredField("mFastScroller").apply { isAccessible = true }.get(this)
    }.getOrNull() ?: return
    val face = ResourcesCompat.getFont(context, R.font.one_ui_sans) ?: return
    for (name in listOf("mPrimaryText", "mSecondaryText")) {
        runCatching {
            val label = scroller.javaClass.getDeclaredField(name).apply { isAccessible = true }.get(scroller) as? TextView
            label?.typeface = face
        }
    }
}
