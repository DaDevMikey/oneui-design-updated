package dev.oneuiproject.oneui.compose.components

import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView

/**
 * Samsung One UI semantic & primitive composition haptics, matching TWidget's `TwidgetHaptics`.
 */
object OneUiHaptics {
    fun performClick(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
    }

    fun performConfirm(view: View) {
        if (Build.VERSION.SDK_INT >= 30) {
            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        } else {
            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
        }
    }

    fun performQuickRise(view: View, scale: Float = 0.65f) {
        if (Build.VERSION.SDK_INT < 30) return
        if (!view.isHapticFeedbackEnabled) return
        val enabled = Settings.System.getInt(
            view.context.contentResolver,
            Settings.System.HAPTIC_FEEDBACK_ENABLED,
            1,
        ) != 0
        if (!enabled) return
        val vibrator = view.context.getSystemService(Vibrator::class.java) ?: return
        if (!vibrator.hasVibrator()) return
        val primitive = VibrationEffect.Composition.PRIMITIVE_QUICK_RISE
        if (!vibrator.arePrimitivesSupported(primitive).all { it }) return
        val effect = VibrationEffect.startComposition().addPrimitive(primitive, scale).compose()
        if (Build.VERSION.SDK_INT >= 33) {
            vibrator.vibrate(
                effect,
                VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_TOUCH)
                    .build(),
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(
                effect,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
        }
    }
}

/**
 * One UI press-scale hold feedback (`0.975f` spring scale + subtle primitive haptic on press),
 * matching TWidget's `CardHoldFeedback`.
 */
@Composable
fun Modifier.oneUiCardHoldFeedback(
    interactionSource: InteractionSource,
    enableHaptics: Boolean = true,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val view = LocalView.current
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(stiffness = 520f, dampingRatio = 0.78f),
        label = "oneUiHoldScale",
    )
    LaunchedEffect(pressed) {
        if (pressed && enableHaptics) {
            OneUiHaptics.performQuickRise(view, 0.45f)
        }
    }
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
