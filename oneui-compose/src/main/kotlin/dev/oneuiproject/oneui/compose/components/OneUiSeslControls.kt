package dev.oneuiproject.oneui.compose.components

import android.content.res.ColorStateList
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.appcompat.view.ContextThemeWrapper
import androidx.appcompat.widget.AppCompatSpinner
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.SeslProgressBar
import androidx.appcompat.widget.SwitchCompat
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.progressSemantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import dev.oneuiproject.oneui.compose.R
import dev.oneuiproject.oneui.compose.theme.LocalOneUiPalette
import dev.oneuiproject.oneui.design.R as DesignR
import dev.oneuiproject.oneui.widget.OneUiLoadingSpinner

@Composable
fun OneUiSwitch(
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
            SwitchCompat(ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9)).apply {
                showText = false
            }
        },
        update = { view ->
            view.setOnCheckedChangeListener(null)
            view.isChecked = checked
            view.isEnabled = enabled
            view.contentDescription = contentDescription
            view.setOnCheckedChangeListener { _, value -> currentOnCheckedChange(value) }
        },
        onRelease = { it.setOnCheckedChangeListener(null) },
    )
}

@Composable
fun OneUiCircularProgress(
    modifier: Modifier = Modifier,
    color: Color = LocalOneUiPalette.current.accent,
) {
    val accent = color.toArgb()
    AndroidView(
        modifier = modifier.size(48.dp).progressSemantics(),
        factory = { context ->
            OneUiLoadingSpinner(ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9)).apply {
                isIndeterminate = true
            }
        },
        update = { it.indeterminateTintList = ColorStateList.valueOf(accent) },
    )
}

@Composable
fun OneUiLinearProgress(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = LocalOneUiPalette.current.accent,
    trackColor: Color = LocalOneUiPalette.current.surfacePill,
) {
    val value = progress().let { if (it.isFinite()) it.coerceIn(0f, 1f) else 0f }
    val accent = color.toArgb()
    AndroidView(
        modifier = modifier.fillMaxWidth().height(4.dp).progressSemantics(value),
        factory = { context ->
            SeslProgressBar(
                ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9),
                null,
                android.R.attr.progressBarStyleHorizontal,
            ).apply {
                isIndeterminate = false
                max = 1000
            }
        },
        update = {
            it.progressTintList = ColorStateList.valueOf(accent)
            it.progressBackgroundTintList = ColorStateList.valueOf(trackColor.toArgb())
            it.progress = (value * it.max).toInt()
        },
    )
}

@Composable
fun OneUiSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
) {
    val currentCallback by rememberUpdatedState(onValueChange)
    AndroidView(
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        factory = { context ->
            SearchView(ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9)).apply {
                setIconifiedByDefault(false)
                isIconified = false
                maxWidth = Int.MAX_VALUE
                findViewById<TextView>(androidx.appcompat.R.id.search_src_text)?.typeface =
                    ResourcesCompat.getFont(context, DesignR.font.one_ui_sans)
            }
        },
        update = { view ->
            view.setOnQueryTextListener(null)
            view.queryHint = hint
            if (view.query.toString() != value) view.setQuery(value, false)
            view.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextChange(text: String): Boolean {
                    currentCallback(text)
                    return true
                }

                override fun onQueryTextSubmit(query: String): Boolean {
                    view.clearFocus()
                    return true
                }
            })
        },
        onRelease = { it.setOnQueryTextListener(null) },
    )
}

/**
 * Native SESL9 [AppCompatSpinner] dropdown hosted in Compose.
 */
@Composable
fun OneUiSpinner(
    entries: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnSelect by rememberUpdatedState(onSelectedIndexChange)
    AndroidView(
        modifier = modifier.heightIn(min = 48.dp),
        factory = { context ->
            AppCompatSpinner(ContextThemeWrapper(context, R.style.Theme_OneUi95_Sesl9))
        },
        update = { spinner ->
            spinner.onItemSelectedListener = null
            val currentItems = (0 until (spinner.adapter?.count ?: 0)).map {
                spinner.adapter.getItem(it).toString()
            }
            if (currentItems != entries) {
                spinner.adapter = ArrayAdapter(
                    spinner.context,
                    androidx.appcompat.R.layout.support_simple_spinner_dropdown_item,
                    entries,
                )
            }
            val safeIndex = selectedIndex.coerceIn(0, (entries.size - 1).coerceAtLeast(0))
            if (spinner.selectedItemPosition != safeIndex && entries.isNotEmpty()) {
                spinner.setSelection(safeIndex, false)
            }
            spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    if (position != selectedIndex) currentOnSelect(position)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
        },
        onRelease = { it.onItemSelectedListener = null },
    )
}
