package com.imedisync.isyncwave.view.resultMenu.localChartList.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.ListItemLocalChartBinding
import com.imedisync.isyncwave.databinding.ListItemSettingTherapyResultBinding
import com.imedisync.isyncwave.model.result.SettingResultListModel
import com.imedisync.isyncwave.model.room.EdfFileModel
import com.imedisync.isyncwave.model.room.RoomBaseModel
import com.imedisync.isyncwave.view.resultMenu.therapyResultList.adapter.SettingTherapyListAdapter
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class LocalChartAdapter : RecyclerView.Adapter<LocalChartAdapter.SearchResultHolder> {
    private var mContext: Context? = null

    private var mSettingResultList = ArrayList<EdfFileModel>()
    private var mSelectedList = ArrayList<Long>()

    private var mOnListClickListener: OnListClickListener? = null

    interface OnListClickListener {
        fun onReplayIconClick(mPosition: Int)
        fun onCheckedIconClick(mPosition: Long)
    }

    constructor(context: Context?, onListClickListener: OnListClickListener?) {
        mContext = context
        mOnListClickListener = onListClickListener
    }

    constructor(context: Context?, resultList: ArrayList<EdfFileModel>, onListClickListener: OnListClickListener?) {
        mContext = context
        mSettingResultList = resultList
        mOnListClickListener = onListClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SearchResultHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_local_chart, parent, false)
        return SearchResultHolder(view)
    }

    override fun onBindViewHolder(holder: SearchResultHolder, position: Int) {
        var context = mContext ?: return
        var data = mSettingResultList[position]
        val edfId = data.edfId ?: return
        val binding = holder.mBinding ?: return
        holder.setIsRecyclable(false)

        binding.resultCheckBox.setOnClickListener {
            mOnListClickListener!!.onCheckedIconClick(edfId)
        }
        val isChecked = mSelectedList.contains(edfId)

        if (isChecked) {
            holder.mBinding!!.resultCheckBox.isChecked = true
            holder.mBinding!!.bgItemSelected.visibility = View.VISIBLE
        } else {
            holder.mBinding!!.resultCheckBox.isChecked = false
            holder.mBinding!!.bgItemSelected.visibility = View.INVISIBLE
        }

        binding.resultDate.text = ""
        binding.resultPatientName.text = ""
        binding.resultStatus.text = ""
        binding.resultFileName.text = ""

        binding.resultDate.text =
            CommonUtil.changeDateFormat(data.date, "yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd HH:mm:ss")
        val lang = CommonUtil.userLocale.language
        binding.resultPatientName.text =
            if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                data.mPatientLastName + " " + data.mPatientFirstName
            } else {
                data.mPatientFirstName + " " + data.mPatientLastName
            }
        binding.resultStatus.text =  data.chartType
        binding.resultFileName.text = data.fileName
        binding.startButton.text = when (data.response) {
            1 -> context.getString(R.string.local_upload_title_status_s)
            0 -> "-"
            else ->"-"
        }

        binding.replayButton.setOnClickListener {
            mOnListClickListener!!.onReplayIconClick(position)
        }
    }

    override fun getItemCount(): Int {
        return mSettingResultList.size
    }

    inner class SearchResultHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListItemLocalChartBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }

    fun setSelectedItems(items: ArrayList<Long>) {
        mSelectedList.clear()
        mSelectedList.addAll(items)
        notifyDataSetChanged()
    }

    fun addItem(mResultList: MutableList<EdfFileModel>) {
        mSelectedList.clear()
        mSettingResultList.clear()
        mSettingResultList.addAll(mResultList)
        notifyDataSetChanged()
    }

    fun clear() {
        mSettingResultList.clear()
        notifyDataSetChanged()
    }

    fun checkClear() {
        mSelectedList.clear()
        notifyDataSetChanged()
    }
}