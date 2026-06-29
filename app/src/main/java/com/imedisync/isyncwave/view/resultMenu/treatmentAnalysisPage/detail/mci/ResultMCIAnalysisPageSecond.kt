package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.mci

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageMciSecondBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown

class ResultMCIAnalysisPageSecond : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageMciSecondBinding? = null
    var result: SummaryResultModel? = null
    private var resultScore = 10.0
    private var resultLevel = 1
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_mci_second, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        if (result!!.data!!.mci != null) {
            resultScore = result!!.data!!.mci!!.probability!!
        }
        mBinding!!.contents02.text = String.format(resources.getString(R.string.result_detail_mci_result_title_01), result!!.data!!.customer!!.clientName, java.lang.Double.toString(resultScore))
        resultLevel = if (resultScore < 50) {
            1
        } else if (resultScore > 50 && resultScore < 60) {
            2
        } else if (resultScore > 60 && resultScore < 70) {
            3
        } else if (resultScore > 70 && resultScore < 85) {
            4
        } else {
            5
        }
        setData()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {}
    override fun onStart() {
        super.onStart()
    }

    @SuppressLint("StringFormatInvalid")
    private fun setData() {
        val selectMciResult = resources.getStringArray(R.array.select_mci_result)

        when (resultLevel) {
            1 -> {
                mBinding!!.contents02.text = String.format(resources.getString(R.string.result_detail_mci_result_title_02), " ~ 50%", selectMciResult[resultLevel - 1])
                mBinding!!.level01.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.color_ccdbe2ed))
                mBinding!!.mciLine0102.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.color_ccdbe2ed)) }
            2 -> {
                mBinding!!.contents02.text = String.format(resources.getString(R.string.result_detail_mci_result_title_02), "50 ~ 60%", selectMciResult[resultLevel - 1])
                mBinding!!.level02.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.color_ccdbe2ed))
                mBinding!!.mciLine0202.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.color_ccdbe2ed))
            }
            3 -> {
                mBinding!!.contents02.text = String.format(resources.getString(R.string.result_detail_mci_result_title_02), "60 ~ 70%", selectMciResult[resultLevel - 1])
                mBinding!!.level03.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.color_ccdbe2ed))
                mBinding!!.mciLine0302.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.color_ccdbe2ed))
            }
            4 -> {
                mBinding!!.contents02.text = String.format(resources.getString(R.string.result_detail_mci_result_title_02), "70 ~ 80%", selectMciResult[resultLevel - 1])
                mBinding!!.level04.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.color_ccdbe2ed))
                mBinding!!.mciLine0402.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.color_ccdbe2ed))
            }
            5 -> {
                mBinding!!.contents02.text = String.format(resources.getString(R.string.result_detail_mci_result_title_02), "85% ~", selectMciResult[resultLevel - 1])
                mBinding!!.level05.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.color_ccdbe2ed))
                mBinding!!.mciLine0502.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.color_ccdbe2ed))
            }
        }
    }

    fun addResult(model: SummaryResultModel) {
        result = model
        resultScore = model.data!!.mci!!.probability!!
    }

    fun menuBack(view: View?) {
        menuDown(requireContext())
    }
}