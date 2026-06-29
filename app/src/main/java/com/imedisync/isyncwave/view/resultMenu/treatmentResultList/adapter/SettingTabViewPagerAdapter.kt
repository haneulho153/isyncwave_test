package com.imedisync.isyncwave.view.resultMenu.treatmentResultList.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.imedisync.isyncwave.view.resultMenu.localChartList.LocalChartListFragment
import com.imedisync.isyncwave.view.resultMenu.therapyResultList.SettingTherapyListFragment
import com.imedisync.isyncwave.view.resultMenu.treatmentEEGResultList.SettingResultEEGListFragment

class SettingTabViewPagerAdapter(fragmentActivity: Fragment): FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when(position) {
            0 -> SettingResultEEGListFragment()
            1 -> SettingTherapyListFragment()
            2 -> LocalChartListFragment()
            else -> SettingResultEEGListFragment()
        }
    }
}