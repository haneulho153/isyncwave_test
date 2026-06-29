package com.imedisync.isyncwave.view.resultMenu.treatmentResultList

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.util.CommonUtil

import com.imedisync.isyncwave.databinding.FragmentSettingResultListBinding
import com.imedisync.isyncwave.view.resultMenu.treatmentResultList.adapter.SettingTabViewPagerAdapter

/**
 * 결과관리 화면.
 */
class SettingResultListFragment : BaseFragment(), ObserverListener {
    private var binding: FragmentSettingResultListBinding? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_setting_result_list, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)

        //맨위 타이틀 바
        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.setting_result_list_title), null)
        binding!!.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_patient_setting_title))
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)


        //viewPage
        binding!!.viewPager.adapter = SettingTabViewPagerAdapter(this)
        binding!!.viewPager.offscreenPageLimit = 1
        binding!!.viewPager.isUserInputEnabled = false

        //tablayout
        val tabTextList = listOf(getString(R.string.result_menu_analysis),getString(R.string.result_menu_led_care),getString(R.string.result_menu_measure))
        TabLayoutMediator(binding!!.tabLayout, binding!!.viewPager, true, false)
        { tab,pos ->
            tab.text = tabTextList[pos]
        }.attach()

        binding!!.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener{
            override fun onTabSelected(tab: TabLayout.Tab?) {
                binding!!.viewPager.currentItem = tab?.position!!
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {

            }

            override fun onTabReselected(tab: TabLayout.Tab?) {

            }
        })
        setTabItemMargin(binding!!.tabLayout)
    }



    override fun onDestroy() {
        super.onDestroy()
        if (publisher != null) publisher!!.delete(this)
    }

    override fun onResume() {
        super.onResume()
        Log.d("SettingResult", "onResume")
    }

    override fun update(objects: Array<Any>) {

    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = publisherListener
        publisher!!.add(this)
    }

    /**
     * tab 제목 설정.
     */
    private fun setTabItemMargin(tabLayout: TabLayout, marginEnd: Int = 20) {
        for (i in 0 until 3) {
            val tabs = tabLayout.getChildAt(0) as ViewGroup
            val layout = (tabLayout.getChildAt(0) as LinearLayout).getChildAt(i) as LinearLayout
            val layoutParams = layout.layoutParams as LinearLayout.LayoutParams
            layoutParams.width = CommonUtil.dpToPx(requireContext(), 220f).toInt()

            layout.layoutParams = layoutParams

            for (i in 0 until tabs.childCount) {
                val tab = tabs.getChildAt(i)
                val tabView : View = tabLayout.getTabAt(i)!!.view
                tabView.setPadding(50,0,50,0)
                val lp = tab.layoutParams as LinearLayout.LayoutParams
                lp.marginEnd = marginEnd
                tab.layoutParams = lp
                tabLayout.requestLayout()
            }
        }


    }


    companion object {
        fun newInstance(): SettingResultListFragment {
            val fragment = SettingResultListFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}