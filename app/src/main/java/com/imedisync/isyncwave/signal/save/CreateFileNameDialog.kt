package com.imedisync.isyncwave.signal.save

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
import android.view.View.OnClickListener
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewModelScope
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.DialogAddDepartmentBinding
import com.imedisync.isyncwave.databinding.DialogNewFileNameBinding
import com.imedisync.isyncwave.databinding.DialogSecurePasswordBinding
import com.imedisync.isyncwave.databinding.DialogSecureTherapyPwBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.room.EdfFileModel
import com.imedisync.isyncwave.model.room.RoomBaseDB
import com.imedisync.isyncwave.view.agencyTablet.editUserAccount.EditUserAccountFragment
import com.imedisync.isyncwave.view.main.selectMain.AgencyMainFragment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

class CreateFileNameDialog(context: Context, clickListener: OnClickItemListener, activity: FragmentActivity?) : Dialog(context, R.style.CustomDialogTransparent) {
    lateinit var binding: DialogNewFileNameBinding
    var onClickItemListener = clickListener
    val activity = activity

    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.inflate(LayoutInflater.from(context), R.layout.dialog_new_file_name, null, false)
        binding.dialog = this
        setContentView(binding.getRoot())
        setCancelable(false)
        setCanceledOnTouchOutside(true)
        init()
    }

    interface OnClickItemListener{
        fun listener(item : String)
    }

    private fun init() {

        binding!!.newFileNameText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                binding.dialogPositiveButton.isEnabled = s.isNotEmpty()
            }
        })


    }


    fun confirm(view: View?) {
        var inputFileName = binding.newFileNameText.text.toString()

        if (inputFileName.isNotEmpty()) {
            searchRoomDb(inputFileName)
        } else {
            Toast.makeText(context, R.string.alert_save_file_name_error_empty, Toast.LENGTH_SHORT)
        }
    }


    private fun searchRoomDb(fileName: String) {
        CoroutineScope(Dispatchers.IO).launch {
            var databaseDb = RoomBaseDB.getInstance(context)
            val dbFileName = databaseDb?.edfFileDao()?.getListSearchFileName("$fileName") as MutableList<EdfFileModel>

            Log.d("dbFileName", dbFileName.toString())

            if (dbFileName.size > 0) {
                activity?.runOnUiThread{
                    Toast.makeText(context, R.string.alert_save_file_name_error_exist, Toast.LENGTH_SHORT).show() }
            }
            else {
                save()
            }
            Log.d("dbFileName 2222 ", dbFileName.toString())
        }
    }

    fun save() {
        onClickItemListener.listener(binding.newFileNameText.text.toString())
        dismiss()
    }

    fun back(view: View?) {
        dismiss()
    }


    fun hideKeyboard(view: View?) {
        Log.d("hideKeyboard", "hideKeyboard")
        CommonUtil.hideKeyboard(view!!)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (MotionEvent.ACTION_UP == event.action) {
            return true
        }
        return false
    }
}