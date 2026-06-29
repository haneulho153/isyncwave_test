package com.imedisync.isyncwave.view.agencyTablet.securePassword

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentActivity
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.DialogSecurePasswordBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.view.agencyTablet.editUserAccount.EditUserAccountFragment
import java.util.regex.Pattern

class SecurePasswordDialog(context: Context, activity: FragmentActivity, uid: String, clientName: String) : Dialog(context, R.style.CustomDialogTransparent), SecurePasswordContract.View {
    lateinit var binding: DialogSecurePasswordBinding
    var presenter: SecurePasswordContract.Presenter? = null
    var textPattern = false
    var mActivity: FragmentActivity
    private val mUid: String
    private val mClientName: String
    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.dialog_secure_password, null, false)
        binding.setDialog(this)
        setContentView(binding.getRoot())
        setCancelable(false)
        setCanceledOnTouchOutside(true)
        init()
    }

    private fun init() {
        presenter = SecurePasswordPresenter(context, this)

        binding!!.info.text = String.format(context.resources.getString(R.string.delete_user_dialog_content), "\"" + mClientName + "\"")
//        binding!!.newPassword.addTextChangedListener(object : TextWatcher {
//            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
//            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
//            override fun afterTextChanged(editable: Editable) {
//                textPattern(editable)
//            }
//        })
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}

    override fun responseDeleteUser(baseModel: BaseModel?) {
        if (baseModel!!.isSuccess) {
            AlertMessageDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_alert, null))
                    .setTitle(R.string.isync_edit_user_title)
                    .setMessage(R.string.delete_user_message)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {
                        moveFragment(baseModel)
                    })
                    .setCancelable(false)
                    .show()
        } else {
            CommonUtil.setErrorMessageDialog(context, context.getString(R.string.edit_user_title), baseModel.message)
        }
    }

    private fun moveFragment(result: BaseModel) {
        if (result.isSuccess) {
            dismiss()
            GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(EditUserAccountFragment::class.java, arrayOf(Constants.DELETE_USER_MODE))
        } else {
            CommonUtil.setErrorMessageDialog(context, context.getString(R.string.input_pin_number_title), result.message)
        }
    }

    private fun textPattern(s: Editable): Boolean {
        if (!Pattern.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[~!@#\$%^&*()+|=])[A-Za-z\\d~!@#\$%^&*()+|=]{8,20}\$", s)) {
            binding.inputIdHint.text = context.getString(R.string.input_create_user_error_1)
            return false
        } else {
            binding.inputIdHint.text = ""
        }

        return true
    }

    override fun refreshFail() {}
    fun confirm(view: View?) {
        if (CommonUtil.getClick(view)) presenter!!.requestDeleteUser(mUid, binding!!.newPassword.text.toString().trim { it <= ' ' })
    }

    fun back(view: View?) {
        dismiss()
    }

    override fun setmPresenter(mPresenter: SecurePasswordContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    fun hideKeyboard(view: View?) {
        Log.d("hideKeyboard", "hideKeyboard")
        CommonUtil.hideKeyboard(view!!)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        // If we've received a touch notification that the user has touched
        // outside the app, finish the activity.
        if (MotionEvent.ACTION_UP == event.action) {
            CommonUtil.hideKeyboard(binding!!.newPassword)
            return true
        }
        return false
    }

    init {
        setContentView(R.layout.dialog_new_secure_password)
        this.mUid = uid
        this.mClientName = clientName
        mActivity = activity
    }
}