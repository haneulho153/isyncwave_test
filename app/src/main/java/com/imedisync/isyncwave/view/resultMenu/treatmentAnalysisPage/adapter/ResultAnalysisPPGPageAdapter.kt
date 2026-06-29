package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppg.*
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppgAgency.ResultAgencyPPGAnalysisPageFirst
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppgAgency.ResultAgencyPPGAnalysisPageSecond
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppgAgency.ResultAgencyPPGAnalysisPageThird

class ResultAnalysisPPGPageAdapter : FragmentStateAdapter {
    var summaryResultModel = SummaryResultModel()
    var resultPPGAnalysisPageFirst: ResultPPGAnalysisPageFirst? = null
    var resultPPGAnalysisPageSecond: ResultPPGAnalysisPageSecond? = null
    var resultPPGAnalysisPageThird: ResultPPGAnalysisPageThird? = null
    var resultPPGAnalysisPageFourth: ResultPPGAnalysisPageFourth? = null
    var resultPPGAnalysisPageFifth: ResultPPGAnalysisPageFifth? = null
    var mResultAgencyPPGAnalysisPageFirst: ResultAgencyPPGAnalysisPageFirst? = null
    var mResultAgencyPPGAnalysisPageSecond: ResultAgencyPPGAnalysisPageSecond? = null
    var mResultAgencyPPGAnalysisPageThird: ResultAgencyPPGAnalysisPageThird? = null

    constructor(fragmentActivity: FragmentActivity?) : super(fragmentActivity!!) {}
    constructor(fragment: Fragment?, resultPPGAnalysisPageFirst: ResultPPGAnalysisPageFirst?,
                resultPPGAnalysisPageSecond: ResultPPGAnalysisPageSecond?, resultPPGAnalysisPageThird: ResultPPGAnalysisPageThird?,
                resultPPGAnalysisPageFourth: ResultPPGAnalysisPageFourth?, resultPPGAnalysisPageFifth: ResultPPGAnalysisPageFifth?) : super(fragment!!) {
        this.resultPPGAnalysisPageFirst = resultPPGAnalysisPageFirst
        this.resultPPGAnalysisPageSecond = resultPPGAnalysisPageSecond
        this.resultPPGAnalysisPageThird = resultPPGAnalysisPageThird
        this.resultPPGAnalysisPageFourth = resultPPGAnalysisPageFourth
        this.resultPPGAnalysisPageFifth = resultPPGAnalysisPageFifth
    }

    constructor(fragment: Fragment?, resultPPGAnalysisPageFirst: ResultAgencyPPGAnalysisPageFirst?,
                resultPPGAnalysisPageSecond: ResultAgencyPPGAnalysisPageSecond?, resultPPGAnalysisPageThird: ResultAgencyPPGAnalysisPageThird?) : super(fragment!!) {
        mResultAgencyPPGAnalysisPageFirst = resultPPGAnalysisPageFirst
        mResultAgencyPPGAnalysisPageSecond = resultPPGAnalysisPageSecond
        mResultAgencyPPGAnalysisPageThird = resultPPGAnalysisPageThird
    }

    override fun createFragment(position: Int): Fragment {
        return if (SharedPreferencesUtil.hrvReportType!!.contains(Constants.HRV_REPORT_TYPE_N1)) {  //서초
            if (position == 0) mResultAgencyPPGAnalysisPageFirst!! else if (position == 1) mResultAgencyPPGAnalysisPageSecond!! else if (position == 2) mResultAgencyPPGAnalysisPageThird!! else mResultAgencyPPGAnalysisPageThird!!
        } else if (SharedPreferencesUtil.hrvReportType!!.contains(Constants.HRV_REPORT_TYPE_P1)) {
            if (position == 0) resultPPGAnalysisPageFirst!! else if (position == 1) resultPPGAnalysisPageSecond!! else if (position == 2) resultPPGAnalysisPageThird!! else if (position == 3) resultPPGAnalysisPageFourth!! else if (position == 4) resultPPGAnalysisPageFifth!! else resultPPGAnalysisPageFifth!!
        } else {
            if (position == 0) resultPPGAnalysisPageFirst!! else if (position == 1) resultPPGAnalysisPageSecond!! else if (position == 2) resultPPGAnalysisPageThird!! else if (position == 3) resultPPGAnalysisPageFourth!! else if (position == 4) resultPPGAnalysisPageFifth!! else resultPPGAnalysisPageFifth!!
        }
    }

    fun setResultModel(resultModel: SummaryResultModel?) {
        summaryResultModel = resultModel!!
        if (SharedPreferencesUtil.hrvReportType!!.contains(Constants.HRV_REPORT_TYPE_N1)) {
            mResultAgencyPPGAnalysisPageFirst!!.addResult(resultModel)
            mResultAgencyPPGAnalysisPageSecond!!.addResult(resultModel)
            mResultAgencyPPGAnalysisPageThird!!.addResult(resultModel)
        } else if (SharedPreferencesUtil.hrvReportType!!.contains(Constants.HRV_REPORT_TYPE_P1)) {
            resultPPGAnalysisPageFirst!!.addResult(resultModel)
            resultPPGAnalysisPageSecond!!.addResult(resultModel)
            resultPPGAnalysisPageThird!!.addResult(resultModel)
            resultPPGAnalysisPageFourth!!.addResult(resultModel)
            resultPPGAnalysisPageFifth!!.addResult(resultModel)
        } else {
            resultPPGAnalysisPageFirst!!.addResult(resultModel)
            resultPPGAnalysisPageSecond!!.addResult(resultModel)
            resultPPGAnalysisPageThird!!.addResult(resultModel)
            resultPPGAnalysisPageFourth!!.addResult(resultModel)
            resultPPGAnalysisPageFifth!!.addResult(resultModel)
        }
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        if (summaryResultModel.data!!.hrv?.reportType!!.contains(Constants.HRV_REPORT_TYPE_N1)) {
            return 3
        } else if (summaryResultModel.data!!.hrv?.reportType!!.contains(Constants.HRV_REPORT_TYPE_P1)) {
            return 5
        }
        return 5
    }
}