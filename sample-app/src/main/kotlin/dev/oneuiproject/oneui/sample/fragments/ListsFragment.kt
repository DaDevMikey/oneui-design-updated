package dev.oneuiproject.oneui.sample.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.indexscroll.widget.SeslArrayIndexer
import androidx.indexscroll.widget.SeslIndexScrollView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dev.oneuiproject.oneui.sample.R
import dev.oneuiproject.oneui.widget.SemToast

class ListsFragment : Fragment(R.layout.fragment_lists) {

    private val allItems = listOf(
        "AppBarLayout", "AppInfoLayout", "BottomNavigationView (Blur)", "BottomTipView",
        "CardItemView", "DividerButtonLayout", "DrawerLayout", "FloatingActionBar",
        "FloatingBottomLayout", "FloatingToolbarLayout", "GridMenuDialog", "IndexScrollView",
        "InsetPreferenceFragment", "NavDrawerLayout", "OneUiBlurRevealText", "OneUiCardShadow",
        "OneUiLoadingSpinner", "OneUiWidgetBlurHelper", "ProgressDialog", "RadioItemView",
        "RelativeLinksCard", "SearchView", "SemBottomSheetDialogFragment", "SeslColorPickerDialog",
        "SeslDatePicker", "SeslNumberPicker", "SeslProgressBar", "SeslSeekBar",
        "SeslSwitchBar", "SeslTimePicker", "StartEndTimePickerDialog", "SwitchCompat",
        "SwitchItemView", "TipPopup", "TipsCard", "ToolbarLayout",
    )

    private var filteredItems = allItems
    private var actionModeActive = false
    private val selectedItems = linkedSetOf<String>()
    private var recyclerView: RecyclerView? = null
    private var indexScrollView: SeslIndexScrollView? = null
    var onSelectionChanged: ((Int, Boolean) -> Unit)? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recycler_view)
        indexScrollView = view.findViewById(R.id.index_scroll_view)

        recyclerView?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            setPadding(0, 0, 0, (104 * resources.displayMetrics.density).toInt())
            clipToPadding = false
            adapter = ListAdapter()
            seslSetFastScrollerEnabled(true)
            seslSetFillBottomEnabled(true)
            seslSetGoToTopEnabled(true)
        }

        updateIndexer()
    }

    fun filter(query: String) {
        filteredItems = if (query.isBlank()) {
            allItems
        } else {
            allItems.filter { it.contains(query.trim(), ignoreCase = true) }
        }
        recyclerView?.adapter?.notifyDataSetChanged()
        updateIndexer()
    }

    fun setActionMode(active: Boolean) {
        actionModeActive = active
        if (!active) selectedItems.clear()
        recyclerView?.adapter?.notifyDataSetChanged()
    }

    fun selectAll(checked: Boolean) {
        if (checked) selectedItems.addAll(filteredItems) else selectedItems.clear()
        recyclerView?.adapter?.notifyDataSetChanged()
        onSelectionChanged?.invoke(selectedItems.size, selectedItems.size == filteredItems.size && filteredItems.isNotEmpty())
    }

    private fun updateIndexer() {
        val rv = recyclerView ?: return
        val initials = filteredItems.map { it.first().uppercaseChar() }.distinct().joinToString(",")
        if (initials.isNotEmpty()) {
            indexScrollView?.setIndexer(SeslArrayIndexer(filteredItems, initials))
            indexScrollView?.attachToRecyclerView(rv)
        }
    }

    private inner class ListAdapter : RecyclerView.Adapter<ItemVH>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemVH {
            val row = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_list_selectable, parent, false)
            return ItemVH(row)
        }

        override fun onBindViewHolder(holder: ItemVH, position: Int) {
            val name = filteredItems[position]
            holder.title.text = name
            holder.checkbox.visibility = if (actionModeActive) View.VISIBLE else View.GONE
            holder.checkbox.isChecked = name in selectedItems
            holder.itemView.setOnClickListener {
                if (actionModeActive) {
                    if (!selectedItems.add(name)) selectedItems.remove(name)
                    holder.checkbox.isChecked = name in selectedItems
                    onSelectionChanged?.invoke(selectedItems.size, selectedItems.size == filteredItems.size)
                } else {
                    SemToast.makeText(requireContext(), name, SemToast.LENGTH_SHORT).show()
                }
            }
        }

        override fun getItemCount(): Int = filteredItems.size
    }

    private class ItemVH(view: View) : RecyclerView.ViewHolder(view) {
        val checkbox: CheckBox = view.findViewById(R.id.item_checkbox)
        val title: TextView = view.findViewById(R.id.item_title)
    }
}
