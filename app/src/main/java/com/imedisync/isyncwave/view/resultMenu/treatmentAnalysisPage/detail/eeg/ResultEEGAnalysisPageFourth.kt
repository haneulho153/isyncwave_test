package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageEegFourthBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.adapter.ResultEEGAnalysisPageContentsFourthAdapter

class ResultEEGAnalysisPageFourth : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageEegFourthBinding? = null
    private var result: SummaryResultModel? = null
    var fourthAdapter: ResultEEGAnalysisPageContentsFourthAdapter? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_eeg_fourth, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        mBinding!!.leftScoreText.text = result?.data?.ec?.lobe?.Frontal_LH + " %ile"
        mBinding!!.rightScoreText.text = result?.data?.ec?.lobe?.Frontal_RH + " %ile"

        fourthAdapter = ResultEEGAnalysisPageContentsFourthAdapter(context)
        mBinding!!.contentsRecyclerview.layoutManager = LinearLayoutManager(context)
        mBinding!!.contentsRecyclerview.adapter = fourthAdapter
        fourthAdapter!!.addItem(result!!)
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