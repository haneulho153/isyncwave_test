package com.imedisync.isyncwave.view.settingMenu.serviceQnA.update

import android.os.Bundle
import android.os.Handler
import android.text.method.ScrollingMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentServiceUpdateQuestionsBinding
import com.imedisync.isyncwave.model.setting.qna.CreateQnaResponseModel
import com.imedisync.isyncwave.model.setting.qna.QnATypeResponseModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus

class ServiceQnAUpdateFragment : BaseFragment(), ServiceQnAUpdateContract.View {
    var binding: FragmentServiceUpdateQuestionsBinding? = null
    var presenter: ServiceQnAUpdatePresenter? = null
    private var listPopupWindow: ListPopupWindow? = null
    private var selectType: String? = ""
    private lateinit var type: Array<String?>
    private var title: String? = null
    private var content: String? = null
    private var id : Int? = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_service_update_questions, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.isync_setting_service_request_text), null)
        //        binding.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(getContext(), R.drawable.ic_patient_setting_title));
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()
        binding!!.contextQuestions.movementMethod = ScrollingMovementMethod()
        selectType = requireArguments().getString("qnaType")
        id = requireArguments().getInt("id")
        content = requireArguments().getString("content")
        title = requireArguments().getString("title")
        binding!!.textQuestions.text = selectType
        binding!!.title.setText(title)
        binding!!.contextQuestions.setText(content)
        presenter = ServiceQnAUpdatePresenter(requireContext(), this)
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
            presenter!!.requestUpdateQuestion(id!!, binding!!.title.text.toString(), binding!!.contextQuestions.text.toString(), selectType)
            binding!!.comfirm.setOnClickListener(null)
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
    override fun responseUpdateQuestion(qnaResponseModel: CreateQnaResponseModel?) {
        if (qnaResponseModel!!.isSuccess) {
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
            }
            listPopupWindow = ListPopupWindow(requireContext())
            listPopupWindow!!.width = CommonUtil.dpToPx(requireContext(), 237f).toInt()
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
        try {
            listPopupWindow!!.dismiss()
        } catch (e: NullPointerException) {
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }

    override fun setmPresenter(mPresenter: ServiceQnAUpdateContract.Presenter?) {}
    fun cancel(view: View?) {
        requireActivity().onBackPressed()
    }

    fun keyboardHide(view: View?) {
        dropdownKeyboardStatus(requireContext(), view)
    }

    companion object {
        fun newInstance(param1: String?, param2: String?): ServiceQnAUpdateFragment {
            val fragment = ServiceQnAUpdateFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}