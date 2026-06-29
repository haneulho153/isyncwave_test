package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.ListItemResultSecondAdapterBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.adapter.ResultAnalysisPageSecondAdapter.ResultAnalysisPageSecondHolder

class ResultAnalysisPageSecondAdapter : RecyclerView.Adapter<ResultAnalysisPageSecondHolder> {
    private var mContext: Context? = null
    private var resultModel: SummaryResultModel? = null
    private val SUMMARY_NORMAL = 85
    private val SUMMARY_BAD = 17

    constructor(context: Context?) {
        mContext = context
    }

    constructor(context: Context?, model: SummaryResultModel?) {
        mContext = context
        resultModel = model
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): ResultAnalysisPageSecondHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_result_second_adapter, parent, false)
        return ResultAnalysisPageSecondHolder(view)
    }

    override fun onBindViewHolder(holder: ResultAnalysisPageSecondHolder, position: Int) {

        val ec_eo_ECModel = resultModel!!.data!!.ec?:resultModel!!.data!!.eo

        if (position == 0) {
            holder.mBinding!!.brainTitle.setText(R.string.result_detail_third_title_brain_frontal_lobe)
            val lang = CommonUtil.userLocale.language
            if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                holder.mBinding!!.brainTitleEnglish.visibility = View.VISIBLE
                holder.mBinding!!.brainTitleEnglish.setText(R.string.result_detail_third_title_brain_frontal_lobe_english)
            } else {
                holder.mBinding!!.brainTitleEnglish.visibility = View.GONE
            }
            holder.mBinding!!.explain.setText(R.string.result_detail_third_title_brain_ex)
            holder.mBinding!!.leftBrainScore.text = ec_eo_ECModel!!.lobe!!.Frontal_LH + " %ile"
            holder.mBinding!!.rightBrainScore.text = ec_eo_ECModel!!.lobe!!.Frontal_RH + " %ile"
            setBackground(holder.mBinding!!.scoreLeftImg, ec_eo_ECModel!!.lobe!!.Frontal_LH!!.toDouble())
            setBackground(holder.mBinding!!.scoreRightImg, ec_eo_ECModel!!.lobe!!.Frontal_RH!!.toDouble())
        } else if (position == 1) {
            holder.mBinding!!.brainTitle.setText(R.string.result_detail_third_title_function_temporia_lobe)
            val lang = CommonUtil.userLocale.language
            if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                holder.mBinding!!.brainTitleEnglish.visibility = View.VISIBLE
                holder.mBinding!!.brainTitleEnglish.setText(R.string.result_detail_third_title_function_temporia_lobe_english)
            } else {
                holder.mBinding!!.brainTitleEnglish.visibility = View.GONE
            }
            holder.mBinding!!.explain.setText(R.string.result_detail_third_title_function_ex)
            holder.mBinding!!.leftBrainScore.text = ec_eo_ECModel!!.lobe!!.Temporal_LH + " %ile"
            holder.mBinding!!.rightBrainScore.text = ec_eo_ECModel!!.lobe!!.Temporal_RH + " %ile"
            setBackground(holder.mBinding!!.scoreLeftImg, ec_eo_ECModel!!.lobe!!.Temporal_LH!!.toDouble())
            setBackground(holder.mBinding!!.scoreRightImg, ec_eo_ECModel!!.lobe!!.Temporal_RH!!.toDouble())
        } else if (position == 2) {
            holder.mBinding!!.brainTitle.setText(R.string.result_detail_third_title_parietal_lobe)
            if (CommonUtil.userLocale.language == Constants.LANG_KO) {
                holder.mBinding!!.brainTitleEnglish.visibility = View.VISIBLE
                holder.mBinding!!.brainTitleEnglish.setText(R.string.result_detail_third_title_parietal_lobe_english)
            } else {
                holder.mBinding!!.brainTitleEnglish.visibility = View.GONE
            }
            holder.mBinding!!.explain.setText(R.string.result_detail_third_title_parietal_ex)
            holder.mBinding!!.leftBrainScore.text = ec_eo_ECModel!!.lobe!!.Parietal_LH + " %ile"
            holder.mBinding!!.rightBrainScore.text = ec_eo_ECModel!!.lobe!!.Parietal_RH + " %ile"
            setBackground(holder.mBinding!!.scoreLeftImg, ec_eo_ECModel!!.lobe!!.Parietal_LH!!.toDouble())
            setBackground(holder.mBinding!!.scoreRightImg, ec_eo_ECModel!!.lobe!!.Parietal_RH!!.toDouble())
        } else if (position == 3) {
            holder.mBinding!!.brainTitle.setText(R.string.result_detail_third_title_occipital_lobe)
            if (CommonUtil.userLocale.language == Constants.LANG_KO) {
                holder.mBinding!!.brainTitleEnglish.visibility = View.VISIBLE
                holder.mBinding!!.brainTitleEnglish.setText(R.string.result_detail_third_title_occipital_lobe_english)
            } else {
                holder.mBinding!!.brainTitleEnglish.visibility = View.GONE
            }
            holder.mBinding!!.explain.setText(R.string.result_detail_third_title_occipital_ex)
            holder.mBinding!!.leftBrainScore.text = ec_eo_ECModel!!.lobe!!.Occipital_LH + " %ile"
            holder.mBinding!!.rightBrainScore.text = ec_eo_ECModel!!.lobe!!.Occipital_RH + " %ile"
            setBackground(holder.mBinding!!.scoreLeftImg, ec_eo_ECModel!!.lobe!!.Occipital_LH!!.toDouble())
            setBackground(holder.mBinding!!.scoreRightImg, ec_eo_ECModel!!.lobe!!.Occipital_RH!!.toDouble())
        }
    }

    fun setBackground(view: TextView, score: Double) {
        if (score >= SUMMARY_NORMAL) {
            view.background = ContextCompat.getDrawable(mContext!!, R.drawable.result_good_button)
            view.text = mContext!!.getString(R.string.result_detail_second_high)
        } else {
            if (score >= SUMMARY_BAD) {
                view.background = ContextCompat.getDrawable(mContext!!, R.drawable.result_usually_button)
                view.text = mContext!!.getString(R.string.result_detail_second_balance)
            } else {
                view.background = ContextCompat.getDrawable(mContext!!, R.drawable.result_bad_button)
                view.text = mContext!!.getString(R.string.result_detail_second_row)
            }
        }
    }

    override fun getItemCount(): Int {
        return 4
        //return mProfileModelList.size();
    }

    fun clear() {
        notifyDataSetChanged()
    }

    inner class ResultAnalysisPageSecondHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListItemResultSecondAdapterBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }
}