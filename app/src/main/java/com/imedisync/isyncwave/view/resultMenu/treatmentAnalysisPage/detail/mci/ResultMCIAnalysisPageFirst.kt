package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.mci

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageMciFirstBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import java.io.FileNotFoundException

class ResultMCIAnalysisPageFirst : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageMciFirstBinding? = null
    private var result: SummaryResultModel? = null
    private var resultScore = 10.0
    private var resultLevel = 1
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_mci_first, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        try {
            Glide.with(requireContext()).load(result!!.data!!.mci!!.imagePath).diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true).into(mBinding!!.brainImg)
        }catch (e: FileNotFoundException){

        }

        //resultScore = result.getData().getMci().getProbability();
        val selectMciResult = resources.getStringArray(R.array.select_mci_result)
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

        if (result!!.data!!.customer!!.clientLastName.equals("") || result!!.data!!.customer!!.clientLastName.equals(null) ||  result!!.data!!.customer!!.clientFirstName.equals(null)) {
            mBinding!!.resultMCI01.text = String.format(resources.getString(R.string.result_detail_mci_result_title_01), result!!.data!!.customer!!.clientName, java.lang.Double.toString(resultScore))
        } else if (CommonUtil.userLocale.language == Constants.LANG_KO || CommonUtil.userLocale.language == Constants.LANG_JA) {
            mBinding!!.resultMCI01.text = String.format(resources.getString(R.string.result_detail_mci_result_title_01), result!!.data!!.customer!!.clientLastName+" "+result!!.data!!.customer!!.clientFirstName, java.lang.Double.toString(resultScore))
        } else {
            mBinding!!.resultMCI01.text = String.format(resources.getString(R.string.result_detail_mci_result_title_01),result!!.data!!.customer!!.clientFirstName+" "+result!!.data!!.customer!!.clientLastName, java.lang.Double.toString(resultScore))
        }

        if (resultLevel == 1) {
            mBinding!!.resultMCI02.text = String.format(resources.getString(R.string.result_detail_mci_result_title_02), " ~ 50%", selectMciResult[resultLevel - 1])
            mBinding!!.resultMCI03.visibility = View.GONE
        } else if (resultLevel == 2) {
            mBinding!!.resultMCI02.text = String.format(resources.getString(R.string.result_detail_mci_result_title_02), "50 ~ 60%", selectMciResult[resultLevel - 1])
            mBinding!!.resultMCI03.text = requireContext().getString(R.string.result_detail_mci_result_level_description_02)
        } else if (resultLevel == 3) {
            mBinding!!.resultMCI02.text = String.format(resources.getString(R.string.result_detail_mci_result_title_02), "60 ~ 70%", selectMciResult[resultLevel - 1])
            mBinding!!.resultMCI03.text = requireContext().getString(R.string.result_detail_mci_result_level_description_03)
        } else if (resultLevel == 4) {
            mBinding!!.resultMCI02.text = String.format(resources.getString(R.string.result_detail_mci_result_title_02), "70 ~ 85%", selectMciResult[resultLevel - 1])
            mBinding!!.resultMCI03.text = requireContext().getString(R.string.result_detail_mci_result_level_description_04)
        } else {
            mBinding!!.resultMCI02.text = String.format(resources.getString(R.string.result_detail_mci_result_title_02), "85% ~", selectMciResult[resultLevel - 1])
            mBinding!!.resultMCI03.text = requireContext().getString(R.string.result_detail_mci_result_level_description_04)
        }

        //}
    }

    fun addResult(model: SummaryResultModel) {
        result = model
        resultScore = model.data!!.mci!!.probability!!
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {}
    fun menuBack(view: View?) {
        menuDown(requireContext())
    }
}