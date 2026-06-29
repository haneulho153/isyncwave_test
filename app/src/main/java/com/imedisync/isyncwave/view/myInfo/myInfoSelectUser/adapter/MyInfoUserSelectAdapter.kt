package com.imedisync.isyncwave.view.myInfo.myInfoSelectUser.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.OnSingleClickListener
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.authSubToken
import com.imedisync.isyncwave.databinding.ListitemUserSelectBinding
import com.imedisync.isyncwave.model.doctor.iSyncMeProfileListResponseModel
import com.imedisync.isyncwave.view.myInfo.myInfoSelectUser.adapter.MyInfoUserSelectAdapter
import com.imedisync.isyncwave.view.myInfo.myInfoSelectUser.adapter.MyInfoUserSelectAdapter.UserSelectHolder
import java.util.*

class MyInfoUserSelectAdapter(context: Context?, profileModelList: MutableList<iSyncMeProfileListResponseModel.List>?, onListClickListener: OnListClickListener?) : RecyclerView.Adapter<UserSelectHolder>() {
    private var mContext: Context = context!!
    private var mProfileModelList: MutableList<iSyncMeProfileListResponseModel.List>? = profileModelList
    private var mOnListClickListener: OnListClickListener? = null

    interface OnListClickListener {
        fun onListClicked(mPosition: Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): UserSelectHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.listitem_user_select, parent, false)
        return UserSelectHolder(view)
    }

    override fun onBindViewHolder(holder: UserSelectHolder, position: Int) {
        val mItem = mProfileModelList!![position]
        holder.mBinding!!.userSelectListImage.setImageDrawable(ContextCompat.getDrawable(mContext!!, R.drawable.tablet_profile_default_img))
        try {
            if (mItem.profile != null && mItem.profile !== "") {
                Glide.with(mContext).load(mItem.profile).diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true).circleCrop().into(holder.mBinding!!.userSelectListImage)
            }
        } catch (e: NullPointerException) {
            holder.mBinding!!.userSelectListImage.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.tablet_profile_default_img))
        }
        holder.mBinding!!.userSelectListName.visibility = View.GONE
        holder.mBinding!!.userSelectListLayout.visibility = View.GONE
        holder.mBinding!!.profileEmptyImageView.visibility = View.GONE
        holder.mBinding!!.userSelectListCheckImage.visibility = View.GONE
        if (mItem.id == 0) {
            holder.mBinding!!.profileEmptyImageView.visibility = View.VISIBLE
            holder.mBinding!!.profileLayout.setOnClickListener(null)
        } else {
            val lang = CommonUtil.userLocale.language
            if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                if (mProfileModelList!![position].lastName == null || mProfileModelList!![position].lastName == null) {
                    holder.mBinding!!.userSelectListName.text = mProfileModelList!![position].name
                } else {
                    holder.mBinding!!.userSelectListName.text = mProfileModelList!![position].lastName + " " + mProfileModelList!![position].firstName
                }
            } else {
                if (mProfileModelList!![position].lastName == null || mProfileModelList!![position].lastName == null) {
                    holder.mBinding!!.userSelectListName.text = mProfileModelList!![position].name
                } else {
                    holder.mBinding!!.userSelectListName.text = mProfileModelList!![position].firstName + " " + mProfileModelList!![position].lastName
                }
            }
            holder.mBinding!!.userSelectListLayout.visibility = View.VISIBLE
            holder.mBinding!!.userSelectListName.visibility = View.VISIBLE
            if (authSubToken == mItem.id) holder.mBinding!!.userSelectListCheckImage.visibility = View.VISIBLE
            holder.mBinding!!.profileLayout.setOnClickListener(object : OnSingleClickListener() {
                override fun onSingleClick(v: View?) {
                    mOnListClickListener!!.onListClicked(position)
                }
            })
        }
    }

    val adminUid: String?
        get() {
            for (i in mProfileModelList!!.indices) {
                if (mProfileModelList!![i].authority == Constants.ROLE_ORG_ADMIN) return mProfileModelList!![i].uid
            }
            return ""
        }

    override fun getItemCount(): Int {
        return mProfileModelList!!.size
    }

    fun setAllProfileListItem(item: ArrayList<iSyncMeProfileListResponseModel.List>?) {
        if (item != null) {
            for (mdata in item) {
                if (!mProfileModelList!!.contains(mdata)) {
                    mProfileModelList!!.add(mdata)
                }
            }
        }
        if (mProfileModelList!!.size <= 4) {
            var i = 0
            while (mProfileModelList!!.size < 5) {
                mProfileModelList!!.add(mProfileModelList!!.size, iSyncMeProfileListResponseModel.List())
                i++
            }
        }
        notifyDataSetChanged()
    }

    fun setProfileListItem(item: iSyncMeProfileListResponseModel.List) {
        if (!mProfileModelList!!.contains(item)) {
            mProfileModelList!!.add(item)
        }
        notifyDataSetChanged()
    }

    inner class UserSelectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var mBinding: ListitemUserSelectBinding?

        init {
            mBinding = DataBindingUtil.bind(itemView)
        }
    }

    fun getDataInfo(mPosition: Int): iSyncMeProfileListResponseModel.List {
        return mProfileModelList!![mPosition]
    }

    companion object {
        private val TAG = MyInfoUserSelectAdapter::class.java.simpleName
        private fun getAge(birthYear: String): Int {
            Log.d(TAG, "birthYear:$birthYear")
            val current = Calendar.getInstance()
            val currentYear = current[Calendar.YEAR]
            val currentMonth = current[Calendar.MONTH] + 1
            val currentDay = current[Calendar.DAY_OF_MONTH]
            val mYear = birthYear.substring(0, 4).toInt()
            val mMonth = birthYear.substring(5, 7).toInt()
            val mDay = birthYear.substring(8, 10).toInt()
            var age = currentYear - mYear
            // 생일 안 지난 경우 -1
            if (mMonth * 100 + mDay > currentMonth * 100 + currentDay) age--
            return age
        }
    }

    init {
        mProfileModelList = profileModelList
        mOnListClickListener = onListClickListener
    }
}