package com.imedisync.isyncwave.view.patientMenu.editPatientAccount

import android.os.Bundle
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnTouchListener
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.CompoundButton
import android.widget.ListPopupWindow
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.AndroidInputWidget
import com.imedisync.isyncwave.common.layout.widget.ListPopupView
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentEditPatientAccountBinding
import com.imedisync.isyncwave.model.doctor.CountryCodeListResponseModel
import com.imedisync.isyncwave.model.doctor.iSyncMeProfileListResponseModel
import com.imedisync.isyncwave.model.patient.CreatePatientModel
import com.imedisync.isyncwave.model.patient.ViewPatientModel
import com.imedisync.isyncwave.view.agencyTablet.settingPatientAccount.SettingPatientAccountFragment
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.patientMenu.createPatientAccount.adapter.CountyAdapter
import java.util.*

class EditPatientAccountFragment : BaseFragment(), EditPatientAccountContract.View, CountyAdapter.OnItemClickListener {
    lateinit var binding: FragmentEditPatientAccountBinding
    private var calendar: Calendar? = null
    private var year: Array<String?>? = null
    private var presenter: EditPatientAccountContract.Presenter? = null
    private var countryCode: ArrayList<CountryCodeListResponseModel.List>? = null
    private var countryCodeText : Array<String?>? = null
    private var code = ""
    private lateinit var doctorList: Array<String?>
    private var doctorListPopupWindow: ListPopupWindow? = null
    private var doctorId: Long = 0
    private var uuid: String? = null
    private var mDoctorUuid: String? = null
    private var lastDate = 0
    private lateinit var date: Array<String?>
    var adapter : CountyAdapter? = null
    var countryAllData : CountryCodeListResponseModel? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_edit_patient_account, container, false)
        binding.setFragment(this)
        init()
        return binding.getRoot()
    }

    private fun init() {
        context ?: return
        presenter = EditPatientAccountPresenter(requireContext(), this)
        presenter!!.requestCreatePatientGetCountryCode()

        uuid = arguments?.getString(Constants.EXTRAS_PATIENT_UUID)
        mDoctorUuid = arguments?.getString(Constants.EXTRAS_DOCTOR_UID)
        binding.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, resources.getString(R.string.edit_patient_card_title),
                null)
        binding.titleBarLayout.setTitleBarBackLayoutListener(activity)

        binding.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_patient_account))
        binding.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))

//        binding.radioManButton.setEnabled(false);
//        binding.radioWomanButton.setEnabled(false);
        binding.radioManButton.setOnCheckedChangeListener(onCheckedChangeListener)
        binding.radioWomanButton.setOnCheckedChangeListener(onCheckedChangeListener)
        binding.radioRightHand.setOnCheckedChangeListener(onCheckedChangeListener)
        binding.radioLeftHand.setOnCheckedChangeListener(onCheckedChangeListener)
        binding.radioBothHand.setOnCheckedChangeListener(onCheckedChangeListener)
        binding.radioNotHand.setOnCheckedChangeListener(onCheckedChangeListener)
        calendar = Calendar.getInstance()
        setYear()
        presenter!!.requestGetDoctorList()
        binding.editTextChartNum.requestFocus()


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

        binding.inputText.setOnEditorActionListener { v, actionId, event ->
            var handled = false
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                dataSearch(binding.inputText.text.toString())
                handled = true
            }
            handled
        }
//        presenter.requestPatientCard();
    }

    var onCheckedChangeListener = CompoundButton.OnCheckedChangeListener { compoundButton, b ->
        if(isAdded){
            if (b) compoundButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_0aafb1)) else compoundButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.setting_main_text_color))
            CommonUtil.hideKeyboard(compoundButton)
        }
    }
    var onTouchListener = OnTouchListener { view, motionEvent ->
        CommonUtil.hideKeyboard(view)
        false
    }

    private fun setYear() {
        year = arrayOfNulls(calendar!![Calendar.YEAR] - 1920 + 1)
        for (i in calendar!![Calendar.YEAR] downTo 1920) {
            year!![Math.abs(i - calendar!![Calendar.YEAR])] = i.toString()
        }
    }

    fun confirm(view: View?) {
        var flag = true

        if (binding.editTextChartNum.text.isNullOrBlank()){
            binding.inputChartNumberHint.setText(getString(R.string.i_chart_no_required))
            flag = false
        } else binding.inputChartNumberHint.setText("")

        if (binding.editTextPatientLastNameKr.text.isNullOrBlank() || binding.editTextPatientFirstNameKr.text.isNullOrBlank()) {
            binding.inputNameHint.setText(getString(R.string.confirm_input_name))
            flag = false
        } else binding.inputNameHint.setText("")

        if (binding.edittextPhone1.text.isNullOrBlank()){
            binding.inputPhoneHint.setText(getString(R.string.i_tel_required))
            flag = false
        } else if (code.isNullOrBlank()) {
            binding.inputPhoneHint.setText(getString(R.string.isync_create_input_country_error))
            flag = false
        } else{
            binding.inputPhoneHint.setText("")
        }

        if (binding.spinnerBirthdayYear.text.isNullOrBlank()|| binding.spinnerBirthdayMonth.text.isNullOrBlank() || binding.spinnerBirthdayDate.text.isNullOrBlank()) {
            binding.inputBirthdayHint.setText(getString(R.string.isync_user_add_birthday_error))
            flag  = false
        }else binding.inputBirthdayHint.setText("")

        if(flag){
            val data = CreatePatientModel.ResultData()
            //data.setChartNo(binding.editTextChartNum.getText().toString().trim());
            data.docNo = doctorId
            if (Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ko") ||
                Locale.getDefault(Locale.Category.DISPLAY).language.toString().equals("ja")) {
                data.firstName = (binding.editTextPatientFirstNameKr.text.toString().trim { it <= ' ' })
                data.lastName = (binding.editTextPatientLastNameKr.text.toString().trim { it <= ' ' })
            } else {
                data.firstName = (binding.editTextPatientLastNameKr.text.toString().trim { it <= ' ' })
                data.lastName = (binding.editTextPatientFirstNameKr.text.toString().trim { it <= ' ' })
            }
            data.email = (binding.editTextInputEmail.text.toString().replace(" ",""))
            data.birth = binding.spinnerBirthdayYear.text.toString() + "-" + binding.spinnerBirthdayMonth.text.toString() + "-" + binding.spinnerBirthdayDate.text.toString()
            data.gender = if (binding.radioManButton.isChecked) Constants.MAN else Constants.FEMALE
            data.phone = binding.edittextPhone1.text.toString().trim { it <= ' ' }
            data.chartNo = binding.editTextChartNum.text.toString().trim { it <= ' ' }
            data.countryCode = code
            data.hand =
                    if (binding.radioRightHand.isChecked) Constants.RIGHT_HAND else if (binding.radioLeftHand.isChecked) Constants.LEFT_HAND else if (binding.radioBothHand.isChecked) Constants.BOTH_HAND else Constants.UNKNOWN_HAND
            val createPatientModel = CreatePatientModel()
            createPatientModel.data = data
            presenter!!.requestPostPatientInfoModify(mDoctorUuid, uuid, createPatientModel)
        }
    }

    override fun errorView(mResultCode: Int, mResultMessage: String) {}
    fun setDoctorName(view: View?) {
        if (doctorListPopupWindow != null) {
            doctorListPopupWindow!!.show()
        }
    }

    override fun responseGetDoctorList(doctorListModel: iSyncMeProfileListResponseModel) {
        context ?: return
        if (isAdded){
            if (doctorListModel.isSuccess) {
                presenter!!.requestGetPatientInfo(uuid)
                if (doctorListModel.list != null || doctorListModel.list!!.size > 0) {
                    doctorList = arrayOfNulls(doctorListModel.list!!.size)
                    val lang = CommonUtil.userLocale.language
                    if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                        for (i in doctorListModel.list!!.indices) {
                            if (doctorListModel.list!![i].firstName == null || doctorListModel.list!![i].lastName == null) {
                                doctorList[i] = doctorListModel.list!![i].name
                            } else {
                                doctorList[i] = doctorListModel.list!![i].lastName + " " + doctorListModel.list!![i].firstName
                            }
                        }
                    } else {
                        for (i in doctorListModel.list!!.indices) {
                            if (doctorListModel.list!![i].firstName == null || doctorListModel.list!![i].lastName == null) {
                                doctorList[i] = doctorListModel.list!![i].name
                            } else {
                                doctorList[i] = doctorListModel.list!![i].firstName + " " + doctorListModel.list!![i].lastName
                            }
                        }
                    }
                    doctorListPopupWindow = ListPopupWindow(requireContext())
                    doctorListPopupWindow!!.width = binding.textViewDoctorName.width.toInt()
                    doctorListPopupWindow!!.height = CommonUtil.dpToPx(requireContext(), 265f).toInt()
                    doctorListPopupWindow!!.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.selector_list_bottom_grey_bg))
                    doctorListPopupWindow!!.anchorView = binding.editTextDoctorName
                    doctorListPopupWindow!!.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_dropdown_department_text, doctorList)) //어댑터 연결
                    doctorListPopupWindow!!.isModal = true
                    doctorListPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
                        binding.textViewDoctorName.text = doctorList[i].toString()
                        doctorId = doctorListModel.list!![i].id.toLong()
                        doctorListPopupWindow!!.dismiss()
                    }
                }
            } else {
                CommonUtil.setErrorMessageDialog(context, getString(R.string.edit_patient_card_title), doctorListModel.message)
            }
        }
    }

    override fun responseGetPatientInfo(user: ViewPatientModel) {
        context ?: return
        if(isAdded){
            if (user.isSuccess) {
                doctorId = user.data?.primaryId!!
                code = user.data?.countryCode?.code.toString()
                val lang = CommonUtil.userLocale.language
                if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                    if (user.data!!.primaryLastName == null || user.data!!.primaryFirstName == null) {
                        binding.textViewDoctorName.text = user.data!!.name
                    } else {
                        binding.textViewDoctorName.text = user.data!!.primaryLastName + " " + user.data!!.primaryFirstName
                    }
                } else {
                    if (user.data!!.primaryLastName == null || user.data!!.primaryFirstName == null) {
                        binding.textViewDoctorName.text = user.data!!.name
                    } else {
                        binding.textViewDoctorName.text = user.data!!.primaryFirstName + " " + user.data!!.primaryLastName
                    }
                }
                binding.editTextChartNum.setText(user.data!!.chartNo)
                binding.editTextInputEmail.setText(user.data!!.email)
                if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                    binding.editTextPatientLastNameKr.setText(user.data!!.lastName)
                    binding.editTextPatientFirstNameKr.setText(user.data!!.firstName)
                } else {
                    binding.editTextPatientFirstNameKr.setText(user.data!!.lastName)
                    binding.editTextPatientLastNameKr.setText(user.data!!.firstName)
                }
                binding.edittextPhone1.setText(user.data!!.phone)
                try {
                    binding.spinnerBirthdayYear.text = user.data!!.birth!!.substring(0, 4)
                    binding.spinnerBirthdayMonth.text = user.data!!.birth!!.substring(5, 7)
                    binding.spinnerBirthdayDate.text = user.data!!.birth!!.substring(8)
                } catch (e: Exception) {
                }
                if (user.data!!.gender == Constants.MAN) {
                    binding.radioManButton.isChecked = true
                } else {
                    binding.radioWomanButton.isChecked = true
                }
                if (user.data!!.hand == Constants.RIGHT_HAND) {
                    binding.radioRightHand.isChecked = true
                } else if (user.data!!.hand == Constants.LEFT_HAND) {
                    binding.radioLeftHand.isChecked = true
                } else if (user.data!!.hand == Constants.BOTH_HAND) {
                    binding.radioBothHand.isChecked = true
                } else {
                    binding.radioNotHand.isChecked = true
                }

                if (user.data?.countryCode?.code != null && user.data?.countryCode?.number !=null) {
                    Glide.with(requireContext()).load(user.data?.countryCode?.flagImgUrl).error(R.drawable.tablet_profile_default_img).into(binding.flagImage)
                    binding.countryCode1.text = " +" + user.data?.countryCode?.number
                }
            } else {
                CommonUtil.setErrorMessageDialog(context, getString(R.string.edit_patient_card_title), user.message)
            }
        }
    }

    fun clickCountryCode(view: View?) {
        binding.countryGroup.visibility = View.VISIBLE
    }

    override fun responsePostPatientInfoModify(user: CreatePatientModel) {
        if(isAdded){
            if (user.isSuccess) {
                NPMobileAlertDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                    .setTitle(R.string.edit_patient_card_title)
                    .setMessage(R.string.patient_info_save_message)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {
                        requireActivity().onBackPressed()
                        GlobalApplication.instance!!.mObserverPublisher!!.notifyObserver(SettingPatientAccountFragment::class.java, arrayOf())
                    })
                    .setCancelable(false)
                    .show()
            } else {
                binding.rightButton.isEnabled = true
                CommonUtil.setErrorMessageDialog(context, getString(R.string.edit_patient_card_title), user.message)
            }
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
        if (isAdded){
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

    fun back(view: View?) {
        requireActivity().onBackPressed()
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: EditPatientAccountContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    fun hideKeyboard(view: View?) {
        dropdownKeyboardStatus(requireContext(), view)
        if(binding.countryGroup.visibility == View.VISIBLE) binding.countryGroup.visibility = View.GONE
    }

    private fun setList(clickView: View, textView: TextView, resourceId: Array<String?>, width: Int, height: Int) {
        context ?: return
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
            if (clickView != binding.backgroundBirthdayDate && clickView != binding.countryCodeLayout) {
                binding.spinnerBirthdayDate.text = ""
            }
            listPopupWindow.dismiss()
        }


        listPopupWindow.show()
    }

    fun clickDate(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) hideKeyboard(view)
        Handler().post({ getDate() })
    }

    fun clickMonth(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) hideKeyboard(view)
        Handler().post { setList(binding.backgroundBirthdayMonth, binding.spinnerBirthdayMonth, resources.getStringArray(R.array.dropdownMonth), CommonUtil.dpToPx(requireContext(), 74f).toInt(), CommonUtil.dpToPx(requireContext(), 200f).toInt()) }
    }

    fun clickYear(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) hideKeyboard(view)
        Handler().post { setList(binding.backgroundBirthdayYear, binding.spinnerBirthdayYear, year!!, CommonUtil.dpToPx(requireContext(), 100f).toInt(), CommonUtil.dpToPx(requireContext(), 200f).toInt()) }
    }

    private fun getDate() {
        if (binding.spinnerBirthdayYear.text.toString().length == 0 || binding.spinnerBirthdayMonth.text.toString().length == 0) {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.edit_patient_card_title), getString(R.string.create_patient_year_date_message))
        } else {
            calendar!![binding.spinnerBirthdayYear.text.toString().toInt(), binding.spinnerBirthdayMonth.text.toString().toInt() - 1] = 1
            lastDate = calendar!!.getActualMaximum(Calendar.DAY_OF_MONTH)
            date = arrayOfNulls(lastDate)
            var last = 0
            while (lastDate > last) {
                date[last] = String.format("%02d", last + 1)
                last++
            }
            setList(binding.backgroundBirthdayDate, binding.spinnerBirthdayDate, date, CommonUtil.dpToPx(requireContext(), 74f).toInt(), 500)
        }
    }
}