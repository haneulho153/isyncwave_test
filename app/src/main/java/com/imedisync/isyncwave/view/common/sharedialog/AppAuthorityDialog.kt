package com.imedisync.isyncwave.view.common.sharedialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.DialogAppAuthBinding

class AppAuthorityDialog //---------------------------------------------------------------------------------------------
// Constructors
//---------------------------------------------------------------------------------------------
(context: Context?, //---------------------------------------------------------------------------------------------
        // Fields
        //---------------------------------------------------------------------------------------------
 private val onClickListener: View.OnClickListener) : Dialog(context!!) {
    private lateinit var mBinding: DialogAppAuthBinding

    //---------------------------------------------------------------------------------------------
    // Override methods
    //---------------------------------------------------------------------------------------------
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.dialog_app_auth, null, false)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        mBinding.setDialog(this)
        setContentView(mBinding.getRoot())
        setCanceledOnTouchOutside(false)
        init()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
    }

    //---------------------------------------------------------------------------------------------
    // Implements methods (View)
    //---------------------------------------------------------------------------------------------
    //---------------------------------------------------------------------------------------------
    // Public methods
    //---------------------------------------------------------------------------------------------
    //---------------------------------------------------------------------------------------------
    // private methods
    //---------------------------------------------------------------------------------------------
    private fun init() {
        initView()
    }

    private fun initView() {
        setClickListener(onClickListener)
    }

    //---------------------------------------------------------------------------------------------
    // Implements methods (MyFolderContract)
    //---------------------------------------------------------------------------------------------
    private fun setClickListener(right: View.OnClickListener?) {
        if (right != null) {
            mBinding!!.dialogPositiveLayout.setOnClickListener(right)
        }
    }

}