package com.imedisync.isyncwave.view.settingMenu.openLicenseSetting.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.databinding.ListitemOpenLicenseBinding
import com.imedisync.isyncwave.model.myInfo.DeviceOpenLicenseModel
import com.imedisync.isyncwave.view.settingMenu.openLicenseSetting.adapter.ShowOpneLicenseAdapter.ShowOpneLicenseHolder
import java.util.*

class ShowOpneLicenseAdapter(private val mContext: Context, mData: ArrayList<DeviceOpenLicenseModel>) : RecyclerView.Adapter<ShowOpneLicenseHolder>() {
    private var mOpenLicense: MutableList<DeviceOpenLicenseModel> = ArrayList()
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShowOpneLicenseHolder {
        val mBinding = ListitemOpenLicenseBinding.inflate(LayoutInflater.from(mContext), parent, false)
        mBinding.healthCareListItem = this
        return ShowOpneLicenseHolder(mBinding)
    }

    override fun onBindViewHolder(holder: ShowOpneLicenseHolder, position: Int) {
        val mItem = mOpenLicense[position]
        holder.mBinding.licenseTitle.text = mItem.name
        holder.mBinding.licenseAddress.text = mItem.address
        holder.mBinding.licenseTitleDescription.text = mItem.description
    }

    override fun getItemCount(): Int {
        return mOpenLicense.size
    }

    fun getIsyncMeInfoItem(position: Int): DeviceOpenLicenseModel {
        return mOpenLicense[position]
    }

    fun setCommunityChattingItem(item: DeviceOpenLicenseModel) {
        if (!mOpenLicense.contains(item)) {
            mOpenLicense.add(item)
        }
        notifyDataSetChanged()
    }

    fun setDataClear() {
        mOpenLicense.clear()
        notifyDataSetChanged()
    }

    fun addAll(mdata: List<DeviceOpenLicenseModel>) {
        mOpenLicense.addAll(mdata)
        notifyDataSetChanged()
    }

    inner class ShowOpneLicenseHolder(var mBinding: ListitemOpenLicenseBinding) : RecyclerView.ViewHolder(mBinding.root)

    init {
        mOpenLicense = mData
    }
}