package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppgAgency

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageAgencyPpgFirstBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import java.io.FileNotFoundException

class ResultAgencyPPGAnalysisPageFirst : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageAgencyPpgFirstBinding? = null
    private var result: SummaryResultModel? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_agency_ppg_first, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        if (result != null) {
            try{
                Glide.with(requireContext()).load(result!!.data!!.hrv!!.circularImage).diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true).into(mBinding!!.graphImage2)
            }catch (e: FileNotFoundException){

            }
            mBinding!!.ppgSubTitle.text = String.format(requireContext().resources.getString(R.string.result_detail_text_ppg_first_page_sub_title), result!!.data!!.customer!!.clientName)
            mBinding!!.ppgDescriptionText.text = result!!.data!!.hrv!!.balanceOpinion
        }
    }

    override fun onStart() {
        super.onStart()
    }

    fun addResult(model: SummaryResultModel?) {
        result = model
    }

    fun menuBack(view: View?) {
        menuDown(requireContext())
    }
}