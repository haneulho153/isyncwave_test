package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.adapter.FragmentViewHolder
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.*
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eegAgency.ResultAgencyEEGAnalysisPageFirst
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eegAgency.ResultAgencyEEGAnalysisPageSecond

/**
 * 소아청소년 추가 adapter
 */
class ResultAnalysisEEG_addChildPageAdapter : FragmentStateAdapter {

    var itemList : List<Fragment> = emptyList<Fragment>()
    var resultModel : SummaryResultModel? = null

    constructor(fragment: Fragment? ,itemList : ArrayList<Fragment>, resultModel : SummaryResultModel) : super(fragment!!) {
        this.itemList = itemList
        this.resultModel = resultModel
    }

    override fun createFragment(position: Int): Fragment {
        var itemFragment = itemList[position]

        when(itemFragment){
            is ResultEEGAnalysisPage_SensorTBR_00 ->{
                itemFragment.addResult(resultModel)
            }
            is ResultEEGAnalysisPage_SensorTBR_01 ->{
                itemFragment.addResult(resultModel)
            }
            is ResultEEGAnalysisPage_alphaWaveDevelopmentIndicator_00 ->{
                itemFragment.addResult(resultModel)
            }
            is ResultEEGAnalysisPage_AgeOfBrainDevelopment ->{
                itemFragment.addResult(resultModel)
            }
            is ResultEEGAnalysisPage_brainBalance ->{
                itemFragment.addResult(resultModel)
            }
            is ResultEEGAnalysisPageFirst ->{
                itemFragment.addResult(resultModel)
            }
            is ResultEEGAnalysisPageSecond ->{
                itemFragment.addResult(resultModel)
            }
            is ResultEEGAnalysisPageThird ->{
                itemFragment.addResult(resultModel)
            }
            is ResultEEGAnalysisPageFourth ->{
                itemFragment.addResult(resultModel)
            }
            is ResultEEGAnalysisPageFifth ->{
                itemFragment.addResult(resultModel)
            }
            is ResultEEGAnalysisPageSixth ->{
                itemFragment.addResult(resultModel)
            }
            is ResultEEGAnalysisPageSeventh ->{
                itemFragment.addResult(resultModel)
            }
        }

        return itemFragment
    }

    override fun getItemCount(): Int {
        return itemList.size
    }



}