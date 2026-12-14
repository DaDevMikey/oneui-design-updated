package dev.oneuiproject.oneui.sample.fragments

import android.graphics.Color
import android.os.Bundle
import android.text.format.DateFormat
import android.view.View
import androidx.fragment.app.Fragment
import androidx.picker.app.SeslDatePickerDialog
import androidx.picker.widget.SeslNumberPicker
import androidx.picker.widget.SeslTimePicker
import androidx.picker3.app.SeslColorPickerDialog
import androidx.appcompat.widget.AppCompatButton
import dev.oneuiproject.oneui.dialog.StartEndTimePickerDialog
import dev.oneuiproject.oneui.sample.R
import dev.oneuiproject.oneui.widget.SemToast
import java.util.Calendar

class PickersFragment : Fragment(R.layout.fragment_pickers) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<SeslNumberPicker>(R.id.number_picker).apply {
            minValue = 1
            maxValue = 10
            value = 5
            setTextSize(36f)
        }

        view.findViewById<SeslTimePicker>(R.id.time_picker).apply {
            setIs24HourView(DateFormat.is24HourFormat(requireContext()))
        }

        view.findViewById<AppCompatButton>(R.id.btn_date_picker_dialog).setOnClickListener {
            val cal = Calendar.getInstance()
            SeslDatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    SemToast.makeText(requireContext(), "$year-${month + 1}-$day", SemToast.LENGTH_SHORT).show()
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH),
            ).show()
        }

        view.findViewById<AppCompatButton>(R.id.btn_time_picker_dialog).setOnClickListener {
            StartEndTimePickerDialog(
                requireContext(),
                9 * 60,
                17 * 60,
                DateFormat.is24HourFormat(requireContext()),
            ) { start, end ->
                SemToast.makeText(
                    requireContext(),
                    "Range: ${start / 60}:${"%02d".format(start % 60)} - ${end / 60}:${"%02d".format(end % 60)}",
                    SemToast.LENGTH_SHORT,
                ).show()
            }.show()
        }

        view.findViewById<AppCompatButton>(R.id.btn_color_picker_dialog).setOnClickListener {
            SeslColorPickerDialog(
                requireContext(),
                { color ->
                    SemToast.makeText(
                        requireContext(),
                        "Color: #${Integer.toHexString(color).uppercase()}",
                        SemToast.LENGTH_SHORT,
                    ).show()
                },
                Color.parseColor("#387AFF"),
                intArrayOf(Color.parseColor("#387AFF"), Color.parseColor("#0381FE")),
                true,
            ).show()
        }
    }
}
