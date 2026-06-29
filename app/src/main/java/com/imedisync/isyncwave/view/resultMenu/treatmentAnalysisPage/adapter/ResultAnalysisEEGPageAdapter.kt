package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.*
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eegAgency.ResultAgencyEEGAnalysisPageFirst
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eegAgency.ResultAgencyEEGAnalysisPageSecond

class ResultAnalysisEEGPageAdapter : FragmentStateAdapter {
    var summaryResultModel = SummaryResultModel()
    var resultAnalysisPageFirst: ResultEEGAnalysisPageFirst? = null
    var resultAnalysisPageSecond: ResultEEGAnalysisPageSecond? = null
    var resultAnalysisPageThird: ResultEEGAnalysisPageThird? = null
    var resultEEGAnalysisPageFourth: ResultEEGAnalysisPageFourth? = null
    var ResultEEGAnalysisPageFifth: ResultEEGAnalysisPageFifth? = null
    var ResultEEGAnalysisPageSixth: ResultEEGAnalysisPageSixth? = null
    var ResultEEGAnalysisPageSeventh: ResultEEGAnalysisPageSeventh? = null
    var resultAgencyEEGAnalysisPageFirst: ResultAgencyEEGAnalysisPageFirst? = null
    var resultAgencyEEGAnalysisPageSecond: ResultAgencyEEGAnalysisPageSecond? = null

    constructor(fragmentActivity: FragmentActivity?) : super(fragmentActivity!!) {}
    constructor(fragment: Fragment?, resultAnalysisPageFirst: ResultEEGAnalysisPageFirst?, resultAnalysisPageSecond: ResultEEGAnalysisPageSecond?,
                resultAnalysisPageThird: ResultEEGAnalysisPageThird?) : super(fragment!!) {
        this.resultAnalysisPageFirst = resultAnalysisPageFirst
        this.resultAnalysisPageSecond = resultAnalysisPageSecond
        this.resultAnalysisPageThird = resultAnalysisPageThird
    }

    constructor(fragment: Fragment?, resultAnalysisPageFirst: ResultEEGAnalysisPageFirst?, resultAnalysisPageSecond: ResultEEGAnalysisPageSecond?,
                resultAnalysisPageThird: ResultEEGAnalysisPageThird?, resultEEGAnalysisPageFourth: ResultEEGAnalysisPageFourth?,
                ResultEEGAnalysisPageFifth: ResultEEGAnalysisPageFifth?, ResultEEGAnalysisPageSixth: ResultEEGAnalysisPageSixth?,
                ResultEEGAnalysisPageSeventh: ResultEEGAnalysisPageSeventh?) : super(fragment!!) {
        this.resultAnalysisPageFirst = resultAnalysisPageFirst
        this.resultAnalysisPageSecond = resultAnalysisPageSecond
        this.resultAnalysisPageThird = resultAnalysisPageThird
        this.resultEEGAnalysisPageFourth = resultEEGAnalysisPageFourth
        this.ResultEEGAnalysisPageFifth = ResultEEGAnalysisPageFifth
        this.ResultEEGAnalysisPageSixth = ResultEEGAnalysisPageSixth
        this.ResultEEGAnalysisPageSeventh = ResultEEGAnalysisPageSeventh
    }

    constructor(fragment: Fragment?, resultAgencyEEGAnalysisPageFirst: ResultAgencyEEGAnalysisPageFirst?,
                resultAgencyEEGAnalysisPageSecond: ResultAgencyEEGAnalysisPageSecond?) : super(fragment!!) {
        this.resultAgencyEEGAnalysisPageFirst = resultAgencyEEGAnalysisPageFirst
        this.resultAgencyEEGAnalysisPageSecond = resultAgencyEEGAnalysisPageSecond
    }

    override fun createFragment(position: Int): Fragment {
        return if (SharedPreferencesUtil.reportType!!.contains(Constants.REPORT_TYPE_N1)) {
            if (position == 0) resultAgencyEEGAnalysisPageFirst!! else if (position == 1) resultAgencyEEGAnalysisPageSecond!! else resultAgencyEEGAnalysisPageSecond!!
        } else if (SharedPreferencesUtil.reportType!!.contains(Constants.REPORT_TYPE_P1)) {
            if (position == 0) resultAnalysisPageFirst!! else if (position == 1) resultAnalysisPageSecond!! else if (position == 2) resultAnalysisPageThird!! else resultAnalysisPageFirst!!
        } else if (SharedPreferencesUtil.reportType!!.contains(Constants.REPORT_TYPE_P2)) {
            if (position == 0) resultAnalysisPageFirst!! else if (position == 1) resultAnalysisPageSecond!! else if (position == 2) resultAnalysisPageThird!! else if (position == 3) resultEEGAnalysisPageFourth!! else if (position == 4) ResultEEGAnalysisPageFifth!! else if (position == 5) ResultEEGAnalysisPageSixth!! else if (position == 6) ResultEEGAnalysisPageSeventh!! else ResultEEGAnalysisPageSeventh!!
        } else {
            if (position == 0) resultAnalysisPageFirst!! else if (position == 1) resultAnalysisPageSecond!! else if (position == 2) resultAnalysisPageThird!! else if (position == 3) resultEEGAnalysisPageFourth!! else if (position == 4) ResultEEGAnalysisPageFifth!! else if (position == 5) ResultEEGAnalysisPageSixth!! else if (position == 6) ResultEEGAnalysisPageSeventh!! else ResultEEGAnalysisPageSeventh!!
        }
    }

    fun setResultModel(resultModel: SummaryResultModel?) {
        if (SharedPreferencesUtil.reportType!!.contains(Constants.REPORT_TYPE_N1)) {
            resultAgencyEEGAnalysisPageFirst!!.addResult(resultModel)
            resultAgencyEEGAnalysisPageSecond!!.addResult(resultModel)
        } else if (SharedPreferencesUtil.reportType!!.contains(Constants.REPORT_TYPE_P1)) {
            resultAnalysisPageFirst!!.addResult(resultModel)
            resultAnalysisPageSecond!!.addResult(resultModel)
            resultAnalysisPageThird!!.addResult(resultModel)
        } else if (SharedPreferencesUtil.reportType!!.contains(Constants.REPORT_TYPE_P2)) {
            resultAnalysisPageFirst!!.addResult(resultModel)
            resultAnalysisPageSecond!!.addResult(resultModel)
            resultAnalysisPageThird!!.addResult(resultModel)
            resultEEGAnalysisPageFourth!!.addResult(resultModel)
            ResultEEGAnalysisPageFifth!!.addResult(resultModel)
            ResultEEGAnalysisPageSixth!!.addResult(resultModel)
            ResultEEGAnalysisPageSeventh!!.addResult(resultModel)
        } else {
            resultAnalysisPageFirst!!.addResult(resultModel)
            resultAnalysisPageSecond!!.addResult(resultModel)
            resultAnalysisPageThird!!.addResult(resultModel)
            resultEEGAnalysisPageFourth!!.addResult(resultModel)
            ResultEEGAnalysisPageFifth!!.addResult(resultModel)
            ResultEEGAnalysisPageSixth!!.addResult(resultModel)
            ResultEEGAnalysisPageSeventh!!.addResult(resultModel)
        }
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return if (SharedPreferencesUtil.reportType!!.contains(Constants.REPORT_TYPE_N1)) {
            2
        } else if (SharedPreferencesUtil.reportType!!.contains(Constants.REPORT_TYPE_P1)) {
            3
        } else if (SharedPreferencesUtil.reportType!!.contains(Constants.REPORT_TYPE_P2)) {
            7
        } else {
            7
        }
    }
}