package dev.oneuiproject.oneui.compose.components

import android.content.res.ColorStateList
import android.widget.CompoundButton
import androidx.appcompat.view.ContextThemeWrapper
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.appcompat.widget.AppCompatRadioButton
import androidx.appcompat.widget.SeslSeekBar
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import dev.oneuiproject.oneui.compose.R
import dev.oneuiproject.oneui.compose.theme.LocalOneUiPalette
import kotlin.math.roundToInt

private const val SESL_SEEKBAR_MODE_STANDARD = 0

/**
 * Native SESL9 [SeslSeekBar] hosted in Compose, supporting standard, level-bar, expand, and dual-color modes.
 */
@Composable
fun OneUiSeekBar(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    mode: Int = SESL_SEEKBAR_MODE_STANDARD,
    enabled: Boolean = true,
    accentColor: Color = LocalOneUiPalette.current.accent,
) {
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val maxSteps = if (steps > 0) steps + 1 else 1000
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1e-6f)
    val normalized = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val progressInt = (normalized * maxSteps).roundToInt()
    val accentArgb = accentColor.toArgb()

    AndroidView(
        modifier = modifier.fillMaxWidth().sizeIn(minHeight = 40.dp),
        factory = { context ->
            SeslSeekBar(ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9)).apply {
                max = maxSteps
                setMode(mode)
            }
        },
        update = { view ->
            view.setOnSeekBarChangeListener(null)
            view.setMode(mode)
            if (view.max != maxSteps) view.max = maxSteps
            if (view.progress != progressInt) view.progress = progressInt
            view.isEnabled = enabled
            view.progressTintList = ColorStateList.valueOf(accentArgb)
            view.thumbTintList = ColorStateList.valueOf(accentArgb)
            view.setOnSeekBarChangeListener(object : SeslSeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeslSeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        val fraction = progress.toFloat() / maxSteps.toFloat()
                        currentOnValueChange(valueRange.start + fraction * span)
                    }
                }
                override fun onStartTrackingTouch(seekBar: SeslSeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeslSeekBar?) = Unit
            })
        },
        onRelease = { it.setOnSeekBarChangeListener(null) },
    )
}

@Composable
fun OneUiCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
) {
    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)
    AndroidView(
        modifier = modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        factory = { context ->
            AppCompatCheckBox(ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9))
        },
        update = { view ->
            view.setOnCheckedChangeListener(null)
            view.isChecked = checked
            view.isEnabled = enabled
            view.contentDescription = contentDescription
            view.setOnCheckedChangeListener { _: CompoundButton?, isChecked: Boolean ->
                currentOnCheckedChange(isChecked)
            }
        },
        onRelease = { it.setOnCheckedChangeListener(null) },
    )
}

@Composable
fun OneUiRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
) {
    val currentOnClick by rememberUpdatedState(onClick)
    AndroidView(
        modifier = modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        factory = { context ->
            AppCompatRadioButton(ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9))
        },
        update = { view ->
            view.setOnClickListener(null)
            view.isChecked = selected
            view.isEnabled = enabled
            view.contentDescription = contentDescription
            view.setOnClickListener { currentOnClick() }
        },
        onRelease = { it.setOnClickListener(null) },
    )
}
