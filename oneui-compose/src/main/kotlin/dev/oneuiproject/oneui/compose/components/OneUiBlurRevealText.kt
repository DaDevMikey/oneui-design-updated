package dev.oneuiproject.oneui.compose.components

import android.graphics.Typeface
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Animated blur-to-sharp staggered letter reveal ported from ThatJoshGuy's Twidget
 * (`AnimatedTitleView`) and Kairo (`LandingBlurText`).
 */
@Composable
fun OneUiBlurRevealText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground,
    style: TextStyle = MaterialTheme.typography.headlineLarge,
    streaming: Boolean = false,
    onAnimationFinished: (() -> Unit)? = null,
) {
    val typeface = LocalFontFamilyResolver.current.resolve(
        fontFamily = style.fontFamily,
        fontWeight = style.fontWeight ?: FontWeight.Normal,
        fontStyle = style.fontStyle ?: FontStyle.Normal,
        fontSynthesis = style.fontSynthesis ?: FontSynthesis.All,
    ).value as Typeface
    val sizePx = with(LocalDensity.current) { style.fontSize.toPx() }
    AndroidView(
        modifier = modifier.fillMaxWidth().semantics { this.text = AnnotatedString(text) },
        factory = { OneUiBlurRevealView(it) },
        update = { view ->
            view.onAnimationFinished = onAnimationFinished
            view.bind(text, typeface, sizePx, color.toArgb(), streaming = streaming)
        },
        onRelease = {
            it.onAnimationFinished = null
            it.cancel()
        },
    )
}
