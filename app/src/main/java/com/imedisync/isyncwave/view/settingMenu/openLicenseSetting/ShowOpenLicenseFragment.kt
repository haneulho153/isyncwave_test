package com.imedisync.isyncwave.view.settingMenu.openLicenseSetting

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.databinding.FragmentShowOpneLicenseBinding
import com.imedisync.isyncwave.model.myInfo.DeviceOpenLicenseModel
import com.imedisync.isyncwave.view.settingMenu.openLicenseSetting.adapter.ShowOpneLicenseAdapter
import java.util.*

class ShowOpenLicenseFragment : BaseFragment() {
    private var mBinding: FragmentShowOpneLicenseBinding? = null
    private val mOpenLicense = ArrayList<DeviceOpenLicenseModel>()
    private var mAdapter: ShowOpneLicenseAdapter? = null
    private val mEmailData: String? = null
    private val mConfirmCodeData: String? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_show_opne_license, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy")
    }

    private fun initView() {
        setData()
        mBinding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.eeg_background_color))
        mAdapter = context?.let { ShowOpneLicenseAdapter(it, mOpenLicense) }
        mBinding!!.openLicenseList.layoutManager = LinearLayoutManager(context)
        mBinding!!.openLicenseList.adapter = mAdapter
    }

    private fun setData() {
        //OkHttp
        var mData = DeviceOpenLicenseModel()
        mData.name = "OkHttp"
        mData.address = "http://www.apache.org/licenses/LICENSE-2.0.txt"
        mData.description = """
            Copyright 2014 Square, Inc.
            Apache License 2.0
            """.trimIndent()
        mOpenLicense.add(mData)

        //RecyclerView
        mData = DeviceOpenLicenseModel()
        mData.name = "Advanced RecyclerView"
        mData.address = "https://github.com/h6ah4i/android-advancedrecyclerview"
        mData.description = """
            Copyright (C) 2015 Haruki Hasegawa
            Apache License 2.0
            """.trimIndent()
        mOpenLicense.add(mData)

        //glide
        mData = DeviceOpenLicenseModel()
        mData.name = "Glide"
        mData.address = "https://github.com/bumptech/glide"
        mData.description = """
            Copyright 2014 Google, Inc. All rights reserved.
            Apache License 2.0
            """.trimIndent()
        mOpenLicense.add(mData)

        //TreeView
        mData = DeviceOpenLicenseModel()
        mData.name = "TreeView"
        mData.address = "https://github.com/bmelnychuk/AndroidTreeView"
        mData.description = """
            2018 Philipp Jahoda
            Apache License 2.0
            """.trimIndent()
        mOpenLicense.add(mData)

        //MPAndroidChart
        mData = DeviceOpenLicenseModel()
        mData.name = "MPAndroidChart"
        mData.address = "https://github.com/PhilJay/MPAndroidChartCopyright"
        mData.description = """
            Version 2.0, January 2004
            Apache License 2.0
            """.trimIndent()
        mOpenLicense.add(mData)

        //WebRTC
        mData = DeviceOpenLicenseModel()
        mData.name = "Licensewebrtc"
        mData.address = "https://webrtc.org/support/license"
        mData.description = "Copyright (c) 2011, The WebRTC project authors. All rights reserved."
        mOpenLicense.add(mData)

        //Google Firebase for Android
        mData = DeviceOpenLicenseModel()
        mData.name = "Google Firebase for Android"
        mData.address = "https://firebase.google.com/docs/android/setupCopyright"
        mData.description = "2015 Google, IncApache License 2.0"
        mOpenLicense.add(mData)

        //CircleProgress
        mData = DeviceOpenLicenseModel()
        mData.name = "CircleProgress"
        mData.address = "https://github.com/lzyzsd/CircleProgress"
        mData.description = "Copyright (C) 2014 Bruce Lee <bruceinpeking#gmail.com>"
        mOpenLicense.add(mData)
    }

    companion object {
        private val TAG = ShowOpenLicenseFragment::class.java.simpleName
    }
}