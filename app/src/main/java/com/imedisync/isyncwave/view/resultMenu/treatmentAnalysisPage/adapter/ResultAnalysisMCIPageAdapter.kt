package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.mci.ResultMCIAnalysisPageFirst
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.mci.ResultMCIAnalysisPageSecond

class ResultAnalysisMCIPageAdapter : FragmentStateAdapter {
    var summaryResultModel = SummaryResultModel()
    var resultMCIAnalysisPageFirst: ResultMCIAnalysisPageFirst? = null
    var resultMCIAnalysisPageSecond: ResultMCIAnalysisPageSecond? = null

    constructor(fragmentActivity: FragmentActivity?) : super(fragmentActivity!!) {}
    constructor(fragment: Fragment?, resultMCIAnalysisPageFirst: ResultMCIAnalysisPageFirst?, resultMCIAnalysisPageSecond: ResultMCIAnalysisPageSecond?) : super(fragment!!) {
        this.resultMCIAnalysisPageFirst = resultMCIAnalysisPageFirst
        this.resultMCIAnalysisPageSecond = resultMCIAnalysisPageSecond
    }

    override fun createFragment(position: Int): Fragment {
        return if (position == 0) resultMCIAnalysisPageFirst!! else if (position == 1) resultMCIAnalysisPageSecond!! else resultMCIAnalysisPageSecond!!
    }

    fun setResultModel(resultModel: SummaryResultModel?) {
        resultModel?.let { resultMCIAnalysisPageFirst!!.addResult(it) }
        resultModel?.let { resultMCIAnalysisPageSecond!!.addResult(it) }
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return 2
    }
}