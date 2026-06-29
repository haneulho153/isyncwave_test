package com.imedisync.isyncwave.view.agencyTablet.infoViewUserAccount

import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.Constants.PASSWORD_REGISTER
import com.imedisync.isyncwave.common.Constants.ROLE_ADMIN
import com.imedisync.isyncwave.common.Constants.ROLE_ORG_ADMIN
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
import com.imedisync.isyncwave.databinding.FragmentInfoViewUserAccountBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.doctor.UserInfoResponseModel
import com.imedisync.isyncwave.model.myInfo.OrgDepartmentsModel
import com.imedisync.isyncwave.model.myInfo.OrgUserProfile
import com.imedisync.isyncwave.view.agencyTablet.editUserAccount.EditUserAccountFragment
import com.imedisync.isyncwave.view.agencyTablet.secureNewPassword.SecureNewPasswordDialog
import com.imedisync.isyncwave.view.agencyTablet.settingUserAccount.SettingUserAccountFragment
import com.imedisync.isyncwave.view.login.UserStartActivity
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import gun0912.tedimagepicker.builder.TedImagePicker
import gun0912.tedimagepicker.builder.listener.OnSelectedListener
import gun0912.tedimagepicker.builder.type.MediaType
import java.io.FileNotFoundException
import java.util.*
import java.util.regex.Pattern

class InfoViewUserAccountFragment : BaseFragment(), InfoViewUserAccountContract.View, ObserverListener {
    private var presenter: InfoViewUserAccountContract.Presenter? = null
    private var binding: FragmentInfoViewUserAccountBinding? = null
    private var filePath: String? = ""
    private var listPopupWindow: ListPopupWindow? = null
    private lateinit var department: Array<String?>
    var orgList = OrgDepartmentsModel.Lists()
    private var selectName: String? = ""
    private var userId: String? = ""
    var orgUserProfile: OrgUserProfile? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        try {
            if (listPopupWindow!!.isShowing || listPopupWindow != null) listPopupWindow!!.dismiss()
        } catch (e: NullPointerException) {
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_info_view_user_account, container, false)
        binding!!.setFragment(this)
        userId = requireArguments().getString(Constants.USER_EMAIL)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        binding!!.titleBarLayout.initTitleBarLayout(
            TitleBarLayout.TITLE_BAR_LEFT_ICON, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
            null, getString(R.string.isync_edit_user_title), null
        )
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()

        if (!Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ko") &&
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

//        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
//        AndroidInputWidget.assistActivity(getActivity());
        orgUserProfile = OrgUserProfile()
        orgUserProfile!!.profile = ""
        presenter = InfoViewUserAccountPresenter(requireContext(), this)
//        presenter!!.requestOrgDepartments()
        presenter!!.requestSelectUserInfo(userId)
    }

    fun moveImagePicker(view: View?) {
        TedImagePicker.with(requireContext())
            .mediaType(MediaType.IMAGE)
            .start(object : OnSelectedListener {
                override fun onSelected(uri: Uri) {
                    try {
                        Glide.with(context!!).load(uri).circleCrop().into(binding!!.imageUserProfile)
                        filePath = CommonUtil.getPath(context!!, uri)
                    } catch (e: FileNotFoundException) {

                    }
                }
            })
    }

    fun editMyInfo(view: View?) {
        val mEditUserAccountFragment = EditUserAccountFragment()
        val bundle = Bundle()
        bundle.putString(Constants.USER_EMAIL, SharedPreferencesUtil.adminUUID)
        mEditUserAccountFragment.arguments = bundle
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.mainContent_layout, mEditUserAccountFragment, null)
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.commit()
    }

    fun manageClient(view: View?) {
        val mSettingUserAccountFragment = SettingUserAccountFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, mSettingUserAccountFragment)
        fragmentTransaction.commit()
    }

    fun logoutButtonClicke(View: View?) {
        AlertMessageDialog.Builder(context)
            .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_alert, null))
            .setTitle(R.string.isync_logout_title_uppper)
            .setMessage(R.string.logout_text)
            .setNegativeButton(R.string.common_0002, android.view.View.OnClickListener { })
            .setPositiveButton(R.string.isync_logout_title_uppper, android.view.View.OnClickListener {
                if (SharedPreferencesUtil.subDoctorUID != null) {
                    presenter!!.requestLogout()
                }
            })
            .setCancelable(false)
            .show()
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}

    override fun responseOrgDepartments(isSuccess: Boolean, lists: ArrayList<OrgDepartmentsModel.Lists>?) {
        if (isSuccess) {
//            if (lists != null || lists!!.size > 0) {
            if (lists?.size!! > 0) {
//                binding.spinnerDepartment.setText(lists.get(0).getName());
                department = arrayOfNulls(lists.size)
                for (i in lists.indices) {
                    department[i] = lists[i]!!.name
                }
                if (isAdded) {
                    listPopupWindow = ListPopupWindow(requireContext())
                    listPopupWindow!!.width = CommonUtil.dpToPx(requireContext(), 237f).toInt()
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
    }


    override fun responseSelectUserInfo(userInfo: UserInfoResponseModel?) {
        if (isAdded) {
            if (userInfo!!.isSuccess) {
                if (userInfo.data!!.authority!!.contains(ROLE_ADMIN)) {
                    binding!!.manageClientButton.visibility = View.VISIBLE
                }

                selectName = userInfo.data!!.name

                if (!Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ko") &&
                    !Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ja")) { //영
                    binding!!.editTextUserLastName.width = CommonUtil.convertDpToPx(192.toFloat(), requireContext())
                    binding!!.editTextUserLastName.text = userInfo.data!!.firstName
                    binding!!.editTextUserFirstName.width = CommonUtil.convertDpToPx(115.toFloat(), requireContext())
                    binding!!.editTextUserFirstName.text = userInfo.data!!.lastName
                } else { //한
                    binding!!.editTextUserLastName.width = CommonUtil.convertDpToPx(115.toFloat(), requireContext())
                    binding!!.editTextUserLastName.text = userInfo.data!!.lastName
                    binding!!.editTextUserFirstName.width = CommonUtil.convertDpToPx(192.toFloat(), requireContext())
                    binding!!.editTextUserFirstName.text = userInfo.data!!.firstName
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
                binding!!.editTextPhoneNumber.text = userInfo.data?.tel
                binding!!.spinnerDivision.text = userInfo.data?.division!!.title
                binding!!.spinnerPosition.text = userInfo.data?.position!!.title

            } else {
                CommonUtil.setErrorMessageDialog(context, getString(R.string.edit_user_title), userInfo.message)
            }
        }
    }

    override fun responseLogout(model: BaseModel) {
        (activity as MainActivity?)!!.appLogout()
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: InfoViewUserAccountContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    companion object {
        fun newInstance(param1: String?, param2: String?): InfoViewUserAccountFragment {
            val fragment = InfoViewUserAccountFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }

    override fun update(objects: Array<Any>) {
        var observerPatten = arrayOf(objects)
        var observerUpdate = observerPatten[0][0]

        if (observerUpdate.equals(Constants.EDITOR_USER_MODE)) {

        }
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = GlobalApplication.instance!!.mObserverPublisher
//        GlobalApplication.getInstance().observerPublisher.add(this)
        publisher!!.add(this@InfoViewUserAccountFragment)
    }
}