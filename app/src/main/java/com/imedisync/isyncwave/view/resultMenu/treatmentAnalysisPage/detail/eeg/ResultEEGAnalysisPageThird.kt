package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg

import android.annotation.SuppressLint
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageEegThirdBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import java.io.FileNotFoundException

class ResultEEGAnalysisPageThird : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageEegThirdBinding? = null
    var result: SummaryResultModel? = null
    private val SUMMARY_NORMAL = 84
    private val SUMMARY_BAD = 16
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_eeg_third, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        try {
            mBinding!!.patientName.text = String.format(resources.getString(R.string.result_patient_name), result!!.data!!.customer!!.clientName)
            setData(result!!.data!!.ec!!.total!!.toDouble())
        }catch (e:Exception){
            e.printStackTrace()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {}
    override fun onStart() {
        super.onStart()
    }

    @SuppressLint("StringFormatInvalid")
    private fun setData(mResult: Double) {
        mBinding!!.total.text = result!!.data!!.ec!!.total
        try{
            Glide.with(requireContext()).load(result!!.data!!.ec!!.contourImage)
                    .listener(object : RequestListener<Drawable> {
                        override fun onResourceReady(resource: Drawable?, model: Any?, target: com.bumptech.glide.request.target.Target<Drawable>?, dataSource: com.bumptech.glide.load.DataSource?, isFirstResource: Boolean): Boolean {
                            mBinding!!.imageProgress.visibility = View.GONE
                            return false
                        }

                        override fun onLoadFailed(e: GlideException?, model: Any?, target: com.bumptech.glide.request.target.Target<Drawable>?, isFirstResource: Boolean): Boolean {
                            mBinding!!.imageProgress.visibility = View.GONE
                            return false
                        }
                    })
                    .diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true).into(mBinding!!.graphImg)
        }catch (e: Exception){

        }
        mBinding!!.summaryTitle.text = String.format(resources.getString(R.string.result_detail_analysis_text_title), "3")
        mBinding!!.patientName.visibility = View.VISIBLE
        mBinding!!.standardIndicatorsImg.visibility = View.GONE
        mBinding!!.patientName.text = String.format(resources.getString(R.string.result_detail_analysis_text_subinfo_01), result!!.data!!.ec!!.total)
        mBinding!!.summarySubTitle1.visibility = View.GONE
        if (mResult > SUMMARY_NORMAL) {
            mBinding!!.summarySubTitle.text = String.format(resources.getString(R.string.result_detail_analysis_score), result!!.data!!.ec!!.total, resources.getString(R.string.result_detail_analysis_score_high))
            //mBinding.summarySubTitle1.setText(getString(R.string.result_detail_analysis_score_high_s));
        } else {
            if (mResult >= SUMMARY_BAD) {
                mBinding!!.summarySubTitle.text = String.format(resources.getString(R.string.result_detail_analysis_score), result!!.data!!.ec!!.total, resources.getString(R.string.result_detail_analysis_score_normal))
                //mBinding.summarySubTitle1.setText(getString(R.string.result_detail_analysis_score_normal_s));
            } else {
                mBinding!!.summarySubTitle.text = String.format(resources.getString(R.string.result_detail_analysis_score), result!!.data!!.ec!!.total, resources.getString(R.string.result_detail_analysis_score_bad))
                //mBinding.summarySubTitle1.setText(getString(R.string.result_detail_analysis_score_bad_s));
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