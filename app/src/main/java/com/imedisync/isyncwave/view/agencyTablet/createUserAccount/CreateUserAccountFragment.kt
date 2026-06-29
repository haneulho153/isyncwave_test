package com.imedisync.isyncwave.view.agencyTablet.createUserAccount

import android.app.AlertDialog
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.SystemClock
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListPopupWindow
import android.widget.PopupWindow
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.AndroidInputWidget
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentCreateUserAccountBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.department.IndustryListModel
import com.imedisync.isyncwave.model.department.OrgDetailModel
import com.imedisync.isyncwave.model.myInfo.OrgDepartmentsModel
import com.imedisync.isyncwave.model.myInfo.OrgUserProfile
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import gun0912.tedimagepicker.builder.TedImagePicker
import gun0912.tedimagepicker.builder.listener.OnSelectedListener
import java.io.FileNotFoundException
import java.util.Locale
import java.util.regex.Pattern


class CreateUserAccountFragment : Fragment(), CreateUserAccountContract.View, MainActivity.onKeyBackPressedListener {
    private var presenter: CreateUserAccountContract.Presenter? = null
    private var binding: FragmentCreateUserAccountBinding? = null
    private var filePath = ""
    private var dpListPopupWindow: ListPopupWindow? = null
    private var divisionListPopupWindow: ListPopupWindow? = null
    private var positionListPopupWindow: ListPopupWindow? = null

    private lateinit var selectDivision: ArrayList<String>
    private lateinit var selectPosition: ArrayList<String>
    private var doubleCheck = false
    private var backDialog : AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        AndroidInputWidget.destroyView()
        try {
            dpListPopupWindow!!.dismiss()
        } catch (e: NullPointerException) {
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_create_user_account, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        (context as MainActivity?)!!.setOnKeyBackPressedListener(this)

        AndroidInputWidget.assistActivity(requireActivity(), binding!!.constraintLayout, 100)
        binding!!.titleBarLayout.initTitleBarLayout(
            TitleBarLayout.TITLE_BAR_LEFT_ICON, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
            null, getString(R.string.new_user_account_title), null
        )
        binding!!.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_user_edit))
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        val lang = Locale.getDefault(Locale.Category.DISPLAY).language
        if (lang != "ko" && lang != "ja") { //영
            binding!!.editTextUserLastName.width = CommonUtil.convertDpToPx(192.toFloat(), requireContext())
            binding!!.editTextUserLastName.hint = getString(R.string.create_patient_account_first_name)
            binding!!.editTextUserFirstName.width = CommonUtil.convertDpToPx(115.toFloat(), requireContext())
            binding!!.editTextUserFirstName.hint = getString(R.string.create_patient_account_last_name)
        } else { //한
            binding!!.editTextUserLastName.width = CommonUtil.convertDpToPx(115.toFloat(), requireContext())
            binding!!.editTextUserLastName.hint = getString(R.string.create_patient_account_last_name)
            binding!!.editTextUserFirstName.width = CommonUtil.convertDpToPx(192.toFloat(), requireContext())
            binding!!.editTextUserFirstName.hint = getString(R.string.create_patient_account_first_name)
        }
        dpListPopupWindow = ListPopupWindow(requireContext())
        divisionListPopupWindow = ListPopupWindow(requireContext())
        positionListPopupWindow = ListPopupWindow(requireContext())

        setTextWatcher(binding!!.editTextUserLastName, binding!!.inputIdHint)
        setTextWatcher(binding!!.editTextUserFirstName, binding!!.inputIdHint)
        setTextWatcher(binding!!.editTextPhoneNumber, binding!!.inputPhoneHint)
        binding!!.editTextEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                doubleCheck = false
                binding!!.emailHint.text = ""
                if(!binding!!.editTextEmail.text.toString().equals("")) binding!!.emailHint.text = ""
            }
        })

        presenter = CreateUserAccountPresenter(requireContext(), this)
        presenter!!.requestOrgDepartments()
        presenter!!.requestOrgDetail()

        selectDivision = arrayListOf()
        selectPosition = arrayListOf()

//        presenter!!.requestIndustryList(0,0)
    }

    fun dropDownMenu(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) CommonUtil.hideKeyboard(requireView())
        Handler().postDelayed({
            if (dpListPopupWindow != null) {
                dpListPopupWindow!!.show()
            }
        }, 200)
    }

    fun dropDownDivision(view: View?) {
        divisionListPopupWindow!!.show()
    }

    fun dropDownPosition(view: View?) {
        if(binding!!.spinnerDivision.text.toString().length > 0) {
            if (binding!!.spinnerPosition.applicationWindowToken != null) positionListPopupWindow!!.show()
        }
    }

    fun moveImagePicker(view: View?) {
        var picker = TedImagePicker.with(requireContext())
        picker.screenOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
        picker.start(object : OnSelectedListener {
            override fun onSelected(uri: Uri) {
                try {
                    Glide.with(context!!).load(uri).circleCrop().into(binding!!.imageUserProfile)
                    filePath = CommonUtil.getPath(context!!, uri)!!
                } catch (e: FileNotFoundException) {

                }
            }
        })
    }

    fun showEmailHintDialog(view: View?) {
        val layout: View = LayoutInflater.from(context).inflate(R.layout.dialog_email_hint_dialog, null)
        var pwindo = PopupWindow(layout, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        pwindo.showAsDropDown(binding!!.emailIcon, 0, CommonUtil.dpToPx(requireContext(), 10.toFloat()).toInt(), Gravity.LEFT)
    }

    fun confirm(view: View?) {
        keyboardHide(view)
        //이메일 중복체크
        var passFlag = true

        if (!doubleCheck) {
            binding!!.emailHint.text = getString(R.string.email_hint_double_check_error)
            passFlag = false
        }

        //성명
        if (binding!!.editTextUserLastName.text.toString().trim { it <= ' ' }.length == 0 || binding!!.editTextUserFirstName.text.toString().trim { it <= ' ' }.length == 0 ||
            !Pattern.matches("^[ㄱ-ㅎ가-힣a-zA-Z]*", binding!!.editTextUserLastName.text) || !Pattern.matches("^[ㄱ-ㅎ가-힣a-zA-Z]*", binding!!.editTextUserFirstName.text)) {
            binding!!.inputIdHint.text = getString(R.string.create_name_error_message)
            passFlag = false
        } else {
            binding!!.inputIdHint.text = ""
        }

        //전화번호
        if (!Pattern.matches("^[0-9]*$", binding!!.editTextPhoneNumber.text)) {
            binding!!.inputPhoneHint.text = getString(R.string.create_phone_error_message)
            passFlag = false

        } else {
            binding!!.inputPhoneHint.text = ""
        }
        //직무
//        if (binding!!.spinnerDivision.text.toString().length == 0 || binding!!.spinnerPosition.text.toString().length == 0) {
//            return
//        }

        val orgUserProfile = OrgUserProfile()
        orgUserProfile.deptId = binding!!.spinnerDepartment.tag.toString()
        orgUserProfile.email = binding!!.editTextEmail.text.toString()

        val lang = Locale.getDefault(Locale.Category.DISPLAY).language.toString().lowercase()
        if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
            orgUserProfile.firstName = binding!!.editTextUserFirstName.text.toString()
            orgUserProfile.lastName = binding!!.editTextUserLastName.text.toString()
        } else {
            orgUserProfile.firstName = binding!!.editTextUserLastName.text.toString()
            orgUserProfile.lastName = binding!!.editTextUserFirstName.text.toString()
        }

        orgUserProfile.tel = binding!!.editTextPhoneNumber.text.toString()
        orgUserProfile.division = selectDivision
        orgUserProfile.position = selectPosition

        if (filePath != "") orgUserProfile.profile = filePath
        if(passFlag){
            presenter!!.requestCreateUserAccount(orgUserProfile)
            binding!!.addUserButton.isEnabled = false
        }
    }

    fun emailDoubleCheck(view: View?) {
        //유효성 검사
        val pattern2 = "^[0-9a-zA-Z]([-_.]?[0-9a-zA-Z])*@[0-9a-zA-Z]([-_.]?[0-9a-zA-Z])*.[a-zA-Z]{2,3}$"
        if (Pattern.matches(pattern2, binding!!.editTextEmail.text.toString())) {
            binding!!.emailHint.text = ""
        } else {
            binding!!.emailHint.text = getString(R.string.create_email_error_message)
            return
        }
        presenter!!.requestCheckEmailDuplicates(binding!!.editTextEmail.text.toString())

        //API 검사


    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun responseCreateUserAccount(baseModel: BaseModel?) {
        if (baseModel!!.isSuccess) {
            NPMobileAlertDialog.Builder(context)
                .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                .setTitle(R.string.add_user_title)
                .setMessage(R.string.create_user_info_contents)
                .setPositiveButton(R.string.common_0001, View.OnClickListener {
                    (context as MainActivity?)!!.setOnKeyBackPressedListener(null)
                    requireActivity().onBackPressed()
                })
                .setCancelable(false)
                .show()
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.new_user_account_title), baseModel.message)
            binding!!.addUserButton.isEnabled = true
        }
    }

    override fun responseOrgDepartments(isSuccess: Boolean, lists: OrgDepartmentsModel?) {
        if (isSuccess) {
            if (lists != null && lists.list!!.size > 0) {
                binding!!.spinnerDepartment.text = lists.list!![0].name
                binding!!.spinnerDepartment.tag = lists.list!![0].id
                var department = arrayListOf<String>()
                for (i in lists.list!!.indices) {
                    department.add(lists.list!![i].name!!)
                }
                setListPopupWindow(dpListPopupWindow, binding!!.dropdownDepartment, binding!!.spinnerDepartment, department)

                dpListPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
                    binding!!.spinnerDepartment.text = lists.list!![i].name
                    binding!!.spinnerDepartment.tag = lists.list!![i].id
                    dpListPopupWindow!!.dismiss()
                }
            }
        } else {
            NPMobileAlertDialog.Builder(context)
                .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                .setTitle(R.string.add_user_title)
                .setMessage(lists!!.message.toString())
                .setPositiveButton(R.string.common_0001, View.OnClickListener {
                    (context as MainActivity?)!!.setOnKeyBackPressedListener(null)
                    requireActivity().onBackPressed() })
                .setCancelable(false)
                .show()
        }
    }

    fun setListPopupWindow(popupWindow: ListPopupWindow?, parentView: View, childView: TextView, list: ArrayList<String>) {
        if(isAdded){
            popupWindow!!.width = CommonUtil.dpToPx(requireContext(), 315f).toInt()
            popupWindow!!.height = CommonUtil.dpToPx(requireContext(), 265f).toInt()
            popupWindow!!.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.selector_list_bottom_grey_bg))
            popupWindow!!.anchorView = parentView
            popupWindow!!.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_dropdown_department_text, list)) //어댑터 연결
            popupWindow!!.isModal = true
        }
    }

    override fun responseCheckEmailDuplicates(model: BaseModel) {
        if (!model.isSuccess) {
            binding!!.emailHint.text = model.message
        } else {
            doubleCheck = true
            binding!!.emailHint.text = getString(R.string.email_hint_double_check_success)
        }
    }

    override fun responseIndustryList(depth: Int, model: IndustryListModel) {
        if (depth == 3) { //division
            var division = arrayListOf<String>()
            for (i in model.list!!.indices) {
                division.add(model.list.get(i).title)
            }

            setListPopupWindow(divisionListPopupWindow, binding!!.dropdownDivision, binding!!.spinnerDivision, division)

            divisionListPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
                var select = model.list.get(i)
                binding!!.spinnerDivision.text = division.get(i)
                selectDivision = arrayListOf(select.id.toString(), select.depth.toString(), select.title, select.parent.toString())
                presenter!!.requestIndustryList(4, model.list.get(i).id)
                divisionListPopupWindow!!.dismiss()
            }
        } else if (depth == 4) { //position
            var position = arrayListOf<String>()
            for (i in model.list!!.indices) {
                position.add(model.list.get(i).title)
            }
            setListPopupWindow(positionListPopupWindow, binding!!.dropdownPosition, binding!!.spinnerPosition, position)
            positionListPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
                var select = model.list.get(i)
                binding!!.spinnerPosition.text = position.get(i)
                selectPosition = arrayListOf(select.id.toString(), select.depth.toString(), select.title, select.parent.toString())
                positionListPopupWindow!!.dismiss()
            }
        }
    }

    override fun responseOrgDetail(model: OrgDetailModel) {
        if (model.isSuccess) {
            presenter!!.requestIndustryList(3, model.data!!.detailIndustry.id)
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), model.message)
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: CreateUserAccountContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    fun keyboardHide(view: View?) {
        if (requireActivity().javaClass.getSimpleName() == "MainActivity") dropdownKeyboardStatus(requireContext(), view) else CommonUtil.hideKeyboard(requireView())
    }

    fun setTextWatcher(editText: EditText,textView: TextView) {
        editText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable) {
                if(!textView.text.toString().equals("")) textView.text = ""
            }
        })
    }

    override fun onBackPressed() {
        if(SystemClock.elapsedRealtime()-CommonUtil.lastRealTime > 1000 || backDialog == null){
            CommonUtil.lastRealTime = SystemClock.elapsedRealtime()
            backDialog = NPMobileAlertDialog.Builder(context)
                .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_alert, null))
                .setTitle(R.string.isync_edit_user_title)
                .setMessage(R.string.create_user_back_pressed)
                .setPositiveButton(R.string.common_0011, View.OnClickListener {
                    (context as MainActivity?)!!.setOnKeyBackPressedListener(null)
                    (context as MainActivity?)!!.onBackPressed()
                })
                .setNegativeButton(R.string.common_0012, View.OnClickListener {
                })
                .setCancelable(false)
                .show()
        }
    }
}