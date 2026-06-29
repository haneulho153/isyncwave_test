package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg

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
import com.bumptech.glide.request.target.Target
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageEegFirstBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import java.io.FileNotFoundException

class ResultEEGAnalysisPageFirst : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageEegFirstBinding? = null
    private var result: SummaryResultModel? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_eeg_first, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        mBinding?.run {
            mBinding!!.contents.text = getString(R.string.result_detail_info_text_normal)
            mBinding!!.summaryTitle.text = String.format(resources.getString(R.string.result_detail_text_title), 1)
            try{
                Glide.with(requireContext()).load(result!!.data!!.ec!!.threeDimensionImage)
                        .listener(object : RequestListener<Drawable> {
                            override fun onResourceReady(resource: Drawable?, model: Any?, target: com.bumptech.glide.request.target.Target<Drawable>?, dataSource: com.bumptech.glide.load.DataSource?, isFirstResource: Boolean): Boolean {
                                mBinding!!.imageProgress.visibility = View.GONE
                                return false
                            }

                            override fun onLoadFailed(e: GlideException?, model: Any?, target: Target<Drawable>?, isFirstResource: Boolean): Boolean {
                                mBinding!!.imageProgress.visibility = View.GONE
                                return false
                            }
                        })
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .skipMemoryCache(true).into(mBinding!!.brainImg)
            }catch (e: Exception){

            }
            if (CommonUtil.userLocale.language == Constants.LANG_KO) {
                mBinding!!.subTitle.setPadding(mBinding!!.subTitle.paddingLeft, CommonUtil.convertDpToPx(100f, requireContext()), mBinding!!.subTitle.paddingRight, mBinding!!.subTitle.paddingBottom)
            } else {
                mBinding!!.subTitle.setPadding(mBinding!!.subTitle.paddingLeft, CommonUtil.convertDpToPx(80f, requireContext()), mBinding!!.subTitle.paddingRight, mBinding!!.subTitle.paddingBottom)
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