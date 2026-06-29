package com.imedisync.isyncwave.view.settingMenu.serviceOfTerms

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.util.CommonUtil.refreshTokenFailReStart
import com.imedisync.isyncwave.common.util.CommonUtil.setErrorMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil.userLocale
import com.imedisync.isyncwave.databinding.FragmentServiceOfTermsBinding
import com.imedisync.isyncwave.model.setting.SettingTermsModel

open class ServiceOfTermsFragment : Fragment(), ServiceOfTermsContract.View {
    private var binding: FragmentServiceOfTermsBinding? = null
    private var presenter: ServiceOfTermsContract.Presenter? = null
    private val mFileName: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_service_of_terms, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    private fun init() {
        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.setting_main_terms_of_service), null)
        //        binding.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(getContext(), R.drawable.ic_patient_setting_title));
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()

        //binding.serviceTermsText.setMovementMethod(new ScrollingMovementMethod());
        presenter = ServiceOfTermsPresenter(requireContext(), this)
        presenter!!.requestGetTerms(if (userLocale.language == "ko") Constants.KoLang else Constants.EnLang, Constants.SERVICE_TERMS)
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun responseGetTerms(settingTermsModel: SettingTermsModel?) {
        if (settingTermsModel!!.isSuccess) {
            if (settingTermsModel.data != null) {
                binding!!.noticeWebView.settings.cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                binding!!.noticeWebView.settings.javaScriptEnabled = false
                binding!!.noticeWebView.settings.builtInZoomControls = true
                binding!!.noticeWebView.settings.setSupportZoom(true)
                binding!!.noticeWebView.loadUrl(settingTermsModel.data!!)
                binding!!.noticeWebView.webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) {
                        super.onPageFinished(view, url)
                        binding!!.progressBar.visibility = View.GONE
                    }
                }
            }
        } else {
            binding!!.progressBar.visibility = View.GONE
            setErrorMessageDialog(context, getString(R.string.setting_main_terms_of_service), settingTermsModel.message)
        }
    }

    override fun refreshFail() {
        refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: ServiceOfTermsContract.Presenter?) {}

    companion object {
        fun newInstance(param1: String?, param2: String?): ServiceOfTermsFragment {
            val fragment = ServiceOfTermsFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}