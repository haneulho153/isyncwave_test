package com.imedisync.isyncwave.view.agencyTablet.patientMedicalHistory.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.databinding.ListItemPatientMedicalHistoryBinding
import com.imedisync.isyncwave.model.result.SettingResultListModel
import java.util.*

class PatientMedicalHistoryAdapter : RecyclerView.Adapter<PatientMedicalHistoryAdapter.SearchPatientHolder> {
    private var mContext: Context? = null
    private var mProfileModelList = ArrayList<SettingResultListModel.Content>()
    private var onListClickListener: OnListClickListener

    interface OnListClickListener {
        fun onDetailResultClicked(mPosition: Int)
        fun onTherapyClicked(mPosition: Int)
        fun onSimpleResultClicked(cardId: String?, mPosition: Int)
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
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_patient_medical_history, parent, false)
        return SearchPatientHolder(view)
    }

    override fun onBindViewHolder(holder: SearchPatientHolder, position: Int) {
        holder.mBinding!!.therapyView.setOnClickListener { onListClickListener.onTherapyClicked(position) }
        holder.mBinding!!.detailIcon.setOnClickListener {
            if (mProfileModelList[position].status == Constants.RESULT_SUCCESS) {
                onListClickListener.onDetailResultClicked(position)
            }
        }
        holder.mBinding!!.simpleIcon.setOnClickListener {
            if (mProfileModelList[position].status != Constants.RESULT_READY) {
                onListClickListener.onSimpleResultClicked(mProfileModelList[position].careId, position)
            }
        }
        try {
            val simpleBirth = mProfileModelList[position].careDate!!.substring(2)
            val year = simpleBirth.substring(0, 2)
            val month = simpleBirth.substring(3, 5)
            val date = simpleBirth.substring(6, 8)
            holder.mBinding!!.resultDate.text = "$year.$month.$date"
        } catch (e: StringIndexOutOfBoundsException) {
        } catch (e: NullPointerException) {
        }

//        if (!mProfileModelList.get(position).getStatus().equals(Constants.RESULT_SUCCESS)) {
//            holder.mBinding.detailIcon.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_detail_deselect));
//            holder.mBinding.simpleIcon.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_simple_analysis_un_select));
//        } else {
//            holder.mBinding.detailIcon.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_detail_select));
//            holder.mBinding.simpleIcon.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_simple_analysis));
//        }
        if (mProfileModelList[position].status == Constants.RESULT_READY) {
            holder.mBinding!!.simpleIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_eeg_disable_chart))
        } else {
            holder.mBinding!!.simpleIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_eeg_chart))
        }
        if (mProfileModelList[position].status != Constants.RESULT_SUCCESS) {
            holder.mBinding!!.detailIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_detail_deselect))
        } else {
            holder.mBinding!!.detailIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_detail_select))
        }
        holder.mBinding!!.resultOperator.text = mProfileModelList[position].operator
        holder.mBinding!!.resultDoctor.text = mProfileModelList[position].familyDoctor
        holder.mBinding!!.resultDevidertName.text = mProfileModelList[position].type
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

    fun getRequestId(mPosition: Int): String? {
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

    inner class SearchPatientHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListItemPatientMedicalHistoryBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }
}