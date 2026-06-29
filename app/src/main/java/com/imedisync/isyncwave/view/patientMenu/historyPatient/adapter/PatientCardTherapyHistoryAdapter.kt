package com.imedisync.isyncwave.view.patientMenu.historyPatient.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.ListItemPatientCardTherapyHistoryBinding
import com.imedisync.isyncwave.model.result.SettingResultListModel
import com.imedisync.isyncwave.view.patientMenu.historyPatient.adapter.PatientCardTherapyHistoryAdapter.SearchPatientTherapyHolder
import java.util.*

class PatientCardTherapyHistoryAdapter : RecyclerView.Adapter<SearchPatientTherapyHolder> {
    private var mContext: Context? = null
    private var mProfileModelList = ArrayList<SettingResultListModel.Content>()
    private var onListClickListener: OnListClickListener? = null

    interface OnListClickListener {
        fun onDetailResultClicked(mPosition: Int)
        fun onTherapyClicked(mPosition: Int)
        fun onSimpleResultClicked(cardId: String?, mPosition: Int)
    }

    constructor(context: Context?) {
        mContext = context
    }

    constructor(context: Context?, click: OnListClickListener?) {
        mContext = context
        onListClickListener = click
    }

    constructor(context: Context?, profileModelList: ArrayList<SettingResultListModel.Content>, click: OnListClickListener?) {
        mContext = context
        mProfileModelList = profileModelList
        onListClickListener = click
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SearchPatientTherapyHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_patient_card_therapy_history, parent, false)
        return SearchPatientTherapyHolder(view)
    }

    override fun onBindViewHolder(holder: SearchPatientTherapyHolder, position: Int) {
        val therapyDataModel = mProfileModelList[position]
        if (therapyDataModel != null) {
            holder.mBinding!!.channel01.isChecked = therapyDataModel.fp1 == "Y"
            holder.mBinding!!.channel02.isChecked = therapyDataModel.fp2 == "Y"
            holder.mBinding!!.channel03.isChecked = therapyDataModel.f7 == "Y"
            holder.mBinding!!.channel04.isChecked = therapyDataModel.f4 == "Y"
            holder.mBinding!!.channel05.isChecked = therapyDataModel.fz == "Y"
            holder.mBinding!!.channel06.isChecked = therapyDataModel.f3 == "Y"
            holder.mBinding!!.channel07.isChecked = therapyDataModel.f8 == "Y"
            holder.mBinding!!.channel08.isChecked = therapyDataModel.t3 == "Y"
            holder.mBinding!!.channel09.isChecked = therapyDataModel.c3 == "Y"
            holder.mBinding!!.channel10.isChecked = therapyDataModel.cz == "Y"
            holder.mBinding!!.channel11.isChecked = therapyDataModel.c4 == "Y"
            holder.mBinding!!.channel12.isChecked = therapyDataModel.t4 == "Y"
            holder.mBinding!!.channel13.isChecked = therapyDataModel.t5 == "Y"
            holder.mBinding!!.channel14.isChecked = therapyDataModel.p3 == "Y"
            holder.mBinding!!.channel15.isChecked = therapyDataModel.pz == "Y"
            holder.mBinding!!.channel16.isChecked = therapyDataModel.p4 == "Y"
            holder.mBinding!!.channel17.isChecked = therapyDataModel.t6 == "Y"
            holder.mBinding!!.channel18.isChecked = therapyDataModel.o1 == "Y"
            holder.mBinding!!.channel19.isChecked = therapyDataModel.o2 == "Y"
            if (therapyDataModel.settingTime < 60) {
                holder.mBinding!!.therapyDoctorTimeText.setText(therapyDataModel.settingTime.toString() + mContext!!.getString(R.string.therapy_second))
            } else {
                if (therapyDataModel.settingTime % 60 == 0) {
                    holder.mBinding!!.therapyDoctorTimeText.setText((therapyDataModel.settingTime / 60).toString() + mContext!!.getString(R.string.therapy_minute))
                } else {
                    holder.mBinding!!.therapyDoctorTimeText.text = (therapyDataModel.settingTime / 60).toString() + mContext!!.getString(R.string.therapy_minute) + " " + therapyDataModel.settingTime % 60 + mContext!!.getString(R.string.therapy_second)
                }
            }
            if (therapyDataModel.therapyTime < 60) {
                holder.mBinding!!.therapyTimeText.setText(therapyDataModel.therapyTime.toString() + mContext!!.getString(R.string.therapy_second))
            } else {
                if (therapyDataModel.therapyTime % 60 == 0) {
                    holder.mBinding!!.therapyTimeText.setText((therapyDataModel.therapyTime / 60).toString() + mContext!!.getString(R.string.therapy_minute))
                } else {
                    holder.mBinding!!.therapyTimeText.text = (therapyDataModel.therapyTime / 60).toString() + mContext!!.getString(R.string.therapy_minute) + " " + therapyDataModel.therapyTime % 60 + mContext!!.getString(R.string.therapy_second)
                }
            }
            val lang = CommonUtil.userLocale.language
            if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                if (mProfileModelList[position].familyDoctorFirstName == null || mProfileModelList[position].familyDoctorLastName == null) {
                    holder.mBinding!!.therapySupervisorText.text = mProfileModelList[position].name
                } else {
                    holder.mBinding!!.therapySupervisorText.text = mProfileModelList[position].familyDoctorLastName + " " + mProfileModelList[position].familyDoctorFirstName
                }
            } else {
                if (mProfileModelList[position].familyDoctorFirstName == null || mProfileModelList[position].familyDoctorLastName == null) {
                    holder.mBinding!!.therapySupervisorText.text = mProfileModelList[position].name
                } else {
                    holder.mBinding!!.therapySupervisorText.text = mProfileModelList[position].familyDoctorFirstName + " " + mProfileModelList[position].familyDoctorLastName
                }
            }
            if (position == 0) {
                holder.mBinding!!.icDate.setText(R.string.therapy_recent_icon)
                holder.mBinding!!.icDate.setBackgroundResource(R.drawable.therapy_recent_round_button)
            } else {
                holder.mBinding!!.icDate.setBackgroundResource(R.drawable.therapy_previous_round_button)
                holder.mBinding!!.icDate.setText(R.string.therapy_previous_icon)
            }
            if (CommonUtil.userLocale.language == "ko") {
                holder.mBinding!!.icDate.width = CommonUtil.convertDpToPx(50f, mContext!!)
                holder.mBinding!!.icDate.height = CommonUtil.convertDpToPx(50f, mContext!!)
            } else {
                holder.mBinding!!.icDate.width = CommonUtil.convertDpToPx(80f, mContext!!)
                holder.mBinding!!.icDate.height = CommonUtil.convertDpToPx(80f, mContext!!)
            }
            holder.mBinding!!.therapyHzrText.setText(therapyDataModel.frequency.toString() + "Hz")
            holder.mBinding!!.lastTherapyDateText.text = CommonUtil.changeLocalDate(therapyDataModel.careDate, "YYYY-MM-dd") + "." + CommonUtil.changeLocalDate(therapyDataModel.careDate, "HH:mm")
        }
    }

    override fun getItemCount(): Int {
        return mProfileModelList.size
    }

    fun addItem(mResultList: ArrayList<SettingResultListModel.Content>) {
        mProfileModelList.addAll(mResultList)
        notifyDataSetChanged()
    }

    inner class SearchPatientTherapyHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListItemPatientCardTherapyHistoryBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }
}