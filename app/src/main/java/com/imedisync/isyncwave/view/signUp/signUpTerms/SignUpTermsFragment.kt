package com.imedisync.isyncwave.view.signUp.signUpTerms

import android.annotation.SuppressLint
import android.net.http.SslError
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.ContextCompat
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentSignUpTermsBinding
import com.imedisync.isyncwave.view.signUp.signUpMain.SignUpFragment

class SignUpTermsFragment : Fragment() {

    companion object {
        private val TAG = SignUpTermsFragment::class.java.simpleName
    }

    private lateinit var mBinding: FragmentSignUpTermsBinding

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        CommonUtil.transStautsBar(requireActivity())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        mBinding = FragmentSignUpTermsBinding.inflate(inflater, container, false)
        // Inflate the layout for this fragment
        initUI()
        return mBinding.root
    }

    private fun initUI(){
        mBinding.titleBarLayout.initTitleBarLayout(
            TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
            null, getString(R.string.setting_main_terms_of_service_title), null)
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
            "https://isyncme.s3.ap-northeast-2.amazonaws.com/policy/v1/policy_ko.html"
        } else {
            "https://isyncme.s3.ap-northeast-2.amazonaws.com/policy/v1/policy_en.html"
        }
        mBinding.webViewPrivacy.loadUrl(url)

//        mBinding.webViewPrivacy.loadUrl("https://isyncme.s3.ap-northeast-2.amazonaws.com/policy/v1/policy_ko.html")

        mBinding.newPatientNextButton.setOnClickListener {
            if(mBinding.checkboxAutoMake.isChecked){
//                val fragment = SignUpFragment()
//                val fm = requireActivity().supportFragmentManager
//                for (i in 0 until fm.backStackEntryCount) {
//                    fm.popBackStack()
//                }
//                val fragmentTransaction = fragmentManager.beginTransaction()
//                fragment.activity
//                fragmentTransaction.addToBackStack(null)
//                fragmentTransaction.replace(R.id.signUpContent_layout, fragment).commitAllowingStateLoss()

                val fragment = SignUpFragment()
                val fragmentManager = requireActivity().supportFragmentManager
                val fragmentTransaction = fragmentManager.beginTransaction()
                fragmentTransaction.replace(R.id.signUpContent_layout, fragment)
                fragmentTransaction.addToBackStack(null)
                fragmentTransaction.commit()

//                val intent = Intent(context, SignUpActivity::class.java)
//                startActivity(intent)
            }else{
                AlertMessageDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                    .setMessage(R.string.sign_up_terms_ploicy_agree_alert_message)
                    .setTitle(R.string.common_0008)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener {})
                    .setPositiveDismiss(true)
                    .setCancelable(true)
                    .show()
            }
        }
    }
}