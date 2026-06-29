package com.imedisync.isyncwave.view.agencyTablet.settingPatientAccount.adpater

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.ListItemSettingPatientBinding
import com.imedisync.isyncwave.model.patient.PatientListModel
import java.util.*

class SettingPatientAccountAdapter : RecyclerView.Adapter<SettingPatientAccountAdapter.SearchPatientHolder> {
    private var mContext: Context? = null
    private var mProfileModelList = ArrayList<PatientListModel.Content>()
    private var onListClickListener: OnListClickListener? = null

    interface OnListClickListener {
        fun onEditPatientClicked(content: PatientListModel.Content?)
    }

    constructor(context: Context?, onListClickListener: OnListClickListener?) {
        mContext = context
        this.onListClickListener = onListClickListener
    }

    constructor(context: Context?, profileModelList: ArrayList<PatientListModel.Content>, onListClickListener: OnListClickListener?) {
        mContext = context
        mProfileModelList = profileModelList
        this.onListClickListener = onListClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SearchPatientHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_setting_patient, parent, false)
        return SearchPatientHolder(view)
    }

    override fun onBindViewHolder(holder: SearchPatientHolder, position: Int) {
        holder.mBinding!!.listItemContents.visibility = View.GONE
        holder.mBinding!!.num.text = ""
        holder.mBinding!!.name.text = ""
        holder.mBinding!!.chartNum.text = ""
        holder.mBinding!!.birthdayText.text = ""
        holder.mBinding!!.phoneNum.text = ""
        holder.mBinding!!.gender.text = ""
        holder.mBinding!!.num.setText(Integer.toString(position + 1) + "")
        val lang = CommonUtil.userLocale.language
        if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
            if (mProfileModelList[position].lastName == null || mProfileModelList[position].firstName == null) holder.mBinding!!.name.text = mProfileModelList[position].name else holder.mBinding!!.name.text = mProfileModelList[position].lastName + " " + mProfileModelList[position].firstName
        } else {
            if (mProfileModelList[position].lastName == null || mProfileModelList[position].firstName == null) holder.mBinding!!.name.text = mProfileModelList[position].name else holder.mBinding!!.name.text = mProfileModelList[position].firstName + " " + mProfileModelList[position].lastName
        }
        holder.mBinding!!.chartNum.text = mProfileModelList[position].chartNo.toString()
        holder.mBinding!!.birthdayText.text = mProfileModelList[position].birth
        holder.mBinding!!.phoneNum.text = mProfileModelList[position].phone
        holder.mBinding!!.gender.text = if (mProfileModelList[position].gender == Constants.MAN) mContext!!.getString(R.string.isync_user_add_male) else mContext!!.getString(R.string.isync_user_add_female)
        holder.mBinding!!.listItemContents.visibility = View.VISIBLE
        holder.mBinding!!.editButton.setOnClickListener { onListClickListener!!.onEditPatientClicked(mProfileModelList[position]) }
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
        var mBinding: ListItemSettingPatientBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }
}