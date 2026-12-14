package dev.oneuiproject.oneui.compose

import dev.oneuiproject.oneui.compose.components.oneUiIconResource
import dev.oneuiproject.oneui.compose.theme.OneUiPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class OneUiComposeTest {
    @Test
    fun iconMappingResolvesKnownIcons() {
        assertNotNull(oneUiIconResource("Rounded.Settings"))
        assertNotNull(oneUiIconResource("Rounded.Search"))
        assertNotNull(oneUiIconResource("Rounded.Mic"))
        assertNull(oneUiIconResource("Rounded.NonExistentIcon"))
    }

    @Test
    fun palettesProduceValidMaterialColorSchemes() {
        val dark = OneUiPalette.Dark.toMaterialColorScheme()
        val light = OneUiPalette.Light.toMaterialColorScheme()
        assertEquals(OneUiPalette.Dark.accent, dark.primary)
        assertEquals(OneUiPalette.Light.accent, light.primary)
    }
}
