# One UI 9.5 Design (`oneui-design-9.5`)

An up-to-date **One UI 9.5 (SESL9)** design system and component library for Android apps, combining:

1. **[`tribalfs/oneui-design`](https://github.com/tribalfs/oneui-design)** (`:oneui-design`) — upgraded to **SESL9** (`compileSdk = 37`, AGP `9.4.1`, Kotlin `2.3.20`) with `Sesl9ToolbarCompatibility` (`FloatingToolbarLayout`, `FloatingBottomLayout`, `seslSetFadingEdgeEnabled`, and `SlidingPaneLayout` rail insets), `OneUiFonts` / `OneUiViewInflater`, `InsetPreferenceFragment`, `OneUiLoadingSpinner` (AVD loop-safe `SeslProgressBar`), and `OneUI.BottomNavigationView.Floating.Blur`.
2. **Kairo One UI 9.5 Compose & Interop** (`:oneui-compose`) — `OneUiTheme`, `OneUiPalette`, variable-weight `OneUiSans` (300–700), `Modifier.oneUiSurfaceRim`, 26dp Samsung cards (`OneUiCard`, `OneUiTipsCard`), pure Compose & native SESL9 button styles (`OneUiButton`, `OneUiContainedButton`, `OneUiNeutralButton`, `OneUiOutlinedButton`, `OneUiTransparentButton`, `OneUiTextButton`, `OneUiSeslButton`, `OneUiDividerButtonBar`), floating blurred bottom nav (`setOneUiFloatingContent` / `OneUiFloatingBottomNav`), `OneUiTopAppBar`, `OneUiBottomSheet`, `OneUiAlertDialog` / `showOneUiSeslAlertDialog`, native SESL9 interop (`OneUiSwitch`, `OneUiCheckbox`, `OneUiRadioButton`, `OneUiSeekBar`, `OneUiSpinner`, `OneUiCircularProgress`, `OneUiLinearProgress`, `OneUiSearchField`), `OneUiIcon`, and `OneUiBlurRevealText`.
3. **TWidget One UI Blur & Card Kit** (`:oneui-widgets`) — `OneUiWidgetBlurHelper` for One UI 7–9.5 live wallpaper blur on home/lock screen widgets (`com.samsung.feature.samsung_experience_mobile` + `@android:id/background`), GPU-cached 9-patch `OneUiCardShadow`, and `OneUiCardHoldFeedback`.

## Modules

| Module | Purpose |
| :--- | :--- |
| `:oneui-design` | SESL9-upgraded One UI XML/View components, `Sesl9ToolbarCompatibility`, `InsetPreferenceFragment`, `OneUiFonts`, `OneUiLoadingSpinner`, `OneUI.BottomNavigationView.Floating.Blur` |
| `:oneui-compose` | Jetpack Compose One UI 9.5 theme (zero Material 3 overrides), `setOneUiFloatingContent`, 7 button styles, native SESL9 interop controls, `OneUiBlurRevealText`, `OneUiIcon` |
| `:oneui-widgets` | Home/lock screen widget wallpaper blur helper, 9-patch blurred card shadows, hold-scale haptic feedback |
| `:sample-app` | Interactive showcase app (`MainActivity` Compose gallery, `SeslXmlShowcaseActivity` multi-page XML + Drawer + Search/ActionMode, `PreferenceActivity`, `SampleAboutActivity`, blurred AppWidget) |

## Setup & Credentials

SESL9 artifacts are hosted on GitHub Packages (`https://maven.pkg.github.com/tribalfs/*`). Supply your GitHub username and a `read:packages` token via any of:

- Environment variables: `GH_PACKAGES_USER` and `GH_PACKAGES_TOKEN` (or `GH_USERNAME` / `GH_ACCESS_TOKEN`)
- `~/.config/oneui-design/github.properties` (or `github.properties` in the repo root):
  ```properties
  ghUsername=YOUR_GITHUB_USERNAME
  ghAccessToken=YOUR_GITHUB_PAT
  ```

## Quick Usage

### Compose + Live Blurred Floating Bottom Nav (`:oneui-compose`)

```kotlin
setOneUiFloatingContent(
    items = listOf(
        OneUiNavItem(1, "Overview", OneUiIconR.drawable.ic_oui_home_outline),
        OneUiNavItem(2, "Buttons", OneUiIconR.drawable.ic_oui_control_device),
    ),
    selectedItemId = selectedTab,
    onSelectItem = { selectedTab.intValue = it },
) {
    OneUiTheme {
        OneUiCard {
            OneUiBlurRevealText("Samsung One UI 9.5")
            OneUiSearchField(value = query, onValueChange = { query = it }, hint = "Search")
            OneUiContainedButton(onClick = {}) { Text("Primary Action") }
            OneUiSwitch(checked = enabled, onCheckedChange = { enabled = it })
        }
    }
}
```

### XML / SESL9 Toolbar, Blurred Bottom Bar & Preferences (`:oneui-design`)

```kotlin
Sesl9ToolbarCompatibility.install(findViewById(android.R.id.content))
Sesl9ToolbarCompatibility.installFloatingBottomBar(coordinatorLayout, bottomNavigationView)
```

For Preference screens, extend `InsetPreferenceFragment` inside a `ToolbarLayout` with `@color/oui_des_background_color` card surfaces.

### Blurred Home Screen Widget (`:oneui-widgets`)

```kotlin
val views = RemoteViews(context.packageName, R.layout.my_widget)
OneUiWidgetBlurHelper.applyWallpaperBlurOrFallback(views, context)
appWidgetManager.updateAppWidget(appWidgetId, views)
```
