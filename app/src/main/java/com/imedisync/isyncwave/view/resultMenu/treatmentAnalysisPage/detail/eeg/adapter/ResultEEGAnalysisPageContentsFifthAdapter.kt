package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.adapter

import android.content.Context
import android.text.SpannableString
import android.text.style.LeadingMarginSpan
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.ListItemResultPageContentsAdapterFifthBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel
import java.util.*

class ResultEEGAnalysisPageContentsFifthAdapter() : RecyclerView.Adapter<ResultEEGAnalysisPageContentsFifthAdapter.BaseViewHolder<*>>() {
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
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9 -> TYPE_ONE
            else -> throw IllegalArgumentException("Invalid type of data " + position)
        }
    }

    abstract class BaseViewHolder<T>(itemView: View) : RecyclerView.ViewHolder(itemView) {
        abstract fun bind(item: Int)
    }


    override fun onCreateViewHolder(parent: ViewGroup, type: Int): BaseViewHolder<*> {
        return when (type) {
            TYPE_ONE -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_result_page_contents_adapter_fifth, parent, false)
                ResultAnalysisPageContentsHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_result_page_contents_adapter_fifth, parent, false)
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
        return 10
    }

    fun clear() {
        notifyDataSetChanged()
    }

    fun textStyle(textView:TextView, text:String ,string:String){
        var text = SpannableString(string)
               .apply {setSpan(LeadingMarginSpan.Standard(10, 25), 0, 0, 0)}
    }

    inner class ResultAnalysisPageContentsHolder(itemView: View) : BaseViewHolder<Integer>(itemView) {
        var binding: ListItemResultPageContentsAdapterFifthBinding?

        init {
            binding = DataBindingUtil.bind(itemView)
        }

        override fun bind(item: Int) {
            var reset = 8

            when (item) {
                0 -> {
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_t1)
                    binding!!.titleText.setText(R.string.eeg_fourth_temporal_pole)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_temporal_pole_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_temporal_pole_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_temporal_pole_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}
                    
                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_temporal_pole_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_temporal_pole_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}


                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_temporal_pole_contents_6)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_temporal_pole_contents_7)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_temporal_pole_contents_8))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}
                    
                    binding!!.image1.setImageResource(R.drawable.result_brain_t1)


                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Temporal_Pole_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Temporal_Pole_RH+ mContext!!.resources.getString(R.string.result_ile))
                }
                1 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_superior_temporal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_t2)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_superior_temporal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_temporal_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_temporal_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_superior_temporal_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_superior_temporal_contents_3)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_temporal_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_temporal_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_t2)


                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Superior_Temporal_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Superior_Temporal_RH+ mContext!!.resources.getString(R.string.result_ile))
                }
                2 -> { //7
                    binding!!.titleText.setText(R.string.eeg_fourth_middle_temporal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_t3)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_middle_temporal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_middle_temporal_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_middle_temporal_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_middle_temporal_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_middle_temporal_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_middle_temporal_contents_6)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_middle_temporal_contents_7)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_middle_temporal_contents_8))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_t3)


                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Middle_Temporal_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Middle_Temporal_RH+ mContext!!.resources.getString(R.string.result_ile))
                }
                3 -> { //8
                    binding!!.titleText.setText(R.string.eeg_fourth_inferior_temporal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_t4)

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_middle_temporal_contents_6)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_middle_temporal_contents_7)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_middle_temporal_contents_8))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_inferior_temporal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_inferior_temporal_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_inferior_temporal_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_inferior_temporal_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_inferior_temporal_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_inferior_temporal_contents_6)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_inferior_temporal_contents_7))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_t4)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Inferior_Temporal_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Inferior_Temporal_RH+ mContext!!.resources.getString(R.string.result_ile))
                }
                4 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_transverse_temporal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_t5)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_transverse_temporal_contents_1))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_transverse_temporal_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_transverse_temporal_contents_3)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_transverse_temporal_contents_4))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_t5)


                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Transverse_Temporal_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Transverse_Temporal_RH+ mContext!!.resources.getString(R.string.result_ile))

                }
                5 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_banks_of_superior_temporal_sulcus)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_t6)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_banks_of_superior_temporal_sulcus_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_banks_of_superior_temporal_sulcus_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}


                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_banks_of_superior_temporal_sulcus_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_banks_of_superior_temporal_sulcus_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_banks_of_superior_temporal_sulcus_contents_5)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_banks_of_superior_temporal_sulcus_contents_6))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_t6)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Banks_of_Superior_Temporal_Sulcus_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Banks_of_Superior_Temporal_Sulcus_RH+ mContext!!.resources.getString(R.string.result_ile))


                }
                6 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_fusiform)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_t7)

                    if (Locale.getDefault(Locale.Category.DISPLAY).language.toString() == "ko") {
                        binding!!.titleContents.text =
                            SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_fusiform_contents_1) +
                                    "\n" + mContext!!.resources.getString(R.string.eeg_fourth_fusiform_contents_2) +
                                    "\n" + mContext!!.resources.getString(R.string.eeg_fourth_fusiform_contents_3)).apply { setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0) }
                    } else {
                        binding!!.titleContents.text =
                            SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_fusiform_contents_1) +
                                    "\n" + mContext!!.resources.getString(R.string.eeg_fourth_fusiform_contents_1_1) +
                                    "\n" + mContext!!.resources.getString(R.string.eeg_fourth_fusiform_contents_2) +
                                    "\n" + mContext!!.resources.getString(R.string.eeg_fourth_fusiform_contents_3)).apply { setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0) }

                    }

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_fusiform_contents_4))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_fusiform_contents_5)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_fusiform_contents_6))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_t7)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Fusiform_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Fusiform_RH+ mContext!!.resources.getString(R.string.result_ile))
                }
                7 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_entorhinal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_t8)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_entorhinal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_entorhinal_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_entorhinal_contents_3)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_entorhinal_contents_4))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}


                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_entorhinal_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_entorhinal_contents_6))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_entorhinal_contents_6)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_entorhinal_contents_7)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_entorhinal_contents_8))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_t8)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Entorhinal_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Entorhinal_RH+ mContext!!.resources.getString(R.string.result_ile))
                }
                8 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_parahippocampal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_t9)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_parahippocampal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_parahippocampal_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_parahippocampal_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_parahippocampal_contents_4))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_parahippocampal_contents_5)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_parahippocampal_contents_6)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_parahippocampal_contents_7))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_t9)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Parahippocampal_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Parahippocampal_RH+ mContext!!.resources.getString(R.string.result_ile))

                }
                9 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_insula)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_t10)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_insula_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_insula_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_insula_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_insula_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_insula_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_insula_contents_6)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_insula_contents_7)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_insula_contents_8)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_insula_contents_9))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_t10)
                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Insula_LH+ mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Insula_RH+ mContext!!.resources.getString(R.string.result_ile))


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