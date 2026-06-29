package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageEegSecondBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.adapter.ResultAnalysisPageSecondAdapter

class ResultEEGAnalysisPageSecond : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageEegSecondBinding? = null
    var adapter: ResultAnalysisPageSecondAdapter? = null
    private var result: SummaryResultModel? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_eeg_second, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    fun initView() {
        mBinding!!.summaryTitle.text = String.format(resources.getString(R.string.result_detail_text_title), 2)
        adapter = ResultAnalysisPageSecondAdapter(context, result)
        mBinding!!.recyclerView.layoutManager = LinearLayoutManager(context)
        mBinding!!.recyclerView.adapter = adapter

    }

    fun addResult(model: SummaryResultModel?) {
        result = model
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        CommonUtil.captureView(view);
    }

    fun menuBack(view: View?) {
        menuDown(requireContext())
    }
}