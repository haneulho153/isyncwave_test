package com.imedisync.isyncwave.view.settingMenu.privacyPolicySetting

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentServiceOfTermsBinding
import com.imedisync.isyncwave.model.setting.SettingTermsModel
import com.imedisync.isyncwave.view.settingMenu.serviceOfTerms.ServiceOfTermsContract
import com.imedisync.isyncwave.view.settingMenu.serviceOfTerms.ServiceOfTermsFragment
import com.imedisync.isyncwave.view.settingMenu.serviceOfTerms.ServiceOfTermsPresenter

class ShowPrivacyPolicyFragment : ServiceOfTermsFragment() {
    private var binding: FragmentServiceOfTermsBinding? = null
    private var presenter: ServiceOfTermsContract.Presenter? = null
    private val mFileName: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_service_of_terms, container, false)
        init()
        return binding!!.getRoot()
    }

    private fun init() {
        binding!!.titleBarLayout.initTitleBarLayout(
            TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
            null, getString(R.string.setting_main_privacy_policy), null)
        //        binding.titleBarLayout.setTitleIcon(ContextCompat.getDrawable(getContext(), R.drawable.ic_patient_setting_title));
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()

        //binding.serviceTermsText.setMovementMethod(new ScrollingMovementMethod());
        presenter = ServiceOfTermsPresenter(requireContext(), this)
        presenter!!.requestGetTerms(if (CommonUtil.userLocale.language == "ko") Constants.KoLang else Constants.EnLang, Constants.PRIVACY_TERMS)
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun responseGetTerms(settingTermsModel: SettingTermsModel?) {
        if (settingTermsModel!!.isSuccess) {
            if (settingTermsModel.data != null) {
                binding!!.noticeWebView.settings.cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                binding!!.noticeWebView.settings.javaScriptEnabled = false
                binding!!.noticeWebView.settings.builtInZoomControls = true
                binding!!.noticeWebView.settings.javaScriptEnabled = true
                binding!!.noticeWebView.settings.setPluginState(WebSettings.PluginState.ON)
                binding!!.noticeWebView.setWebViewClient(Callback())
                binding!!.noticeWebView.settings.setSupportZoom(true)
                binding!!.noticeWebView.loadUrl("https://drive.google.com/viewerng/viewer?embedded=true&url="+"https://isyncme.s3.ap-northeast-2.amazonaws.com/terms/iSyncWave_Policy.pdf")
                binding!!.noticeWebView.webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) {
                        super.onPageFinished(view, url)
                        binding!!.progressBar.visibility = View.GONE
                    }
                }
            }
        } else {
            binding!!.progressBar.visibility = View.GONE
            CommonUtil.setErrorMessageDialog(
                context,
                getString(R.string.setting_main_privacy_policy),
                settingTermsModel.message
            )
        }
    }

    private class Callback : WebViewClient() {
        override fun shouldOverrideUrlLoading(
            view: WebView, url: String
        ): Boolean {
            return false
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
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