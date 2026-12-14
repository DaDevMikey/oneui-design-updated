package dev.oneuiproject.oneui.sample

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.format.DateFormat
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SeslSeekBar
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.picker.app.SeslDatePickerDialog
import androidx.picker3.app.SeslColorPickerDialog
import dev.oneuiproject.oneui.R as OneUiIconR
import dev.oneuiproject.oneui.compose.R as OneUiComposeR
import dev.oneuiproject.oneui.compose.components.OneUiAlertDialog
import dev.oneuiproject.oneui.compose.components.OneUiAnimatedAiIcon
import dev.oneuiproject.oneui.compose.components.OneUiBlurRevealText
import dev.oneuiproject.oneui.compose.components.OneUiBottomSheet
import dev.oneuiproject.oneui.compose.components.OneUiButton
import dev.oneuiproject.oneui.compose.components.OneUiButtonStyle
import dev.oneuiproject.oneui.compose.components.OneUiCard
import dev.oneuiproject.oneui.compose.components.OneUiChartPoint
import dev.oneuiproject.oneui.compose.components.OneUiCheckbox
import dev.oneuiproject.oneui.compose.components.OneUiChip
import dev.oneuiproject.oneui.compose.components.OneUiCircularProgress
import dev.oneuiproject.oneui.compose.components.OneUiCollapsingScaffold
import dev.oneuiproject.oneui.compose.components.OneUiContainedButton
import dev.oneuiproject.oneui.compose.components.OneUiDividerButtonBar
import dev.oneuiproject.oneui.compose.components.OneUiIcon
import dev.oneuiproject.oneui.compose.components.OneUiIconButton
import dev.oneuiproject.oneui.compose.components.OneUiLinearProgress
import dev.oneuiproject.oneui.compose.components.OneUiListRow
import dev.oneuiproject.oneui.compose.components.OneUiMenuItem
import dev.oneuiproject.oneui.compose.components.OneUiMetricChart
import dev.oneuiproject.oneui.compose.components.OneUiNavItem
import dev.oneuiproject.oneui.compose.components.OneUiNeutralButton
import dev.oneuiproject.oneui.compose.components.OneUiOutlinedButton
import dev.oneuiproject.oneui.compose.components.OneUiRadioButton
import dev.oneuiproject.oneui.compose.components.OneUiSearchField
import dev.oneuiproject.oneui.compose.components.OneUiSeekBar
import dev.oneuiproject.oneui.compose.components.OneUiSeparator
import dev.oneuiproject.oneui.compose.components.OneUiSeslButton
import dev.oneuiproject.oneui.compose.components.OneUiSeslButtonStyle
import dev.oneuiproject.oneui.compose.components.OneUiSpinner
import dev.oneuiproject.oneui.compose.components.OneUiSquircleIcon
import dev.oneuiproject.oneui.compose.components.OneUiSwitch
import dev.oneuiproject.oneui.compose.components.OneUiTextButton
import dev.oneuiproject.oneui.compose.components.OneUiTipsCard
import dev.oneuiproject.oneui.compose.components.OneUiTopAppBar
import dev.oneuiproject.oneui.compose.components.OneUiTransparentButton
import dev.oneuiproject.oneui.compose.components.OneUiValueText
import dev.oneuiproject.oneui.compose.components.oneUiHeroGradient
import dev.oneuiproject.oneui.compose.components.setOneUiFloatingContent
import dev.oneuiproject.oneui.compose.components.showOneUiSeslAlertDialog
import dev.oneuiproject.oneui.compose.components.showOneUiSnackbar
import dev.oneuiproject.oneui.compose.theme.LocalOneUiPalette
import dev.oneuiproject.oneui.compose.theme.OneUiTheme
import dev.oneuiproject.oneui.compose.theme.OneUiTypography
import dev.oneuiproject.oneui.compose.theme.oneUiSurfaceRim
import dev.oneuiproject.oneui.dialog.StartEndTimePickerDialog
import dev.oneuiproject.oneui.widget.SemToast
import dev.oneuiproject.oneui.widgets.OneUiWidgetBlurHelper
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    private val selectedTab = mutableIntStateOf(1)

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_SELECTED_TAB, selectedTab.intValue)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            selectedTab.intValue = savedInstanceState.getInt(KEY_SELECTED_TAB, 1)
        }
        enableEdgeToEdge()

        val navItems = listOf(
            OneUiNavItem(1, "Overview", OneUiIconR.drawable.ic_oui_home_outline, OneUiIconR.drawable.ic_oui_home),
            OneUiNavItem(2, "Buttons", OneUiIconR.drawable.ic_oui_control_device),
            OneUiNavItem(3, "Controls", OneUiIconR.drawable.ic_oui_settings_outline, OneUiIconR.drawable.ic_oui_settings),
            OneUiNavItem(4, "XML & Blur", OneUiIconR.drawable.ic_oui_palette),
        )

        setOneUiFloatingContent(
            items = navItems,
            selectedItemId = selectedTab,
            onSelectItem = { selectedTab.intValue = it },
        ) {
            val isDark = isSystemInDarkTheme()
            OneUiTheme(darkTheme = isDark) {
                OneUiComposeGallery(
                    selectedTab = selectedTab.intValue,
                    isDark = isDark,
                    onToggleDark = {
                        AppCompatDelegate.setDefaultNightMode(
                            if (isDark) AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES,
                        )
                    },
                )
            }
        }
    }

    private companion object {
        private const val KEY_SELECTED_TAB = "selected_tab"
    }
}

@Composable
private fun OneUiComposeGallery(
    selectedTab: Int,
    isDark: Boolean,
    onToggleDark: () -> Unit,
) {
    val context = LocalContext.current
    val palette = LocalOneUiPalette.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var showComposeDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }

    val menuItems = remember(isDark) {
        listOf(
            OneUiMenuItem("Full SESL9 XML Showcase") {
                context.startActivity(Intent(context, SeslXmlShowcaseActivity::class.java))
            },
            OneUiMenuItem("Preferences") {
                context.startActivity(Intent(context, PreferenceActivity::class.java))
            },
            OneUiMenuItem("About (AppInfoLayout)") {
                context.startActivity(Intent(context, SampleAboutActivity::class.java))
            },
            OneUiMenuItem("Native SESL9 AlertDialog") {
                showOneUiSeslAlertDialog(
                    context = context,
                    title = "Native SESL9 Dialog",
                    message = "Inflated using Samsung SESL9 AppCompat AlertDialog with One UI 9.5 styling.",
                )
            },
            OneUiMenuItem("One UI 9.5 Bottom Sheet") {
                showSheet = true
            },
            OneUiMenuItem(if (isDark) "Switch to Light Mode" else "Switch to Dark Mode", onToggleDark),
        )
    }

    val pageTitle = when (selectedTab) {
        2 -> "Buttons"
        3 -> "Controls"
        4 -> "XML & Blur"
        else -> "One UI 9.5"
    }

    OneUiCollapsingScaffold(
        title = pageTitle,
        menuItems = menuItems,
        headerAction = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OneUiIconButton(onClick = { showSearch = !showSearch }) {
                    OneUiIcon(Icons.Rounded.Search, contentDescription = "Search", tint = palette.textPrimary)
                }
                OneUiIconButton(onClick = onToggleDark) {
                    OneUiIcon(Icons.Rounded.Contrast, contentDescription = "Theme", tint = palette.textPrimary)
                }
            }
        },
    ) {
        if (showSearch) {
            OneUiSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                hint = "Search One UI 9.5 components",
            )
        }

        when (selectedTab) {
            1 -> OverviewTab(
                onOpenXmlShowcase = {
                    context.startActivity(Intent(context, SeslXmlShowcaseActivity::class.java))
                },
                onOpenPreferences = {
                    context.startActivity(Intent(context, PreferenceActivity::class.java))
                },
                onOpenAbout = {
                    context.startActivity(Intent(context, SampleAboutActivity::class.java))
                },
            )
            2 -> ButtonsTab(
                onShowDialog = { showComposeDialog = true },
                onShowSheet = { showSheet = true },
            )
            3 -> ControlsAndPickersTab(
                onShowComposeDialog = { showComposeDialog = true },
                onShowBottomSheet = { showSheet = true },
            )
            4 -> WidgetsAndBlurTab(
                onOpenXmlShowcase = {
                    context.startActivity(Intent(context, SeslXmlShowcaseActivity::class.java))
                },
            )
        }
    }

    if (showComposeDialog) {
        OneUiAlertDialog(
            onDismissRequest = { showComposeDialog = false },
            title = "One UI 9.5 Dialog",
            message = "Bottom-anchored 28dp One UI 9.5 dialog with One UI Sans typography and neutral Samsung surfaces.",
            confirmLabel = "Confirm",
            onConfirm = { showComposeDialog = false },
            dismissLabel = "Cancel",
        )
    }

    if (showSheet) {
        OneUiBottomSheet(onDismissRequest = { showSheet = false }) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    "One UI 9.5 Bottom Sheet",
                    style = OneUiTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                )
                Text(
                    "28dp rounded top corners, native drag handle pill, and subtle inner-glow rim stroke.",
                    style = OneUiTypography.bodyMedium,
                    color = palette.textSecondary,
                )
                OneUiContainedButton(
                    onClick = {
                        showSheet = false
                        context.startActivity(Intent(context, SeslXmlShowcaseActivity::class.java))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Open Full SESL9 XML Showcase") }
                OneUiNeutralButton(
                    onClick = {
                        showSheet = false
                        context.startActivity(Intent(context, PreferenceActivity::class.java))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Open SESL9 Preferences") }
            }
        }
    }
}

@Composable
private fun OverviewTab(
    onOpenXmlShowcase: () -> Unit,
    onOpenPreferences: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    val palette = LocalOneUiPalette.current
    var showTip by remember { mutableStateOf(true) }

    OneUiBlurRevealText(
        text = "Samsung One UI 9.5",
        style = OneUiTypography.headlineLarge,
        color = palette.textPrimary,
    )

    if (showTip) {
        OneUiTipsCard(
            title = "Unified TWidget + Kairo + oneui-design",
            summary = "Uses SESL9 natively everywhere: floating blurred bottom navigation, 7 button styles, variable One UI Sans, and blur widgets.",
            actionLabel = "Open XML Showcase",
            onAction = onOpenXmlShowcase,
            onDismiss = { showTip = false },
        )
    }

    OneUiSeparator("Hero Radial Glow & Galaxy AI (TWidget Kit)")
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(palette.cornerDp))
            .oneUiHeroGradient()
            .oneUiSurfaceRim(palette.cornerDp)
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Weekly Reach", style = OneUiTypography.labelLarge, color = palette.textSecondary)
                    OneUiValueText(value = "12,480")
                }
                Box(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.accent)
                        .oneUiSurfaceRim(14.dp)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    OneUiAnimatedAiIcon()
                }
            }
            OneUiMetricChart(
                points = listOf(
                    OneUiChartPoint("Mon", 42f),
                    OneUiChartPoint("Tue", 68f),
                    OneUiChartPoint("Wed", 54f),
                    OneUiChartPoint("Thu", 91f),
                    OneUiChartPoint("Fri", 77f),
                    OneUiChartPoint("Sat", 104f),
                    OneUiChartPoint("Sun", 88f),
                ),
            )
            val activity = LocalContext.current as? AppCompatActivity
            if (activity != null) {
                OneUiNeutralButton(
                    onClick = {
                        showOneUiSnackbar(
                            activity = activity,
                            message = "One UI 9.5 Suggestion Snackbar",
                            actionText = "Open XML",
                            onAction = onOpenXmlShowcase,
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Preview SESL Suggestion Snackbar")
                }
            }
        }
    }

    OneUiSeparator("One UI Sans Variable Typography (300–700)")
    OneUiCard {
        Text("Light (300) · Display & Subtitles", style = OneUiTypography.bodyLarge.copy(fontWeight = FontWeight.Light))
        Spacer(Modifier.height(6.dp))
        Text("Regular (400) · Body Prose", style = OneUiTypography.bodyLarge.copy(fontWeight = FontWeight.Normal))
        Spacer(Modifier.height(6.dp))
        Text("Medium (500) · List Titles", style = OneUiTypography.titleMedium.copy(fontWeight = FontWeight.Medium))
        Spacer(Modifier.height(6.dp))
        Text("SemiBold (600) · Section & Buttons", style = OneUiTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold))
        Spacer(Modifier.height(6.dp))
        Text("Bold (700) · Expanded Headers", style = OneUiTypography.headlineSmall.copy(fontWeight = FontWeight.Bold))
    }

    OneUiSeparator("Quick Navigation")
    OneUiCard {
        OneUiListRow(
            title = "Full SESL9 XML Multi-Page Showcase",
            subtitle = "NavDrawer, ToolbarLayout, Pickers, SeekBars, Lists & Tabs",
            showBottomDivider = true,
            onClick = onOpenXmlShowcase,
        )
        OneUiListRow(
            title = "SESL9 Preferences",
            subtitle = "InsetPreferenceFragment, SwitchBarPreference, HorizontalRadio",
            showBottomDivider = true,
            onClick = onOpenPreferences,
        )
        OneUiListRow(
            title = "About (AppInfoLayout)",
            subtitle = "Samsung AppInfoLayout & update status states",
            onClick = onOpenAbout,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ButtonsTab(
    onShowDialog: () -> Unit,
    onShowSheet: () -> Unit,
) {
    val context = LocalContext.current
    var selectedChip by remember { mutableIntStateOf(0) }

    OneUiSeparator("Pure One UI 9.5 Compose Buttons (Zero Material 3)")
    OneUiCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OneUiContainedButton(onClick = onShowDialog, modifier = Modifier.fillMaxWidth()) {
                Text("Contained Primary (26dp Pill)")
            }
            OneUiNeutralButton(onClick = onShowSheet, modifier = Modifier.fillMaxWidth()) {
                Text("Contained Neutral (#303033 / #E5E5E9)")
            }
            OneUiButton(
                onClick = { SemToast.makeText(context, "Contained Transparent", SemToast.LENGTH_SHORT).show() },
                style = OneUiButtonStyle.ContainedTransparent,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Contained Transparent")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val compactPadding = PaddingValues(horizontal = 6.dp, vertical = 12.dp)
                OneUiOutlinedButton(
                    onClick = {},
                    modifier = Modifier.weight(1f),
                    contentPadding = compactPadding,
                ) { Text("Outlined", maxLines = 1) }
                OneUiTransparentButton(
                    onClick = {},
                    modifier = Modifier.weight(1f),
                    contentPadding = compactPadding,
                ) { Text("Transparent", maxLines = 1) }
                OneUiTextButton(
                    onClick = {},
                    modifier = Modifier.weight(1f),
                    contentPadding = compactPadding,
                ) { Text("Colored", maxLines = 1) }
            }
        }
    }

    OneUiSeparator("All 7 Native SESL9 XML AppCompatButton Styles")
    OneUiCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OneUiSeslButton("1. Default SESL9", style = OneUiSeslButtonStyle.Default, onClick = {})
            OneUiSeslButton("2. Colored", style = OneUiSeslButtonStyle.Colored, onClick = {})
            OneUiSeslButton("3. Transparent", style = OneUiSeslButtonStyle.Transparent, onClick = {})
            OneUiSeslButton("4. Outlined", style = OneUiSeslButtonStyle.Outlined, onClick = {})
            OneUiSeslButton("5. Contained Neutral", style = OneUiSeslButtonStyle.ContainedNeutral, onClick = {})
            OneUiSeslButton("6. Contained Primary", style = OneUiSeslButtonStyle.ContainedPrimary, onClick = {})
            OneUiSeslButton("7. Contained Transparent", style = OneUiSeslButtonStyle.ContainedTransparent, onClick = {})
        }
    }

    OneUiSeparator("SESL9 DividerButtonLayout & One UI Chips")
    OneUiCard {
        OneUiDividerButtonBar(
            items = listOf(
                "Cancel" to { SemToast.makeText(context, "Cancel", SemToast.LENGTH_SHORT).show() },
                "Apply" to { SemToast.makeText(context, "Apply", SemToast.LENGTH_SHORT).show() },
            ),
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("SESL9", "One UI 9.5", "Frosted Blur", "Foldables").forEachIndexed { idx, label ->
                OneUiChip(
                    selected = selectedChip == idx,
                    onClick = { selectedChip = idx },
                    label = label,
                )
            }
        }
    }
}

@Composable
private fun ControlsAndPickersTab(
    onShowComposeDialog: () -> Unit,
    onShowBottomSheet: () -> Unit,
) {
    val context = LocalContext.current
    var switchChecked by remember { mutableStateOf(true) }
    var checkboxChecked by remember { mutableStateOf(true) }
    var selectedRadio by remember { mutableIntStateOf(0) }
    var selectedSpinner by remember { mutableIntStateOf(0) }
    var standardSeek by remember { mutableFloatStateOf(0.65f) }
    var levelSeek by remember { mutableFloatStateOf(0.60f) }

    OneUiSeparator("Native SESL9 Selection & Dropdown")
    OneUiCard {
        OneUiListRow(
            title = "SwitchCompat",
            subtitle = "Native Samsung toggle",
            showBottomDivider = true,
            trailing = { OneUiSwitch(checked = switchChecked, onCheckedChange = { switchChecked = it }) },
        )
        OneUiListRow(
            title = "AppCompatCheckBox",
            subtitle = "Native Samsung checkmark animation",
            showBottomDivider = true,
            trailing = { OneUiCheckbox(checked = checkboxChecked, onCheckedChange = { checkboxChecked = it }) },
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf("Radio 1", "Radio 2").forEachIndexed { idx, label ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OneUiRadioButton(selected = selectedRadio == idx, onClick = { selectedRadio = idx })
                    Text(label, style = OneUiTypography.bodyMedium)
                }
            }
        }
        OneUiSpinner(
            entries = listOf("One UI 9.5", "SESL9 Native", "Frosted Glass", "Live Effect"),
            selectedIndex = selectedSpinner,
            onSelectedIndexChange = { selectedSpinner = it },
        )
    }

    OneUiSeparator("SESL9 Progress & SeekBars")
    OneUiCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OneUiCircularProgress()
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OneUiLinearProgress(progress = { standardSeek })
                OneUiSeekBar(value = standardSeek, onValueChange = { standardSeek = it })
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("LevelBar SeekBar (5 steps)", style = OneUiTypography.bodySmall)
        OneUiSeekBar(
            value = levelSeek,
            onValueChange = { levelSeek = it },
            steps = 4,
            mode = SeslSeekBar.MODE_LEVEL_BAR,
        )
    }

    OneUiSeparator("SESL9 Pickers, Dialogs & Sheets")
    OneUiCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OneUiNeutralButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val cal = Calendar.getInstance()
                        SeslDatePickerDialog(
                            context,
                            { _, y, m, d -> SemToast.makeText(context, "$y-${m + 1}-$d", SemToast.LENGTH_SHORT).show() },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    },
                ) { Text("Date Picker") }
                OneUiNeutralButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        StartEndTimePickerDialog(
                            context,
                            9 * 60,
                            17 * 60,
                            DateFormat.is24HourFormat(context),
                        ) { s, e ->
                            SemToast.makeText(context, "${s / 60}:00 - ${e / 60}:00", SemToast.LENGTH_SHORT).show()
                        }.show()
                    },
                ) { Text("Time Picker") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OneUiNeutralButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        SeslColorPickerDialog(
                            context,
                            { color ->
                                SemToast.makeText(context, "#${Integer.toHexString(color).uppercase()}", SemToast.LENGTH_SHORT).show()
                            },
                            Color.parseColor("#387AFF"),
                            intArrayOf(Color.parseColor("#387AFF"), Color.parseColor("#0381FE")),
                            true,
                        ).show()
                    },
                ) { Text("Color Picker") }
                OneUiNeutralButton(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        showOneUiSeslAlertDialog(
                            context = context,
                            title = "SESL9 AlertDialog",
                            message = "Native Samsung dialog launched from Compose.",
                        )
                    },
                ) { Text("SESL9 Dialog") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OneUiContainedButton(onClick = onShowComposeDialog, modifier = Modifier.weight(1f)) {
                    Text("Compose Dialog")
                }
                OneUiOutlinedButton(onClick = onShowBottomSheet, modifier = Modifier.weight(1f)) {
                    Text("Bottom Sheet")
                }
            }
        }
    }
}

@Composable
private fun WidgetsAndBlurTab(
    onOpenXmlShowcase: () -> Unit,
) {
    val context = LocalContext.current
    val palette = LocalOneUiPalette.current
    val isSamsung = remember { OneUiWidgetBlurHelper.isSamsungOneUiDevice(context) }

    OneUiSeparator("One UI 9.5 Home & Lock Screen Blur Widget Kit")
    OneUiCard {
        Text(
            if (isSamsung) "Samsung One UI Host Detected (${OneUiWidgetBlurHelper.SAMSUNG_EXPERIENCE_FEATURE})"
            else "Non-Samsung Host (Rounded Fallback Active)",
            style = OneUiTypography.titleMedium,
            color = palette.accent,
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(palette.surfaceGlass)
                .oneUiSurfaceRim(22.dp)
                .padding(16.dp),
        ) {
            Column {
                Text("4×1 Blur Widget Preview", style = OneUiTypography.titleMedium, color = palette.textPrimary)
                Text(
                    "Alpha ${OneUiWidgetBlurHelper.DEFAULT_BLUR_ALPHA}/255 tint on @android:id/background with sem_widget_style=\"colorful\"",
                    style = OneUiTypography.bodySmall,
                    color = palette.textSecondary,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        OneUiContainedButton(onClick = onOpenXmlShowcase, modifier = Modifier.fillMaxWidth()) {
            Text("Open Full Multi-Page SESL9 XML Showcase")
        }
    }
}
