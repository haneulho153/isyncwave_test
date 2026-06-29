package com.imedisync.isyncwave.view.agencyTablet.findPassword

import android.app.AlertDialog
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnFocusChangeListener
import android.view.ViewGroup
import android.view.WindowManager
import androidx.core.content.ContextCompat
import androidx.core.util.PatternsCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.AndroidInputWidget.Companion.assistActivity
import com.imedisync.isyncwave.common.layout.widget.AndroidInputWidget.Companion.destroyView
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil.dpToPx
import com.imedisync.isyncwave.common.util.CommonUtil.getClick
import com.imedisync.isyncwave.common.util.CommonUtil.hideKeyboard
import com.imedisync.isyncwave.common.util.CommonUtil.refreshTokenFailReStart
import com.imedisync.isyncwave.common.util.CommonUtil.setErrorMessageDialog
import com.imedisync.isyncwave.databinding.FragmentFindPasswordBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.login.FindPasswordConfirmCode
import com.imedisync.isyncwave.view.myInfo.myInfoSelectUser.MyInfoUserSelectFragment
import java.util.regex.Pattern

class FindPasswordFragment : Fragment(), FindPasswordContract.View {
    var binding: FragmentFindPasswordBinding? = null
    var presenter: FindPasswordContract.Presenter? = null
    var verifyCode: String? = ""
    var countDownTimer: CountDownTimer? = null
    var countDownFlag = false
    var textPattern = false
    var successDialog: AlertDialog? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        //        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_UNSPECIFIED);
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_find_password, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        assistActivity(requireActivity(), binding!!.constraintLayout, 100)
        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.isync_setting_account_password_find_text), null)
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        presenter = FindPasswordPresenter(requireContext(), this)

//        binding.inputNewPassword.setEnabled(false);
//        binding.againInputNewPassword.setEnabled(false);
//        binding.confirmBtn.setBackground(ContextCompat.getDrawable(getContext(), R.drawable.selector_round_gray_button));
        binding!!.inputNewPassword.onFocusChangeListener = OnFocusChangeListener { view, b ->
            if (b) {
                binding!!.scroll.postDelayed({ binding!!.scroll.smoothScrollBy(0, (binding!!.againInputNewPassword.bottom + dpToPx(requireContext(), 50f)).toInt()) }, 180)
            }
        }
        binding!!.againInputNewPassword.onFocusChangeListener = OnFocusChangeListener { view, b ->
            if (b) {
                binding!!.scroll.postDelayed({ binding!!.scroll.smoothScrollBy(0, (binding!!.againInputNewPassword.bottom + dpToPx(requireContext(), 50f)).toInt()) }, 180)
            }
        }
        binding!!.inputNewPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun afterTextChanged(s: Editable) {
                textPattern(s)
            }
        })
        binding!!.againInputNewPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun onTextChanged(charSequence: CharSequence, i: Int, i1: Int, i2: Int) {}
            override fun afterTextChanged(editable: Editable) {
                if (binding!!.againInputNewPassword.text.toString().trim { it <= ' ' } == binding!!.inputNewPassword.text.toString().trim { it <= ' ' } && editable.length == binding!!.againInputNewPassword.text.length) {
                    binding!!.confirmPasswordHint.text = getString(R.string.input_new_password_confirm_input_new_password_hint_5)
                } else {
                    binding!!.confirmPasswordHint.text = getString(R.string.input_new_password_confirm_input_new_password_hint_4)
                }
            }
        })
        binding!!.inputCertificationNum.onFocusChangeListener = OnFocusChangeListener { view, b -> if (b) binding!!.confirmBox.setBackgroundResource(R.drawable.selector_focus_edittext) else binding!!.confirmBox.setBackgroundResource(R.drawable.selector_center_grey_10_button) }
    }

    private fun textPattern(s: Editable): Boolean {
//        val passwordLength = s.toString().trim { it <= ' ' }.length
//        if (passwordLength < 8) {
//            binding!!.newPasswordHint.text = getString(R.string.input_new_password_confirm_input_new_password_hint_1)
//            return false
//        }

        if (!Pattern.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[~!@#\$%^&*()+|=])[A-Za-z\\d~!@#\$%^&*()+|=]{8,20}\$", s)) {
            binding!!.newPasswordHint.text = getString(R.string.input_create_user_error_1)
            return false
        }else{
            binding!!.newPasswordHint.text = ""
        }

        return true
    }

    private fun startCountDownTimer() {
        countDownTimer = object : CountDownTimer(180000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = (millisUntilFinished / 1000).toInt() % 60
                val minutes = (millisUntilFinished / (1000 * 60) % 60).toInt()
                val newtime = "$minutes:$seconds"
                if (newtime == "0:0") {
                    binding!!.timer.text = "00:00"
                } else if (minutes.toString().length == 1 && seconds.toString().length == 1) {
                    binding!!.timer.text = "$minutes:0$seconds"
                } else if (minutes.toString().length == 1) {
                    binding!!.timer.text = "$minutes:$seconds"
                } else if (seconds.toString().length == 1) {
                    binding!!.timer.text = "$minutes:0$seconds"
                } else {
                    binding!!.timer.text = "$minutes:$seconds"
                }
            }

            override fun onFinish() {
                countDownFlag = false
                binding!!.codeHint.text = getText(R.string.input_new_password_confirm_input_new_password_hint_6)
            }
        }
        countDownTimer!!.start()
        countDownFlag = true
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {
        setErrorMessageDialog(context, getString(R.string.isync_setting_account_password_find_text), getString(R.string.server_error))
    }

    override fun responseFindPasswordAccount(baseModel: BaseModel?) {
        if (baseModel!!.isSuccess) {
            if (countDownFlag) {
                countDownTimer!!.cancel()
                countDownFlag = false
            }
            startCountDownTimer()
            binding!!.sendCertificationNum.text = getString(R.string.input_new_password_retry)
            binding!!.codeHint.text = ""
            binding!!.inputIdHint.text = ""
        } else {
            if (countDownFlag) {
                countDownTimer!!.cancel()
                binding!!.timer.text = "00:00"
                countDownFlag = false
            }
            setErrorMessageDialog(context, getString(R.string.isync_setting_account_password_find_text), baseModel.message)
            binding!!.inputIdHint.text = baseModel.message
        }
    }

    override fun responseFindPasswordConfirmCode(result: FindPasswordConfirmCode?) {
        if (result!!.isSuccess) {
            if (countDownFlag) countDownTimer!!.cancel()
            verifyCode = result.data!!.verifyCode
            binding!!.codeHint.text = ""
            binding!!.idText.isEnabled = false
//            binding!!.domainText.isEnabled = false
            binding!!.sendCertificationNum.background = ContextCompat.getDrawable(requireContext(), R.drawable.selector_gray_square_button)
            binding!!.sendCertificationNum.isClickable = false
            binding!!.inputCertificationNum.isEnabled = false
            binding!!.comfirmCode.background = ContextCompat.getDrawable(requireContext(), R.drawable.selector_gray_square_button)
            binding!!.comfirmCode.isClickable = true
//            binding!!.confirmBtn.background = ContextCompat.getDrawable(requireContext(), R.drawable.selector_round_button)
            binding!!.confirmBtn.isClickable = true
            binding!!.sendCertificationNum.isClickable = false
            binding!!.inputNewPassword.isEnabled = true
            binding!!.againInputNewPassword.isEnabled = true
            binding!!.sendCertificationNum.isClickable = false
            binding!!.comfirmCode.isClickable = false
        } else {
            setErrorMessageDialog(context, getString(R.string.isync_setting_account_password_find_text), result.message)
            binding!!.codeHint.text = result.message
        }
    }

    override fun responseFindPasswordChange(baseModel: BaseModel?) {
        successDialog = if (baseModel!!.isSuccess) {
            AlertMessageDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                    .setTitle(R.string.isync_setting_account_password_find_text)
                    .setMessage(R.string.i_password_change_success)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {
                        requireActivity().onBackPressed()
                        successDialog!!.dismiss()
                    })
                    .setCancelable(false)
                    .show()
        } else {
            AlertMessageDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                    .setTitle(R.string.isync_setting_account_password_find_text)
                    .setMessage(baseModel.message!!)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener { successDialog!!.dismiss() })
                    .setCancelable(false)
                    .show()
        }
    }

    val VALID_EMAIL_ADDRESS_REGEX = PatternsCompat.EMAIL_ADDRESS

    fun getCertificationNumber(view: View?) {
        if (getClick(view)) {
//            if (!Pattern.matches("^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*", binding!!.idText.text.toString().trim { it <= ' ' })) {
//                binding!!.inputIdHint.text = getString(R.string.input_new_password_message_email_error)
//            } else if (!Pattern.matches("^[a-zA-Z0-9-]+\\.[a-zA-Z0-9-.]+", binding!!.domainText.text.toString().trim { it <= ' ' })) {
//                binding!!.inputIdHint.text = getString(R.string.input_new_password_message_email_error)
//            } else {
//                presenter!!.requestFindPasswordAccount(binding!!.idText.text.toString().trim { it <= ' ' } + "@" + binding!!.domainText.text.toString().trim { it <= ' ' })
//            }

            if(!VALID_EMAIL_ADDRESS_REGEX.matcher(binding!!.idText.text.toString()).find()){
                binding!!.inputIdHint.text = getString(R.string.input_new_password_message_email_error)
            }else{
                presenter!!.requestFindPasswordAccount(binding!!.idText.text.toString())
            }
        }
    }

    fun confirmCode(view: View?) {
        if (getClick(view)) {
            if (!countDownFlag) {
                binding!!.codeHint.text = getText(R.string.input_new_password_confirm_input_new_password_hint_6)
            } else {
//                presenter!!.requestFindPasswordConfirmCode(binding!!.idText.text.toString().trim { it <= ' ' } + "@" + binding!!.domainText.text.toString().trim { it <= ' ' }, binding!!.inputCertificationNum.text.toString().trim { it <= ' ' })
                presenter!!.requestFindPasswordConfirmCode( binding!!.idText.text.toString(), binding!!.inputCertificationNum.text.toString().trim { it <= ' ' })
            }
        }
    }

    fun changePassword(view: View?) {
        if (getClick(view)) {
            keyboardHide(view)
            if (binding!!.inputNewPassword.text.toString().trim { it <= ' ' } == binding!!.againInputNewPassword.text.toString().trim { it <= ' ' }) {
//                presenter!!.requestFindPasswordChange(binding!!.idText.text.toString().trim { it <= ' ' } + "@" + binding!!.domainText.text.toString().trim { it <= ' ' }, verifyCode, binding!!.againInputNewPassword.text.toString().trim { it <= ' ' })
                presenter!!.requestFindPasswordChange(binding!!.idText.text.toString().trim { it <= ' ' } , verifyCode, binding!!.againInputNewPassword.text.toString().trim { it <= ' ' })
            }
        }
    }

    fun cancelChangePassword(view:View?){
        activity?.onBackPressed()
    }

    override fun refreshFail() {
        refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: FindPasswordContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    fun keyboardHide(view: View?) {
        hideKeyboard(requireView())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        destroyView()
        if (countDownFlag) countDownTimer!!.cancel()
    }

    private fun startMyInfoUserSelectFragment() {
        val mMyInfoUserSelectFragment = MyInfoUserSelectFragment()
        val bundle = Bundle()
        bundle.putString("loadActivity", "UserStartActivity")
        mMyInfoUserSelectFragment.arguments = bundle
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.main_layout, mMyInfoUserSelectFragment)
        fragmentTransaction.commit()
    }

    companion object {
        fun newInstance(param1: String?, param2: String?): FindPasswordFragment {
            val fragment = FindPasswordFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}