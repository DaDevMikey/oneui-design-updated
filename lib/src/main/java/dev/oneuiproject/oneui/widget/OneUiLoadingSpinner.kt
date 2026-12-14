package dev.oneuiproject.oneui.widget

import android.content.Context
import android.graphics.drawable.AnimatedVectorDrawable
import android.util.AttributeSet
import androidx.appcompat.widget.SeslProgressBar

/**
 * SESL9 loading spinner with its AVD loop callback cleared before stopping a hidden or detached view.
 */
class OneUiLoadingSpinner @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : SeslProgressBar(context, attrs) {

    override fun onVisibilityAggregated(isVisible: Boolean) {
        if (!isVisible) clearLoopCallback()
        super.onVisibilityAggregated(isVisible)
    }

    override fun onDetachedFromWindow() {
        clearLoopCallback()
        super.onDetachedFromWindow()
    }

    private fun clearLoopCallback() {
        (indeterminateDrawable as? AnimatedVectorDrawable)?.clearAnimationCallbacks()
    }
}
