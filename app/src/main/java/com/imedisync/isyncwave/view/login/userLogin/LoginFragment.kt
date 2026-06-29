package com.imedisync.isyncwave.view.login.userLogin

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.OnSingleClickListener
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentLoginBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.doctor.iSyncMeProfileListResponseModel
import com.imedisync.isyncwave.model.login.LoginResponseModel
import com.imedisync.isyncwave.model.myInfo.UserDiseaseInfo
import com.imedisync.isyncwave.view.agencyTablet.findEmail.FindEmailFragment
import com.imedisync.isyncwave.view.agencyTablet.findPassword.FindPasswordFragment
import com.imedisync.isyncwave.view.agencyTablet.secureNewPassword.SecureNewPasswordDialog
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.signUp.SignUpActivity
import java.util.ArrayList
import java.util.regex.Pattern

class LoginFragment : BaseFragment(), LoginContract.View , ObserverListener {
    private var mPresenter: LoginContract.Presenter? = null
    private var mBinding: FragmentLoginBinding? = null

    private var mEmailData: String? = null
    private var mPassWordData: String? = null
    var subUser = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        super.onCreate(savedInstanceState)

        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_login, container, false)
        mBinding!!.setFragment(this)
        LoginPresenter(requireContext(), this)
        initView()
        return mBinding!!.getRoot()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_CANCELED) {
            if (resultCode == Activity.RESULT_OK) {
                when (requestCode) {
                    REQUEST_CREATE_ACCOUNT -> {
                        mBinding!!.loginEmailEditText.setText(data!!.getStringExtra("mEmail"))
                        mBinding!!.loginPasswordEditText.setText(data.getStringExtra("mPassword"))
                    }
                    REQUEST_FORGOT_PASSWORD -> {
                        mBinding!!.loginEmailEditText.setText(data!!.getStringExtra("mEmail"))
                        mBinding!!.loginPasswordEditText.setText(data.getStringExtra("mPassword"))
                    }
                    REQUEST_TUTORIAL -> if (SharedPreferencesUtil.authSubToken == 0 && subUser) { //선택한 부계정이 없지만 유저리스트는 있을 때
                    } else if (SharedPreferencesUtil.authSubToken == 0 && !subUser) { //선택한부계정이 없고 유저리스트도 없을때
                        startMyInfoUserAddFragment()
                    } else { //선택된 부계정이 있을때
                    }
                    else -> {
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mPresenter!!.setViewAlive(false)
        if (publisher != null) publisher!!.delete(this)
    }

    override fun responseLoginEmail(mLoginResData: LoginResponseModel) {
        setAutoLogin()
        SharedPreferencesUtil.userEmail = mBinding!!.loginEmailEditText.text.toString()
        if (mLoginResData.isSuccess) {
            if (mLoginResData.data != null) {
                SharedPreferencesUtil.adminUUID = mLoginResData.data.uid
                SharedPreferencesUtil.accessToken = mLoginResData.data.accessToken
                SharedPreferencesUtil.refreshToken = mLoginResData.data.refreshToken
                SharedPreferencesUtil.subDoctorUID = mLoginResData.data.uid
                SharedPreferencesUtil.measureDoctorUID = mLoginResData.data.uid
                SharedPreferencesUtil.authority = mLoginResData.data.authority
                Log.d(TAG, "TOKEN:" + mLoginResData.data)
            }

            if(mLoginResData.data!!.firstLogin){
                val secureNewPasswordDialog = SecureNewPasswordDialog(requireContext(), requireActivity(), SharedPreferencesUtil.adminUUID!!, Constants.PASSWORD_REGISTER)
                secureNewPasswordDialog.show()
            }else{
                startMainActivity()
            }
        } else {
            AlertMessageDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                    .setTitle(R.string.login_error_title)
                    .setMessage(mLoginResData.message.toString())
                    .setPositiveButton(R.string.common_0001, View.OnClickListener { })
                    .setCancelable(false)
                    .show()
        }
    }

    private fun startMainActivity() {
        val intent = Intent(context, MainActivity::class.java)
        startActivity(intent)
        requireActivity().finish()
    }

    override fun responseUserList(loginResponseModel: iSyncMeProfileListResponseModel) {
        if (loginResponseModel.isSuccess) {
            if (loginResponseModel.list != null) {
                if (loginResponseModel.list!!.size > 0) {
                    subUser = true
                    SharedPreferencesUtil.isShowMainUserSelect = false
                }
            }
        }
    }

    override fun responsePushRegister(model: BaseModel) {
        if (model.isSuccess) CommonUtil.setErrorMessageDialog(context, getString(R.string.login_error_title), getString(R.string.login_error_contents))
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun errorView(mResultCode: Int, mResultMessage: String) {
        AlertMessageDialog.Builder(context)
                .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                .setTitle(R.string.login_error_title)
                .setMessage(R.string.server_error)
                .setPositiveButton(R.string.common_0001, View.OnClickListener { })
                .setCancelable(false)
                .show()
    }

    private fun initView() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w(LoginFragment.TAG, "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }
            val mToken = task.result
            SharedPreferencesUtil.pushToken = mToken
            Log.d("Push mToken", mToken!!)
        })
        val android_id = Settings.Secure.getString(requireActivity().applicationContext.contentResolver, Settings.Secure.ANDROID_ID)
        SharedPreferencesUtil.deviceId = android_id
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)

        mBinding!!.loginButtonTextView.setOnClickListener(singleClickListener)
//        mBinding!!.createAccountTextView.setOnClickListener(singleClickListener)
        mBinding!!.loginForgotPasswordText.setOnClickListener(singleClickListener)
        mBinding!!.loginEmailDeleteImageView.setOnClickListener(singleClickListener)
        mBinding!!.loginPasswordDeleteImageView.setOnClickListener(singleClickListener)
        mBinding!!.buttonSignUp.setOnClickListener(singleClickListener)
        mBinding!!.buttonFindEmail.setOnClickListener(singleClickListener)
        mBinding!!.buttonFindPassword.setOnClickListener(singleClickListener)
        //        mBinding.nestedScrollView.setFillViewport(true);
        setEmailPasswordChangeListener()
        val isSaveId = SharedPreferencesUtil.isAutoLogin
        Log.d(TAG, "AUTO LOGIN isSaveId:$isSaveId")

        if (isSaveId) {
            mBinding!!.loginEmailEditText.setText(SharedPreferencesUtil.userEmail)
            mBinding!!.loginPasswordEditText.setText(SharedPreferencesUtil.userPassword)
            mBinding!!.loginAutoCheckinCheckBox.isChecked = true
            Log.d(TAG, "AUTO LOGIN save email:" + SharedPreferencesUtil.userEmail)
            Log.d(TAG, "AUTO LOGIN save pass:" + SharedPreferencesUtil.userPassword)
            Log.d(TAG, "AUTO LOGIN text email:" + mBinding!!.loginEmailEditText.text.toString())
            Log.d(TAG, "AUTO LOGIN save pass:" + mBinding!!.loginPasswordEditText.text.toString())
            loginUserAccount(mBinding!!.loginEmailEditText.text.toString(), mBinding!!.loginPasswordEditText.text.toString())
        } else {
//            mBinding.loginEmailEditText.setText("");
//            mBinding.loginPasswordEditText.setText("");
            mBinding!!.loginAutoCheckinCheckBox.isChecked = false
        }
        mBinding!!.changeView.layoutParams.height = CommonUtil.getScreenHeight(requireContext())
        mBinding!!.changeView.layoutParams.width = CommonUtil.getScreenWidth(requireContext())
        mBinding!!.changeView.requestLayout()
        mBinding!!.backgroundView.layoutParams.height = CommonUtil.getScreenHeight(requireContext())
        mBinding!!.backgroundView.layoutParams.width = CommonUtil.getScreenWidth(requireContext())
        mBinding!!.backgroundView.requestLayout()
    }

    private fun setEmailPasswordChangeListener() {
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
        mBinding!!.loginPasswordEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                if (!Pattern.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d~!@#$%^&*()+|=]{8,20}$", s.toString())) {
                    //todo hana
                }
            }
        })
    }

    private fun loginUserAccount(mEmailData: String?, mPassWordData: String?) {
        if (mEmailData != null && mPassWordData != null) {
            try {
                Log.d("TEST_LOGIN", "mEmailData:$mEmailData")
                Log.d("TEST_LOGIN", "mPassWordData:$mPassWordData")
                mPresenter!!.requestLoginEmail(mEmailData.trim(), mPassWordData.trim())
            } catch (e: Exception) {
                Log.e("TEST_LOGIN", "error:" + e.message)
            }
        } else {
            Toast.makeText(context, "Login failed! Please try again later", Toast.LENGTH_LONG).show()
        }
    }

    private fun startFindEmailFragment(){
        val fragment = FindEmailFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.main_layout, fragment)
        fragmentTransaction.commit()
    }

    private fun startCreateAccoutFragment() {
//        val fragment = SignUpPrivacyFragment()
//        val fragmentManager = requireActivity().supportFragmentManager
//        val fragmentTransaction = fragmentManager.beginTransaction()
//        fragmentTransaction.addToBackStack(null)
//        fragmentTransaction.replace(R.id.main_layout, fragment)
//        fragmentTransaction.commit()

        val intent = Intent(context, SignUpActivity::class.java)
        startActivity(intent)
    }

    private fun startForgotPasswordActivity() {
//        Intent intent = new Intent(getContext(), ForgotPasswordFragment.class);
//        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
//        startActivityForResult(intent, REQUEST_FORGOT_PASSWORD);

        val findPasswordFragment = FindPasswordFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.main_layout, findPasswordFragment)
        fragmentTransaction.commit()
    }

    private fun setAutoLogin() {
        if (mBinding!!.loginAutoCheckinCheckBox.isChecked) {
            SharedPreferencesUtil.isAutoLogin = true
            SharedPreferencesUtil.userEmail = mBinding!!.loginEmailEditText.text.toString()
            SharedPreferencesUtil.userPassword = mBinding!!.loginPasswordEditText.text.toString()
        } else {
            SharedPreferencesUtil.isAutoLogin = false
            SharedPreferencesUtil.userEmail = ""
            SharedPreferencesUtil.userPassword = ""
        }
    }

    override fun setmPresenter(mPresenter: LoginContract.Presenter?) {
        this.mPresenter = mPresenter
        this.mPresenter!!.setViewAlive(true)
    }

    private fun startMyInfoUserAddFragment() {
//        MyInfoUserAddFragment mMyInfoUserAddFragment = new MyInfoUserAddFragment();
//
//        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
//        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
//
//        fragmentTransaction.addToBackStack(null);
//        fragmentTransaction.replace(R.id.main_layout, mMyInfoUserAddFragment);
//        fragmentTransaction.commit();
    }

    fun keyboardHide(view: View?) {
        CommonUtil.hideKeyboard(requireView())
    }

    fun checkLayout(view: View?) {
        mBinding!!.loginAutoCheckinCheckBox.isChecked = !mBinding!!.loginAutoCheckinCheckBox.isChecked
    }

    var singleClickListener: OnSingleClickListener = object : OnSingleClickListener() {
        override fun onSingleClick(v: View?) {
            when (v?.id) {
                R.id.loginButton_textView -> {
                    mEmailData = mBinding!!.loginEmailEditText.text.toString()
                    mPassWordData = mBinding!!.loginPasswordEditText.text.toString()
                    loginUserAccount(mEmailData, mPassWordData)
                }
                R.id.button_sign_up -> startCreateAccoutFragment()
                R.id.button_find_email -> startFindEmailFragment()
//                R.id.button_find_password -> startForgotPasswordActivity()
                R.id.login_forgot_password_text -> startForgotPasswordActivity()
                R.id.loginEmailDelete_imageView -> {
                    mEmailData = null
                    mBinding!!.loginEmailEditText.setText(mEmailData)
                }
                R.id.loginPasswordDelete_imageView -> {
                    mPassWordData = null
                    mBinding!!.loginPasswordEditText.setText(mPassWordData)
                }
            }
        }
    }

    companion object {
        private val TAG = LoginFragment::class.java.simpleName

        //---------------------------------------------------------------------------------------------
        // Constants
        //---------------------------------------------------------------------------------------------
        private const val REQUEST_CREATE_ACCOUNT = 2000
        private const val REQUEST_FORGOT_PASSWORD = 2001
        private const val REQUEST_TUTORIAL = 2002
    }

    override fun update(objects: Array<Any>) {
        var observerPatten = arrayOf(objects)
        var observerUpdate = observerPatten[0][0]

        if (observerUpdate.equals(Constants.CREATE_USER_MODE)) {
            startMainActivity()
        }
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = GlobalApplication.instance!!.mObserverPublisher
//        GlobalApplication.getInstance().observerPublisher.add(this)
        publisher!!.add(this@LoginFragment)
    }

    override fun onResume() {
        super.onResume()
        try{
            if (requireArguments().getSerializable(Constants.USER_EMAIL) != null) {
                val userEmail = requireArguments().getSerializable(Constants.USER_EMAIL) as String
                if(userEmail.isNotEmpty()){
                    mBinding!!.loginEmailEditText.setText(userEmail)
                }
            }
        }catch (e: IllegalStateException){}
    }
}