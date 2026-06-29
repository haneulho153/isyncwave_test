package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.NetworkUtil
import com.imedisync.isyncwave.common.util.StringUtil
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageEegBrainBalanceBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.adapter.ResultEEGAnalysisPageContentsFifthAdapter

/**
 * 뇌 밸런스(Brain network)
 */
class ResultEEGAnalysisPage_brainBalance : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageEegBrainBalanceBinding? = null
    private var result: SummaryResultModel? = null
    var fourthAdapter : ResultEEGAnalysisPageContentsFifthAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_eeg_brain_balance, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        mBinding?.run {
            val ec_eo_ECModel = NetworkUtil.selectedECModel(result!!)

            ec_eo_ECModel?.brainBalance3dImage?.let {
                Glide.with(context!!).load(it).into(imageViewBrainBalance3dImage)
            }
            ec_eo_ECModel?.brainBalanceImage?.let {
                Glide.with(context!!).load(it).into(imageViewBrainBalanceImage)
            }
            ec_eo_ECModel?.brainBalance?.run {
                var stringLHRH = ""
                if(LH >= 50 &&  RH >= 50){
                    stringLHRH = getString(R.string.type_lhrh_00)
                }else if (LH >= 50 &&  RH < 50) {
                    stringLHRH = getString(R.string.type_lhrh_01)
                }else if (LH < 50 &&  RH >= 50) {
                    stringLHRH = getString(R.string.type_lhrh_02)
                } else {
                    stringLHRH = getString(R.string.type_lhrh_03)
                }

                textViewAnalysisResults.text =  String.format(getString(R.string.type_lhrh_result_contents),
                            LH,RH
                    ,stringLHRH)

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