package com.imedisync.isyncwave.view.settingMenu.serviceQnA.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentViewServiceQuestionsBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.setting.qna.CreateQnaResponseModel
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.settingMenu.serviceQnA.update.ServiceQnAUpdateFragment

class ServiceQnAViewFragment : BaseFragment(), ServiceQnAViewContract.View {
    var binding: FragmentViewServiceQuestionsBinding? = null
    var presenter: ServiceQnAViewPresenter? = null
    private var id : Int? = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_view_service_questions, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    fun init() {
        presenter = ServiceQnAViewPresenter(requireContext(), this)
        id = this.requireArguments().getInt("id")
        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.isync_setting_service_request_text), null)
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()
        presenter!!.requestQnADetail(id!!)
    }

    fun keyboardHide(view: View?) {
        dropdownKeyboardStatus(requireContext(), view)
    }

    fun modify(view: View?) {
        val serviceQnAUpdateFragment = ServiceQnAUpdateFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val bundle = Bundle()
        bundle.putInt("id", id!!)
        bundle.putString("content", binding!!.errorContents.text.toString())
        bundle.putString("title", binding!!.errorName.text.toString())
        bundle.putString("qnaType", binding!!.errorType.text.toString())
        serviceQnAUpdateFragment.arguments = bundle
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, serviceQnAUpdateFragment)
        fragmentTransaction.commit()
    }

    fun delete(view: View?) {
        AlertMessageDialog.Builder(context)
                .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_alert, null))
                .setTitle(R.string.common_0017)
                .setMessage(R.string.service_questions_fragment_view_delete_title)
                .setNegativeButton(R.string.common_0002, View.OnClickListener { })
                .setPositiveButton(R.string.common_0001, View.OnClickListener { presenter!!.requestQnADelete(id!!) })
                .setCancelable(false)
                .show()
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun responseQnADetail(qnaResponseModel: CreateQnaResponseModel?) {
        if (qnaResponseModel!!.isSuccess) {
            binding!!.errorName.text = qnaResponseModel.data!!.title
            binding!!.errorContents.text = qnaResponseModel.data!!.content
            binding!!.answerName.text = qnaResponseModel.data!!.content
            binding!!.answerContents.text = qnaResponseModel.data!!.answer
            binding!!.errorType.text = qnaResponseModel.data!!.qnaType
            binding!!.answerName.text = qnaResponseModel.data!!.answerName
            if (qnaResponseModel.data!!.answer != "") {
                binding!!.deleteLayout.visibility = View.GONE
                binding!!.modifyLayout.visibility = View.GONE
                binding!!.answerView.visibility = View.VISIBLE
                binding!!.answerDate.text = CommonUtil.changeLocalDate(qnaResponseModel.data!!.answerTime, "yyyy-MM-dd HH:mm")
                binding!!.errorDate.text = CommonUtil.changeLocalDate(qnaResponseModel.data!!.dateTime, "yyyy-MM-dd HH:mm")
            } else {
                binding!!.answerView.visibility = View.GONE
            }
        } else {
            CommonUtil.setErrorMessageBackDialog(context, requireActivity(), getString(R.string.isync_setting_service_request_text), qnaResponseModel.message)
        }
    }

    override fun responseQnADelete(baseModel: BaseModel?) {
        if (baseModel!!.isSuccess) {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.isync_setting_service_request_text), getString(R.string.delete_user_dialog_content_success))
            requireActivity().onBackPressed()
        } else {
            CommonUtil.setErrorMessageBackDialog(context, requireActivity(), getString(R.string.isync_setting_service_request_text), baseModel.message)
        }
    }

    fun back(view: View?) {
        requireActivity().onBackPressed()
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: ServiceQnAViewContract.Presenter?) {}

    companion object {
        fun newInstance(param1: String?, param2: String?): ServiceQnAViewFragment {
            val fragment = ServiceQnAViewFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}