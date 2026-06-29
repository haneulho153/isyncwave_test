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
import com.imedisync.isyncwave.databinding.ListItemResultPageContentsAdapterFifthBinding
import com.imedisync.isyncwave.databinding.ListItemResultPageContentsAdapterSeventhBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel

class ResultEEGAnalysisPageContentsSeventhAdapter() : RecyclerView.Adapter<ResultEEGAnalysisPageContentsSeventhAdapter.BaseViewHolder<*>>() {
    private var mContext: Context? = null
    private var resultModel: SummaryResultModel? = null

    companion object {
        private const val TYPE_ONE = 0
        private const val TYPE_TWO = 1
    }

    constructor(context: Context?) : this() {
        mContext = context
    }

//    constructor(context: Context?, model: SummaryResultModel?) {
//        mContext = context
//        resultModel = model
//    }

    fun addItem(model :SummaryResultModel){
        resultModel = model
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (position) {
            0, 1, 2, 3 -> TYPE_ONE
            else -> throw IllegalArgumentException("Invalid type of data " + position)
        }
    }

    abstract class BaseViewHolder<T>(itemView: View) : RecyclerView.ViewHolder(itemView) {
        abstract fun bind(item: Int)
    }


    override fun onCreateViewHolder(parent: ViewGroup, type: Int): BaseViewHolder<*> {
        return when (type) {
            TYPE_ONE -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_result_page_contents_adapter_seventh, parent, false)
                ResultAnalysisPageContentsHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_result_page_contents_adapter_seventh, parent, false)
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
        return 4
    }

    fun clear() {
        notifyDataSetChanged()
    }

    inner class ResultAnalysisPageContentsHolder(itemView: View) : BaseViewHolder<Integer>(itemView) {
        var binding: ListItemResultPageContentsAdapterSeventhBinding?

        init {
            binding = DataBindingUtil.bind(itemView)
        }

        override fun bind(item: Int) {
            val reset = 10
            when (item) {
                0 -> {
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_o1)

                    binding!!.titleText.setText(R.string.eeg_fourth_lateral_occipital)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_lateral_occipital_contents_1))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_lateral_occipital_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_lateral_occipital_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_o1)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Lateral_Occipital_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Lateral_Occipital_RH+ mContext!!.resources.getString(R.string.result_ile))

                }
                1 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_cuneus)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_o2)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_cuneus_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_cuneus_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_cuneus_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_cuneus_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_cuneus_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_o2)


                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Cuneus_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Cuneus_RH+ mContext!!.resources.getString(R.string.result_ile))

                }
                2 -> { //7
                    binding!!.titleText.setText(R.string.eeg_fourth_pericalcarine)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_o3)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_pericalcarine_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_pericalcarine_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_pericalcarine_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_pericalcarine_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_pericalcarine_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_o3)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Pericalcarine_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Pericalcarine_RH+ mContext!!.resources.getString(R.string.result_ile))

                }
                3 -> { //8
                    binding!!.titleText.setText(R.string.eeg_fourth_lingual)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_o4)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_lingual_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_lingual_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_lingual_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_lingual_contents_4))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_lingual_contents_5)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_lingual_contents_6))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_o4)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Lingual_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Lingual_RH+ mContext!!.resources.getString(R.string.result_ile))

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