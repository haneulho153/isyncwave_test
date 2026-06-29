package com.imedisync.isyncwave.view.agencyTablet.searchTherapyPatient.adpater

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.CommonUtil.userLocale
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.measurePatientId
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.measurePatientName
import com.imedisync.isyncwave.databinding.ListItemPatientSearchBinding
import com.imedisync.isyncwave.model.patient.PatientListModel
import java.util.*

class SearchTherapyPatientAdapter : RecyclerView.Adapter<SearchTherapyPatientAdapter.SearchPatientHolder> {
    private var mContext: Context? = null
    private var mProfileModelList = ArrayList<PatientListModel.Content>()
    private var onListClickListener: OnListClickListener

    interface OnListClickListener {
        fun onListClicked(item: PatientListModel.Content?)
    }

    constructor(context: Context?, onListClickListener: OnListClickListener) {
        mContext = context
        this.onListClickListener = onListClickListener
    }

    constructor(context: Context?, profileModelList: ArrayList<PatientListModel.Content>, onListClickListener: OnListClickListener) {
        mContext = context
        mProfileModelList = profileModelList
        this.onListClickListener = onListClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SearchPatientHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_patient_search, parent, false)
        return SearchPatientHolder(view)
    }

    override fun onBindViewHolder(holder: SearchPatientHolder, position: Int) {
        holder.mBinding!!.num.text = ""
        holder.mBinding!!.name.text = ""
        holder.mBinding!!.chartNum.text = ""
        holder.mBinding!!.birthdayText.text = ""
        holder.mBinding!!.phoneNum.text = ""
        holder.mBinding!!.lastCheck.text = ""

        holder.mBinding!!.num.setText((position + 1).toString() + "")
        val lang = userLocale.language
        if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
            if (mProfileModelList[position].lastName == null || mProfileModelList[position].lastName == null) {
                holder.mBinding!!.name.text = mProfileModelList[position].name
            } else {
                holder.mBinding!!.name.text = mProfileModelList[position].lastName +" "+ mProfileModelList[position].firstName
            }
        } else {
            if (mProfileModelList[position].lastName == null || mProfileModelList[position].lastName == null) {
                holder.mBinding!!.name.text = mProfileModelList[position].name
            } else {
                holder.mBinding!!.name.text = mProfileModelList[position].firstName +" "+ mProfileModelList[position].lastName
            }
        }
        holder.mBinding!!.chartNum.text = mProfileModelList[position].chartNo.toString()
        if(mProfileModelList.get(position).latestDate!=null)
            holder.mBinding!!.lastCheck.setText(CommonUtil.changeUTCDateText("yyyy-MM-dd'T'HH:mm:ss", "yyyy/MM/dd", mProfileModelList.get(position).latestDate))
        holder.mBinding!!.birthdayText.text = mProfileModelList[position].birth!!

        holder.mBinding!!.phoneNum.text = mProfileModelList[position].phoneNo
        holder.mBinding!!.editButton.setOnClickListener {
            measurePatientName = mProfileModelList[position].name
            measurePatientId = mProfileModelList[position].uuid
            onListClickListener.onListClicked(mProfileModelList[position])
        }
    }

    override fun getItemCount(): Int {
        return mProfileModelList.size
    }

    fun clear() {
        mProfileModelList.clear()
        notifyDataSetChanged()
    }

    fun addItem(profileModelList: ArrayList<PatientListModel.Content>) {
        mProfileModelList.addAll(profileModelList)
        notifyDataSetChanged()
    }

    inner class SearchPatientHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListItemPatientSearchBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }
}