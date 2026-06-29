package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eegAgency

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageAgencyEegSecondBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import java.io.FileNotFoundException

class ResultAgencyEEGAnalysisPageSecond : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageAgencyEegSecondBinding? = null
    var result: SummaryResultModel? = null
    private val SUMMARY_NORMAL = 84
    private val SUMMARY_BAD = 16
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_agency_eeg_second, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        mBinding!!.patientName.text = String.format(resources.getString(R.string.result_patient_name), result!!.data!!.customer!!.clientName)
        setData(result!!.data!!.ec!!.total!!.toDouble())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {}
    override fun onStart() {
        super.onStart()
    }

    @SuppressLint("StringFormatInvalid")
    private fun setData(mResult: Double) {
        mBinding!!.total.text = result!!.data!!.ec!!.total
        try{
            Glide.with(requireContext()).load(result!!.data!!.ec!!.contourImage).diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true).into(mBinding!!.graphImg)
        }catch (e: FileNotFoundException){

        }
        mBinding!!.summaryTitle.text = String.format(resources.getString(R.string.result_detail_analysis_text_title), "2")
        mBinding!!.patientName.visibility = View.GONE
        val gasDrawable = if (CommonUtil.userLocale.language == "ko") R.drawable.summary_standard_img else R.drawable.summary_standard_img_eng
        mBinding!!.standardIndicatorsImg.background = ContextCompat.getDrawable(
            requireContext(), gasDrawable)

        if (mResult > SUMMARY_NORMAL) {
            mBinding!!.summarySubTitle.text = String.format(resources.getString(R.string.result_detail_analysis_score_2), result!!.data!!.ec!!.total, resources.getString(R.string.result_detail_analysis_score_high))
        } else {
            if (mResult >= SUMMARY_BAD) {
                mBinding!!.summarySubTitle.text = String.format(resources.getString(R.string.result_detail_analysis_score_2), result!!.data!!.ec!!.total, resources.getString(R.string.result_detail_analysis_score_normal))
            } else {
                mBinding!!.summarySubTitle.text = String.format(resources.getString(R.string.result_detail_analysis_score_2), result!!.data!!.ec!!.total, resources.getString(R.string.result_detail_analysis_score_bad))
            }
        }
    }

    fun addResult(model: SummaryResultModel?) {
        result = model
    }

    fun menuBack(view: View?) {
        menuDown(requireContext())
    }
}