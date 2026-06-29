package com.imedisync.isyncwave.view.agencyTablet.secureNewPassword

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentActivity
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.Constants.PASSWORD_UPDATE
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.DialogNewSecurePasswordBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.view.agencyTablet.editUserAccount.EditUserAccountFragment
import com.imedisync.isyncwave.view.login.userLogin.LoginFragment
import com.imedisync.isyncwave.view.myInfo.myInfoSelectUser.MyInfoUserSelectFragment
import java.util.*
import java.util.regex.Pattern

class SecureNewPasswordDialog(context: Context, activity: FragmentActivity, uid: String, mType: String) : Dialog(context, R.style.CustomDialogTransparent), SecureNewPasswordContract.View {
    lateinit var binding: DialogNewSecurePasswordBinding
    var presenter: SecureNewPasswordContract.Presenter? = null
    var textPattern = false
    var mActivity: FragmentActivity
    private val adminUid: String
    private val uid: String
    private val type: String

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.dialog_new_secure_password, null, false)
        binding.setDialog(this)
        setContentView(binding.getRoot())
        setCancelable(false)
        setCanceledOnTouchOutside(true)
        init()
    }

    private fun init() {
        presenter = SecureNewPasswordPresenter(context, this)

        if(!type.equals(PASSWORD_UPDATE)){
            binding!!.passwordLayout.layoutParams.height = CommonUtil.dpToPx(context, 390f).toInt()
            binding!!.passwordLayout.requestLayout()

            binding.existingPasswordLayout.visibility = View.GONE
        } else {
        }
        val lang = Locale.getDefault(Locale.Category.DISPLAY).language.toString()
        if (lang == "ko" || lang == "ja") {
            binding!!.passwordLayout.layoutParams.width = CommonUtil.dpToPx(context, 700f).toInt()
            binding!!.passwordLayout.requestLayout()
        }else{
            binding!!.passwordLayout.layoutParams.width = CommonUtil.dpToPx(context, 1000f).toInt()
            binding!!.passwordLayout.requestLayout()
        }

        binding.newPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun afterTextChanged(editable: Editable) {
                textPattern(editable)
            }
        })
        binding.inputRePassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun afterTextChanged(editable: Editable) {
                if (binding!!.newPassword.text.toString().trim { it <= ' ' } == binding!!.newPassword.text.toString().trim { it <= ' ' } && editable.length == binding!!.newPassword.text.length) {
                    binding!!.inputRePasswordHint.text = context.getString(R.string.input_new_password_confirm_input_new_password_hint_5)
                } else {
                    binding!!.inputRePasswordHint.text = context.getString(R.string.input_new_password_confirm_input_new_password_hint_4)
                }
            }
        })
    }

    override fun errorView(mResultCode: Int, mResultMessage: String) {}
    override fun responseFirstResetPassword(result: BaseModel) {
        if (result.isSuccess) {
            dismiss()
            AlertMessageDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                    .setTitle(R.string.dialog_secure_password_title)
                    .setMessage(R.string.i_password_change_success)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {
                        dismiss()
                        if(type.equals(PASSWORD_UPDATE)){
                            GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(LoginFragment::class.java, arrayOf(Constants.CREATE_USER_MODE))
                        } else{
                            GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(EditUserAccountFragment::class.java, arrayOf(Constants.EDITOR_USER_MODE))
                        }
                    })
                    .setCancelable(false)
                    .show()
        } else {
            CommonUtil.setErrorMessageDialog(context, context.getString(R.string.dialog_secure_password_title), result.message)
        }
    }

    override fun responseUpdatePassword(baseModel: BaseModel) {
        TODO("Not yet implemented")
    }

    private fun textPattern(s: Editable) :Boolean{
//        val passwordLength = s.toString().trim { it <= ' ' }.length
//        if (passwordLength < 8) {
//            binding!!.inputIdHint.text = context.getString(R.string.input_new_password_confirm_input_new_password_hint_1)
//            return false
//        }

        if (!Pattern.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[~!@#\$%^&*()+|=])[A-Za-z\\d~!@#\$%^&*()+|=]{8,20}\$", s)) {
            binding.inputIdHint.text = context.getString(R.string.input_create_user_error_1)
            return false
        }else{
            binding.inputIdHint.text = ""
        }

        return true
    }

    override fun refreshFail() {}
    fun confirm(view: View?) {
        if(!type.equals(PASSWORD_UPDATE)){
            if (binding.newPassword.text.toString().trim { it <= ' ' } == binding.inputRePassword.text.toString().trim { it <= ' ' } && CommonUtil.getClick(view)) {
                presenter!!.requestFirstResetPassword(uid, binding.inputRePassword.text.toString().trim { it <= ' ' })
            }
        }else{
            if (binding.newPassword.text.toString().trim { it <= ' ' } == binding.inputRePassword.text.toString().trim { it <= ' ' } && CommonUtil.getClick(view)) {
                presenter!!.requestUpdatePassword(uid, binding.existingPassword.text.toString(), binding.inputRePassword.text.toString().trim { it <= ' ' })
            }
        }
    }

    fun back(view: View?) {
        dismiss()
    }

    override fun setmPresenter(mPresenter: SecureNewPasswordContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    fun hideKeyboard(view: View?) {
        CommonUtil.hideKeyboard(view!!)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // If we've received a touch notification that the user has touched
        // outside the app, finish the activity.
        if (MotionEvent.ACTION_UP == event.action) {
            CommonUtil.hideKeyboard(binding.newPassword)
            return true
        }
        return false
    }

    init {
        setContentView(R.layout.dialog_new_secure_password)
        this.adminUid = SharedPreferencesUtil.adminUUID!!
        this.uid = uid
        this.type = mType
        mActivity = activity
    }
}