package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.NetworkUtil
import com.imedisync.isyncwave.common.util.StringUtil
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageEegAgeOfBraindevelopmentBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.adapter.ResultEEGAnalysisPageContentsFifthAdapter

/**
 * AI 영역 뇌발달 나이
 */
class ResultEEGAnalysisPage_AgeOfBrainDevelopment : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageEegAgeOfBraindevelopmentBinding? = null
    private var result: SummaryResultModel? = null
    var fourthAdapter : ResultEEGAnalysisPageContentsFifthAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_eeg_age_of_braindevelopment, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {

        mBinding?.run {
            val ec_eo_ECModel = NetworkUtil.selectedECModel(result!!)

            ec_eo_ECModel?.brainAgeGraphImage?.let {
                Glide.with(context!!).load(it).into(imageViewAgeOfBrain)
            }

            //현재나이
            result?.data?.customer?.treatmentAge?.let{
                textViewCurrentAge.text = StringUtil.convertDecimal_0_0(it)

            }
            //ai 뇌 바달 나이 (평균)
            ec_eo_ECModel?.brainAge?.avg?.let{
                textViewCurrentAgeNormal.text = StringUtil.convertDecimal_0_0(it)
            }
            //뇌 발달 나이 평균보다 낮으면 빨강색으로 글자 변경.
            if(result?.data?.customer?.treatmentAge!! > ec_eo_ECModel?.brainAge?.avg!!){
                textViewSe.setTextColor(Color.RED)
                textViewBrainAgeNormal.setTextColor(Color.RED)
                textViewCurrentAgeNormal.setTextColor(Color.RED)
            }
        }
    }

    fun addResult(model: SummaryResultModel?) {
        result = model
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {}
    fun menuBack(view: View?) {
        menuDown(requireContext())
    }
}