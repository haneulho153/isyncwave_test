package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppgAgency

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageAgencyPpgSecondBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.adapter.ResultAnalysisPageSecondAdapter

class ResultAgencyPPGAnalysisPageSecond : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageAgencyPpgSecondBinding? = null
    var adapter: ResultAnalysisPageSecondAdapter? = null
    private var result: SummaryResultModel? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_agency_ppg_second, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    fun initView() {
        if (result != null) {
            val gasTitle = resources.getStringArray(R.array.select_ppg_anxiety_gas_title)
            val gasDescription = resources.getStringArray(R.array.select_ppg_anxiety_agency_gas_description)
            val lang = CommonUtil.userLocale.language
            val gasDrawable = if (lang == "ko") resources.obtainTypedArray(R.array.select_ppg_anxiety_gas_image) else if (lang == "ja") resources.obtainTypedArray(R.array.select_ppg_anxiety_gas_image_ja) else resources.obtainTypedArray(R.array.select_ppg_anxiety_gas_image_en)


            mBinding!!.gasTitle.text = gasTitle[result!!.data!!.hrv!!.phase.toInt() - 1]
            mBinding!!.gasDescription.text = gasDescription[result!!.data!!.hrv!!.phase.toInt() - 1]
            mBinding!!.depressionImg.setImageResource(gasDrawable.getResourceId(result!!.data!!.hrv!!.phase.toInt() - 1, 0))
            when (result!!.data!!.hrv!!.phase.toInt()) {
                1 -> mBinding!!.status01.visibility = View.VISIBLE
                2 -> mBinding!!.status02.visibility = View.VISIBLE
                3 -> mBinding!!.status03.visibility = View.VISIBLE
                4 -> mBinding!!.status04.visibility = View.VISIBLE
                5 -> mBinding!!.status05.visibility = View.VISIBLE
            }
        }
    }

    fun addResult(model: SummaryResultModel?) {
        result = model
    }

    fun menuBack(view: View?) {
        menuDown(requireContext())
    }
}