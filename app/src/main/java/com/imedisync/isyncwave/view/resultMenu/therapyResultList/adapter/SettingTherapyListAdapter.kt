package com.imedisync.isyncwave.view.resultMenu.therapyResultList.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.ListItemSettingTherapyResultBinding
import com.imedisync.isyncwave.model.result.SettingResultListModel
import java.util.*

class SettingTherapyListAdapter : RecyclerView.Adapter<SettingTherapyListAdapter.SearchResultHolder> {
    private var mContext: Context? = null
    private var mSettingResultList = ArrayList<SettingResultListModel.Content>()
    private var mOnListClickListener: OnListClickListener? = null

    interface OnListClickListener {
        fun onDetailIconClick(mPosition: Int)
        fun onEEGIconClick(cardId: String?, position: Int)
        fun onErrorMessageView(position: Int)
        fun onClickImpedanceView(mCareId: String?)
    }

    constructor(context: Context?, onListClickListener: OnListClickListener?) {
        mContext = context
        mOnListClickListener = onListClickListener
    }

    constructor(context: Context?, resultList: ArrayList<SettingResultListModel.Content>, onListClickListener: OnListClickListener?) {
        mContext = context
        mSettingResultList = resultList
        mOnListClickListener = onListClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SearchResultHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_setting_therapy_result, parent, false)
        return SearchResultHolder(view)
    }

    override fun onBindViewHolder(holder: SearchResultHolder, position: Int) {
        holder.mBinding!!.resultPatientName.text = ""
        holder.mBinding!!.resultCharNumber.text = ""
        holder.mBinding!!.resultDate.text = ""
        holder.mBinding!!.resultListNum.text = ""
        holder.mBinding!!.resultDetailIcon.setOnClickListener {
            //                if (mSettingResultList.get(position).getStatus().equals(Constants.RESULT_SUCCESS)) {
            mOnListClickListener!!.onDetailIconClick(position)
            //                }
        }
        holder.mBinding!!.resultListNum.text = (position + 1).toString()
        holder.mBinding!!.resultBirthday.text = mSettingResultList[position].birth
        holder.mBinding!!.resultDate.text = CommonUtil.changeLocalDate(mSettingResultList[position].careDate, "yy-MM-dd") + "." + CommonUtil.changeLocalDate(mSettingResultList[position].careDate, "HH:mm")
        val lang = CommonUtil.userLocale.language
        if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
            if (mSettingResultList[position].lastName == null || mSettingResultList[position].lastName == null) {
                holder.mBinding!!.resultPatientName.text = mSettingResultList[position].name
            } else {
                holder.mBinding!!.resultPatientName.text = mSettingResultList[position].lastName + " " + mSettingResultList[position].firstName
            }
        } else {
            if (mSettingResultList[position].lastName == null || mSettingResultList[position].lastName == null) {
                holder.mBinding!!.resultPatientName.text = mSettingResultList[position].name
            } else {
                holder.mBinding!!.resultPatientName.text = mSettingResultList[position].firstName + " " + mSettingResultList[position].lastName
            }
        }
        holder.mBinding!!.resultCharNumber.text = mSettingResultList[position].chartNo
    }

    override fun getItemCount(): Int {
        return mSettingResultList.size
    }

    fun getMeasureDate(mPosition: Int): String? {
        return mSettingResultList[mPosition].careDate
    }

    fun getPatientName(mPosition: Int): String? {
        return mSettingResultList[mPosition].name
    }

    fun getItemCareId(mPosition: Int): String? {
        return mSettingResultList[mPosition].careId
    }

    fun getItemErrorMessage(mPosition: Int): String? {
        return mSettingResultList[mPosition].message
    }

    inner class SearchResultHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListItemSettingTherapyResultBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }

    fun addItem(mResultList: ArrayList<SettingResultListModel.Content>) {
        mSettingResultList.addAll(mResultList)
        notifyDataSetChanged()
    }

    fun clear() {
        mSettingResultList.clear()
        notifyDataSetChanged()
    }
}