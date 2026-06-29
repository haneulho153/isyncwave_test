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
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageEegSensorTbr00Binding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown

/**
 * 전두엽 발달 지표(Sensor TBR) 00페이지
 */
class ResultEEGAnalysisPage_SensorTBR_00 : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageEegSensorTbr00Binding? = null
    private var result: SummaryResultModel? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_eeg_sensor_tbr_00, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        mBinding?.run {
            val ec_eo_ECModel = NetworkUtil.selectedECModel(result!!)

            ec_eo_ECModel?.frontalLobeDevelopmentGraph_image?.let {
                Glide.with(context!!).load(it).into(imageViewGraph)
            }
            ec_eo_ECModel?.frontalLobeDevelopment?.run {

                textViewAgeNormalRange.text = "${StringUtil.convertDecimal_0_0(percentile)} %ile"
                textViewSensorTbrCz.text = "${StringUtil.convertDecimal_0_0(sensor_tbr_cz)}"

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