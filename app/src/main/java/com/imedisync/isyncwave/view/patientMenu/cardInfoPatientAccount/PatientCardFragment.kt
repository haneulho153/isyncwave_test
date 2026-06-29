package com.imedisync.isyncwave.view.patientMenu.cardInfoPatientAccount

import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.AndroidInputWidget
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentPatientCardAccountBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.patient.ViewPatientModel
import com.imedisync.isyncwave.view.patientMenu.editPatientAccount.EditPatientAccountFragment
import com.imedisync.isyncwave.view.patientMenu.historyPatient.PatientHistoryFragment
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import java.util.*

class PatientCardFragment : BaseFragment(), PatientCardContract.View {
    lateinit var binding: FragmentPatientCardAccountBinding
    lateinit var presenter: PatientCardContract.Presenter
    private var mPatientUuid: String? = null
    private var mDoctorUuid: String? = null
    var viewPatientModel: ViewPatientModel? = null
    private var page = 0
    private var totalCount = 0
    private var editMode = false
    private var doctorListPopupWindow: ListPopupWindow? = null
    private var doctorList: Array<String>? = null
    private var countryCode: Array<String>? = null
    private var loadAPI = false
    private var calendar: Calendar? = null
    private var year: Array<String?>? = null
    private var lastDate = 0
    private var date: Array<String?>? = null
    private var doctorId: Long = 0
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_patient_card_account, container, false)
        binding.setFragment(this)
        init()
        return binding.getRoot()
    }

    private fun init() {
        AndroidInputWidget.assistActivity(requireActivity(), binding!!.constraintLayout, 100)
        presenter = PatientCardPresenter(requireContext(), this)

        mPatientUuid = arguments?.getString(Constants.EXTRAS_PATIENT_UUID)
        mDoctorUuid = arguments?.getString(Constants.EXTRAS_DOCTOR_UID)
        presenter.requestPatientCard(mPatientUuid)
        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, resources.getString(R.string.patient_card_title), null)
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))
        setCheckBox(false)
        calendar = Calendar.getInstance()
        setYear()
    }

    private fun setYear() {
        year = arrayOfNulls(calendar!![Calendar.YEAR] - 1920 + 1)
        for (i in calendar!![Calendar.YEAR] downTo 1920) {
            year!![Math.abs(i - calendar!![Calendar.YEAR])] = i.toString()
        }
    }

    fun delete(view :View?){
        AlertMessageDialog.Builder(context)
                .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_alert, null))
                .setTitle(getString(R.string.common_0008))
                .setMessage(getString(R.string.patient_card_delete_text))
                .setPositiveButton(R.string.common_0001, View.OnClickListener {
                    presenter.requestDeletePatientCard(mPatientUuid)
                })
                .setNegativeButton(R.string.common_0012, View.OnClickListener { })
                .setCancelable(false)
                .show()
    }

    fun setEditMode(view: View?) {
        val editPatientAccountFragment = EditPatientAccountFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val bundle = Bundle()
        bundle.putString(Constants.EXTRAS_PATIENT_UUID, mPatientUuid)
        bundle.putString(Constants.EXTRAS_DOCTOR_UID, mDoctorUuid)
        editPatientAccountFragment.arguments = bundle
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, editPatientAccountFragment)
        fragmentTransaction.commit()
    }

    override fun errorView(mResultCode: Int, mResultMessage: String) {}
    override fun responsePatientCard(model: ViewPatientModel) {
        if (isAdded){
            if (model.isSuccess) {
                viewPatientModel = model
                val lang = CommonUtil.userLocale.language
                if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                    if (model.data!!.primaryLastName == null || model.data!!.primaryFirstName == null) {
                        binding.editTextUser.text = model.data!!.name
                    } else {
                        binding.editTextUser.text = model.data!!.primaryLastName + " " + model.data!!.primaryFirstName
                    }
                } else {
                    if (model.data!!.primaryLastName == null || model.data!!.primaryFirstName == null) {
                        binding.editTextUser.text = model.data!!.name
                    } else {
                        binding.editTextUser.text = model.data!!.primaryFirstName + " " + model.data!!.primaryLastName
                    }
                }
                binding.editTextInputEmail.text = model.data!!.email
                binding.editTextChartNum.setText(model.data!!.chartNo)
                if (lang == Constants.LANG_KO || lang == Constants.LANG_JA) {
                    binding.editTextPatientFirstNameKr.setText(model.data!!.firstName)
                    binding.editTextPatientLastNameKr.setText(model.data!!.lastName)
                } else {
                    binding.editTextPatientFirstNameKr.setText(model.data!!.lastName)
                    binding.editTextPatientLastNameKr.setText(model.data!!.firstName)
                }

                if (model.data!!.countryCode != null) binding.countryCode1.text = "+" + model.data!!.countryCode!!.number
                context ?: return
                Glide.with(requireContext()).load(model.data!!.countryCode!!.flagImgUrl).error(R.drawable.tablet_profile_default_img).into(binding.flagImage)
                binding.flagImage.setColorFilter(Color.parseColor("#BACCCCCC"), PorterDuff.Mode.SRC_ATOP)


                binding.edittextPhone1.setText(model.data!!.phone)
                try {
                    binding.spinnerBirthdayYear.text = CommonUtil.changeDateFormat(model.data!!.birth, "yyyy-MM-dd", "yyyy")
                    binding.spinnerBirthdayMonth.text = CommonUtil.changeDateFormat(model.data!!.birth, "yyyy-MM-dd", "MM")
                    binding.spinnerBirthdayDate.text = CommonUtil.changeDateFormat(model.data!!.birth, "yyyy-MM-dd", "dd")
                    if (model.data!!.gender == "M") {
                        binding.radioManButton.isChecked = true
                    } else {
                        binding.radioWomanButton.isChecked = true
                    }
                    if (model.data!!.hand == Constants.RIGHT_HAND) {
                        binding.radioRightHand.isChecked = true
                    } else if (model.data!!.hand == Constants.LEFT_HAND) {
                        binding.radioLeftHand.isChecked = true
                    } else if (model.data!!.hand == Constants.BOTH_HAND) {
                        binding.radioBothHand.isChecked = true
                    } else {
                        binding.radioNotHand.isChecked = true
                    }
                } catch (e: Exception) {
                }
            } else {
                CommonUtil.setErrorMessageDialog(this.activity, getString(R.string.patient_card_title), model.message)
            }
        }
    }

    override fun responseDeletePatient(model:BaseModel) {
        if(isAdded){
            if(model.isSuccess){
                CommonUtil.setErrorMessageBackDialog(context,requireActivity(),getString(R.string.common_0008), getString(R.string.delete_user_dialog_content_success))
            } else{
                CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), model.message)
            }
        }

    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: PatientCardContract.Presenter?) {
        presenter = mPresenter!!
        presenter!!.setViewAlive(true)
    }

    fun hideKeyboard(view: View?) {
        dropdownKeyboardStatus(requireContext(), view)
    }

    private fun setCheckBox(useAble: Boolean) {
        binding.radioManButton.isClickable = useAble
        binding.radioWomanButton.isClickable = useAble
        binding.radioRightHand.isClickable = useAble
        binding.radioLeftHand.isClickable = useAble
        binding.radioBothHand.isClickable = useAble
        binding.radioNotHand.isClickable = useAble
        binding.backgroundBirthdayYear.isClickable = useAble
        binding.backgroundBirthdayMonth.isClickable = useAble
        binding.backgroundBirthdayDate.isClickable = useAble
        binding.countryCodeLayout.isClickable = useAble
    }

    private fun setList(clickView: View, textView: TextView, resourceId: Array<String?>, width: Int, height: Int) {
        val listPopupWindow = ListPopupWindow(requireContext())
        listPopupWindow.width = width
        listPopupWindow.height = height
        listPopupWindow.anchorView = clickView
        listPopupWindow.verticalOffset = CommonUtil.convertDpToPx(-15f, requireContext())
        listPopupWindow.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.selector_list_bottom_grey_bg))
        listPopupWindow.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_dropdown_text, resourceId))
        listPopupWindow.isModal = true
        listPopupWindow.setOnItemClickListener { adapterView, view, i, l ->
            textView.text = resourceId[i].toString()
            if (clickView !== binding.backgroundBirthdayDate && clickView !== binding.countryCodeLayout) {
                binding.spinnerBirthdayDate.text = ""
            }
            listPopupWindow.dismiss()
        }
        listPopupWindow.show()
    }

    fun setDoctorName(view: View?) {
        doctorListPopupWindow?.show()
    }

    fun clickDate(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) hideKeyboard(view)
        Handler().post { getDate() }
    }

    fun clickMonth(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) hideKeyboard(view)
        Handler().post { setList(binding.backgroundBirthdayMonth, binding.spinnerBirthdayMonth, resources.getStringArray(R.array.dropdownMonth), CommonUtil.dpToPx(requireContext(), 90f).toInt(), CommonUtil.dpToPx(requireContext(), 200f).toInt()) }
    }

    fun clickYear(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) hideKeyboard(view)
        Handler().post { setList(binding.backgroundBirthdayYear, binding.spinnerBirthdayYear, year!!, CommonUtil.dpToPx(requireContext(), 100f).toInt(), CommonUtil.dpToPx(requireContext(), 200f).toInt()) }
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

    fun movePatientHistoryFragment(view: View?) {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mPatientHistoryFragment = PatientHistoryFragment()
        fragmentManager.beginTransaction().remove(this@PatientCardFragment).commit()
        val bundle = Bundle()
        bundle.putString(Constants.EXTRAS_PATIENT_UUID, mPatientUuid)
        bundle.putString(Constants.EXTRAS_DOCTOR_UID, mDoctorUuid)
        mPatientHistoryFragment.arguments = bundle
        fragmentTransaction.replace(R.id.mainContent_layout, mPatientHistoryFragment)
        fragmentTransaction.commit()
    }
}