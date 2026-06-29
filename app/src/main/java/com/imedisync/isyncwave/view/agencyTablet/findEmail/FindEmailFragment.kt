package com.imedisync.isyncwave.view.agencyTablet.findEmail

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentFindEmailBinding
import com.imedisync.isyncwave.view.login.UserStartActivity
import com.imedisync.isyncwave.view.login.userLogin.LoginFragment

class FindEmailFragment : Fragment() , UserStartActivity.onKeyBackPressedListener{

    private lateinit var mBinding:FragmentFindEmailBinding
    private lateinit var viewModel:FindEmailViewModel
    private var alertDialog:AlertDialog? = null
    private var mBackPressPopup: AlertDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        mBinding = FragmentFindEmailBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this)[FindEmailViewModel::class.java]

        initUI()
        setObserver()

        return mBinding.root
    }

    private fun initUI(){
        mBinding.titleBarLayout.initTitleBarLayout(
            TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
            null, getString(R.string.find_email_title), null)
        mBinding.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))
        mBinding.titleBarLayout.setTitleBarBackLayoutListener(activity)

        mBinding.buttonComplete.setOnClickListener { moveToLoginPage() }
        mBinding.buttonCancel.setOnClickListener { backPressPopUp() }
        mBinding.buttonEmailAuthCall.setOnClickListener { viewModel.requestSearchEmail() }

        setTextWatcherModule(mBinding.inputTextOwnerFirstName, FindEmailViewModel.FindEmailInputType.FIRST_NAME , 100 , true)
        setTextWatcherModule(mBinding.inputTextOwnerLastName, FindEmailViewModel.FindEmailInputType.LAST_NAME, 30)
        setTextWatcherModule(mBinding.inputTextPhoneNumber, FindEmailViewModel.FindEmailInputType.PHONE_NUMBER, 13, true)
    }

    private fun setObserver(){

        viewModel.searchedEmail.observe(viewLifecycleOwner){
            if(it.isNotEmpty()){
                mBinding.textSearchResult.text = it.toString()
                mBinding.textSearchResult.setBackgroundResource(R.drawable.selector_center_light_green_10_button)
            }else{
                mBinding.textSearchResult.text = ""
                mBinding.textSearchResult.setBackgroundResource(R.drawable.selector_center_grey_10_button)
            }
            CommonUtil.hideKeyboard(requireView())
        }

        viewModel.rejectedValidationType.observe(viewLifecycleOwner){
            when(it){
                FindEmailViewModel.FindEmailInputType.FIRST_NAME -> showSingleShotDialog(R.string.confirm_input_name)
                FindEmailViewModel.FindEmailInputType.LAST_NAME -> showSingleShotDialog(R.string.sign_up_required_last_name)
                FindEmailViewModel.FindEmailInputType.PHONE_NUMBER -> showSingleShotDialog(R.string.i_tel_required)
                else -> {}
            }
        }

        viewModel.errorResponseModelV2.observe(viewLifecycleOwner){
            showSingleShotDialog(getString(R.string.error_find_email_not_found_user))// fast api 언어별 임시대응 코드 by bhk. 새 서버 생성 시 제거.
//            it.msg?.let { message -> showSingleShotDialog(message) }
        }
    }

    private fun setTextWatcherModule(textView: EditText, type: FindEmailViewModel.FindEmailInputType, maxCount:Int = 60, blankBool:Boolean = false){
        textView.addTextChangedListener( object : TextWatcher {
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
                    FindEmailViewModel.FindEmailInputType.FIRST_NAME -> viewModel.entryFirstName = textView.text.toString()
                    FindEmailViewModel.FindEmailInputType.LAST_NAME -> viewModel.entryLastName = textView.text.toString()
                    FindEmailViewModel.FindEmailInputType.PHONE_NUMBER -> viewModel.entryTel = textView.text.toString()
                }
            }
        })
    }

    private fun moveToLoginPage(){
        // 이메일이 검색 된 상태라면 해당 이메일을 로그인 페이지로 전송. 로그인 아이디 입력 창에 주입하기.

        (context as UserStartActivity).setOnKeyBackPressedListener(null)

        val fragment = LoginFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()

        if(viewModel.searchedEmail.value?.isNotEmpty() == true){
            val bundle = Bundle()
            bundle.putString(Constants.USER_EMAIL, viewModel.searchedEmail.value)
            fragment.arguments = bundle
        }
        fragmentManager.beginTransaction().remove(this@FindEmailFragment).commit()
        fragmentTransaction.replace(R.id.main_layout, fragment)
        fragmentTransaction.commit()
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
//            .setCancelable(true)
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
//            .setCancelable(true)
            .show()
    }

    private fun backPressPopUp(){
        mBackPressPopup = NPMobileAlertDialog.Builder(context)
            .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
            .setTitle(R.string.common_0008)
            .setMessage(R.string.alert_find_email_end_message)
            .setPositiveButton(R.string.common_0012, View.OnClickListener {
                mBackPressPopup!!.dismiss()
            })
            .setNegativeButton(R.string.common_0011, View.OnClickListener {
                mBackPressPopup!!.dismiss()
                (context as UserStartActivity).setOnKeyBackPressedListener(null)
                moveToLoginPage()
            }).show()
    }

    override fun onBackPressed() {
        backPressPopUp()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        (context as UserStartActivity).setOnKeyBackPressedListener(this)
    }
}