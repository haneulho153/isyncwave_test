package com.imedisync.isyncwave.view.agencyTablet.settingUserAccount.adpater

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
import com.imedisync.isyncwave.databinding.ListItemSettingUserBinding
import com.imedisync.isyncwave.model.doctor.UserListResponseModel
import java.util.*

class SettingUserAccountAdapter : RecyclerView.Adapter<SettingUserAccountAdapter.SearchPatientHolder> {
    private var mContext: Context? = null
    private var mProfileModelList: MutableList<UserListResponseModel.Content> = ArrayList()
    private var onListClickListener: OnListClickListener

    interface OnListClickListener {
       fun onListClicked(mPosition: Int)
    }

    constructor(context: Context?, onListClickListener: OnListClickListener) {
        mContext = context
        this.onListClickListener = onListClickListener
    }

    constructor(context: Context?, profileModelList: MutableList<UserListResponseModel.Content>, onListClickListener: OnListClickListener) {
        mContext = context
        mProfileModelList = profileModelList
        this.onListClickListener = onListClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SearchPatientHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_setting_user, parent, false)
        return SearchPatientHolder(view)
    }

    override fun onBindViewHolder(holder: SearchPatientHolder, position: Int) {
        holder.mBinding!!.userlistNo.text = ""
        holder.mBinding!!.userlistName.text = ""
        holder.mBinding!!.userlistDeparture.text = ""
        holder.mBinding!!.userlistLicenseNo.text = ""
        holder.mBinding!!.editButton.setOnClickListener(null)
        holder.mBinding!!.userlistNo.text = (position + 1).toString()
        val lang = userLocale.language
        if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
            if (mProfileModelList[position].lastName == null || mProfileModelList[position].lastName == null) {
                holder.mBinding!!.userlistName.text = mProfileModelList[position].name
            } else {
                holder.mBinding!!.userlistName.text = mProfileModelList[position].lastName + " " + mProfileModelList[position].firstName
            }
        } else {
            if (mProfileModelList[position].lastName == null || mProfileModelList[position].lastName == null) {
                holder.mBinding!!.userlistName.text = mProfileModelList[position].name
            } else {
                holder.mBinding!!.userlistName.text = mProfileModelList[position].firstName + " " + mProfileModelList[position].lastName
            }
        }
        holder.mBinding!!.userlistDeparture.text = mProfileModelList[position].deptName
        holder.mBinding!!.userlistLicenseNo.text = mProfileModelList[position].email
        if (!authority!!.contains(Constants.ROLE_ADMIN)) {
            if (mProfileModelList[position].uid == subDoctorUID) {
                holder.mBinding!!.editButton.background = ContextCompat.getDrawable(mContext!!, R.drawable.selector_create_account_code_button)
                holder.mBinding!!.editButton.setTextColor(mContext!!.resources.getColorStateList(R.color.selector_button_text, null))
                holder.mBinding!!.editButton.setOnClickListener { onListClickListener.onListClicked(position) }
            } else {
                holder.mBinding!!.editButton.background = ContextCompat.getDrawable(mContext!!, R.drawable.setting_user_account_edit_button_disable)
                holder.mBinding!!.editButton.setTextColor(ContextCompat.getColor(mContext!!, R.color.color_dbe2ed))
            }
        } else {
            holder.mBinding!!.editButton.background = ContextCompat.getDrawable(mContext!!, R.drawable.selector_create_account_code_button)
            holder.mBinding!!.editButton.setTextColor(mContext!!.resources.getColorStateList(R.color.selector_button_text, null))
            holder.mBinding!!.editButton.setOnClickListener { onListClickListener.onListClicked(position) }
        }
    }

    override fun getItemCount(): Int {
        return mProfileModelList.size
    }

    fun clear() {
        mProfileModelList.clear()
        notifyDataSetChanged()
    }

    fun addItem(mUserModelList: ArrayList<UserListResponseModel.Content>) {
        //mProfileModelList.addAll(mUserModelList)


        for (mdata in mUserModelList) {
            if (!mdata.uid.equals(SharedPreferencesUtil.adminUUID)) {
                mProfileModelList!!.add(mdata)
            }
        }

        notifyDataSetChanged()
    }

    fun getUserId(mPosition: Int): String? {
        return mProfileModelList[mPosition].uid
    }

    fun getUserEmail(mPosition: Int): String? {
        return mProfileModelList[mPosition].email
    }

    inner class SearchPatientHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListItemSettingUserBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }
}