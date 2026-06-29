package com.imedisync.isyncwave.view.patientMenu.createPatientAccount

import android.opengl.Visibility
import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.CompoundButton
import android.widget.ListPopupWindow
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.OnSingleClickListener
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.ListPopupView
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentCreatePatientAccountBinding
import com.imedisync.isyncwave.model.doctor.CountryCodeListResponseModel
import com.imedisync.isyncwave.model.patient.CreateChartNumModel
import com.imedisync.isyncwave.model.patient.CreatePatientModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.patientMenu.agreementSignPatientAccount.PersonalAgreementFragment
import com.imedisync.isyncwave.view.patientMenu.createPatientAccount.adapter.CountyAdapter
import java.util.*
import kotlin.collections.ArrayList


class CreatePatientAccountFragment : BaseFragment(), CreatePatientAccountContract.View, CountyAdapter.OnItemClickListener{
    private lateinit var binding: FragmentCreatePatientAccountBinding
    private var calendar: Calendar? = null
    private var year: Array<String?>? = null
    private var code = ""
    private var presenter: CreatePatientAccountContract.Presenter? = null
    private var doctorId: Long = 0
    private var loadFragment: String? = null
    private var mUserUUID: String? = null
    private var lastDate = 0
    private var date: Array<String?>? = null
    var adapter : CountyAdapter? = null
    var countryAllData : CountryCodeListResponseModel? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_create_patient_account, container, false)
        binding.setActivity(this)
        init()
        return binding.getRoot()
    }

    private fun init() {
        presenter = CreatePatientAccountPresenter(requireContext(), this)

        if (!Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ko")) { //영
            (binding.editTextPatientLastNameKr.layoutParams as ConstraintLayout.LayoutParams).matchConstraintPercentWidth = 0.25f
            binding.editTextPatientLastNameKr.requestLayout()

            (binding.editTextPatientFirstNameKr.layoutParams as ConstraintLayout.LayoutParams).matchConstraintPercentWidth = 0.18f
            binding.editTextPatientFirstNameKr.requestLayout()

            binding!!.editTextPatientLastNameKr.hint = getString(R.string.create_patient_account_first_name)
            binding!!.editTextPatientFirstNameKr.hint = getString(R.string.create_patient_account_last_name)
        } else { //한

            (binding.sexRadioGroup.layoutParams as ConstraintLayout.LayoutParams).matchConstraintPercentWidth = 0.13f
            binding.sexRadioGroup.requestLayout()

            (binding.editTextPatientLastNameKr.layoutParams as ConstraintLayout.LayoutParams).matchConstraintPercentWidth = 0.18f
            binding.editTextPatientLastNameKr.requestLayout()

            (binding.editTextPatientFirstNameKr.layoutParams as ConstraintLayout.LayoutParams).matchConstraintPercentWidth = 0.25f
            binding.editTextPatientFirstNameKr.requestLayout()

            binding!!.editTextPatientLastNameKr.hint = getString(R.string.create_patient_account_last_name)
            binding!!.editTextPatientFirstNameKr.hint = getString(R.string.create_patient_account_first_name)
        }

        presenter!!.requestCreatePatientGetCountryCode()
        binding.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.new_patient_account_title), null)
        binding.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_patient_account))
        binding.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))
        binding.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding.radioRightHand.setOnCheckedChangeListener(onCheckedChangeListener)
        binding.radioLeftHand.setOnCheckedChangeListener(onCheckedChangeListener)
        binding.radioBothHand.setOnCheckedChangeListener(onCheckedChangeListener)
        binding.radioNotHand.setOnCheckedChangeListener(onCheckedChangeListener)

        binding.newPatientNextButton.setOnClickListener(singleClickListener)
        binding.checkboxAutoMake.setOnCheckedChangeListener(onCheckedChartNumberChangeListener)
        calendar = Calendar.getInstance()
        loadFragment = arguments?.getString(Constants.LOAD_FRAGMENT)
        setYear()

        binding.inputText.setOnEditorActionListener { v, actionId, event ->
            var handled = false
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                dataSearch(binding.inputText.text.toString())
                handled = true
            }
            handled
        }

    }

    var onCheckedChartNumberChangeListener = CompoundButton.OnCheckedChangeListener { compoundButton, b ->
        if (b) presenter!!.requestCreatePatientGetChartNum() else binding!!.editTextChartNum.setText("")
        CommonUtil.hideKeyboard(compoundButton)
    }
    var onCheckedChangeListener = CompoundButton.OnCheckedChangeListener { compoundButton, b ->
        if (b) compoundButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0aafb1)) else compoundButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.setting_main_text_color))
        CommonUtil.hideKeyboard(compoundButton)
    }

    var singleClickListener: OnSingleClickListener = object : OnSingleClickListener() {
        override fun onSingleClick(v: View?) {
            when (v?.id) {
                R.id.new_patient_next_button -> {
                    confirm()
                }
            }
        }
    }

    private fun setList(clickView: View, textView: TextView, resourceId: Array<String?>, width: Int, height: Int) {
        val listPopupWindow = ListPopupWindow(requireContext())
        listPopupWindow.width = clickView.width
        listPopupWindow.height = height
        listPopupWindow.anchorView = clickView
        listPopupWindow.verticalOffset = CommonUtil.convertDpToPx(-15f, requireContext())
        listPopupWindow.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.selector_list_bottom_grey_bg))
        listPopupWindow.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_dropdown_text, resourceId))
        listPopupWindow.isModal = true
        listPopupWindow.setOnItemClickListener { adapterView, view, i, l ->
            textView.text = resourceId[i].toString()
            if (clickView == binding.backgroundBirthdayYear || clickView == binding.backgroundBirthdayMonth) {
                binding.spinnerBirthdayDate.text = ""
            }
            listPopupWindow.dismiss()
        }
        listPopupWindow.show()
    }

    fun clickDate(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) hideKeyboard(view)
        Handler().post {
            getDate()
            //                setList(binding.backgroundBirthdayDate, binding.spinnerBirthdayDate, getResources().getStringArray(R.array.dropdown_date_31), (int) CommonUtil.dpToPx(getContext(), 90), (int) CommonUtil.dpToPx(getContext(), 200));
        }
    }

    fun clickMonth(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) hideKeyboard(view)
        Handler().post { setList(binding.backgroundBirthdayMonth, binding.spinnerBirthdayMonth, resources.getStringArray(R.array.dropdownMonth), CommonUtil.dpToPx(requireContext(), 90f).toInt(), CommonUtil.dpToPx(requireContext(), 200f).toInt()) }
    }

    fun clickYear(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) hideKeyboard(view)
        Handler().post { setList(binding.backgroundBirthdayYear, binding.spinnerBirthdayYear, year!!, CommonUtil.dpToPx(requireContext(), 100f).toInt(), CommonUtil.dpToPx(requireContext(), 200f).toInt()) }
    }

    fun clickCountryCode(view: View?) {
        binding.countryGroup.visibility = View.VISIBLE
    }

    private fun setYear() {
        year = arrayOfNulls(calendar!![Calendar.YEAR] - 1920 + 1)
        for (i in calendar!![Calendar.YEAR] downTo 1920) {
            year!![Math.abs(i - calendar!![Calendar.YEAR])] = i.toString()
        }
    }

    private fun startPersonalAgreementFragment() {
        val mPersonalAgreementFragment = PersonalAgreementFragment()
        val bundle = Bundle()

        bundle.putString(Constants.EXTRAS_PATIENT_NAME, binding.editTextPatientLastNameKr.text.toString() + " " + binding.editTextPatientFirstNameKr.text.toString())
        bundle.putString(Constants.EXTRAS_PATIENT_UUID, mUserUUID)
        bundle.putString(Constants.LOAD_FRAGMENT, loadFragment)
        mPersonalAgreementFragment.arguments = bundle
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentManager.beginTransaction().remove(this@CreatePatientAccountFragment).commit()
        //        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.add(R.id.mainContent_layout, mPersonalAgreementFragment)
        fragmentTransaction.commit()
    }

    fun confirm() {
        var flag = true

        if (binding.editTextChartNum.text.isNullOrBlank()){
            binding.inputChartNumberHint.setText(getString(R.string.i_chart_no_required))
            flag = false
        } else binding.inputChartNumberHint.setText("")

        if (binding.editTextPatientLastNameKr.text.isNullOrBlank() || binding.editTextPatientFirstNameKr.text.isNullOrBlank()) {
            binding.inputNameHint.setText(getString(R.string.confirm_input_name))
            flag = false
        } else binding.inputNameHint.setText("")

        if (binding.spinnerBirthdayYear.text.isNullOrBlank()|| binding.spinnerBirthdayMonth.text.isNullOrBlank() || binding.spinnerBirthdayDate.text.isNullOrBlank()) {
            binding.inputBirthdayHint.setText(getString(R.string.isync_user_add_birthday_error))
            flag  = false
        }else binding.inputBirthdayHint.setText("")

        if (binding.edittextPhone1.text.isNullOrBlank()){
            binding.inputPhoneHint.setText(getString(R.string.i_tel_required))
            flag = false
        } else if (code.isNullOrBlank()) {
            binding.inputPhoneHint.setText(getString(R.string.isync_create_input_country_error))
            flag = false
        } else{
            binding.inputPhoneHint.setText("")
        }

        if(flag) {
            val data = CreatePatientModel.ResultData()
            data.chartNo = (binding.editTextChartNum.text.toString().trim { it <= ' ' })
            data.docNo = (doctorId)
            if (Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ko") ||
                Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ja")) {
                data.firstName = (binding.editTextPatientFirstNameKr.text.toString().trim { it <= ' ' })
                data.lastName = (binding.editTextPatientLastNameKr.text.toString().trim { it <= ' ' })
            } else {
                data.firstName = (binding.editTextPatientLastNameKr.text.toString().trim { it <= ' ' })
                data.lastName = (binding.editTextPatientFirstNameKr.text.toString().trim { it <= ' ' })
            }

            data.birth = (binding.spinnerBirthdayYear.text.toString() + "-" + binding.spinnerBirthdayMonth.text.toString() + "-" + binding.spinnerBirthdayDate.text.toString())
            data.gender = (if (binding.radioManButton.isChecked) Constants.MAN else Constants.FEMALE)
            data.countryCode = code
            data.phone = (binding.edittextPhone1.text.toString().trim { it <= ' ' })
            data.hand =
                (if (binding.radioRightHand.isChecked) Constants.RIGHT_HAND else if (binding.radioLeftHand.isChecked) Constants.LEFT_HAND else if (binding.radioBothHand.isChecked) Constants.BOTH_HAND else Constants.UNKNOWN_HAND)
            data.email = binding.editTextInputEmail.text.toString().replace(" ", "")
            val createPatientModel = CreatePatientModel()
            createPatientModel.data = (data)

            presenter!!.requestCreatePatientAccount(createPatientModel)
            binding.newPatientNextButton.isEnabled = false

        }
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {

    }

    override fun responseCreatePatientAccount(user: CreatePatientModel) {
        context ?: return
        if (user.isSuccess) {
            mUserUUID = user.data?.uuid
            SharedPreferencesUtil.measurePatientId = mUserUUID
            SharedPreferencesUtil.measurePatientChartNumber = user.data?.chartNo
            SharedPreferencesUtil.measurePatientName = user.data?.firstName + user.data?.lastName
            SharedPreferencesUtil.measurePatientFirstName = user.data?.firstName
            SharedPreferencesUtil.measurePatientLastName = user.data?.lastName
            SharedPreferencesUtil.measureDoctorUID = user.data?.uid
            startPersonalAgreementFragment()
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.new_patient_account_title), user.message)
            binding.newPatientNextButton.isEnabled = true
        }
    }

    fun setSearchClear(view : View){
        binding.inputText.setText("")
    }

    override fun onItemClick(data : CountryCodeListResponseModel.List) {
        code = data.code.toString()
        binding.countryGroup.visibility = View.GONE
        binding.flagImage.visibility = View.VISIBLE
        Glide.with(requireContext()).load(data.flagImgUrl).error(R.drawable.tablet_profile_default_img).into(binding.flagImage)
        binding.countryCode1.text = "+${data.number}"
    }

    override fun responseCreatePatientGetCountryCode(mCountryCodeModel: CountryCodeListResponseModel) {
        context ?: return
        if (mCountryCodeModel != null) {
            adapter = CountyAdapter(requireContext(), this)
            countryAllData = mCountryCodeModel
            adapter?.addDataList(mCountryCodeModel.list!!)
            binding.countryView.adapter = adapter
            binding.countryView.layoutManager = LinearLayoutManager(context)

            binding.inputText.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(p0: Editable?) {
                    dataSearch(p0.toString())
                }
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                }
                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                }
            })
        }
    }

    fun dataSearch(data: String?){
        var filter = arrayListOf<CountryCodeListResponseModel.List>()

        for (i in 0 until countryAllData?.list!!.size) {
            if (countryAllData?.list?.get(i)!!.name?.uppercase()!!.contains(data.toString().uppercase()) || countryAllData?.list?.get(i)!!.number!!.contains(data.toString())){
                filter?.add(countryAllData?.list?.get(i)!!)
            }
        }

        if (filter.size > 0) {
            adapter?.addDataList(filter)
        }else{
            adapter?.dataListClear()
        }
    }

    override fun responseCreatePatientGetChartNum(model: CreateChartNumModel) {
        if (model.isSuccess) {
            binding.editTextChartNum.setText(model.data)
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: CreatePatientAccountContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    fun hideKeyboard(view: View?) {
        dropdownKeyboardStatus(requireContext(), view)
        if(binding.countryGroup.visibility == View.VISIBLE) binding.countryGroup.visibility = View.GONE
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    private fun getDate() {
        if (binding.spinnerBirthdayYear.text.toString().length == 0 || binding.spinnerBirthdayMonth.text.toString().length == 0) {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.new_patient_account_title), getString(R.string.create_patient_year_date_message))
        } else {
            calendar!![binding.spinnerBirthdayYear.text.toString().toInt(), binding.spinnerBirthdayMonth.text.toString().toInt() - 1] = 1
            lastDate = calendar!!.getActualMaximum(Calendar.DAY_OF_MONTH)
            date = arrayOfNulls(lastDate)
            var last = 0
            while (lastDate > last) {
                date!![last] = String.format("%02d", last + 1)
                last++
            }
            setList(binding.backgroundBirthdayDate, binding.spinnerBirthdayDate, date!!, CommonUtil.dpToPx(requireContext(), 90f).toInt(), 500)
        }
    }
}