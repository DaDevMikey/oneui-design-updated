package dev.oneuiproject.oneui.sample.fragments

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.widget.SeslProgressBar
import androidx.appcompat.widget.SeslSeekBar
import androidx.fragment.app.Fragment
import dev.oneuiproject.oneui.sample.R

class ProgressSeekBarFragment : Fragment(R.layout.fragment_progress_seekbar) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val progressHorizontal = view.findViewById<SeslProgressBar>(R.id.progress_horizontal)
        val label = view.findViewById<TextView>(R.id.seekbar_value_label)

        view.findViewById<SeslSeekBar>(R.id.seekbar_continuous).setOnSeekBarChangeListener(
            object : SeslSeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeslSeekBar?, progress: Int, fromUser: Boolean) {
                    progressHorizontal.progress = progress
                    label.text = "Continuous: $progress%"
                }
                override fun onStartTrackingTouch(seekBar: SeslSeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeslSeekBar?) = Unit
            },
        )

        view.findViewById<SeslSeekBar>(R.id.seekbar_discrete).setMode(SeslSeekBar.MODE_LEVEL_BAR)
        view.findViewById<SeslSeekBar>(R.id.seekbar_level).setMode(SeslSeekBar.MODE_EXPAND)
    }
}
