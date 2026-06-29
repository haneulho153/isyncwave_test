package com.imedisync.isyncwave.view.agencyTablet.addDepartment.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil.userLocale
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.authority
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.subDoctorUID
import com.imedisync.isyncwave.databinding.ListItemAddDepartmentBinding
import com.imedisync.isyncwave.databinding.ListItemSettingUserBinding
import com.imedisync.isyncwave.model.department.DepartmentModel
import com.imedisync.isyncwave.model.doctor.UserListResponseModel
import java.util.*

class AddDepartmentAdapter : RecyclerView.Adapter<AddDepartmentAdapter.AddDepartmentHolder> {
    private var mContext: Context? = null
    private var resultModelList: MutableList<DepartmentModel.Data> = ArrayList()
    private var onListClickListener: OnListClickListener? = null

    interface OnListClickListener {
       fun onListClicked(mPosition: Int)
    }

    constructor(context: Context?, onListClickListener: OnListClickListener) {
        mContext = context
        this.onListClickListener = onListClickListener
    }

    constructor(context: Context?, profileModelList: MutableList<DepartmentModel.Data>, onListClickListener: OnListClickListener) {
        mContext = context
        resultModelList = profileModelList
        this.onListClickListener = onListClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): AddDepartmentHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_add_department, parent, false)
        return AddDepartmentHolder(view)
    }

    override fun onBindViewHolder(holder: AddDepartmentHolder, position: Int) {
        holder.mBinding!!.departmentName.setText(resultModelList.get(position).name)
        holder.mBinding!!.deleteButton.setOnClickListener { onListClickListener!!.onListClicked(resultModelList.get(position).id!!) }
    }

    override fun getItemCount(): Int {
        return resultModelList.size
    }

    fun addItem(resultList : MutableList<DepartmentModel.Data>){
        resultModelList = resultList
        notifyDataSetChanged()
    }

    fun clear() {
        resultModelList.clear()
        notifyDataSetChanged()
    }

    inner class AddDepartmentHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListItemAddDepartmentBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }
}
