package dev.oneuiproject.oneui.widgets

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.widget.RemoteViews
import androidx.annotation.ColorInt
import androidx.annotation.DrawableRes
import androidx.annotation.IdRes

/**
 * Helper for Samsung One UI 7–9.5 home-screen and lock-screen widget wallpaper blur.
 *
 * One UI Home renders live wallpaper blur behind an AppWidget's outer `FrameLayout` when:
 * 1. The device advertises `com.samsung.feature.samsung_experience_mobile`.
 * 2. The widget provider metadata declares `sem_widget_style="colorful"` (or One UI size class).
 * 3. The outer container uses `@android:id/background` and receives a translucent `ColorDrawable`
 *    tint (e.g. alpha 153/255), with inner content layers left transparent.
 *
 * Non-Samsung devices and third-party launchers receive the rounded [fallbackDrawableRes].
 *
 * Reference: https://github.com/thatjoshguy67/blur-widget-demo/wiki/One-UI-Blur-Integration
 */
object OneUiWidgetBlurHelper {

    const val SAMSUNG_EXPERIENCE_FEATURE = "com.samsung.feature.samsung_experience_mobile"
    const val DEFAULT_BLUR_ALPHA = 153

    fun isSamsungOneUiDevice(context: Context): Boolean =
        context.packageManager.hasSystemFeature(SAMSUNG_EXPERIENCE_FEATURE)

    fun applyWallpaperBlurOrFallback(
        views: RemoteViews,
        context: Context,
        @IdRes backgroundViewId: Int = android.R.id.background,
        @ColorInt blurTintColor: Int = Color.argb(DEFAULT_BLUR_ALPHA, 18, 19, 24),
        @DrawableRes fallbackDrawableRes: Int = R.drawable.oneui_widget_fallback_bg,
    ) {
        if (isSamsungOneUiDevice(context) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            views.setInt(backgroundViewId, "setBackgroundColor", blurTintColor)
        } else {
            views.setInt(backgroundViewId, "setBackgroundResource", fallbackDrawableRes)
        }
    }
}
