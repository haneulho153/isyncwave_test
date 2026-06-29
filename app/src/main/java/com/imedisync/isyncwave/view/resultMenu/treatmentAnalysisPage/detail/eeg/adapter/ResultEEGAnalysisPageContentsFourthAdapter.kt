package com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.adapter

import android.content.Context
import android.text.Html
import android.text.SpannableString
import android.text.style.LeadingMarginSpan
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.marginRight
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.ListItemResultPageContentsAdapterBinding
import com.imedisync.isyncwave.databinding.ListItemResultPageContentsTwoAdapterBinding
import com.imedisync.isyncwave.model.result.SummaryResultModel

class ResultEEGAnalysisPageContentsFourthAdapter() : RecyclerView.Adapter<ResultEEGAnalysisPageContentsFourthAdapter.BaseViewHolder<*>>() {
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


    override fun getItemViewType(position: Int): Int {
        return when (position) {
            2 -> TYPE_TWO
            0, 1, 3, 4, 5, 6, 7, 8, 9 -> TYPE_ONE
            else -> throw IllegalArgumentException("Invalid type of data " + position)
        }
    }

    abstract class BaseViewHolder<T>(itemView: View) : RecyclerView.ViewHolder(itemView) {
        abstract fun bind(item: Int)
    }


    override fun onCreateViewHolder(parent: ViewGroup, type: Int): BaseViewHolder<*> {
        return when (type) {
            TYPE_TWO -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_result_page_contents_two_adapter, parent, false)
                ResultAnalysisPageContentTwosHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_result_page_contents_adapter, parent, false)
                ResultAnalysisPageContentsHolder(view)
            }
        }
    }

    fun addItem(model: SummaryResultModel) {
        resultModel = model
        notifyDataSetChanged()
    }


    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        when (holder) {
            is ResultAnalysisPageContentTwosHolder -> holder.bind(position)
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

    inner class ResultAnalysisPageContentTwosHolder(itemView: View) : BaseViewHolder<Integer>(itemView) {
        var binding: ListItemResultPageContentsTwoAdapterBinding?

        init {
            binding = DataBindingUtil.bind(itemView)
        }

        override fun bind(item: Int) {
            when (item) {
                2 -> { //5,6
                    binding!!.titleText.setText(R.string.eeg_fourth_rostral_middle_frontal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_f5)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_rostral_middle_frontal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_rostral_middle_frontal_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_rostral_middle_frontal_contents_3))
                            .apply {
                                setSpan(LeadingMarginSpan.Standard(0, 10), 0, 0, 0)
                            }

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_rostral_middle_frontal_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_rostral_middle_frontal_contents_5)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_rostral_middle_frontal_contents_6))
                            .apply {
                                setSpan(LeadingMarginSpan.Standard(0, 10), 0, 0, 0)
                            }

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_rostral_middle_frontal_contents_7)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_rostral_middle_frontal_contents_8)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_rostral_middle_frontal_contents_9)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_rostral_middle_frontal_contents_10))
                            .apply {
                                setSpan(LeadingMarginSpan.Standard(0, 10), 0, 0, 0)
                            }


                    binding!!.image1.setImageResource(R.drawable.result_brain_f5)

                    binding!!.channelLabel2.setText(R.string.eeg_fourth_title_f6)
                    binding!!.titleText2.setText(R.string.eeg_fourth_caudal_middle_frontal)
                    binding!!.image12.setImageResource(R.drawable.result_brain_f6)

                    var lt1Text = resultModel?.data?.ec?.roi?.Rostral_Middle_Frontal_LH + mContext!!.resources.getString(R.string.result_ile)+"<br><br>"+
                            resultModel?.data?.ec?.roi?.Caudal_Middle_Frontal_LH + mContext!!.resources.getString(R.string.result_ile)

                    binding!!.lt1.setText(Html.fromHtml(lt1Text, Html.FROM_HTML_MODE_LEGACY))

                    var rt1Text = resultModel?.data?.ec?.roi?.Rostral_Middle_Frontal_RH + mContext!!.resources.getString(R.string.result_ile)+"<br><br>"+
                            resultModel?.data?.ec?.roi?.Caudal_Middle_Frontal_RH + mContext!!.resources.getString(R.string.result_ile)

                    binding!!.rt1.setText(Html.fromHtml(rt1Text, Html.FROM_HTML_MODE_LEGACY))
                }
            }
        }

        fun Int.dpToPixels(context: Context):Int = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,this.toFloat(),context.resources.displayMetrics
        ).toInt()
    }

    inner class ResultAnalysisPageContentsHolder(itemView: View) : BaseViewHolder<Integer>(itemView) {
        var binding: ListItemResultPageContentsAdapterBinding?

        init {
            binding = DataBindingUtil.bind(itemView)
        }

        override fun bind(item: Int) {
            val reset = 10
            binding!!.titleText2.visibility = View.GONE
            binding!!.titleText3.visibility = View.GONE
            binding!!.channelLabel2.visibility = View.GONE
            binding!!.channelLabel3.visibility = View.GONE

            binding!!.lt2.visibility = View.GONE
            binding!!.rt2.visibility = View.GONE
            binding!!.lt3.visibility = View.GONE
            binding!!.rt3.visibility = View.GONE

            when (item) {
                0 -> { //1
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_f1)
                    binding!!.titleText.setText(R.string.eeg_fourth_frontal_pole)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_frontal_pole_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_frontal_pole_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_frontal_pole_contents_3))
                            .apply {
                                setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}
                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_frontal_pole_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_frontal_pole_contents_5))
                            .apply {
                                setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_frontal_pole_contents_6)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_frontal_pole_contents_7))
                            .apply {
                                setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_f1)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Frontal_Pole_LH + mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Frontal_Pole_RH + mContext!!.resources.getString(R.string.result_ile))

                }
                1 -> { //2,3,4
                    binding!!.titleText2.visibility = View.VISIBLE
                    binding!!.titleText3.visibility = View.VISIBLE
                    binding!!.channelLabel2.visibility = View.VISIBLE
                    binding!!.channelLabel3.visibility = View.VISIBLE

                    binding!!.lt2.visibility = View.VISIBLE
                    binding!!.rt2.visibility = View.VISIBLE
                    binding!!.lt3.visibility = View.VISIBLE
                    binding!!.rt3.visibility = View.VISIBLE

                    binding!!.titleText.setText(R.string.eeg_fourth_pars_triangularis)
                    binding!!.titleText2.setText(R.string.eeg_fourth_pars_opercularis)
                    binding!!.titleText3.setText(R.string.eeg_fourth_pars_orbitalis)

                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_f4)
                    binding!!.channelLabel2.setText(R.string.eeg_fourth_title_f2)
                    binding!!.channelLabel3.setText(R.string.eeg_fourth_title_f3)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_pars_opercularis_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_pars_opercularis_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_pars_opercularis_contents_3))
                            .apply {
                                setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}
                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_pars_opercularis_contents_4))
                            .apply {
                                setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}
                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_pars_opercularis_contents_5)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_pars_opercularis_contents_6))
                            .apply {
                                setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_f2f3f4)


                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Pars_Opercularis_LH + mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Pars_Opercularis_RH + mContext!!.resources.getString(R.string.result_ile))

                    binding!!.lt2.setText(resultModel?.data?.ec?.roi?.Pars_Orbitalis_LH + mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt2.setText(resultModel?.data?.ec?.roi?.Pars_Orbitalis_RH + mContext!!.resources.getString(R.string.result_ile))

                    binding!!.lt3.setText(resultModel?.data?.ec?.roi?.Pars_Triangularis_LH + mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt3.setText(resultModel?.data?.ec?.roi?.Pars_Triangularis_RH + mContext!!.resources.getString(R.string.result_ile))


                }
                3 -> { //7
                    binding!!.titleText.setText(R.string.eeg_fourth_superior_frontal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_f7)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_superior_frontal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_frontal_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_rostral_middle_frontal_contents_3)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_frontal_contents_4))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}
                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_superior_frontal_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}
                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_superior_frontal_contents_6)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_frontal_contents_7)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_superior_frontal_contents_8))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.f7)


                    binding!!.lt1.text = resultModel?.data?.ec?.roi?.Superior_Frontal_LH + mContext!!.resources.getString(R.string.result_ile)
                    binding!!.rt1.text = (resultModel?.data?.ec?.roi?.Superior_Frontal_RH) + mContext!!.resources.getString(R.string.result_ile)

                }
                4 -> { //8
                    binding!!.titleText.setText(R.string.eeg_fourth_medial_orbitofrontal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_f8)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_medial_orbitofrontal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_medial_orbitofrontal_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_medial_orbitofrontal_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_medial_orbitofrontal_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_medial_orbitofrontal_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_f8)


                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Medial_Orbitofrontal_LH + mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Medial_Orbitofrontal_RH + mContext!!.resources.getString(R.string.result_ile))
                }
                5 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_Lateral_orbitofrontal)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_f9)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_Lateral_orbitofrontal_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_Lateral_orbitofrontal_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}
                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_Lateral_orbitofrontal_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_Lateral_orbitofrontal_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_Lateral_orbitofrontal_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_f9)


                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Lateral_Orbitofrontal_LH + mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Lateral_Orbitofrontal_RH + mContext!!.resources.getString(R.string.result_ile))
                }
                6 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_precentral)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_f10)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_precentral_contents_1))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}
                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_precentral_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}
                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_precentral_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_f10)


                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Precentral_LH + mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Precentral_RH + mContext!!.resources.getString(R.string.result_ile))
                }
                7 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_paracentral)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_f11)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_paracentral_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_paracentral_contents_1_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_paracentral_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_paracentral_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_paracentral_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_paracentral_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_f11)


                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Paracentral_LH + mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Paracentral_RH + mContext!!.resources.getString(R.string.result_ile))

                }
                8 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_rostal_anterior_cingulate)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_f12)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_rostal_anterior_cingulate_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_rostal_anterior_cingulate_contents_2))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_rostal_anterior_cingulate_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_rostal_anterior_cingulate_contents_4)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_rostal_anterior_cingulate_contents_5))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_f12)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Rostral_Anterior_Cingulate_LH + mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Rostral_Anterior_Cingulate_RH + mContext!!.resources.getString(R.string.result_ile))

                }

                9 -> {
                    binding!!.titleText.setText(R.string.eeg_fourth_caudal_anterior_cingulate)
                    binding!!.channelLabel.setText(R.string.eeg_fourth_title_f13)

                    binding!!.titleContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_caudal_anterior_cingulate_contents_1)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_caudal_anterior_cingulate_contents_2)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_caudal_anterior_cingulate_contents_3))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.exContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_caudal_anterior_cingulate_contents_4))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.lowContents.text = SpannableString(mContext!!.resources.getString(R.string.eeg_fourth_caudal_anterior_cingulate_contents_5)
                            + "\n" + mContext!!.resources.getString(R.string.eeg_fourth_caudal_anterior_cingulate_contents_6))
                            .apply {setSpan(LeadingMarginSpan.Standard(0, reset), 0, 0, 0)}

                    binding!!.image1.setImageResource(R.drawable.result_brain_f13)

                    binding!!.lt1.setText(resultModel?.data?.ec?.roi?.Caudal_Anterior_Cingulate_LH + mContext!!.resources.getString(R.string.result_ile))
                    binding!!.rt1.setText(resultModel?.data?.ec?.roi?.Caudal_Anterior_Cingulate_RH + mContext!!.resources.getString(R.string.result_ile))

                    val param = binding!!.f7Layout.layoutParams as ViewGroup.MarginLayoutParams
                    param.setMargins(param.leftMargin, param.topMargin, param.rightMargin, 100)
                    binding!!.f7Layout.layoutParams = param

                }

            }
        }

        fun Int.dpToPixels(context: Context):Int = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,this.toFloat(),context.resources.displayMetrics
        ).toInt()
    }
}