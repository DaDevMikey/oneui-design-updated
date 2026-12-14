package dev.oneuiproject.oneui.widgets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.util.LruCache
import androidx.annotation.ColorInt
import kotlin.math.ceil

/**
 * GPU-friendly 9-patch blurred shadow renderer for One UI cards, ported from ThatJoshGuy's Twidget.
 * Blurs one small rounded patch once and stretches only its straight edges.
 */
object OneUiCardShadow {
    const val PADDING_DP = 36

    private val patches = object : LruCache<String, Bitmap>(4 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.allocationByteCount
    }

    fun paint(
        context: Context,
        @ColorInt cardBackgroundColor: Int,
        blurDp: Float = 30f,
        offsetDp: Float = 6f,
        @ColorInt shadowColor: Int = Color.argb(40, 0, 0, 0),
    ): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cardBackgroundColor
        val density = context.resources.displayMetrics.density
        setShadowLayer(blurDp * density, 0f, offsetDp * density, shadowColor)
    }

    fun renderer(
        context: Context,
        radiusPx: Float,
        @ColorInt cardBackgroundColor: Int,
        blurDp: Float = 30f,
        offsetDp: Float = 6f,
        @ColorInt shadowColor: Int = Color.argb(40, 0, 0, 0),
    ): Renderer {
        val padding = PADDING_DP * context.resources.displayMetrics.density
        val edge = ceil(padding + radiusPx).toInt()
        val size = edge * 2 + 1
        val key = "$edge:$padding:$radiusPx:$blurDp:$offsetDp:$shadowColor:$cardBackgroundColor"
        val patch = patches[key] ?: Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).also {
            Canvas(it).drawRoundRect(
                padding,
                padding,
                size - padding,
                size - padding,
                radiusPx,
                radiusPx,
                paint(context, cardBackgroundColor, blurDp, offsetDp, shadowColor),
            )
            patches.put(key, it)
        }
        return Renderer(patch, edge, padding)
    }

    class Renderer(
        private val patch: Bitmap,
        private val edge: Int,
        private val padding: Float,
    ) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val source = Rect()
        private val target = RectF()
        private val x = FloatArray(4)
        private val y = FloatArray(4)
        private val cuts = intArrayOf(0, edge, edge + 1, patch.width)

        fun draw(canvas: Canvas, width: Int, height: Int) {
            val corner = edge - padding
            x[1] = padding + corner
            x[2] = width - padding - corner
            x[3] = width.toFloat()
            y[1] = padding + corner
            y[2] = height - padding - corner
            y[3] = height.toFloat()
            for (row in 0..2) {
                for (column in 0..2) {
                    source.set(cuts[column], cuts[row], cuts[column + 1], cuts[row + 1])
                    target.set(x[column], y[row], x[column + 1], y[row + 1])
                    canvas.drawBitmap(patch, source, target, paint)
                }
            }
        }
    }
}

fun Drawable.setOneUiCardCornerRadius(radiusPx: Float) {
    when (this) {
        is GradientDrawable -> cornerRadius = radiusPx
        is LayerDrawable -> for (index in 0 until numberOfLayers) {
            getDrawable(index).setOneUiCardCornerRadius(radiusPx)
        }
    }
}
