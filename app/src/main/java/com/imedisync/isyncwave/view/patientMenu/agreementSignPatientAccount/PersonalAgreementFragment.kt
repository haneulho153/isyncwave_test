package com.imedisync.isyncwave.view.patientMenu.agreementSignPatientAccount

import android.app.AlertDialog
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.CheckBox
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentPsersonalInfoAgreementBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.patient.PointRemainModel
import com.imedisync.isyncwave.model.setting.SettingTermsModel
import com.imedisync.isyncwave.view.bluetooth.ConnectActivity
import com.imedisync.isyncwave.view.bluetooth.product.SelectProductFragment
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.patientMenu.agreementSignPatientAccount.PersonalSingDialog.PersonalSingDialogListener
import com.imedisync.isyncwave.view.settingMenu.guideVideo.MeasureGuideFragment
import java.io.File

class PersonalAgreementFragment : Fragment(), PersonalAgreementContract.View, PersonalSingDialogListener, MainActivity.onKeyBackPressedListener {
    private lateinit var mBinding: FragmentPsersonalInfoAgreementBinding
    private lateinit var mSingDialog: PersonalSingDialog
    private lateinit var mUserName: String
    private var mUserUUID: String? = null
    private lateinit var presenter: PersonalAgreementContract.Presenter
    private var mSignFile: File? = null
    private var loadFragment: String? = null
    private val mFileName: String? = null
    private var mBackPressPopup: AlertDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_psersonal_info_agreement, container, false)
        mBinding.setFragment(this)
        init()
        return mBinding.getRoot()
    }

    fun init() {
        (context as MainActivity).setOnKeyBackPressedListener(this)

        presenter = PersonalAgreementPresenter(requireContext(), this)
        val lang = CommonUtil.userLocale.language
        presenter.requestGetTerms(if (lang == "ko") Constants.KoLang else Constants.EnLang, Constants.PRIVACY_TERMS)
        mBinding.titleBarLayout.initTitleBarLayout(
            TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
            null, getString(R.string.personal_info_agreement_title), null
        )
        mBinding.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        mBinding.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.title_bar_background))
        mBinding.titleBarLayout.setTitleBarBackLayoutListener(activity)
        mUserUUID = arguments?.getString(Constants.EXTRAS_PATIENT_UUID)
        mUserName = arguments?.getString(Constants.EXTRAS_PATIENT_NAME)!!
        loadFragment = arguments?.getString(Constants.LOAD_FRAGMENT)
        mBinding.nameText.text = String.format(resources.getString(R.string.personal_agreement_sign), mUserName)
        //mBinding.detailImageView.setMovementMethod(new ScrollingMovementMethod());
        val mDate = CommonUtil.currentDate
        mBinding.dataText.text = mDate

//        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
//        AndroidInputWidget.assistActivity(getActivity());
        mBinding.loginAutoCheckinCheckBox.setOnClickListener { v ->
            if ((v as CheckBox).isChecked) {
                startPersonalSignFragment()
            }
        }
        //        ClearFragmentBackStack();
    }

    private fun startPersonalSignFragment() {
        mSingDialog = PersonalSingDialog(requireContext(), mUserName, CommonUtil.currentDate, this)
        mSingDialog.window!!.setBackgroundDrawableResource(R.color.transparent)
        mSingDialog.show()
    }

    override fun OnDrawSingListener(mFile: File?) {
        mSignFile = mFile
        presenter.requestUploadPatientSign(mUserUUID, mFile)
    }


    override fun OnCloseListener() {
        mSingDialog.dismiss()
        mBinding.loginAutoCheckinCheckBox.isChecked = false
    }

    override fun errorView(mResultCode: Int, mResultMessage: String) {}
    override fun responseCreatePatientAccount(mAgreementData: BaseModel) {
        mSingDialog.dismiss()
        if (mSignFile!!.exists()) {
            if (mSignFile!!.delete()) Log.i("FileUtils", "File Deleted.")
        }
        if (mAgreementData.isSuccess) {
            Log.d(TAG, "Upload Success")
            //back stack clear
//            startBleDeviceScanFragment();
            NPMobileAlertDialog.Builder(activity)
                .setLayoutView(LayoutInflater.from(activity).inflate(R.layout.dialog_confirm_alert, null))
                .setMessage(R.string.create_patient_success)
                .setTitle(R.string.personal_info_agreement_title)
                .setPositiveButton(R.string.common_0001, View.OnClickListener {
                    if (loadFragment!!.contains(Constants.SETTING_PATIENT)) {
                        startBackKeyPressFragment()
                    } else {
                        startMeasureGuideFragment()
//                        startSelectPaymentProductFragment()
                    }
                })
                .setCancelable(false)
                .show()
        } else {
            Log.d(TAG, "Upload Fail")
            CommonUtil.showToast(R.string.isync_main_fail)
            startPersonalSignFragment()
        }
    }

    override fun responseGetTerms(model: SettingTermsModel) {
        if (model.isSuccess) {
            if (model.data != null) {
                mBinding.noticeWebView.settings.cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                mBinding.noticeWebView.settings.javaScriptEnabled = false
                mBinding.noticeWebView.settings.builtInZoomControls = true
                mBinding.noticeWebView.settings.setSupportZoom(true)
                mBinding.noticeWebView.loadUrl(model.data!!)
                mBinding.noticeWebView.webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) {
                        super.onPageFinished(view, url)
                        mBinding.progressBar.visibility = View.GONE
                    }
                }
            }
        } else {
            mBinding.progressBar.visibility = View.GONE
            CommonUtil.setErrorMessageDialog(context, getString(R.string.setting_main_terms_of_service), model.message)
        }
    }

    override fun responseSearchRemainPointPatient(pointRemainModel: PointRemainModel) {
        (context as MainActivity).setOnKeyBackPressedListener(null)

        if (pointRemainModel.isSuccess) {
            if (pointRemainModel.data?.available!!) {

            } else {
                checkRemainPoint()
            }
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), pointRemainModel.message)
        }
    }

    private fun checkRemainPoint() {
        NPMobileAlertDialog.Builder(context)
            .setLayoutView(View.inflate(context, R.layout.dialog_confirm_alert, null))
            .setTitle(R.string.common_0008)
            .setMessage(R.string.row_point_message)
            .setPositiveButton(R.string.common_0007, object : View.OnClickListener {
                override fun onClick(v: View) {
                    requireActivity().onBackPressed()
                }
            }).show()
    }

    fun startBackKeyPressFragment() {
        (context as MainActivity).setOnKeyBackPressedListener(null)

        val fragmentManager = requireActivity().supportFragmentManager
        fragmentManager.beginTransaction().remove(this@PersonalAgreementFragment).commit()
        requireActivity().onBackPressed()
    }

    fun startMeasureGuideFragment() {
        (context as MainActivity).setOnKeyBackPressedListener(null)

        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val measureGuideFragment = MeasureGuideFragment()
        val bundle = Bundle()
        bundle.putString(Constants.BLE_SCAN_ENTER_MODE, Constants.EEG_MODE)
        measureGuideFragment.arguments = bundle
        fragmentManager.beginTransaction().remove(this@PersonalAgreementFragment).commit()
        requireActivity().onBackPressed()
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.replace(R.id.mainContent_layout, measureGuideFragment)
        fragmentTransaction.commit()
    }

    fun startSelectPaymentProductFragment() {
        (context as MainActivity).setOnKeyBackPressedListener(null)

        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val selectProductFragment = SelectProductFragment()
        val bundle = Bundle()
        bundle.putString(Constants.BLE_SCAN_ENTER_MODE, Constants.EEG_MODE)
        selectProductFragment.arguments = bundle
        fragmentManager.beginTransaction().remove(this@PersonalAgreementFragment).commit()
//        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.add(R.id.mainContent_layout, selectProductFragment)
        fragmentTransaction.commit()
    }

    override fun onBackPressed() {
        if (SystemClock.elapsedRealtime() - CommonUtil.lastRealTime > 1000 || mBackPressPopup == null) {
            CommonUtil.lastRealTime = SystemClock.elapsedRealtime()

            if (isVisible) {
                mBackPressPopup = NPMobileAlertDialog.Builder(context)
                    .setLayoutView(View.inflate(context, R.layout.dialog_common_popup, null))
                    .setTitle(R.string.common_0008)
                    .setMessage(R.string.alert_agree_end_message)
                    .setPositiveButton(R.string.common_0012, View.OnClickListener {
                    })
                    .setNegativeButton(R.string.common_0011, View.OnClickListener {
                        (context as MainActivity).setOnKeyBackPressedListener(null)
                        val fragmentManager = requireActivity().supportFragmentManager
                        fragmentManager.beginTransaction().remove(this@PersonalAgreementFragment).commit()
                        requireActivity().onBackPressed()
                    }).show()
            }
        }


    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: PersonalAgreementContract.Presenter?) {
        presenter = mPresenter!!
        presenter!!.setViewAlive(true)
    }

    companion object {
        private val TAG = PersonalAgreementFragment::class.java.simpleName
    }
}