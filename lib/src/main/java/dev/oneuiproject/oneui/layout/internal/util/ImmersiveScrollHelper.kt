package dev.oneuiproject.oneui.layout.internal.util

import android.os.Build
import android.view.View
import androidx.activity.ComponentActivity
import androidx.annotation.FloatRange
import androidx.annotation.RequiresApi
import androidx.annotation.RestrictTo
import com.google.android.material.appbar.AppBarLayout

/**
 * SESL9 compatibility shim for [ImmersiveScrollHelper].
 *
 * SESL9 removed `SeslImmersiveScrollBehavior` and `AppBarLayout.seslSetImmersiveScroll(...)`
 * in favor of standard edge-to-edge and `FloatingToolbarLayout`. This preserves the
 * public/internal contract of [dev.oneuiproject.oneui.layout.ToolbarLayout] on SESL9.
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
@RequiresApi(Build.VERSION_CODES.R)
internal class ImmersiveScrollHelper(
    private val activity: ComponentActivity,
    private val appBarLayout: AppBarLayout,
    private var bottomView: View?,
    @field:FloatRange(0.0, 1.0)
    private val bottomViewAlpha: Float = 1f,
) {
    var isImmersiveScrollActivated = false
        private set

    @RequiresApi(Build.VERSION_CODES.R)
    fun activateImmersiveScroll() {
        if (isImmersiveScrollActivated || activity.isDestroyed || activity.isFinishing) return
        isImmersiveScrollActivated = true
        appBarLayout.rootView.requestApplyInsets()
    }

    @RequiresApi(Build.VERSION_CODES.R)
    fun deactivateImmersiveScroll() {
        if (!isImmersiveScrollActivated || activity.isDestroyed || activity.isFinishing) return
        isImmersiveScrollActivated = false
        appBarLayout.rootView.requestApplyInsets()
    }

    fun setBottomView(view: View?) {
        bottomView = view
    }
}
