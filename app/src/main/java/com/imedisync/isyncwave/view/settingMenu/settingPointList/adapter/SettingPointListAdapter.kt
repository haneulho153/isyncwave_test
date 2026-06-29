package com.imedisync.isyncwave.view.settingMenu.settingPointList.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.ListItemSettingPointBinding
import com.imedisync.isyncwave.model.setting.SettingPointModel.ChargeList
import com.imedisync.isyncwave.view.settingMenu.settingPointList.adapter.SettingPointListAdapter.SettingPointListHolder
import java.util.*

class SettingPointListAdapter(context: Context?, private val onListClickListener: OnListClickListener) : RecyclerView.Adapter<SettingPointListHolder>() {
    private var mContext: Context? = null
    private val mResponseModels = ArrayList<ChargeList>()

    interface OnListClickListener {
        fun onListClicked(mPosition: Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SettingPointListHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_setting_point, parent, false)
        return SettingPointListHolder(view)
    }

    override fun onBindViewHolder(holder: SettingPointListHolder, position: Int) {
        val resultList = mResponseModels[position]
        holder.mBinding!!.pointDate.text = CommonUtil.changeLocalDate(resultList.chargeTime, "yyyy-MM-dd HH:mm")
        holder.mBinding!!.pointAmount.text = Integer.toString(resultList.amount)
        holder.mBinding!!.pointCharge.text = resultList.chargePoint
        holder.mBinding!!.pointRemain.text = resultList.remainPoint

        holder.mBinding!!.listLayout.setOnClickListener { onListClickListener.onListClicked(position) }
    }

    override fun getItemCount(): Int {
        return mResponseModels.size
    }

    fun setPointList(responseModels: ArrayList<ChargeList>) {
        mResponseModels.addAll(responseModels)
        notifyDataSetChanged()
    }

    inner class SettingPointListHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListItemSettingPointBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }

    init {
        mContext = context
    }
}