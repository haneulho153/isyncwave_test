package com.imedisync.isyncwave.measure

import androidx.annotation.DimenRes
import androidx.annotation.DrawableRes
import com.imedisync.isyncwave.R

data class PanelFlexibleLayoutGuide private constructor(
    val isWide: Boolean,
    val columnCount: Int,
    val rowCount: Int,
    @DimenRes
    val size: Int,
    @DimenRes
    val panelWidth: Int,
    @DimenRes
    val stampSize: Int,
    @DrawableRes
    val arrowImage: Int,
) {
    companion object {
        fun wideGuide(): PanelFlexibleLayoutGuide {
            return PanelFlexibleLayoutGuide(
                true, 3, 2,
                R.dimen.timestamp_button_width_wide, R.dimen.eeg_measure_panel_width_wide,
                R.dimen.eeg_measure_panel_stamp_width_wide, R.drawable.tab_arrow_open,
            )
        }

        fun narrowGuide(): PanelFlexibleLayoutGuide {
            return PanelFlexibleLayoutGuide(
                false, 1, 6,
                R.dimen.timestamp_button_width_narrow, R.dimen.eeg_measure_panel_width_narrow,
                R.dimen.eeg_measure_panel_stamp_width_narrow, R.drawable.tab_arrow_close,
            )
        }
    }
}