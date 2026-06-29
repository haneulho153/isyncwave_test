package com.imedisync.isyncwave.view.patientMenu.historyPatient.adapter

import android.content.Context
import android.text.SpannableString
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.ListItemPatientCardEegHistoryBinding
import com.imedisync.isyncwave.model.result.SettingResultListModel
import java.util.*

class PatientCardEEGHistoryAdapter : RecyclerView.Adapter<PatientCardEEGHistoryAdapter.SearchPatientHolder> {
    private var mContext: Context? = null
    private var mProfileModelList = ArrayList<SettingResultListModel.Content>()
    private var onListClickListener: OnListClickListener

    interface OnListClickListener {
        fun onDetailResultClicked(mPosition: Int)
        fun onTherapyClicked(mPosition: Int)
        fun onSimpleResultClicked(cardId: String?, mPosition: Int, requestId : String?)
        fun onErrorMessageView(position: Int)
    }

    constructor(context: Context?, click: OnListClickListener) {
        mContext = context
        onListClickListener = click
    }

    constructor(context: Context?, profileModelList: ArrayList<SettingResultListModel.Content>, click: OnListClickListener) {
        mContext = context
        mProfileModelList = profileModelList
        onListClickListener = click
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SearchPatientHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_patient_card_eeg_history, parent, false)
        return SearchPatientHolder(view)
    }

    override fun onBindViewHolder(holder: SearchPatientHolder, position: Int) {
        val holder = holder.mBinding ?: return
        holder.simpleIcon.setOnClickListener(null)
        holder.detailIcon.setOnClickListener(null)
        holder.detailIcon.setImageDrawable(null)
        holder.simpleIcon.setImageDrawable(null)

        if (mProfileModelList[position].careDate != null) holder.resultDate.text = CommonUtil.changeLocalDate(mProfileModelList[position].careDate, "yyyy-MM-dd HH:mm")

        when(mProfileModelList[position].status) {
            Constants.RESULT_SUCCESS -> {
                if (mProfileModelList[position].requestId != null) {
                    holder.simpleIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_cleaned_eeg))
                    holder.simpleIcon.setOnClickListener {
                        onListClickListener!!.onSimpleResultClicked(mProfileModelList[position].careId, position, mProfileModelList[position].requestId)
                    }
                } else {
                    holder.simpleIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_cleaned_eeg_disable))
                }
                holder.detailIcon.setBackgroundResource(R.drawable.ic_setting_result_s)
            }
            Constants.RESULT_ERROR -> {
                holder.detailIcon.setBackgroundResource(R.drawable.ic_setting_result_f)
                holder.simpleIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_cleaned_eeg_disable))
            }
            Constants.RESULT_PROCESSING, Constants.RESULT_PROGRESS, Constants.RESULT_READY
            -> {
                holder.detailIcon.setBackgroundResource(R.drawable.icon_loading_result)
                holder.simpleIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_cleaned_eeg_disable))
            }
            Constants.RESULT_NONE-> {
                holder.detailIcon.setBackgroundResource(R.drawable.ic_result_na)
                holder.simpleIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_cleaned_eeg_disable))
            }
        }


        holder.detailIcon.setOnClickListener {
            when(mProfileModelList[position].status) {
                Constants.RESULT_SUCCESS ->   onListClickListener.onDetailResultClicked(position)
                Constants.RESULT_ERROR -> onListClickListener.onErrorMessageView(position)
            }
        }

        val lang = CommonUtil.userLocale.language
        if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
            if (mProfileModelList[position].familyDoctorFirstName == null || mProfileModelList[position].familyDoctorLastName == null) {
                holder.resultDoctor.text = mProfileModelList[position].name
            } else {
                holder.resultDoctor.text = mProfileModelList[position].familyDoctorLastName + " " + mProfileModelList[position].familyDoctorFirstName
            }
        } else {
            if (mProfileModelList[position].familyDoctorFirstName == null || mProfileModelList[position].familyDoctorLastName == null) {
                holder.resultDoctor.text = mProfileModelList[position].name
            } else {
                holder.resultDoctor.text = mProfileModelList[position].familyDoctorFirstName + " " + mProfileModelList[position].familyDoctorLastName
            }
        }
    }

    override fun getItemCount(): Int {
        return mProfileModelList.size
    }

    fun addItem(mResultList: ArrayList<SettingResultListModel.Content>) {
        mProfileModelList.addAll(mResultList)
        notifyDataSetChanged()
    }

    fun getMeasureDate(mPosition: Int): String? {
        return mProfileModelList[mPosition].careDate
    }

    fun getPatientName(mPosition: Int): String? {
        return mProfileModelList[mPosition].name
    }

    fun getItemRequestId(mPosition: Int): String? {
        return mProfileModelList[mPosition].requestId
    }

    fun getItemHrvRequestId(mPosition: Int): String? {
        return mProfileModelList[mPosition].hrvRequestId
    }
    fun getItemCareId(mPosition: Int): String? {
        return mProfileModelList[mPosition].careId
    }

    fun getItemCareDate(mPosition: Int): String? {
        return mProfileModelList[mPosition].careDate
    }

    fun getItemUuid(mPosition: Int): String? {
        return mProfileModelList[mPosition].uuid
    }

    fun getItemErrorMessage(mPosition: Int): String? {
        return mProfileModelList[mPosition].message
    }

    inner class SearchPatientHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListItemPatientCardEegHistoryBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }
}