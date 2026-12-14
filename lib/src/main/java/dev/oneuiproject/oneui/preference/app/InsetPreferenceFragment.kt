package dev.oneuiproject.oneui.preference.app

import android.os.Bundle
import android.view.View
import androidx.appcompat.util.SeslRoundedCorner
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceScreen
import androidx.preference.SeslPreferenceCaption
import androidx.recyclerview.widget.RecyclerView
import dev.oneuiproject.oneui.preference.InsetPreferenceCategory
import dev.oneuiproject.oneui.utils.OneUiFonts

/**
 * Base for One UI 9.5 preference screens, ported from ThatJoshGuy's Twidget.
 *
 * Disables the trailing last-item rounded corner and ends screens cleanly with an
 * [InsetPreferenceCategory] bottom cap + [SeslPreferenceCaption] helper.
 */
abstract class InsetPreferenceFragment : PreferenceFragmentCompat() {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        listView.seslSetLastRoundedCorner(false)
        listView.addOnChildAttachStateChangeListener(
            object : RecyclerView.OnChildAttachStateChangeListener {
                override fun onChildViewAttachedToWindow(view: View) {
                    OneUiFonts.applyTo(view)
                }

                override fun onChildViewDetachedFromWindow(view: View) = Unit
            }
        )
        for (index in 0 until listView.childCount) {
            OneUiFonts.applyTo(listView.getChildAt(index))
        }
    }

    protected fun PreferenceScreen.addDescribedPreference(preference: Preference) {
        val description = preference.summary
        preference.summary = null
        addPreference(preference)
        if (!description.isNullOrBlank()) {
            addPreference(
                SeslPreferenceCaption(context).apply {
                    key = "${preference.key}_description"
                    title = description
                    isPersistent = false
                }
            )
        }
    }

    protected fun PreferenceScreen.addBottomInset() {
        addPreference(
            InsetPreferenceCategory(context).apply {
                key = "bottom_inset"
                seslSetSubheaderRoundedBackground(
                    SeslRoundedCorner.ROUNDED_CORNER_BOTTOM_LEFT or
                        SeslRoundedCorner.ROUNDED_CORNER_BOTTOM_RIGHT
                )
            }
        )
    }
}
