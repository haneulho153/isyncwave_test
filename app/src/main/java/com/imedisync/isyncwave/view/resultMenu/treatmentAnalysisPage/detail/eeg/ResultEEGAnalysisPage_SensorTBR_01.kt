package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg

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
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageEegSensorTbr01Binding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.adapter.ResultEEGAnalysisPageContentsFifthAdapter

/**
 * 전두엽 발달 지표(Sensor TBR) 01페이지
 */
class ResultEEGAnalysisPage_SensorTBR_01 : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageEegSensorTbr01Binding? = null
    private var result: SummaryResultModel? = null
    var fourthAdapter : ResultEEGAnalysisPageContentsFifthAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_eeg_sensor_tbr_01, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        mBinding?.run {
            val ec_eo_ECModel = NetworkUtil.selectedECModel(result!!)

            ec_eo_ECModel?.informationProcessingSpeed?.run {

                if(occipital_alpha_peak_freq != null){
                    ec_eo_ECModel?.informationProcessingSpeedGraphImage?.let {
                        Glide.with(context!!).load(it).into(imageViewGraph)
                    }


                    textViewAgeNormalRange.text = "${StringUtil.convertDecimal_0_0(percentile?:0)} %ile"
                    textViewSensorTbrCz.text = "${StringUtil.convertDecimal_0_0(occipital_alpha_peak_freq?:0)} Hz"
                }else{
                    ec_eo_ECModel?.informationProcessingSpeedGraphImage?.let {
                        Glide.with(context!!).load(it).into(imageViewGraph)
                    }

                    layoutAgeNormalRange.setBackgroundColor(0xFFE0E0E0.toInt())
                    textViewAgeNormalRange.text = "-"
                    textViewSensorTbrCz.text = "- Hz"
                    textViewSensorTbrCz.setTextColor(0xFFE0E0E0.toInt())
                }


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