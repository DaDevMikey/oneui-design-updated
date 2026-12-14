package dev.oneuiproject.oneui.widget

import android.content.Context
import android.util.AttributeSet
import android.view.View
import androidx.annotation.Keep
import androidx.appcompat.app.AppCompatViewInflater
import androidx.appcompat.widget.AppCompatAutoCompleteTextView
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.appcompat.widget.AppCompatCheckedTextView
import androidx.appcompat.widget.AppCompatEditText
import androidx.appcompat.widget.AppCompatMultiAutoCompleteTextView
import androidx.appcompat.widget.AppCompatRadioButton
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.AppCompatToggleButton
import dev.oneuiproject.oneui.utils.OneUiFonts

/**
 * Custom [AppCompatViewInflater] ported from ThatJoshGuy's Twidget that applies
 * One UI Sans typography across AppCompat views, dialogs, and popup menus.
 */
@Keep
class OneUiViewInflater : AppCompatViewInflater() {
    private fun <T : View> T.withOneUiFont(): T = apply {
        OneUiFonts.applyTo(this)
        addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(view: View) {
                OneUiFonts.observeWindow(view.rootView)
                OneUiFonts.applyTo(view)
            }
            override fun onViewDetachedFromWindow(view: View) = Unit
        })
    }

    override fun createTextView(context: Context, attrs: AttributeSet): AppCompatTextView =
        super.createTextView(context, attrs).withOneUiFont()

    override fun createButton(context: Context, attrs: AttributeSet): AppCompatButton =
        super.createButton(context, attrs).withOneUiFont()

    override fun createEditText(context: Context, attrs: AttributeSet): AppCompatEditText =
        super.createEditText(context, attrs).withOneUiFont()

    override fun createCheckedTextView(context: Context, attrs: AttributeSet): AppCompatCheckedTextView =
        super.createCheckedTextView(context, attrs).withOneUiFont()

    override fun createCheckBox(context: Context, attrs: AttributeSet): AppCompatCheckBox =
        super.createCheckBox(context, attrs).withOneUiFont()

    override fun createRadioButton(context: Context, attrs: AttributeSet): AppCompatRadioButton =
        super.createRadioButton(context, attrs).withOneUiFont()

    override fun createToggleButton(context: Context, attrs: AttributeSet): AppCompatToggleButton =
        super.createToggleButton(context, attrs).withOneUiFont()

    override fun createAutoCompleteTextView(context: Context, attrs: AttributeSet): AppCompatAutoCompleteTextView =
        super.createAutoCompleteTextView(context, attrs).withOneUiFont()

    override fun createMultiAutoCompleteTextView(context: Context, attrs: AttributeSet): AppCompatMultiAutoCompleteTextView =
        super.createMultiAutoCompleteTextView(context, attrs).withOneUiFont()
}
