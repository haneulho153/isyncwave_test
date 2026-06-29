package com.imedisync.isyncwave.view.signUp.signUpPrivacy

import android.annotation.SuppressLint
import android.net.http.SslError
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentSignUpPrivacyBinding
import com.imedisync.isyncwave.view.signUp.signUpTerms.SignUpTermsFragment

class SignUpPrivacyFragment : Fragment() {

    companion object {
        private val TAG = SignUpPrivacyFragment::class.java.simpleName
    }

    private lateinit var mBinding:FragmentSignUpPrivacyBinding
    private lateinit var viewModel: SignUpPrivacyViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        CommonUtil.transStautsBar(requireActivity())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        mBinding = FragmentSignUpPrivacyBinding.inflate(inflater, container, false)
//        viewModel = ViewModelProvider(this)[SignUpPrivacyViewModel::class.java]

        initUI()
        // Inflate the layout for this fragment
        return mBinding.root
    }

    private fun initUI(){
        mBinding.titleBarLayout.initTitleBarLayout(
            TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
            null, getString(R.string.personal_info_agreement_title), null)
        mBinding.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))
        mBinding.titleBarLayout.setTitleBarBackLayoutListener(activity)

        mBinding.webViewPrivacy.webChromeClient = WebChromeClient()
//        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
        mBinding.webViewPrivacy.settings.javaScriptEnabled = true
        mBinding.webViewPrivacy.settings.domStorageEnabled = true
        mBinding.webViewPrivacy.setNetworkAvailable(true)
        mBinding.webViewPrivacy.settings.loadWithOverviewMode = true
        mBinding.webViewPrivacy.settings.useWideViewPort = true
        //https://support.google.com/faqs/answer/7071387 todo
//        mBinding.webViewPrivacy.webViewClient = object : WebViewClient(){
//            @SuppressLint("WebViewClientOnReceivedSslError")
//            override fun onReceivedSslError(view: WebView?, handler: SslErrorHandler?, error: SslError?) {
////                super.onReceivedSslError(view, handler, error)
//                handler?.proceed()
//            }
//        }

        val url = if (CommonUtil.userLocale.language == "ko") {
            "https://isyncme.s3.ap-northeast-2.amazonaws.com/privacy/v1/privacy_ko.html"
        } else {
            "https://isyncme.s3.ap-northeast-2.amazonaws.com/privacy/v1/privacy_en.html"
        }
        mBinding.webViewPrivacy.loadUrl(url)

        mBinding.newPatientNextButton.setOnClickListener {
            if(mBinding.checkboxAgreePrivacy.isChecked){

                val fragment = SignUpTermsFragment()
                val fragmentManager = requireActivity().supportFragmentManager
                val fragmentTransaction = fragmentManager.beginTransaction()
                fragmentTransaction.replace(R.id.signUpContent_layout, fragment)
                fragmentTransaction.addToBackStack(null)
                fragmentTransaction.commit()
            }else{
                AlertMessageDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                    .setMessage(R.string.sign_up_privacy_ploicy_agree_alert_message)
                    .setTitle(R.string.common_0008)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {})
                    .setPositiveDismiss(true)
                    .setCancelable(true)
                    .show()
            }
        }
    }
}