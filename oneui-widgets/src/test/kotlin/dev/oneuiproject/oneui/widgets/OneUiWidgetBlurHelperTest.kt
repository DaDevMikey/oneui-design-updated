package dev.oneuiproject.oneui.widgets

import org.junit.Assert.assertEquals
import org.junit.Test

class OneUiWidgetBlurHelperTest {
    @Test
    fun constantsMatchOneUiContract() {
        assertEquals("com.samsung.feature.samsung_experience_mobile", OneUiWidgetBlurHelper.SAMSUNG_EXPERIENCE_FEATURE)
        assertEquals(153, OneUiWidgetBlurHelper.DEFAULT_BLUR_ALPHA)
    }
}
