package dev.oneuiproject.oneui.sample.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import dev.oneuiproject.oneui.app.SemBottomSheetDialogFragment
import dev.oneuiproject.oneui.sample.R
import dev.oneuiproject.oneui.widget.BottomTabLayout

class NavigationFragment : Fragment(R.layout.fragment_navigation) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val statusText = view.findViewById<TextView>(R.id.tab_status_text)
        val tabLayout = view.findViewById<TabLayout>(R.id.tab_layout)
        listOf("Overview", "Details", "History").forEach { title ->
            tabLayout.addTab(tabLayout.newTab().setText(title))
        }
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                statusText.text = "Tab \"${tab.text}\" Selected"
            }
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })

        view.findViewById<BottomTabLayout>(R.id.bottom_tab_layout).apply {
            addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab) {
                    statusText.text = "BottomTab \"${tab.text}\" Selected"
                }
                override fun onTabUnselected(tab: TabLayout.Tab) = Unit
                override fun onTabReselected(tab: TabLayout.Tab) = Unit
            })
        }

        view.findViewById<AppCompatButton>(R.id.btn_open_bottom_sheet).setOnClickListener {
            SampleBottomSheet().show(childFragmentManager, "sample_bottom_sheet")
        }

        view.findViewById<AppCompatButton>(R.id.btn_show_snackbar).setOnClickListener {
            Snackbar.seslMake(
                view,
                "One UI 9.5 Suggestion Snackbar",
                Snackbar.LENGTH_SHORT,
                Snackbar.SESL_SNACKBAR_TYPE_SUGGESTION,
            ).setAction("OK") {}.show()
        }
    }

    class SampleBottomSheet : SemBottomSheetDialogFragment() {
        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?,
        ): View = inflater.inflate(R.layout.fragment_sample_bottom_sheet, container, false)

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)
            view.findViewById<AppCompatButton>(R.id.btn_close_sheet).setOnClickListener { dismiss() }
        }
    }
}
