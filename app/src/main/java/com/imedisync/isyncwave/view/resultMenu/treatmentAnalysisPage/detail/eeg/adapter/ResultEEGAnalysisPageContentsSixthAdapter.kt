package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.adapter

import android.content.Context
import android.text.SpannableString
import android.text.style.LeadingMarginSpan
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.ListItemResultPageContentsAdapterSixthBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel

class ResultEEGAnalysisPageContentsSixthAdapter() : RecyclerView.Adapter<ResultEEGAnalysisPageContentsSixthAdapter.BaseViewHolder<*>>() {
    private var mContext: Context? = null
    private var resultModel: SummaryResultModel? = null

    companion object {
        private const val TYPE_ONE = 0
    }

    constructor(context: Context?) : this() {
        mContext = context
    }

    fun addItem(model :SummaryResultModel){
        resultModel = model
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (position) {
            0, 1, 2, 3, 4, 5-> TYPE_ONE
            else -> throw IllegalArgumentException("Invalid type of data " + position)
        }
    }

    abstract class BaseViewHolder<T>(itemView: View) : RecyclerView.ViewHolder(itemView) {
        abstract fun bind(item: Int)
    }


    override fun onCreateViewHolder(parent: ViewGroup, type: Int): BaseViewHolder<*> {
        return when (type) {
            TYPE_ONE -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_result_page_contents_adapter_sixth, parent, false)
                ResultAnalysisPageContentsHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_result_page_contents_adapter_sixth, parent, false)
                ResultAnalysisPageContentsHolder(view)
            }
        }
    }


    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        when (holder) {
            is ResultAnalysisPageContentsHolder -> holder.bind(position)
            else -> throw IllegalArgumentException()
        }
    }


    override fun getItemCount(): Int {
        return 6
    }

    fun clear() {
        notifyDataSetChanged()
    }

    inner class ResultAnalysisPageContentsHolder(itemView: View) : BaseViewHolder<Integer>(itemView) {
        var binding: ListItemResultPageContentsAdapterSixthBinding?

        init {
            binding = DataBindingUtil.bind(itemView)
        }

        override fun bind(item: Int) {
            val reset = 5
            when (item) {
                0 -> {
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_p1)
                    binding!!.titleText.setText(R.string.eeg_fourth_postcentral)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_postcentral_contents_1))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_postcentral_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_postcentral_contents_3)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_postcentral_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_postcentral_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_p1)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Postcentral_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Postcentral_RH+ mContext!!.resources.getString(R.string.result_ile))

                }
                1 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_superior_parietal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_p2)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_superior_parietal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_parietal_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_parietal_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_superior_parietal_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_parietal_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_superior_parietal_contents_6)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_parietal_contents_7)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_parietal_contents_8))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_p2)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Superior_Parietal_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Superior_Parietal_RH+ mContext!!.resources.getString(R.string.result_ile))

                }
                2 -> { //7
                    binding!!.titleText.setText(R.string.eeg_fourth_inferior_parietal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_p3)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_inferior_parietal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_inferior_parietal_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_inferior_parietal_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_inferior_parietal_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_inferior_parietal_contents_5)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_inferior_parietal_contents_6))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_inferior_parietal_contents_7)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_inferior_parietal_contents_8))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_p3)


                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Inferior_Parietal_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Inferior_Parietal_RH+ mContext!!.resources.getString(R.string.result_ile))

                }
                3 -> { //8
                    binding!!.titleText.setText(R.string.eeg_fourth_supramarginal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_p4)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_supramarginal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_supramarginal_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_supramarginal_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_supramarginal_contents_4))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_supramarginal_contents_5)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_supramarginal_contents_6)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_supramarginal_contents_7))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_p4)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Supramarginal_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Supramarginal_RH+ mContext!!.resources.getString(R.string.result_ile))

                }
                4 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_precuneus)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_p5)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_precuneus_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_precuneus_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_precuneus_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_precuneus_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_precuneus_contents_5)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_precuneus_contents_6))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_precuneus_contents_7)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_precuneus_contents_8)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_precuneus_contents_9))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}


                    binding!!.image1.setImageResource(R.drawable.result_brain_p5)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Precuneus_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Precuneus_RH+ mContext!!.resources.getString(R.string.result_ile))

                }
                5 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_posterior_cingulate)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_p6)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_posterior_cingulate_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_posterior_cingulate_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_posterior_cingulate_contents_3)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_posterior_cingulate_contents_4))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_posterior_cingulate_contents_5)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_posterior_cingulate_contents_6))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_posterior_cingulate_contents_7)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_posterior_cingulate_contents_8))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_p6)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Posterior_Cingulate_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Posterior_Cingulate_RH+ mContext!!.resources.getString(R.string.result_ile))

                    val param = binding!!.f7Layout.layoutParams as ViewGroup.MarginLayoutParams
                    param.setMargins(param.leftMargin,param.topMargin,param.rightMargin, 100)
                    binding!!.f7Layout.layoutParams = param
                }
            }
        }

        fun Int.dpToPixels(context: Context):Int = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,this.toFloat(),context.resources.displayMetrics
        ).toInt()
    }
}