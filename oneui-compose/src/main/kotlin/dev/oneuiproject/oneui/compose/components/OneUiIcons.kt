package dev.oneuiproject.oneui.compose.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import dev.oneuiproject.oneui.compose.R
import dev.oneuiproject.oneui.R as OneUiR

/**
 * Maps standard Material icon names to One UI vector drawables from
 * `io.github.oneuiproject:icons` and the bundled `oneui-icons` set.
 */
@DrawableRes
fun oneUiIconResource(vectorName: String): Int? {
    return when (vectorName.substringAfterLast('.')) {
        "Settings" -> R.drawable.oneui_tw_ic_ab_setting_mtrl
        "Edit" -> R.drawable.oneui_tw_ic_ab_edit_mtrl
        "Close" -> OneUiR.drawable.ic_oui_close
        "Mic" -> R.drawable.oneui_ic_foldable_voice
        "ArrowUpward" -> R.drawable.oneui_ic_foldable_send
        "Psychology" -> R.drawable.oneui_tw_ic_ai_assistant
        "AutoAwesome", "GalaxyAi" -> R.drawable.oneui_ic_galaxy_ai
        "Policy", "Security" -> R.drawable.oneui_security_glyph
        "Hearing" -> R.drawable.oneui_ic_audio_bixby
        "ArrowBack" -> OneUiR.drawable.ic_oui_back
        "Search" -> OneUiR.drawable.ic_oui_search
        "AddPhotoAlternate" -> OneUiR.drawable.ic_oui_image_outline
        "CheckCircle" -> OneUiR.drawable.ic_oui_checkbox_checked_outline
        "ContentCopy" -> OneUiR.drawable.ic_oui_copy_outline
        "DeleteOutline" -> OneUiR.drawable.ic_oui_delete_outline
        "Download" -> OneUiR.drawable.ic_oui_download
        "ErrorOutline" -> OneUiR.drawable.ic_oui_error
        "Favorite" -> OneUiR.drawable.ic_oui_heart
        "Language" -> OneUiR.drawable.ic_oui_internet_website
        "Extension" -> OneUiR.drawable.ic_oui_puzzle
        "FavoriteBorder" -> OneUiR.drawable.ic_oui_heart_outline
        "Hub" -> OneUiR.drawable.ic_oui_nearby_devices
        "KeyboardArrowDown" -> OneUiR.drawable.ic_oui_keyboard_arrow_down
        "Lock" -> OneUiR.drawable.ic_oui_lock_outline
        "Memory" -> OneUiR.drawable.ic_oui_device_outline
        "NewReleases" -> OneUiR.drawable.ic_oui_notes
        "OpenInFull" -> OneUiR.drawable.ic_oui_expand
        "Compress" -> OneUiR.drawable.ic_oui_folder_shrink
        "Refresh" -> OneUiR.drawable.ic_oui_refresh
        "Screenshot" -> OneUiR.drawable.ic_oui_screenshot
        "Share" -> OneUiR.drawable.ic_oui_share_outline
        "Stop" -> OneUiR.drawable.ic_oui_control_stop
        "VolumeUp" -> OneUiR.drawable.ic_oui_volume_up
        "VolumeOff" -> OneUiR.drawable.ic_oui_sound_mute_outline
        else -> null
    }
}

@Composable
fun OneUiIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    val resource = oneUiIconResource(imageVector.name)
    if (resource != null) {
        Icon(painterResource(resource), contentDescription, modifier, tint)
    } else {
        Icon(imageVector, contentDescription, modifier, tint)
    }
}

/**
 * Animated Galaxy AI 4-sparkle glyph with a smooth One UI pulse & shimmer.
 */
@Composable
fun OneUiAnimatedAiIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    contentDescription: String? = "Galaxy AI",
) {
    val transition = rememberInfiniteTransition(label = "galaxyAiPulse")
    val scale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "galaxyAiScale",
    )
    val rotation by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "galaxyAiRotation",
    )
    Icon(
        painter = painterResource(R.drawable.oneui_ic_galaxy_ai),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationZ = rotation
        },
    )
}
