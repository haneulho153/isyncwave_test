package com.imedisync.isyncwave.view.signUp.signUpComplete

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentSignUpCompleteBinding
import com.imedisync.isyncwave.view.login.userLogin.LoginFragment

class SignUpCompleteFragment : Fragment() {
    private lateinit var mBinding:FragmentSignUpCompleteBinding

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        CommonUtil.transStautsBar(requireActivity())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment

        mBinding = FragmentSignUpCompleteBinding.inflate(inflater, container, false)

        initUI()
        return mBinding.root
    }

    private fun initUI(){

        val userEmail = requireArguments().getSerializable(Constants.USER_EMAIL) as String

        mBinding.textSignUpCompleteDesc2.text = getString(R.string.sign_up_registration_description_1 , userEmail)

        mBinding.buttonConfirm.setOnClickListener {
//            val fragment = LoginFragment()
//            val fragmentManager = requireActivity().supportFragmentManager
//            val fragmentTransaction = fragmentManager.beginTransaction()
//            fragmentManager.beginTransaction().remove(this@SignUpCompleteFragment).commit()
//            fragmentTransaction.replace(R.id.main_layout, fragment)
//            fragmentTransaction.commit()

            requireActivity().finish()
        }
    }
}