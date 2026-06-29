package com.imedisync.isyncwave.view.agencyTablet.therapyPasswordDialog


import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentActivity
import com.imedisync.isyncwave.BuildConfig
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.DialogSecureTherapyPwBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.view.agencyTablet.searchTherapyPatient.SearchTherapyPatientFragment
import java.util.regex.Pattern

class TherapyPasswordDialog(context: Context, activity: FragmentActivity, uid: String) : Dialog(context, R.style.CustomDialogTransparent), TherapyPasswordContract.View {
    lateinit var binding: DialogSecureTherapyPwBinding
    var presenter: TherapyPasswordContract.Presenter? = null
    var textPattern = false
    var mActivity: FragmentActivity
    private val mUid: String
    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.dialog_secure_therapy_pw, null, false)
        binding.setDialog(this)
        setContentView(binding.getRoot())
        setCancelable(false)
        setCanceledOnTouchOutside(true)
        init()
    }

    private fun init() {
        context ?: return
        presenter = TherapyPasswordPresenter(context, this)


        if(BuildConfig.DEBUG_MODE){
            binding.newPassword.setText("12345678")
        }

    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}

    override fun responsePostTherapyPw(baseModel: BaseModel?) {
        if(baseModel!!.isSuccess) {
            val searchPatientAccountFragment = SearchTherapyPatientFragment()
            val fragmentManager = mActivity.supportFragmentManager
            val fragmentTransaction = fragmentManager.beginTransaction()
            fragmentTransaction.addToBackStack(null)
            fragmentTransaction.replace(R.id.mainContent_layout, searchPatientAccountFragment)
            fragmentTransaction.commit()
        }else {
            CommonUtil.setErrorMessageDialog(context, context.getString(R.string.common_0008), baseModel.message)
        }
        hideKeyboard(binding.newPassword)
        this.dismiss()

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
        if (CommonUtil.getClick(view) && binding!!.newPassword.text.toString().length > 0){
            presenter!!.requestPostTherapyPw(mUid, binding!!.newPassword.text.toString().trim { it <= ' ' })
        }
    }

    fun back(view: View?) {
        dismiss()
    }

    override fun setmPresenter(mPresenter: TherapyPasswordContract.Presenter?) {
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
        mActivity = activity
    }
}