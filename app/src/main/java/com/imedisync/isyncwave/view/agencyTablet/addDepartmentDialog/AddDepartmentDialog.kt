package com.imedisync.isyncwave.view.agencyTablet.addDepartmentDialog

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.os.SystemClock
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
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.DialogAddDepartmentBinding
import com.imedisync.isyncwave.databinding.DialogSecurePasswordBinding
import com.imedisync.isyncwave.databinding.DialogSecureTherapyPwBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.view.agencyTablet.editUserAccount.EditUserAccountFragment
import com.imedisync.isyncwave.view.main.selectMain.AgencyMainFragment
import java.util.regex.Pattern

class AddDepartmentDialog(context: Context) : Dialog(context, R.style.CustomDialogTransparent), AddDepartmentContract.View {
    lateinit var binding: DialogAddDepartmentBinding
    var presenter: AddDepartmentContract.Presenter? = null

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.dialog_add_department, null, false)
        binding.setDialog(this)
        setContentView(binding.getRoot())
        setCancelable(false)
        setCanceledOnTouchOutside(true)
        init()
    }

    private fun init() {
        presenter = AddDepartmentPresenter(context, this)
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}

    override fun responseAddDepartment(baseModel: BaseModel?) {
        if (baseModel!!.isSuccess) {
            this.dismiss()
        } else {
            binding.dialogPositiveButton.isEnabled = true
            CommonUtil.setErrorMessageDialog(context, context.getString(R.string.common_0008), baseModel.message)
        }
    }

    override fun refreshFail() {}

    fun confirm(view: View?) {
        if (binding.departmentName.text.toString().trim().length == 0) {
            binding.inputIdHint.setText(context.getString(R.string.page_add_department_title_ex))
            binding.inputIdHint.visibility = View.VISIBLE
            return
        }
        if (CommonUtil.getClick(view) && binding!!.departmentName.text.toString().length >= 2 && binding!!.departmentName.text.toString().length <= 20) {
            presenter!!.requestAddDepartment(binding!!.departmentName.text.toString().trim { it <= ' ' })
            binding.inputIdHint.text = ""
            binding.dialogPositiveButton.isEnabled = false
        } else {
            binding.inputIdHint.visibility = View.VISIBLE
            binding.inputIdHint.setText(context.getString(R.string.department_limit_text))
        }
    }

    fun back(view: View?) {
        dismiss()
    }

    override fun setmPresenter(mPresenter: AddDepartmentContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    fun hideKeyboard(view: View?) {
        Log.d("hideKeyboard", "hideKeyboard")
        CommonUtil.hideKeyboard(view!!)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (MotionEvent.ACTION_UP == event.action) {
            CommonUtil.hideKeyboard(binding!!.departmentName)
            return true
        }
        return false
    }
}