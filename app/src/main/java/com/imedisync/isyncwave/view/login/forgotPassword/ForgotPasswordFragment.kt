package com.imedisync.isyncwave.view.login.forgotPassword

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.util.CommonUtil.refreshTokenFailReStart
import com.imedisync.isyncwave.common.util.CommonUtil.showToast
import com.imedisync.isyncwave.common.util.CommonUtil.showToastLong
import com.imedisync.isyncwave.databinding.FragmentForgotPasswordBinding
import com.imedisync.isyncwave.model.login.ForgotPasswordResponseModel
import com.imedisync.isyncwave.view.login.UserStartActivity
import java.util.regex.Pattern

class ForgotPasswordFragment : BaseFragment(), ForgotPasswordContract.View, View.OnClickListener {
    private var mPresenter: ForgotPasswordContract.Presenter? = null
    private var mBinding: FragmentForgotPasswordBinding? = null
    private var mEmailData: String? = null
    private var mVerifyCode: String? = null
    private val mPassWordData: String? = null
    private var mRePassWordData: String? = null
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        super.onCreate(savedInstanceState)
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_forgot_password, container, false)
        mBinding!!.setFragment(this)
        ForgotPasswordPresenter(requireContext(), this)
        initView()
        return mBinding!!.getRoot()
    }

    override fun onStart() {
        super.onStart()
    }

    override fun onDestroy() {
        super.onDestroy()
        mPresenter!!.setViewAlive(false)
    }

    override fun responseForgotPasswordGetConfirmCode(mForgotPassResData: ForgotPasswordResponseModel?) {
        if (mForgotPassResData!!.success) {
            mBinding!!.forgotPasswordConfirmCode.visibility = View.VISIBLE
            showToast(R.string.i_auth_code_send_success)
        } else {
            showToast(R.string.isync_confirm_code_send_fail)
        }
    }

    override fun responseForgotPasswordConfirmCode(mForgotPassResData: ForgotPasswordResponseModel?) {
        if (mForgotPassResData!!.success) {
            mBinding!!.loginConfirmCodeImageView.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.ic_login_confirm_code_ok))
            mBinding!!.signupButtonTextView.visibility = View.VISIBLE
            showToast(R.string.i_auth_code_confirm_success)
        } else {
            showToast(R.string.isync_confirm_code_fail)
        }
    }

    override fun responseForgotPassword(mForgotPassResData: ForgotPasswordResponseModel?) {
        if (mForgotPassResData!!.success) {
            showToastLong(requireContext().resources.getString(R.string.i_password_change_success))
            (activity as UserStartActivity?)!!.moveLoginActivity(mPassWordData, mEmailData)
        }
    }

    override fun refreshFail() {
        refreshTokenFailReStart(activity)
    }

    override fun responseForgotPasswordGetConfirmCodeForAccessToken(mEmail: String?) {
        mPresenter!!.requestForgotPasswordGetConfirmCodeForAccessToken(mEmail)
    }

    override fun responseForgotPasswordConfirmCodeForAccessToken(mEmail: String?, mVerifyCode: String?) {
        mPresenter!!.requestForgotPasswordConfirmCodeForAccessToken(mEmail, mVerifyCode)
    }

    override fun responseForgotPasswordForAccessToken(mEmail: String?, mVerifyCode: String?) {
        mPresenter!!.requestForgotPasswordForAccessToken(mEmail, mVerifyCode)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.confirm_textView -> {
                mEmailData = mBinding!!.loginEmailEditText.text.toString()
                //                mBinding.confirmTextView.setVisibility(View.VISIBLE);
                passwordResetGetConfirmCode(mEmailData)
            }
            R.id.loginConfirmCode_button -> {
                mEmailData = mBinding!!.loginEmailEditText.text.toString()
                mVerifyCode = mBinding!!.loginConfirmCodeEditText.text.toString()
                hideKeyborad()
                passwordResetConfirmCode(mEmailData, mVerifyCode)
            }
            R.id.confirmButton_textView -> {
                mEmailData = mBinding!!.loginEmailEditText.text.toString()
                mRePassWordData = mBinding!!.verifyPasswordEditText.text.toString()
                passwordReset(mEmailData, mRePassWordData)
            }
            R.id.signup_Button_textView -> changePasswordResetView()
            R.id.loginEmailDelete_imageView -> {
                mEmailData = null
                mBinding!!.loginEmailEditText.setText(mEmailData)
            }
            R.id.loginConfirmCode_imageView -> {
                mVerifyCode = null
                mBinding!!.loginConfirmCodeEditText.setText(mVerifyCode)
            }
            R.id.password_imageView_on -> {
                mBinding!!.passwordImageViewOn.visibility = View.GONE
                mBinding!!.passwordImageViewOff.visibility = View.VISIBLE
                mBinding!!.passwordEditText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                mBinding!!.passwordEditText.transformationMethod = PasswordTransformationMethod.getInstance()
                mBinding!!.verifyPasswordEditText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                mBinding!!.verifyPasswordEditText.transformationMethod = PasswordTransformationMethod.getInstance()
            }
            R.id.password_imageView_off -> {
                mBinding!!.passwordImageViewOn.visibility = View.VISIBLE
                mBinding!!.passwordImageViewOff.visibility = View.GONE
                mBinding!!.passwordEditText.inputType = InputType.TYPE_CLASS_TEXT
                mBinding!!.verifyPasswordEditText.inputType = InputType.TYPE_CLASS_TEXT
            }
            R.id.verify_password_imageView -> {
                mRePassWordData = null
                mBinding!!.verifyPasswordEditText.setText(mRePassWordData)
            }
        }
    }

    private fun initView() {
        mBinding!!.confirmTextView.setOnClickListener(this)
        mBinding!!.loginConfirmCodeButton.setOnClickListener(this)
        mBinding!!.signupButtonTextView.setOnClickListener(this)
        mBinding!!.loginEmailDeleteImageView.setOnClickListener(this)
        mBinding!!.loginConfirmCodeEditText.setOnClickListener(this)
        mBinding!!.passwordImageViewOn.setOnClickListener(this)
        mBinding!!.passwordImageViewOff.setOnClickListener(this)
        mBinding!!.verifyPasswordImageView.setOnClickListener(this)
        mBinding!!.confirmButtonTextView.setOnClickListener(this)
        mBinding!!.loginEmailEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                if (!Patterns.EMAIL_ADDRESS.matcher(s.toString()).matches()) {
                    mBinding!!.loginEmailInfoLayout.visibility = View.VISIBLE
                } else {
                    mBinding!!.loginEmailInfoLayout.visibility = View.GONE
                }
            }
        })
        mBinding!!.passwordEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun afterTextChanged(editable: Editable) {

                if (Pattern.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[~!@#\$%^&*()+|=])[A-Za-z\\d~!@#\$%^&*()+|=]{8,20}\$", mBinding!!.passwordEditText.text.toString()))
                    mBinding!!.pwRuleConfirmHint.visibility = View.GONE
                else
                    mBinding!!.pwRuleConfirmHint.visibility = View.VISIBLE


                if (editable.length > 0
                        && mBinding!!.passwordEditText.text.toString().trim { it <= ' ' } == mBinding!!.verifyPasswordEditText.text.toString().trim { it <= ' ' }) {
                    mBinding!!.verifyPasswordImageView.visibility = View.VISIBLE
                } else {
                    mBinding!!.verifyPasswordImageView.visibility = View.GONE
                }
            }
        })
        mBinding!!.verifyPasswordEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun afterTextChanged(editable: Editable) {
                if (mBinding!!.passwordEditText.text.toString().trim { it <= ' ' } == mBinding!!.verifyPasswordEditText.text.toString().trim { it <= ' ' }  && editable.length == mBinding!!.passwordEditText.text.length) {
                    mBinding!!.verifyPasswordImageView.visibility = View.VISIBLE
                    mBinding!!.pwConfirmHint.visibility = View.GONE
                } else {
                    mBinding!!.verifyPasswordImageView.visibility = View.GONE
                    mBinding!!.pwConfirmHint.visibility = View.VISIBLE
                }
            }
        })
    }

    private fun passwordResetGetConfirmCode(mEmail: String?) {
        if (mEmail != null) {
            try {
                Log.d(TAG, "Email:$mEmail")
                mPresenter!!.requestForgotPasswordGetConfirmCode(mEmail)
            } catch (e: Exception) {
                Log.e(TAG, "error:" + e.message)
            }
        } else {
            Toast.makeText(context, "Login failed! Please try again later", Toast.LENGTH_LONG).show()
        }
    }

    private fun passwordResetConfirmCode(mEmail: String?, mVerifyCode: String?) {
        if (mEmail != null && mVerifyCode != null) {
            try {
                Log.d(TAG, "Email:$mEmail")
                Log.d(TAG, "mVerifyCode:$mVerifyCode")
                mBinding!!.confirmTextView.text = getString(R.string.isync_create_account_get_re_create_account_text)
                mPresenter!!.requestForgotPasswordConfirmCode(mEmail, mVerifyCode)
            } catch (e: Exception) {
                Log.e(TAG, "error:" + e.message)
            }
        } else {
            Toast.makeText(context, "Login failed! Please try again later", Toast.LENGTH_LONG).show()
        }
    }

    private fun passwordReset(mEmail: String?, mRePassWordData: String?) {
        if (mEmail != null && mRePassWordData != null) {
            try {
                Log.d(TAG, "Email:$mEmail")
                Log.d(TAG, "mRePassWordData:$mRePassWordData")
                mPresenter!!.requestForgotPassword(mEmail, mRePassWordData)
            } catch (e: Exception) {
                Log.e(TAG, "error:" + e.message)
            }
        } else {
            Toast.makeText(context, "Login failed! Please try again later", Toast.LENGTH_LONG).show()
        }
    }

    private fun changePasswordResetView() {
        mBinding!!.createAccountTitleText.text = getString(R.string.isync_forgot_password_input_title_text)
        mBinding!!.createAccountDescriptionText.text = getString(R.string.isync_forgot_password_input_description_text)
        mBinding!!.confirmCodeLayout.visibility = View.GONE
        mBinding!!.resetPasswordLayout.visibility = View.VISIBLE
    }

    override fun setmPresenter(mPresenter: ForgotPasswordContract.Presenter?) {
        this.mPresenter = mPresenter
        this.mPresenter!!.setViewAlive(true)
    }

    private fun hideKeyborad() {
        val mKeyBoard = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        mKeyBoard.hideSoftInputFromWindow(mBinding!!.confirmTextView.windowToken, 0)
    }

    companion object {
        private val TAG = ForgotPasswordFragment::class.java.simpleName
    }
}