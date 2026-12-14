package dev.oneuiproject.oneui.sample.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatSpinner
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import com.google.android.material.oneui.dividerbuttonlayout.DividerButtonLayout
import dev.oneuiproject.oneui.dialog.GridMenuDialog
import dev.oneuiproject.oneui.dialog.ProgressDialog
import dev.oneuiproject.oneui.ktx.setEntries
import dev.oneuiproject.oneui.sample.PreferenceActivity
import dev.oneuiproject.oneui.sample.R
import dev.oneuiproject.oneui.sample.SampleAboutActivity
import dev.oneuiproject.oneui.widget.BottomTipView
import dev.oneuiproject.oneui.widget.CardItemView
import dev.oneuiproject.oneui.widget.FloatingActionBar
import dev.oneuiproject.oneui.widget.RelativeLinksCard
import dev.oneuiproject.oneui.widget.SemToast
import dev.oneuiproject.oneui.widget.TipPopup
import dev.oneuiproject.oneui.widget.TipsCard

class WidgetsFragment : Fragment(R.layout.fragment_widgets) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TipsCard>(R.id.tips_card).apply {
            setTitle("One UI 9.5 SESL9 Widgets")
            setSummary("Native Samsung SESL9 widgets, all 7 One UI button styles, DividerButtonLayout, and FloatingActionBar.")
            addButton("Preferences") {
                startActivity(Intent(requireContext(), PreferenceActivity::class.java))
            }
            setOnClickListener {
                SemToast.makeText(requireContext(), "TipsCard clicked", SemToast.LENGTH_SHORT).show()
            }
        }

        val buttonIds = listOf(
            R.id.btn_default to "Default SESL Button",
            R.id.btn_colored to "Colored Button",
            R.id.btn_transparent to "Transparent Button",
            R.id.btn_outlined to "Outlined Button",
            R.id.btn_contained_neutral to "Contained Neutral",
            R.id.btn_contained_primary to "Contained Primary",
            R.id.btn_contained_transparent to "Contained Transparent",
        )
        buttonIds.forEach { (id, label) ->
            view.findViewById<AppCompatButton>(id).setOnClickListener {
                SemToast.makeText(requireContext(), label, SemToast.LENGTH_SHORT).show()
            }
        }

        view.findViewById<DividerButtonLayout>(R.id.divider_button_layout).apply {
            val barMenu = getMenu()
            barMenu.add(0, 1, 0, "Cancel")
            barMenu.add(0, 2, 1, "Save")
            applyBlurInfo(requireContext())
            setOnMenuItemClickListener { item ->
                SemToast.makeText(requireContext(), "DividerButton: ${item.title}", SemToast.LENGTH_SHORT).show()
                true
            }
        }

        var spinnerInitialized = false
        view.findViewById<AppCompatSpinner>(R.id.spinner_compat).setEntries(
            entries = listOf("One UI 9.5", "SESL9 Native", "Frosted Blur", "Blur Widgets"),
            onSelect = { pos, _ ->
                if (!spinnerInitialized) {
                    spinnerInitialized = true
                    return@setEntries
                }
                if (isResumed && pos != null) {
                    SemToast.makeText(requireContext(), "Spinner item #$pos", SemToast.LENGTH_SHORT).show()
                }
            },
        )

        view.findViewById<SearchView>(R.id.searchview_inline).apply {
            queryHint = "Inline SESL9 SearchView"
            seslSetUpButtonVisibility(View.VISIBLE)
            seslSetOnUpButtonClickListener {
                setQuery("", false)
                clearFocus()
            }
        }

        view.findViewById<CardItemView>(R.id.card_item_view).setOnClickListener {
            GridMenuDialog(requireContext()).apply {
                inflateMenu(R.menu.menu_bottom_nav_blur)
                setOnItemClickListener { item ->
                    SemToast.makeText(requireContext(), "GridMenu: ${item.title}", SemToast.LENGTH_SHORT).show()
                    true
                }
                show()
            }
        }

        view.findViewById<FloatingActionBar>(R.id.floating_action_bar).setOnButtonSelectedListener { index ->
            if (index == 0) {
                TipPopup(view.findViewById(R.id.floating_action_bar), TipPopup.Mode.TRANSLUCENT).apply {
                    setMessage("Native SESL9 TipPopup anchored to FloatingActionBar!")
                    setAction("OK") { dismiss(true) }
                    show(TipPopup.Direction.DEFAULT)
                }
            } else {
                val dlg = ProgressDialog(requireContext()).apply {
                    setMessage("Loading SESL9...")
                    isIndeterminate = true
                    setCancelable(true)
                }
                dlg.show()
                view.postDelayed({ if (dlg.isShowing) dlg.dismiss() }, 1500)
            }
        }

        view.findViewById<RelativeLinksCard>(R.id.related_card).apply {
            addLink("Preferences") {
                startActivity(Intent(requireContext(), PreferenceActivity::class.java))
            }
            addLink("About (AppInfoLayout)") {
                startActivity(Intent(requireContext(), SampleAboutActivity::class.java))
            }
        }

        view.findViewById<BottomTipView>(R.id.bottom_tip_view).setOnLinkClickListener {
            startActivity(Intent(requireContext(), PreferenceActivity::class.java))
        }
    }
}
