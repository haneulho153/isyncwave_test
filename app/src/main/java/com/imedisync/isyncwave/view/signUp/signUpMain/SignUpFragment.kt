package com.imedisync.isyncwave.view.signUp.signUpMain

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListPopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModelProvider
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentSignUpBinding
import com.imedisync.isyncwave.view.signUp.SignUpActivity
import com.imedisync.isyncwave.view.signUp.signUpComplete.SignUpCompleteFragment


class SignUpFragment : Fragment(), SignUpActivity.onKeyBackPressedListener {

    companion object {
        private val TAG = SignUpFragment::class.java.simpleName
    }

    private lateinit var mBinding: FragmentSignUpBinding
    private lateinit var viewModel: SignUpViewModel

    private var industryListPopupWindow: ListPopupWindow? = null
    private var detailListPopupWindow: ListPopupWindow? = null
    private var countryListPopUpWindow : ListPopupWindow? = null
    private var alertDialog: AlertDialog? = null
    private var mBackPressPopup: AlertDialog? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        CommonUtil.transStautsBar(requireActivity())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        mBinding = FragmentSignUpBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this).get(SignUpViewModel::class.java)
        lifecycle.addObserver(viewModel)

        initUI()
        setObserver()
        setData()
        // Inflate the layout for this fragment
        return mBinding.root
    }

    private fun initUI(){

        mBinding.titleBarLayout.initTitleBarLayout(
            TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
            null, getString(R.string.sign_up_title), null)
        mBinding.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))
        mBinding.titleBarLayout.setTitleBarBackLayoutListener(activity)

        countryListPopUpWindow = ListPopupWindow(requireContext())
        industryListPopupWindow = ListPopupWindow(requireContext())
        detailListPopupWindow = ListPopupWindow(requireContext())


        mBinding.inputTextCountry.setOnClickListener {
            if(isAdded) {
                if (countryListPopUpWindow?.anchorView?.applicationWindowToken != null) {
                    countryListPopUpWindow?.show()
                }
                keyboardHide()
            }
        }
        mBinding.inputTextIndustry.setOnClickListener {
            if(isAdded){
                if (industryListPopupWindow!!.anchorView?.applicationWindowToken!=null) {
                    industryListPopupWindow!!.show()
                }
                keyboardHide()
            }
        }
        mBinding.inputTextIndustryDetail.setOnClickListener {
            if(isAdded){
                if (detailListPopupWindow!!.anchorView?.applicationWindowToken !=null){
                    detailListPopupWindow!!.show()
                }
                keyboardHide()
            }
        }

        mBinding.checkboxNoneAgency.setOnCheckedChangeListener { buttonView, isChecked ->
            viewModel.entryIndividualBool = isChecked

            if(isChecked){
                viewModel.entryInstituteName = ""
                mBinding.inputTextInstituteName.setText("")
                mBinding.inputTextInstituteName.clearFocus()
                mBinding.inputTextInstituteName.isFocusableInTouchMode = false
                mBinding.inputTextInstituteName.isClickable = false
                mBinding.inputTextInstituteName.alpha = 0.6f
            }else{
                mBinding.inputTextInstituteName.isFocusableInTouchMode = true
                mBinding.inputTextInstituteName.isClickable = true
                mBinding.inputTextInstituteName.alpha = 1f
            }
        }

        mBinding.buttonEmailAuthCall.setOnClickListener { // 인증코드 메일 발송
            viewModel.requestEmailDuplicateCheck() // 이메일 중복 체크
        }

        mBinding.buttonAuthCode.setOnClickListener { //  인증코드 확인
            if(mBinding.inputTextAuthCode.text?.isNotEmpty() == true) {
                viewModel.requestVerificationEmailCode()
            }else{
                showSingleShotDialog(R.string.warning_null_verification_number)
            }
        }

        mBinding.buttonCancel.setOnClickListener {  // 회원 가입 취소
            backPressPopUp()
        }

        mBinding.buttonComplete.setOnClickListener { // 회원 가입
            viewModel.validationSignUpEntry()
        }

        setTextWatcherModule(mBinding.inputTextInstituteName,
            SignUpViewModel.SignUpInputDataType.INSTITUTE_NAME , 60
        ) // 기관이름, 최대 글자 60,
        setTextWatcherModule(mBinding.inputTextFirstName,
            SignUpViewModel.SignUpInputDataType.FIRST_NAME, 100, true
        ) // 대표 성명, 최대 글자 100, 공백 금지
        setTextWatcherModule(mBinding.inputTextOwnerLastName,
            SignUpViewModel.SignUpInputDataType.LAST_NAME, 40
        ) // 이메일 , 최대 글자 40
        setTextWatcherModule(mBinding.inputTextEmail, SignUpViewModel.SignUpInputDataType.EMAIL)
        setTextWatcherModule(mBinding.inputTextAuthCode,
            SignUpViewModel.SignUpInputDataType.VERIFICATION
        )
        setTextWatcherModule(mBinding.inputTextPassword,
            SignUpViewModel.SignUpInputDataType.PASSWORD, 30
        )
        setTextWatcherModule(mBinding.inputTextPasswordConfirm,
            SignUpViewModel.SignUpInputDataType.PASSWORD_CONFIRM, 30
        )
        setTextWatcherModule(mBinding.inputTextPhoneNumber,
            SignUpViewModel.SignUpInputDataType.PHONE_NUMBER, 13
        )
        setTextWatcherModule(mBinding.inputTextAddress, SignUpViewModel.SignUpInputDataType.ADDRESS, 100)
        setTextWatcherModule(mBinding.inputTextBusinessNumber,
            SignUpViewModel.SignUpInputDataType.BUSINESS_LICENSE, 15
        )
        setTextWatcherModule(mBinding.inputTextNursingHomeNumber,
            SignUpViewModel.SignUpInputDataType.NURSING_INSTITUTION, 15
        )
    }

    private fun setTextWatcherModule(textView:EditText, type: SignUpViewModel.SignUpInputDataType, maxCount:Int = 60, blankBool:Boolean = false){
        textView.addTextChangedListener( object :TextWatcher{
            var maxText = ""
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                maxText = s.toString()
            }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {

                if( blankBool && textView.text.contains(" ")){
                    Toast.makeText(requireContext(), "공백은 포함될 수 없습니다.", Toast.LENGTH_SHORT).show()
                    maxText = maxText.replace(" ", "")
                    textView.setText(maxText)
                    textView.setSelection(textView.length())
                }

                if(textView.length() > maxCount ){
                    Toast.makeText(requireContext(), "최대 $maxCount 자 까지 입력 가능합니다.", Toast.LENGTH_SHORT).show()
                    textView.setText(maxText)
                    textView.setSelection(textView.length())
                }

                when(type){
                    SignUpViewModel.SignUpInputDataType.INSTITUTE_NAME -> viewModel.entryInstituteName = textView.text.toString()
                    SignUpViewModel.SignUpInputDataType.FIRST_NAME -> viewModel.entryFirstname = textView.text.toString()
                    SignUpViewModel.SignUpInputDataType.LAST_NAME -> viewModel.entryLastName = textView.text.toString()
                    SignUpViewModel.SignUpInputDataType.EMAIL -> viewModel.entryEmail = textView.text.toString()
                    SignUpViewModel.SignUpInputDataType.VERIFICATION -> viewModel.entryVerificationCode = textView.text.toString()
                    SignUpViewModel.SignUpInputDataType.PASSWORD -> viewModel.entryPassword = textView.text.toString()
                    SignUpViewModel.SignUpInputDataType.PASSWORD_CONFIRM -> viewModel.entryPasswordConfirmation = textView.text.toString()
                    SignUpViewModel.SignUpInputDataType.PHONE_NUMBER -> viewModel.entryPhoneNumber = textView.text.toString()
                    SignUpViewModel.SignUpInputDataType.ADDRESS -> viewModel.entryAddress = textView.text.toString()
                    SignUpViewModel.SignUpInputDataType.BUSINESS_LICENSE -> viewModel.entryBusinessLicenseNumber = textView.text.toString()
                    SignUpViewModel.SignUpInputDataType.NURSING_INSTITUTION -> viewModel.entryNursingInstitutionNumber = textView.text.toString()
                    else -> {}
                }
            }
        })
    }

    private fun setValidationObserverModule(textView: TextView, liveData: LiveData<Boolean>){
        liveData.observe(viewLifecycleOwner){
            when(it){
                true -> textView.visibility = View.VISIBLE
                else -> textView.visibility = View.INVISIBLE
            }
        }
    }

    private fun setObserver(){
        setValidationObserverModule(mBinding.warningTextAgencyName, viewModel.rejectedInstituteName)
        setValidationObserverModule(mBinding.warningTextOwnerName, viewModel.rejectedFirstname)
        setValidationObserverModule(mBinding.warningTextOwnerLastName, viewModel.rejectedLastName)
        setValidationObserverModule(mBinding.warningTextEmail, viewModel.rejectedEmail)
        setValidationObserverModule(mBinding.warningTextAuthCode, viewModel.rejectedVerification)
        setValidationObserverModule(mBinding.warningTextPassword, viewModel.rejectedPassword)
        setValidationObserverModule(mBinding.warningTextPasswordConfirm, viewModel.rejectedPasswordConfirmation)
        setValidationObserverModule(mBinding.warningTextCountry, viewModel.rejectedCountry)
        setValidationObserverModule(mBinding.warningTextPhone, viewModel.rejectedPhoneNumber)
        setValidationObserverModule(mBinding.warningTextAddress, viewModel.rejectedAddress)
        setValidationObserverModule(mBinding.warningTextIndustry, viewModel.rejectedIndustryCategory)
        setValidationObserverModule(mBinding.warningTextIndustryDetail, viewModel.rejectedIndustryDetail)

        viewModel.passedExamination.observe(viewLifecycleOwner){
            when(it){
                true -> { // 경고 문구 모두 숨김 처리.
                    mBinding.warningTextAgencyName.visibility = View.INVISIBLE
                    mBinding.warningTextOwnerName.visibility = View.INVISIBLE
                    mBinding.warningTextOwnerLastName.visibility = View.INVISIBLE
                    mBinding.warningTextEmail.visibility = View.INVISIBLE
                    mBinding.warningTextAuthCode.visibility = View.INVISIBLE
                    mBinding.warningTextPassword.visibility = View.INVISIBLE
                    mBinding.warningTextPasswordConfirm.visibility = View.INVISIBLE
                    mBinding.warningTextCountry.visibility = View.INVISIBLE
                    mBinding.warningTextPhone.visibility = View.INVISIBLE
                    mBinding.warningTextAddress.visibility = View.INVISIBLE
                    mBinding.warningTextIndustry.visibility = View.INVISIBLE
                    mBinding.warningTextIndustry.visibility = View.INVISIBLE
                    mBinding.warningTextIndustryDetail.visibility = View.INVISIBLE

                    viewModel.requestSignUp()
                }
                else -> Log.d(TAG, "")
            }
        }

        viewModel.industryListModel.observe(viewLifecycleOwner){
            val division = arrayListOf<String>()
            for(i in it.list!!.indices){
                division.add(it.list[i].title)
            }
            setListPopupWindow(industryListPopupWindow, mBinding.layout82, division)

            industryListPopupWindow?.setOnItemClickListener { adapterView, view, i, l ->
                mBinding.inputTextIndustry.text = division[i]
                mBinding.inputTextIndustryDetail.text = ""
                viewModel.entryIndustryCategory = it.list[i].title
                viewModel.entryIndustryCategoryId = viewModel.industryListModel.value?.list?.get(i)?.id!!
                viewModel.entryIndustryDetailId = 0
                viewModel.requestIndustryList(2, it.list[i].id)
                industryListPopupWindow!!.dismiss()
            }
            mBinding.layout82.isClickable = true
        }

        viewModel.industryDetailModel.observe(viewLifecycleOwner){
            val position = arrayListOf<String>()
            for ( i in it.list!!.indices){
                position.add(it.list[i].title)
            }

            setListPopupWindow(detailListPopupWindow, mBinding.layout84, position)
            detailListPopupWindow?.setOnItemClickListener { adapterView, view, i, l ->
                mBinding.inputTextIndustryDetail.text = viewModel.industryDetailModel.value?.list?.get(i)?.title
                viewModel.entryIndustryDetail = viewModel.industryDetailModel.value?.list?.get(i)?.title!!
                viewModel.entryIndustryDetailId = viewModel.industryDetailModel.value?.list?.get(i)?.id!!
                detailListPopupWindow?.dismiss()
            }
            mBinding.layout84.isClickable = true
        }

        viewModel.countryCodeListResponseModel.observe(viewLifecycleOwner){
            val countryCode = arrayListOf<String>()
            for( i in it.list!!.indices){
                countryCode.add( it.list!![i].name.toString() /*it.list!![i].code + " +" + it.list!![i].number*/)
            }

            setListPopupWindow(countryListPopUpWindow, mBinding.layout62, countryCode)
            countryListPopUpWindow?.setOnItemClickListener { adapterView, view, i, l ->
                mBinding.inputTextCountry.text = countryCode[i]
                viewModel.entryCountry = countryCode[i]
                viewModel.entryCountryId = viewModel.countryCodeListResponseModel.value?.list?.get(i)?.id!!
                countryListPopUpWindow?.dismiss()
            }
            mBinding.layout62.isClickable = true
        }


        // 이메일 인증 코드 발송 요청 결과.
        viewModel.emailAuthResponseModel.observe(viewLifecycleOwner){
            mBinding.inputTextEmail.clearFocus()
            showSingleShotDialog(R.string.sign_up_send_verification_email_alert_message)
        }

        // 이메일 코드 인증 결과 분기 처리.
        viewModel.responseVerification.observe(viewLifecycleOwner){
            when(it){
                SignUpViewModel.VerificationCode.SUCCESS -> {
                    mBinding.inputTextAuthCode.clearFocus()
                    showSingleShotDialog(R.string.sign_up_verification_complete_message)
                }
                SignUpViewModel.VerificationCode.EXPIRED ->{
                    mBinding.warningTextAuthCode.visibility = View.VISIBLE
                    showSingleShotDialog(R.string.sign_up_verification_expired_message)
                }
                SignUpViewModel.VerificationCode.FAIL ->{
                    mBinding.warningTextAuthCode.visibility = View.VISIBLE
                    showSingleShotDialog(R.string.sign_up_verification_alert_message)
                }
                else -> {
                    mBinding.warningTextAuthCode.visibility = View.VISIBLE
                    showSingleShotDialog(R.string.sign_up_verification_alert_message)
                }
            }
        }

        // 회원 가입 422 에러 -
        viewModel.errorValidationResponse.observe(viewLifecycleOwner){
            it.detail?.get(0)?.msg?.let { message -> showSingleShotDialog(message) }

            // 회원 가입 실패에 대한 공통 적용 메시지 존재 시 표출.
//            if(it.detail?.get(0)?.msg != null) {  showSingleShotDialog(it.detail[0].msg!!) }
//            else{showSingleShotDialog(R.string.sign_up_verification_alert_message) }
        }

        //회원 가입 실패 - 에러 메시지 다이얼로그 표시
        viewModel.signUpFailResponseModel.observe(viewLifecycleOwner){
            it.msg?.let { message -> showSingleShotDialog(message) }
//            it.code?.let { code ->
//                when(code){
//                    "200001" -> viewModel.rejectedEmail.value = true
//                }
//            }
        }

        // 서버 에러 - 에러 메시지 다이얼로그 표시
        viewModel.errorResponseModelV2.observe(viewLifecycleOwner){
            showSingleShotDialog(it.resultMessage)
        }

        // 회원 가입 API 통과.
        viewModel.signUpComplete.observe(viewLifecycleOwner){
            /*AlertMessageDialog.Builder(context)
                        .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                        .setMessage(R.string.sign_up_master_registration)
                        .setPositiveButton(R.string.common_0001, View.OnClickListener {
                            val fragment = SignUpCompleteFragment()
                            val fragmentManager = requireActivity().supportFragmentManager
                            val fragmentTransaction = fragmentManager.beginTransaction()
                            fragmentManager.beginTransaction().remove(this@SignUpFragment).commit()
                            fragmentTransaction.replace(R.id.main_layout, fragment)
                            fragmentTransaction.commit()
                        })
                        .setCancelable(true)
                        .show()*/

            if(it == true){
                (context as SignUpActivity).setOnKeyBackPressedListener(null)

                val fragment = SignUpCompleteFragment()
                val fragmentManager = requireActivity().supportFragmentManager
                val fragmentTransaction = fragmentManager.beginTransaction()
                val bundle = Bundle()
                bundle.putString(Constants.USER_EMAIL, viewModel.entryEmail)
                fragment.arguments = bundle

                fragmentManager.beginTransaction().remove(this@SignUpFragment).commit()
                fragmentTransaction.replace(R.id.signUpContent_layout, fragment)
                fragmentTransaction.commit()

            }
        }

        // 이메일 중복 체크 실패
        viewModel.errorBaseModelV1.observe(viewLifecycleOwner){
            if(it.code == "200001"){ // fast api 언어별 임시대응 코드 by bhk. 새 서버 생성 시 제거.
                showSingleShotDialog(getString(R.string.error_sign_up_email_already_exists))
            }else{
                it.message?.let { msg -> showSingleShotDialog(msg) }
            }
        }
        viewModel.emailValidationFail.observe(viewLifecycleOwner){
            if(it){
                showSingleShotDialog(R.string.warning_email_format)
            }
        }
    }

    /**
     * 국가, 산업 목록 데이터 호출.
     * */
    private fun setData(){
        viewModel.run{
            requestCreatePatientGetCountryCode()
            requestIndustryList(1, 0)
        }
    }

    /**
     * 스피너 리스트 팝업 세팅
     * param : popupWindow - ,  parentView - , list -
     * */
    private fun setListPopupWindow(popupWindow: ListPopupWindow?, parentView: View, list: ArrayList<String>) {
        if(isAdded) {
            popupWindow?.run {
                width = CommonUtil.dpToPx(requireContext(), 360f).toInt()
                height = CommonUtil.dpToPx(requireContext(), 265f).toInt()
                setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.bg_list_pop_up_sign_up))
                anchorView = parentView
                setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_dropdown_department_text, list)) //어댑터 연결
                isModal = true
            }
        }
    }

    /**
     * 단발성 알림 Dialog 호출. title - 알림
     * param : msgID - 표시할 문구 resource id
     * */
    private fun showSingleShotDialog(msgID:Int){
        if(alertDialog != null){
            alertDialog?.dismiss()
            alertDialog = null
        }
        alertDialog = AlertMessageDialog.Builder(context)
            .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
            .setMessage(msgID)
            .setTitle(R.string.common_0008)
            .setPositiveButton(R.string.common_0001, View.OnClickListener {})
            .setPositiveDismiss(true)
            .setCancelable(true)
            .show()
    }

    /**
     * 단발성 알림 Dialog 호출. title - 알림
     * param : msg - 표시할 문구 String
     * */
    private fun showSingleShotDialog(msg:String){
        if(alertDialog != null){
            alertDialog?.dismiss()
            alertDialog = null
        }
        alertDialog = AlertMessageDialog.Builder(context)
            .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
            .setMessage(msg)
            .setTitle(R.string.common_0008)
            .setPositiveButton(R.string.common_0001, View.OnClickListener {})
            .setPositiveDismiss(true)
            .setCancelable(true)
            .show()
    }

    private fun backPressPopUp(){
        mBackPressPopup = NPMobileAlertDialog.Builder(context)
            .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
            .setTitle(R.string.common_0008)
            .setMessage(R.string.alert_sign_up_end_message)
            .setPositiveButton(R.string.common_0012, View.OnClickListener {
                mBackPressPopup!!.dismiss()
            })
            .setNegativeButton(R.string.common_0011, View.OnClickListener {
                mBackPressPopup!!.dismiss()
                (context as SignUpActivity).setOnKeyBackPressedListener(null)
                requireActivity().finish()
            }).show()
    }

    private fun keyboardHide(){
        if (CommonUtil.isKeyboard(requireView())) CommonUtil.hideKeyboard(requireView())
    }

    override fun onBackPressed() {
        backPressPopUp()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        (context as SignUpActivity).setOnKeyBackPressedListener(this)
    }
}