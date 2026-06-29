package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.ppg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPagePpgFifthBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.adapter.ResultAnalysisPageSecondAdapter

class ResultPPGAnalysisPageFifth : BaseFragment() {
    var mBinding: FragmentResultAnalysisPagePpgFifthBinding? = null
    var adapter: ResultAnalysisPageSecondAdapter? = null
    private var result: SummaryResultModel? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_ppg_fifth, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    fun initView() {
        if (result != null) {
            val depressionString = resources.getStringArray(R.array.select_ppg_depression_result)
            val descriptionString = resources.getStringArray(R.array.select_ppg_depression_result_description)
            val depressionDrawable = resources.obtainTypedArray(R.array.select_ppg_depression_result_image)
            mBinding!!.depressionImgText.text = depressionString[result!!.data!!.hrv!!.depression.toInt() - 1]

            val lang = CommonUtil.userLocale.language
            if (result!!.data!!.customer!!.clientLastName.equals("") || result!!.data!!.customer!!.clientLastName.equals(null) ||  result!!.data!!.customer!!.clientFirstName.equals(null)) {
                mBinding!!.depressionText.text = String.format(requireContext().resources.getString(R.string.result_detail_text_ppg_third_page_patient_depression_title),
                        result!!.data!!.customer!!.clientName, depressionString[result!!.data!!.hrv!!.depression.toInt() - 1])
            } else if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                mBinding!!.depressionText.text = String.format(requireContext().resources.getString(R.string.result_detail_text_ppg_third_page_patient_depression_title),
                        result!!.data!!.customer!!.clientLastName + " " + result!!.data!!.customer!!.clientFirstName, depressionString[result!!.data!!.hrv!!.depression.toInt() - 1])
            } else {
                mBinding!!.depressionText.text = String.format(requireContext().resources.getString(R.string.result_detail_text_ppg_third_page_patient_depression_title),
                        result!!.data!!.customer!!.clientFirstName + " " + result!!.data!!.customer!!.clientLastName, depressionString[result!!.data!!.hrv!!.depression.toInt() - 1])
            }

            mBinding!!.depressionImg.setImageResource(depressionDrawable.getResourceId(result!!.data!!.hrv!!.depression.toInt() - 1, -1))
            mBinding!!.depressionDescription.text = descriptionString[result!!.data!!.hrv!!.depression.toInt() - 1]
            val anxietyString = resources.getStringArray(R.array.select_ppg_anxiety_result)
            val anxietyDescriptionString = resources.getStringArray(R.array.select_ppg_anxiety_result_description)
            val anxietyDrawable = resources.obtainTypedArray(R.array.select_ppg_anxiety_result_image)
            mBinding!!.anxietyImgText.text = anxietyString[result!!.data!!.hrv!!.anxiety.toInt() - 1]

            if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                mBinding!!.anxietyText.text = String.format(requireContext().resources.getString(R.string.result_detail_text_ppg_third_page_patient_anxiety_title),
                        result!!.data!!.customer!!.clientLastName+ " "+ result!!.data!!.customer!!.clientFirstName, anxietyString[result!!.data!!.hrv!!.anxiety.toInt() - 1])

            }else{
                mBinding!!.anxietyText.text = String.format(requireContext().resources.getString(R.string.result_detail_text_ppg_third_page_patient_anxiety_title),
                        result!!.data!!.customer!!.clientFirstName+ " "+ result!!.data!!.customer!!.clientLastName, anxietyString[result!!.data!!.hrv!!.anxiety.toInt() - 1])

            }

            mBinding!!.anxietyImg.setImageResource(anxietyDrawable.getResourceId(result!!.data!!.hrv!!.anxiety.toInt() - 1, -1))
            mBinding!!.anxietyDescription.text = anxietyDescriptionString[result!!.data!!.hrv!!.anxiety.toInt() - 1]
        }
    }

    fun menuBack(view: View?) {
        menuDown(requireContext())
    }

    fun addResult(model: SummaryResultModel?) {
        result = model
    }
}