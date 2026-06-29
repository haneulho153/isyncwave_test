package com.imedisync.isyncwave.view.login.permissionCheck

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.databinding.FragmentPermissionCheckBinding

class PermissionCheckFragment(onClickListener: View.OnClickListener) : BaseFragment(){
    private var mBinding: FragmentPermissionCheckBinding? = null
    private val mOnClickListener = onClickListener

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_permission_check, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    private fun initView() {
        setClickListener(mOnClickListener)
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    private fun setClickListener(confirmButton: View.OnClickListener?) {
        if (confirmButton != null) {
            mBinding!!.ConfirmButton.setOnClickListener(confirmButton)
        }
    }

    companion object {
        private val TAG = PermissionCheckFragment::class.java.simpleName
    }
}