package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPagePpgThirdBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.adapter.ResultAnalysisPageSecondAdapter
import java.io.FileNotFoundException

class ResultPPGAnalysisPageThird : BaseFragment() {
    var mBinding: FragmentResultAnalysisPagePpgThirdBinding? = null
    var adapter: ResultAnalysisPageSecondAdapter? = null
    private var result: SummaryResultModel? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_ppg_third, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    fun initView() {
        if (result != null) {
            val histogramString = resources.getStringArray(R.array.select_histogram_result)
            val lang = CommonUtil.userLocale.language
            val name =  if (lang == "ko" || lang == "ja")  result?.data?.customer?.clientLastName +" "+ result?.data?.customer?.clientFirstName else   result?.data?.customer?.clientFirstName +" "+ result?.data?.customer?.clientLastName
            mBinding!!.summary3TextBox.text = String.format(histogramString[result!!.data!!.hrv!!.histogram.toInt() - 1], name)
            mBinding!!.summary3Text.text = requireContext().resources.getString(R.string.result_ppg_sub_second_title_2)

            try{
                Glide.with(requireContext()).load(result!!.data!!.hrv!!.histogramImage).diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true).into(mBinding!!.image2)
            }catch (e: FileNotFoundException){

            }
        }
    }

    fun menuBack(view: View?) {
        menuDown(requireContext())
    }

    fun addResult(model: SummaryResultModel?) {
        result = model
    }
}