package com.imedisync.isyncwave.view.myInfo.myInfoSelectUser

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.Constants.PASSWORD_UPDATE
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentMyinfoUserSelectBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.doctor.iSyncMeProfileListResponseModel
import com.imedisync.isyncwave.model.login.PinStatusModel
import com.imedisync.isyncwave.view.agencyTablet.createUserAccount.CreateUserAccountFragment
import com.imedisync.isyncwave.view.agencyTablet.secureNewPassword.SecureNewPasswordDialog
import com.imedisync.isyncwave.view.agencyTablet.securePassword.SecurePasswordDialog
import com.imedisync.isyncwave.view.login.UserStartActivity
import com.imedisync.isyncwave.view.main.MainActivity
import com.imedisync.isyncwave.view.myInfo.myInfoSelectUser.adapter.MyInfoUserSelectAdapter

class MyInfoUserSelectFragment : BaseFragment(), MyInfoUserSelectContract.View, MyInfoUserSelectAdapter.OnListClickListener, ObserverListener {
    private var mBinding: FragmentMyinfoUserSelectBinding? = null
    private var mUserSelectAdapter: MyInfoUserSelectAdapter? = null
    private val mProfileModelList: MutableList<iSyncMeProfileListResponseModel.List>? = ArrayList()
    private var mPresenter: MyInfoUserSelectContract.Presenter? = null
    private var selectActivity: String? = ""
    private val userName = ""
    private var userPosition = 0
    private var selectUid: String? = null
    private var createUserFlag = false

    //---------------------------------------------------------------------------------------------
    // Constructors
    //---------------------------------------------------------------------------------------------
    fun newInstance(): MyInfoUserSelectFragment {
        return MyInfoUserSelectFragment()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        requireActivity().window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)

        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_myinfo_user_select, container, false)
        mBinding!!.setFragment(this)
        initView()
        return mBinding!!.getRoot()
    }

    override fun onResume() {
        super.onResume()
        Log.d("onResume", "onResume")
        //        mPresenter.requestUserSelectList();
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause")
    }

    override fun onDestroy() {
        super.onDestroy()
        mPresenter!!.setViewAlive(false)
        if (publisher != null) publisher!!.delete(this)
        Log.d(TAG, "onDestroy")
    }

    private fun initView() {
        CommonUtil.changeSystemTitleTranslucent(context, requireActivity())
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)

        mPresenter = MyInfoUserSelectPresenter(requireContext(), this)
        selectActivity = arguments?.getString("loadActivity")
        mPresenter!!.requestUserSelectList()
//        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
//            if (!task.isSuccessful) {
//                Log.w(TAG, "Fetching FCM registration token failed", task.exception)
//                return@OnCompleteListener
//            }
//            val mToken = task.result
//            SharedPreferencesUtil.pushToken = mToken
//            Log.d("Push mToken", mToken!!)
//        })
//        val android_id = Settings.Secure.getString(requireActivity().applicationContext.contentResolver, Settings.Secure.ANDROID_ID)
//        SharedPreferencesUtil.deviceId = android_id
        mBinding!!.logoutButtonLayout.setOnClickListener {
            AlertMessageDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_alert, null))
                    .setTitle(R.string.isync_logout_title_uppper)
                    .setMessage(R.string.logout_text)
                    .setNegativeButton(R.string.common_0002, View.OnClickListener { })
                    .setPositiveButton(R.string.isync_logout_title_uppper, View.OnClickListener {
                        if (SharedPreferencesUtil.subDoctorUID != null) {
                            mPresenter!!.requestPinReturn()
                        }
                    })
                    .setCancelable(false)
                    .show()
        }
        initAdapter()
    }

    private fun initAdapter() {
        mUserSelectAdapter = MyInfoUserSelectAdapter(context, mProfileModelList, this)
        mBinding!!.userSelectRecyclerView.layoutManager = LinearLayoutManager(activity, LinearLayoutManager.HORIZONTAL, false)
        mBinding!!.userSelectRecyclerView.adapter = mUserSelectAdapter
        //        mBinding.userSelectRecyclerView.startNestedScroll(1f);
        mBinding!!.userSelectRecyclerView.scrollTo(-500, 0)
    }

    override fun onListClicked(mPosition: Int) {
        //todo hana set Profile
        userPosition = mPosition
        selectUid = mUserSelectAdapter!!.getDataInfo(mPosition).uid
        createUserFlag = false
        mPresenter!!.requestPinStatus(SharedPreferencesUtil.adminUUID!!, selectUid!!)
    }

    override fun responseUserSelectList(isSuccess: Boolean, mResData: ArrayList<iSyncMeProfileListResponseModel.List>?) {
        if (mResData != null) {
            mUserSelectAdapter!!.setAllProfileListItem(mResData)
            if (mResData.size >= 6) {
                mBinding!!.shadow.visibility = View.GONE
            }
        }
    }

    override fun responsePinStatus(model: PinStatusModel) {
        if (model.isSuccess) {
            if (model.data!!.status == Constants.PIN_TYPE_REGISTERED) {

                val securePasswordDialog = SecurePasswordDialog(requireContext(), requireActivity(), SharedPreferencesUtil.adminUUID!!, selectUid!!)
                securePasswordDialog.show()
            } else {
                if (createUserFlag) {
                    CommonUtil.setErrorMessageDialog(context, getString(R.string.user_select_title_text), getString(R.string.select_create_user_pin_error))
                } else {
                    val secureNewPasswordDialog = SecureNewPasswordDialog(requireContext(), requireActivity(), SharedPreferencesUtil.adminUUID!!, PASSWORD_UPDATE)
                    secureNewPasswordDialog.show()
                }
            }
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.user_select_title_text), model.message)
        }
    }

    override fun responsePinReturn(model: BaseModel) {
        if (selectActivity == "UserStartActivity") (activity as UserStartActivity?)!!.appLogout() else (activity as MainActivity?)!!.appLogout()
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun errorView(mResultCode: Int, mResultMessage: String) {}

    override fun setmPresenter(mPresenter: MyInfoUserSelectContract.Presenter?) {
        this.mPresenter = mPresenter
        this.mPresenter!!.setViewAlive(true)
    }

    fun startUserAddFragment(view: View?) {
        if (mUserSelectAdapter!!.itemCount > 10) {
            AlertMessageDialog.Builder(context)
                    .setLayoutView(LayoutInflater.from(context).inflate(R.layout.dialog_confirm_alert, null))
                    .setTitle(R.string.user_select_title_text)
                    .setMessage(R.string.select_user_limit_error_title)
                    .setPositiveButton(R.string.common_0001, View.OnClickListener { })
                    .setCancelable(false)
                    .show()
            return
        } else {
            createUserFlag = true
            selectUid = SharedPreferencesUtil.adminUUID
            mPresenter!!.requestPinStatus(SharedPreferencesUtil.adminUUID!!, SharedPreferencesUtil.adminUUID!!)
        }
    }

    override fun update(objects: Array<Any>) {
        var observerPatten = arrayOf(objects)
        var observerUpdate = observerPatten[0][0]

        if (observerUpdate.equals(Constants.CREATE_USER_MODE)) {
            val createUserAccountFragment = CreateUserAccountFragment()
            val fragmentManager = requireActivity().supportFragmentManager
            val fragmentTransaction = fragmentManager.beginTransaction()
            if (requireActivity().javaClass.getSimpleName().contains("UserStartActivity")) {
                fragmentTransaction.replace(R.id.main_layout, createUserAccountFragment)
            } else {
                fragmentTransaction.replace(R.id.mainContent_layout, createUserAccountFragment)
            }
            fragmentTransaction.addToBackStack(null)
            fragmentTransaction.commit()
        }  else if (observerUpdate.equals(Constants.MOVE_MAIN_MODE)) {
            SharedPreferencesUtil.subDoctorUID = selectUid
            SharedPreferencesUtil.authority = mUserSelectAdapter!!.getDataInfo(userPosition).authority
            startMainActivity()
        }
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = GlobalApplication.instance!!.mObserverPublisher
//        GlobalApplication.getInstance().observerPublisher.add(this)
        publisher!!.add(this@MyInfoUserSelectFragment)
    }


    private fun startMainActivity() {
        val intent: Intent
        intent = Intent(context, MainActivity::class.java)
        startActivity(intent)
        requireActivity().finish()

    }

    companion object {
        private val TAG = MyInfoUserSelectFragment::class.java.simpleName
    }
}
