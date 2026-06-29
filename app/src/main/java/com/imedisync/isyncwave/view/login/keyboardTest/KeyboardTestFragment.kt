package com.imedisync.isyncwave.view.login.keyboardTest

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.FragmentKeyboardTestBinding

class KeyboardTestFragment : Fragment() {

    private lateinit var mBinding : FragmentKeyboardTestBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        mBinding = FragmentKeyboardTestBinding.inflate(inflater, container, false)

        return mBinding.root
    }

    fun initView(){


    }
}