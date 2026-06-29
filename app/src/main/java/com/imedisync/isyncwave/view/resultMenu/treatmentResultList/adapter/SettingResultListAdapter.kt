package com.imedisync.isyncwave.view.resultMenu.treatmentResultList.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.BuildConfig
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.ListItemSettingResultBinding
import com.imedisync.isyncwave.model.result.SettingResultListModel

class SettingResultListAdapter : RecyclerView.Adapter<SettingResultListAdapter.SearchResultHolder> {
    private var mContext: Context? = null
    private var mSettingResultList = ArrayList<SettingResultListModel.Content>()
    private var mOnListClickListener: OnListClickListener? = null

    interface OnListClickListener {
        fun onDetailIconClick(mPosition: Int)
        fun onEEGIconClick(cardId: String?, requestId: String?, position: Int)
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
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_setting_result, parent, false)
        return SearchResultHolder(view)
    }

    override fun onBindViewHolder(holder: SearchResultHolder, position: Int) {
        var bind = holder.mBinding ?: return
        mContext ?: return

        holder.mBinding!!.resultDetailIcon.setImageDrawable(null)
        holder.mBinding!!.resultPatientName.text = ""
        holder.mBinding!!.resultDate.text = ""
        holder.mBinding!!.resultStatus.text = ""

        holder.mBinding!!.resultDetailIcon.setOnClickListener {
            val m = mSettingResultList[position]
            if (m.requestId != null && m.status == Constants.RESULT_SUCCESS) {
                if (mSettingResultList[position].status == Constants.RESULT_SUCCESS) mOnListClickListener!!.onEEGIconClick(m.careId, m.requestId, position)
            }
        }

        holder.mBinding!!.resultStatus.setOnClickListener {
            if (mSettingResultList[position].status == Constants.RESULT_ERROR) {
                mOnListClickListener!!.onErrorMessageView(position)
            } else if (mSettingResultList[position].status == Constants.RESULT_SUCCESS) {
                mOnListClickListener!!.onDetailIconClick(position)
            }
        }

        if (BuildConfig.DEBUG) {
            holder.mBinding!!.resultPatientName.setOnClickListener { if (BuildConfig.DEBUG) mOnListClickListener!!.onClickImpedanceView(mSettingResultList[position].careId) }
        }

        val status = mSettingResultList[position].status
        if (status == Constants.RESULT_SUCCESS ) {
            bind.resultStatus.setBackgroundResource(R.drawable.ic_setting_result_s)
            if (mSettingResultList[position].requestId != null) {
                holder.mBinding!!.resultDetailIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_cleaned_eeg))
            } else {
                holder.mBinding!!.resultDetailIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_cleaned_eeg_disable))
            }
        } else if (status == Constants.RESULT_ERROR) {
            bind.resultStatus.setBackgroundResource(R.drawable.ic_setting_result_f)
            holder.mBinding!!.resultDetailIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_cleaned_eeg_disable))
        } else if (status == Constants.RESULT_PROCESSING || status== Constants.RESULT_PROGRESS || status == Constants.RESULT_READY) {
            bind.resultStatus.setBackgroundResource(R.drawable.icon_loading_result)
            holder.mBinding!!.resultDetailIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_cleaned_eeg_disable))
        } else if (status == Constants.RESULT_NONE) {
            bind.resultStatus.setBackgroundResource(R.drawable.ic_result_na)
            holder.mBinding!!.resultDetailIcon.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.ic_cleaned_eeg_disable))
        }

        if (mSettingResultList[position].careDate != null) {
            holder.mBinding!!.resultDate.text = CommonUtil.changeLocalDate(mSettingResultList[position].careDate, "yy.MM.dd") + "." + CommonUtil.changeLocalDate(mSettingResultList[position].careDate, "HH:mm")
        }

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
    }

    override fun getItemCount(): Int {
        return mSettingResultList.size
    }

    fun getMeasureDate(mPosition: Int): String? {
        return mSettingResultList[mPosition].careDate
    }

    fun getPatientName(mPosition: Int): String? {
        val lang = CommonUtil.userLocale.language
        return if (lang == Constants.LANG_KO || lang == Constants.LANG_JA)
            mSettingResultList[mPosition].lastName + " " + mSettingResultList[mPosition].firstName
        else
            mSettingResultList[mPosition].firstName + " " + mSettingResultList[mPosition].lastName
    }

    fun getItemCareId(mPosition: Int): String? {
        return mSettingResultList[mPosition].careId
    }

    fun getItemRequestId(mPosition: Int): String? {
        return mSettingResultList[mPosition].requestId
    }

    fun getItemHrvRequestId(mPosition: Int): String? {
        return mSettingResultList[mPosition].hrvRequestId
    }

    fun getItemCareDate(mPosition: Int): String? {
        return mSettingResultList[mPosition].careDate
    }

    fun getItemUuid(mPosition: Int): String? {
        return mSettingResultList[mPosition].uuid
    }

    fun getItemErrorMessage(mPosition: Int): String? {
        return mSettingResultList[mPosition].message
    }

    inner class SearchResultHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListItemSettingResultBinding?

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