package com.imedisync.isyncwave.view.signUp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.ActivitySignUpBinding
import com.imedisync.isyncwave.view.signUp.signUpPrivacy.SignUpPrivacyFragment

class SignUpActivity : AppCompatActivity() {

    private lateinit var mBinding:ActivitySignUpBinding
    private lateinit var transaction: FragmentTransaction
    private var fragmentManager: FragmentManager? = null
    private var mOnKeyBackPressedListener: onKeyBackPressedListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_sign_up)

        mBinding = DataBindingUtil.setContentView(this, R.layout.activity_sign_up)
        mBinding.activity = this
        fragmentManager = supportFragmentManager

//        initFragment(SignUpFragment())
        initFragment(SignUpPrivacyFragment())
    }

    private fun initFragment(showFragment: Fragment) {
        val fm = supportFragmentManager
        for (i in 0 until fm.backStackEntryCount) {
            fm.popBackStack()
        }
        transaction = fm.beginTransaction()
        transaction.addToBackStack(null)
        transaction.replace(R.id.signUpContent_layout, showFragment).commitAllowingStateLoss()
    }

    interface onKeyBackPressedListener {
        fun onBackPressed()
    }

    fun setOnKeyBackPressedListener(listener: onKeyBackPressedListener?) {
        mOnKeyBackPressedListener = listener
    }

    override fun onBackPressed() {
        if (mOnKeyBackPressedListener != null) {
            mOnKeyBackPressedListener!!.onBackPressed()
        } else {
            val count = supportFragmentManager.backStackEntryCount
            if (count > 1) {   //popup message view back
                supportFragmentManager.popBackStack()
            } else {   //scan screen back
                if (mOnKeyBackPressedListener != null) {
                    setOnKeyBackPressedListener(null)
                }
                finish()
            }
        }
    }
}