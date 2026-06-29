package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.NetworkUtil
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageEegAlphawaveDevelopmentindicator00Binding
import com.imedisync.isyncwave.databinding.FragmentResultAnalysisPageEegFifthBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.adapter.ResultEEGAnalysisPageContentsFifthAdapter

/**
 * 알파파 발달 지표
 */
class ResultEEGAnalysisPage_alphaWaveDevelopmentIndicator_00 : BaseFragment() {
    var mBinding: FragmentResultAnalysisPageEegAlphawaveDevelopmentindicator00Binding? = null
    private var result: SummaryResultModel? = null
    var fourthAdapter : ResultEEGAnalysisPageContentsFifthAdapter? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_result_analysis_page_eeg_alphawave_developmentindicator_00, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {

        mBinding?.run {
            val ec_eo_ECModel = NetworkUtil.selectedECModel(result!!)

            ec_eo_ECModel?.alphaBandDevelopmentLineGraphImage?.let {
                Glide.with(context!!).load(it).into(imageViewBrainWave)
            }
            ec_eo_ECModel?.alphaBandDevelopmentBarGraphImage?.let {
                Glide.with(context!!).load(it).into(imageViewAlphaWaveGravity)
            }
            ec_eo_ECModel?.alphaBandDevelopment?.run {
                var stringResultType = 0//todo:사용 될 가능성이 있음.

                var float_Ec_alpha_proportion_percentile: Float? = ec_alpha_proportion_percentile?.toFloatOrNull()
                var float_Eo_alpha_proportion_percentile: Float? = eo_alpha_proportion_percentile?.toFloatOrNull()

                /**
                 * EC,EO 있을 경우
                 */
                if(float_Ec_alpha_proportion_percentile != null && float_Eo_alpha_proportion_percentile != null){

                    when {
                        float_Ec_alpha_proportion_percentile!! < 16 -> {
                            when {
                                float_Eo_alpha_proportion_percentile!! < 16 -> {
                                    stringResultType =1
                                    textViewResultTitle.text = getString(R.string.alpha_wave_indicator_title_case_01)
                                    textViewResultContents.text = getString(R.string.alpha_wave_indicator_case_01)

                                }
                                float_Eo_alpha_proportion_percentile!! <= 84 -> {
                                    stringResultType =2
                                    textViewResultTitle.text = getString(R.string.alpha_wave_indicator_title_case_02)
                                    textViewResultContents.text = getString(R.string.alpha_wave_indicator_case_02)
                                }
                                float_Eo_alpha_proportion_percentile!! < 100 -> {
                                    stringResultType =3
                                    textViewResultTitle.text = getString(R.string.alpha_wave_indicator_title_case_03)
                                    textViewResultContents.text = getString(R.string.alpha_wave_indicator_case_03)
                                }

                                else -> {}
                            }
                        }
                        float_Ec_alpha_proportion_percentile!! <= 84 -> {
                            when {
                                float_Eo_alpha_proportion_percentile!! < 16 -> {
                                    stringResultType =4
                                    textViewResultTitle.text = getString(R.string.alpha_wave_indicator_title_case_04)
                                    textViewResultContents.text = getString(R.string.alpha_wave_indicator_case_04)
                                }
                                float_Eo_alpha_proportion_percentile!! <= 84 -> {
                                    stringResultType =5
                                    textViewResultTitle.text = getString(R.string.alpha_wave_indicator_title_case_05)
                                    textViewResultContents.text = getString(R.string.alpha_wave_indicator_case_05)
                                }
                                float_Eo_alpha_proportion_percentile!! < 100 -> {
                                    stringResultType =6
                                    textViewResultTitle.text = getString(R.string.alpha_wave_indicator_title_case_06)
                                    textViewResultContents.text = getString(R.string.alpha_wave_indicator_case_06)
                                }
                                else -> {}
                            }
                        }
                        float_Ec_alpha_proportion_percentile!! < 100 -> {
                            when {
                                float_Eo_alpha_proportion_percentile!! < 16 -> {
                                    stringResultType =7
                                    textViewResultTitle.text = getString(R.string.alpha_wave_indicator_title_case_07)
                                    textViewResultContents.text = getString(R.string.alpha_wave_indicator_case_07)
                                }
                                float_Eo_alpha_proportion_percentile!! <= 84 -> {
                                    stringResultType =8
                                    textViewResultTitle.text = getString(R.string.alpha_wave_indicator_title_case_08)
                                    textViewResultContents.text = getString(R.string.alpha_wave_indicator_case_08)
                                }
                                float_Eo_alpha_proportion_percentile!! < 100 -> {
                                    stringResultType =9
                                    textViewResultTitle.text = getString(R.string.alpha_wave_indicator_title_case_09)
                                    textViewResultContents.text = getString(R.string.alpha_wave_indicator_case_09)
                                }
                                else -> {}
                            }
                        }

                        else -> {}
                    }


                }
                /**
                 * EC만 있을 경우
                 */
                else if(float_Eo_alpha_proportion_percentile == null ){//EC만 있을 경우

                    float_Ec_alpha_proportion_percentile?.let {
                        when {
                            it < 16 -> {
                                stringResultType =1
                                textViewResultTitle.text = getString(R.string.alpha_wave_indicator_ec_title_case_01)
                                textViewResultContents.text = getString(R.string.alpha_wave_indicator_ec_case_01)
                            }
                            it <= 84 -> {
                                stringResultType =4
                                textViewResultTitle.text = getString(R.string.alpha_wave_indicator_ec_title_case_02)
                                textViewResultContents.text = getString(R.string.alpha_wave_indicator_ec_case_02)
                            }
                            it < 100 -> {
                                stringResultType =7
                                textViewResultTitle.text = getString(R.string.alpha_wave_indicator_ec_title_case_03)
                                textViewResultContents.text = getString(R.string.alpha_wave_indicator_ec_case_03)
                            }
                            else -> {}
                        }
                    }

                }
                /**
                 * EO만 있을 경우
                 */
                else if(float_Ec_alpha_proportion_percentile == null ){//EO만 있을 경우

                    float_Eo_alpha_proportion_percentile?.let {
                        when {
                            it < 16 -> {
                                stringResultType =1
                                textViewResultTitle.text = getString(R.string.alpha_wave_indicator_eo_title_case_01)
                                textViewResultContents.text = getString(R.string.alpha_wave_indicator_eo_case_01)
                            }
                            it <= 84 -> {
                                stringResultType =2
                                textViewResultTitle.text = getString(R.string.alpha_wave_indicator_eo_title_case_02)
                                textViewResultContents.text = getString(R.string.alpha_wave_indicator_eo_case_02)

                            }
                            it < 100 -> {
                                stringResultType =3
                                textViewResultTitle.text = getString(R.string.alpha_wave_indicator_eo_title_case_03)
                                textViewResultContents.text = getString(R.string.alpha_wave_indicator_eo_case_03)
                            }
                            else -> {}
                        }
                    }
                } else {

                }
            }
        }

//        mBinding!!.leftScoreText.text = ec_eo_ECModel?.lobe?.Temporal_LH + " %ile"
//        mBinding!!.rightScoreText.text = ec_eo_ECModel?.lobe?.Temporal_RH + " %ile"
//
//        fourthAdapter = ResultEEGAnalysisPageContentsFifthAdapter(context)
//        mBinding!!.contentsRecyclerview.layoutManager = LinearLayoutManager(context)
//        mBinding!!.contentsRecyclerview.adapter = fourthAdapter
//        fourthAdapter!!.addItem(result!!)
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