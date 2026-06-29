package com.imedisync.isyncwave.view.agencyTablet.editUserAccount

import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.Constants.PASSWORD_REGISTER
import com.imedisync.isyncwave.common.Constants.PASSWORD_UPDATE
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.AndroidInputWidget
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentEditUserAccountBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.department.IndustryListModel
import com.imedisync.isyncwave.model.doctor.UserInfoResponseModel
import com.imedisync.isyncwave.model.myInfo.OrgDepartmentsModel
import com.imedisync.isyncwave.model.myInfo.OrgUserProfile
import com.imedisync.isyncwave.view.agencyTablet.secureNewPassword.SecureNewPasswordDialog
import com.imedisync.isyncwave.view.agencyTablet.securePassword.SecurePasswordDialog
import com.imedisync.isyncwave.view.agencyTablet.settingUserAccount.SettingUserAccountFragment
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.myInfo.myInfoSelectUser.MyInfoUserSelectFragment
import gun0912.tedimagepicker.builder.TedImagePicker
import gun0912.tedimagepicker.builder.listener.OnSelectedListener
import gun0912.tedimagepicker.builder.type.MediaType
import java.io.FileNotFoundException
import java.util.*
import java.util.regex.Pattern

class EditUserAccountFragment : BaseFragment(), EditUserAccountContract.View, ObserverListener, MainActivity.onKeyBackPressedListener {
    lateinit var presenter: EditUserAccountContract.Presenter
    private var binding: FragmentEditUserAccountBinding? = null
    private var filePath: String? = ""
    private var listPopupWindow: ListPopupWindow? = null
    private lateinit var department: Array<String?>
    var orgList = OrgDepartmentsModel.Lists()
    private var selectName: String? = ""
    private var userId: String? = ""
    lateinit var orgUserProfile: OrgUserProfile

    private var divisionListPopupWindow: ListPopupWindow? = null
    private var positionListPopupWindow: ListPopupWindow? = null
    private var divisionId = 0
    private var positionId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        //AndroidInputWidget.destroyView()
        try {
            if (listPopupWindow!!.isShowing || listPopupWindow != null) listPopupWindow!!.dismiss()
        } catch (e: NullPointerException) {
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_edit_user_account, container, false)
        binding!!.setFragment(this)
        userId = requireArguments().getString(Constants.USER_EMAIL)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        if (SharedPreferencesUtil.adminUUID.equals(userId)) {
            (context as MainActivity).setOnKeyBackPressedListener(this)
        }

        binding!!.titleBarLayout.initTitleBarLayout(
            TitleBarLayout.TITLE_BAR_LEFT_ICON, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
            null, getString(R.string.isync_edit_user_title), null
        )
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()

        if (
            !Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ko") &&
            !Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ja")) { //영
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

        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)

        divisionListPopupWindow = ListPopupWindow(requireContext())
        positionListPopupWindow = ListPopupWindow(requireContext())

        orgUserProfile = OrgUserProfile()
        orgUserProfile!!.profile = ""
        presenter = EditUserAccountPresenter(requireContext(), this)
        presenter!!.requestOrgDepartments()
        presenter!!.requestSelectUserInfo(userId)
    }

    fun dropDownMenu(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) CommonUtil.hideKeyboard(requireView())
        Handler().postDelayed({
            if (listPopupWindow != null) {
                listPopupWindow!!.show()
            }
        }, 200)
    }

    fun dropDownDivision(view: View?) {
        if(isAdded){
            if (divisionListPopupWindow!!.anchorView?.applicationWindowToken!=null) {
                divisionListPopupWindow!!.show()
            }
        }
    }

    fun dropDownPosition(view: View?) {
        if(isAdded){
            if (positionListPopupWindow!!.anchorView?.applicationWindowToken !=null){
                positionListPopupWindow!!.show()
            }
        }
    }


    fun moveImagePicker(view: View?) {
        var picker = TedImagePicker.with(requireContext())
        picker.screenOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
        picker.start(object : OnSelectedListener {
            override fun onSelected(uri: Uri) {
                try {
                    Glide.with(context!!).load(uri).circleCrop().into(binding!!.imageUserProfile)
                    filePath = CommonUtil.getPath(context!!, uri)
                } catch (e: FileNotFoundException) {

                }
            }
        })
    }

    fun confirm(view: View?) {
        keyboardHide(view)

        //성명
        if (binding!!.editTextUserLastName.text.toString().trim { it <= ' ' }.length == 0 || binding!!.editTextUserFirstName.text.toString().trim { it <= ' ' }.length == 0 ||
            !Pattern.matches("^[ㄱ-ㅎ가-힣a-zA-Z]*", binding!!.editTextUserLastName.text) || !Pattern.matches("^[ㄱ-ㅎ가-힣a-zA-Z]*", binding!!.editTextUserFirstName.text)
        ) {
            binding!!.inputIdHint.text = getString(R.string.create_name_error_message)
            return
        } else {
            binding!!.inputIdHint.text = ""
        }

        //전화번호
        if (!Pattern.matches("^[0-9]*$", binding!!.editTextPhoneNumber.text)) {
            binding!!.inputPhoneHint.text = getString(R.string.create_phone_error_message)
            return
        } else {
            binding!!.inputPhoneHint.text = ""
        }

        orgUserProfile!!.deptId = orgList.name.toString()
        if (divisionId!=0) orgUserProfile!!.divisionId = divisionId
        orgUserProfile!!.positionId = positionId

        val lang = Locale.getDefault(Locale.Category.DISPLAY).language
        if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
            orgUserProfile.firstName = binding!!.editTextUserFirstName.text.toString()
            orgUserProfile.lastName = binding!!.editTextUserLastName.text.toString()
        } else {
            orgUserProfile.firstName = binding!!.editTextUserLastName.text.toString()
            orgUserProfile.lastName = binding!!.editTextUserFirstName.text.toString()
        }
        orgUserProfile!!.tel = binding!!.editTextPhoneNumber.text.toString()
        orgUserProfile!!.deptName = binding!!.spinnerDepartment.text.toString()
        orgUserProfile!!.userType = Constants.DOCTOR
        var email = binding!!.editTextEmail.text.toString()
        email = email.replace(" ", "")
        orgUserProfile.email = email

        if (filePath != null) orgUserProfile!!.profile = filePath
        presenter!!.requestEditUser(orgUserProfile, userId)
        binding!!.addUserButton.isEnabled = false
    }

    fun delete(view: View?) {
        val securePasswordDialog = SecurePasswordDialog(requireContext(), requireActivity(), userId!!, selectName!!)
        securePasswordDialog.show()
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}

    private fun ClearFragmentBackStack() {
        val fm = requireActivity().supportFragmentManager
        for (i in 0 until fm.backStackEntryCount) {
            fm.popBackStack()
        }
    }

    override fun responseOrgDepartments(isSuccess: Boolean, lists: ArrayList<OrgDepartmentsModel.Lists>?) {
        if (isSuccess) {
//            if (lists != null || lists!!.size > 0) {
            if(lists?.size!! > 0){
//                binding.spinnerDepartment.setText(lists.get(0).getName());
                department = arrayOfNulls(lists.size)
                for (i in lists.indices) {
                    department[i] = lists[i]!!.name
                }
                listPopupWindow = ListPopupWindow(requireContext())
                listPopupWindow!!.width = CommonUtil.dpToPx(requireContext(), 315f).toInt()
                listPopupWindow!!.height = CommonUtil.dpToPx(requireContext(), 265f).toInt()
                listPopupWindow!!.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.selector_list_bottom_grey_bg))
                listPopupWindow!!.anchorView = binding!!.dropdownDepartment
                listPopupWindow!!.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_dropdown_department_text, department)) //어댑터 연결
                listPopupWindow!!.isModal = true
                listPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
                    binding!!.spinnerDepartment.text = department[i].toString()
                    orgList.name = department[i].toString()
                    listPopupWindow!!.dismiss()
                }
            }
        }
    }

    override fun responseEditUser(baseModel: BaseModel?) {
        binding!!.addUserButton.isEnabled = true

        if (baseModel!!.isSuccess) {
            (context as MainActivity).setOnKeyBackPressedListener(null)

            NPMobileAlertDialog.Builder(context)
                .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                .setTitle(R.string.edit_user_title)
                .setMessage(R.string.isync_edit_user_success)
                .setPositiveButton(R.string.common_0001, View.OnClickListener {
                    requireActivity().onBackPressed()
                    GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(SettingUserAccountFragment::class.java, arrayOf())
                })
                .setCancelable(false)
                .show()
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.edit_user_title), baseModel.message)
        }
    }
    override fun responseSelectUserInfo(userInfo: UserInfoResponseModel?) {
        if (userInfo!!.isSuccess) {
            if (userId.equals(SharedPreferencesUtil.adminUUID)) { // 나일때
                binding!!.addUserButton.visibility = View.VISIBLE
                binding!!.deleteUserButton.visibility = View.GONE
                binding!!.changePasswordButton.visibility = View.VISIBLE
            } else if(SharedPreferencesUtil.authority!!.contains(Constants.ROLE_ADMIN)){
                binding!!.changePasswordButton.visibility = View.VISIBLE
                binding!!.addUserButton.visibility = View.VISIBLE
                binding!!.deleteUserButton.visibility = View.VISIBLE
            } else {
                binding!!.changePasswordButton.visibility = View.GONE
                binding!!.addUserButton.visibility = View.GONE
                binding!!.deleteUserButton.visibility = View.GONE
            }

            selectName = userInfo.data!!.name

            if (userInfo.data!!.division!!.id  != null ){
                divisionId = userInfo.data!!.division!!.id!!
            }
            if (userInfo.data!!.position!!.id != null){
                positionId = userInfo.data!!.position!!.id!!
            }

            if (userInfo.data!!.division!!.id != null) {
                presenter!!.requestIndustryList(3, userInfo.data!!.division!!.parent!!)
                presenter!!.requestIndustryList(4, userInfo.data!!.division!!.id!!)

            } else {
                presenter!!.requestIndustryList(3, SharedPreferencesUtil.agencyDetailIndustry!!)
            }

            if (!Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ko") &&
                !Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ja")) { //영
                binding!!.editTextUserLastName.setText(userInfo.data!!.firstName)
                binding!!.editTextUserFirstName.setText(userInfo.data!!.lastName)
            } else { //한
                binding!!.editTextUserLastName.setText(userInfo.data!!.lastName)
                binding!!.editTextUserFirstName.setText(userInfo.data!!.firstName)
            }
            binding!!.editTextEmail.setText(userInfo.data!!.email)
            binding!!.spinnerDepartment.text = userInfo.data!!.deptName

            try {
                if (userInfo.data!!.profile != null && userInfo.data!!.profile !== "") {
                    Glide.with(requireContext()).load(userInfo.data!!.profile).circleCrop().error(R.drawable.tablet_profile_default_img).into(binding!!.imageUserProfile)
                }
            } catch (e: NullPointerException) {
                binding!!.imageUserProfile.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.tablet_profile_default_img))
            }
            binding!!.editTextEmail.text = userInfo.data!!.email!!
            binding!!.spinnerDivision.text = userInfo.data?.division!!.title
            binding!!.spinnerPosition.text = userInfo.data?.position!!.title
            binding!!.editTextPhoneNumber.setText(userInfo.data!!.tel)

        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.edit_user_title), userInfo.message)
        }
    }

    override fun responseIndustryList(depth: Int, model: IndustryListModel) {
        if (depth == 3) { //division
            var division = arrayListOf<String>()
            for (i in model.list!!.indices) {
                division.add(model.list.get(i).title)
            }
            setListPopupWindow(divisionListPopupWindow, binding!!.dropdownDivision, division)

            divisionListPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
                var select = model.list.get(i)
                binding!!.spinnerDivision.text = division.get(i)
                binding!!.spinnerPosition.text = ""
                positionId = 0
                divisionId = select.id
                presenter!!.requestIndustryList(4, model.list.get(i).id)
                binding!!.spinnerPosition.text = ""
                divisionListPopupWindow!!.dismiss()

            }
            binding!!.dropdownDivision.isClickable = true
        } else if (depth == 4) { //position
            var position = arrayListOf<String>()
            for (i in model.list!!.indices) {
                position.add(model.list.get(i).title)
            }
            setListPopupWindow(positionListPopupWindow, binding!!.dropdownPosition, position)
            positionListPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
                var select = model.list.get(i)
                binding!!.spinnerPosition.text = position.get(i)
                positionId = select.id
                positionListPopupWindow!!.dismiss()
            }
            binding!!.dropdownPosition.isClickable = true

        }
    }

    fun setListPopupWindow(popupWindow: ListPopupWindow?, parentView: View, list: ArrayList<String>) {
        if(isAdded) {
            popupWindow!!.width = CommonUtil.dpToPx(requireContext(), 315f).toInt()
            popupWindow!!.height = CommonUtil.dpToPx(requireContext(), 265f).toInt()
            popupWindow!!.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.selector_list_bottom_grey_bg))
            popupWindow!!.anchorView = parentView
            popupWindow!!.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_dropdown_department_text, list)) //어댑터 연결
            popupWindow!!.isModal = true
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: EditUserAccountContract.Presenter?) {
        presenter = mPresenter!!
        presenter!!.setViewAlive(true)
    }

    fun keyboardHide(view: View?) {
        if (requireActivity().javaClass.getSimpleName() == "MainActivity") dropdownKeyboardStatus(requireContext(), view) else CommonUtil.hideKeyboard(requireView())
    }

    fun changePassword(view: View) {
        val secureNewPasswordDialog = SecureNewPasswordDialog(requireContext(), requireActivity(), SharedPreferencesUtil.adminUUID!!, PASSWORD_UPDATE)
        secureNewPasswordDialog.show()
    }

    companion object {
        fun newInstance(param1: String?, param2: String?): EditUserAccountFragment {
            val fragment = EditUserAccountFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }

    override fun update(objects: Array<Any>) {
        if (isAdded) {
            var observerPatten = arrayOf(objects)
            var observerUpdate = observerPatten[0][0]

            if (observerUpdate.equals(Constants.EDITOR_USER_MODE)) {

            } else if (observerUpdate.equals(Constants.DELETE_USER_MODE)) {
                requireActivity().onBackPressed()
            }
        }
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = GlobalApplication.instance!!.mObserverPublisher
//        GlobalApplication.getInstance().observerPublisher.add(this)
        publisher!!.add(this@EditUserAccountFragment)
    }

    override fun onBackPressed() {
        NPMobileAlertDialog.Builder(context)
            .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_alert, null))
            .setTitle(R.string.isync_edit_user_title)
            .setMessage(R.string.qna_backpressed_error)
            .setPositiveButton(R.string.common_0011, View.OnClickListener {
                (context as MainActivity).setOnKeyBackPressedListener(null)
                (context as MainActivity?)!!.onBackPressed()
            })
            .setNegativeButton(R.string.common_0012, View.OnClickListener { //getSupportFragmentManager().popBackStack();
            })
            .setCancelable(false)
            .show()
    }
}