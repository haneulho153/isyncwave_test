package com.imedisync.isyncwave.view.settingMenu.serviceQnA.list

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.style.UnderlineSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.databinding.FragmentServiceQuestionsListBinding

class ServiceQnAListFragment : BaseFragment(){
    var binding: FragmentServiceQuestionsListBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_service_questions_list, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    private fun init() {
        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.isync_setting_service_request_text), null)
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()

        val content = SpannableString(getString(R.string.service_qna_contents_url))
        content.setSpan(UnderlineSpan(), 0, content.length, 0)
        binding!!.brainUrl.text = content

    }

    fun startServiceQuestionsFragment(view: View?) {
        val i = Intent(Intent.ACTION_VIEW)
        i.data = Uri.parse("https://www.imedisync.com/supports/customer-support/")
        startActivity(i)
    }

    fun close(view: View?) {
        requireActivity().onBackPressed()
    }

    companion object {
        fun newInstance(param1: String?, param2: String?): ServiceQnAListFragment {
            val fragment = ServiceQnAListFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}