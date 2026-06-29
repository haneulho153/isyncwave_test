package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppg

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
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPagePpgSecondBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.adapter.ResultAnalysisPageSecondAdapter
import java.io.FileNotFoundException

class ResultPPGAnalysisPageSecond : BaseFragment() {
    var mBinding: FragmentResultAnalysisPagePpgSecondBinding? = null
    var adapter: ResultAnalysisPageSecondAdapter? = null
    private var result: SummaryResultModel? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_ppg_second, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    fun initView() {
        if (result != null) {
            val contourString = resources.getStringArray(R.array.select_contour_result)
            result ?: return
            val name =  if (CommonUtil.userLocale.language.contains("ko") || CommonUtil.userLocale.language.contains("ja"))  result?.data?.customer?.clientLastName +" "+ result?.data?.customer?.clientFirstName else   result?.data?.customer?.clientFirstName +" "+ result?.data?.customer?.clientLastName
            mBinding!!.summary2TextBox.text = String.format(requireContext().resources.getString(R.string.result_ppg_case_contour_title), name) +" "+contourString[result!!.data!!.hrv!!.contour.toInt() - 1]
            try{
                Glide.with(requireContext()).load(result!!.data!!.hrv!!.contourImage)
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
                        .diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true).into(mBinding!!.image1)
            }catch (e: FileNotFoundException){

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