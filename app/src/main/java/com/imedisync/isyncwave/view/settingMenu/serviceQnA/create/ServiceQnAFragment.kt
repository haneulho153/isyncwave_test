package com.imedisync.isyncwave.view.settingMenu.serviceQnA.create

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentServiceQuestionsBinding
import com.imedisync.isyncwave.model.setting.qna.CreateQnaResponseModel
import com.imedisync.isyncwave.model.setting.qna.QnATypeResponseModel
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.main.MainActivity

class ServiceQnAFragment : BaseFragment(), ServiceQnAContract.View, MainActivity.onKeyBackPressedListener {
    var binding: FragmentServiceQuestionsBinding? = null
    var presenter: ServiceQnAPresenter? = null
    private var listPopupWindow: ListPopupWindow? = null
    private var selectType = ""
    private lateinit var type: Array<String?>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_service_questions, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        (context as MainActivity).setOnKeyBackPressedListener(this)

        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.isync_setting_service_request_text), null)
        //        binding.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(getContext(), R.drawable.ic_patient_setting_title));
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.contextQuestions.movementMethod = ScrollingMovementMethod()
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()
        presenter = ServiceQnAPresenter(requireContext(), this)
        presenter!!.requestGetType()
    }

    fun confirm(view: View?) {
        if (selectType == "") {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.isync_setting_service_request_text), getString(R.string.create_service_type_select))
        } else if (binding!!.title.text.toString().length < 1) {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.isync_setting_service_request_text), getString(R.string.service_questions_fragment_title_hint))
        } else if (binding!!.contextQuestions.toString().length < 1) {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.isync_setting_service_request_text), getString(R.string.service_questions_fragment_contents_hint))
        } else {
            presenter!!.requestCreateQuestion(binding!!.title.text.toString(), binding!!.contextQuestions.text.toString(), selectType)
        }
    }

    fun dropDownMenu(view: View?) {
        if (CommonUtil.isKeyboard(requireView())) CommonUtil.hideKeyboard(requireView())
        Handler().postDelayed({
            if (listPopupWindow != null) {
                listPopupWindow!!.show()
            }
        }, 200)
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun responseCreateQuestion(qnaResponseModel: CreateQnaResponseModel?) {
        if (qnaResponseModel!!.isSuccess) {
            (context as MainActivity).setOnKeyBackPressedListener(null)
            CommonUtil.setErrorMessageBackDialog(context, requireActivity(), getString(R.string.isync_setting_service_request_text), getString(R.string.create_service_confirm))
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.isync_setting_service_request_text), qnaResponseModel.message)
        }
    }

    override fun responseGetType(model: QnATypeResponseModel?) {
        if (model!!.isSuccess) {
            type = arrayOfNulls(model.list!!.size)
            for (i in model.list!!.indices) {
                type[i] = model.list!![i]
                Log.d("type [i]: ", model.list!![i])
            }
            listPopupWindow = ListPopupWindow(requireContext())
            listPopupWindow!!.width = CommonUtil.dpToPx(requireContext(), 250f).toInt()
            listPopupWindow!!.height = CommonUtil.dpToPx(requireContext(), 265f).toInt()
            listPopupWindow!!.setBackgroundDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.selector_list_bottom_grey_bg))
            listPopupWindow!!.anchorView = binding!!.selectQuestions
            listPopupWindow!!.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_dropdown_department_text, type)) //어댑터 연결
            listPopupWindow!!.isModal = true
            listPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
                selectType = type[i].toString()
                binding!!.textQuestions.text = selectType
                listPopupWindow!!.dismiss()
            }
        } else {
            CommonUtil.setErrorMessageBackDialog(context, requireActivity(), getString(R.string.isync_setting_service_request_text), model.message)
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
        try {
            listPopupWindow!!.dismiss()
        } catch (e: NullPointerException) {
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }

    override fun setmPresenter(mPresenter: ServiceQnAContract.Presenter?) {}
    fun cancel(view: View?) {
        onBackPressed()
    }

    fun keyboardHide(view: View?) {
        Log.d("keyboardHide", "keyboardHide")
        CommonUtil.hideKeyboard(requireView())
    }

    companion object {
        fun newInstance(param1: String?, param2: String?): ServiceQnAFragment {
            val fragment = ServiceQnAFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }

    override fun onBackPressed() {
        NPMobileAlertDialog.Builder(context)
                .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_alert, null))
                .setTitle(R.string.isync_setting_service_request_text)
                .setMessage(R.string.qna_backpressed_error)
                .setPositiveButton(R.string.common_0011, View.OnClickListener {
                    (context as MainActivity).setOnKeyBackPressedListener(null)
                    (context as MainActivity?)!!.onBackPressed() })
                .setNegativeButton(R.string.common_0012, View.OnClickListener { //getSupportFragmentManager().popBackStack();
                })
                .setCancelable(false)
                .show()
    }
}