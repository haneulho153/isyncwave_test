package com.imedisync.isyncwave.view.agencyTablet.settingUserAccount

import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnFocusChangeListener
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import android.widget.TextView.OnEditorActionListener
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.Constants.ROLE_ADMIN
import com.imedisync.isyncwave.common.Constants.ROLE_ORG_ADMIN
import com.imedisync.isyncwave.common.application.GlobalApplication
import com.imedisync.isyncwave.common.event.observer.ObserverListener
import com.imedisync.isyncwave.common.event.observer.PublisherListener
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.layout.widget.AndroidInputWidget
import com.imedisync.isyncwave.common.layout.widget.list.AlertMessageDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.Mp4Download
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil.sharedmemoryUserGuideVersion
import com.imedisync.isyncwave.common.util.iSyncMeUtil.checkGuideFileExisted
import com.imedisync.isyncwave.databinding.FragmentSettingUserAccountBinding
import com.imedisync.isyncwave.model.doctor.UserListResponseModel
import com.imedisync.isyncwave.model.setting.SettingUserGuideModel
import com.imedisync.isyncwave.view.agencyTablet.addDepartment.AddDepartmentFragment
import com.imedisync.isyncwave.view.agencyTablet.createUserAccount.CreateUserAccountFragment
import com.imedisync.isyncwave.view.agencyTablet.editUserAccount.EditUserAccountFragment
import com.imedisync.isyncwave.view.agencyTablet.settingUserAccount.adpater.SettingUserAccountAdapter
import com.imedisync.isyncwave.view.agencyTablet.settingUserAccount.adpater.SettingUserAccountAdapter.OnListClickListener
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown
import java.io.File
import java.net.URLEncoder
import kotlin.properties.Delegates

class SettingUserAccountFragment : BaseFragment(), SettingUserAccountContract.View, ObserverListener{
    var binding: FragmentSettingUserAccountBinding? = null
    var settingUserAccountAdapter: SettingUserAccountAdapter? = null
    var presenter: SettingUserAccountContract.Presenter? = null
    var listPopupWindow: ListPopupWindow? = null
    private var totalPageCount = 0
    private var totalListCount = 0
    private var page by Delegates.notNull<Int>()
    private var guideFilePath: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_setting_user_account, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    private fun init() {
        AndroidInputWidget.assistActivity(requireActivity(), binding!!.constraintLayout, 100)
        settingPublisher(GlobalApplication.instance!!.mObserverPublisher)

        if(SharedPreferencesUtil.authority!!.contains(ROLE_ADMIN)){
            binding!!.addClientButton.visibility = VISIBLE
        }

        binding!!.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_information), 0)
        page = 0
        presenter = SettingUserAccountPresenter(requireContext(), this)
        presenter!!.requestSettingUserList(page, Constants.DC_ALL,Constants.DC_ALL, binding!!.searchText.text.toString())

        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.home_tab_user_management_text), null)
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()
        settingUserAccountAdapter = SettingUserAccountAdapter(context, object : OnListClickListener {
            override fun onListClicked(mPosition: Int) {
                onListAdapterClicked(mPosition)
            }
        })
        binding!!.searchList.layoutManager = LinearLayoutManager(context)
        binding!!.searchList.adapter = settingUserAccountAdapter
        listPopupWindow = ListPopupWindow(requireContext())

        listPopupWindow!!.width = CommonUtil.convertDpToPx(165.toFloat(), requireContext())
        listPopupWindow!!.height = CommonUtil.dpToPx(requireContext(), 200f).toInt()
        listPopupWindow!!.anchorView = binding!!.spinnerSelectUser
        listPopupWindow!!.setAdapter(ArrayAdapter(requireContext(), R.layout.spinner_dropdown_text, resources.getStringArray(R.array.dropdown_setting_user))) //어댑터 연결
        listPopupWindow!!.isModal = true
        listPopupWindow!!.setOnItemClickListener { adapterView, view, i, l ->
            binding!!.spinnerSelectUserText.text = resources.getStringArray(R.array.dropdown_setting_user)[i].toString()
            listPopupWindow!!.dismiss()
        }
        binding!!.searchText.onFocusChangeListener = OnFocusChangeListener { view, b -> if (b) binding!!.searchTextBackground.setBackgroundResource(R.drawable.selector_focus_edittext) else binding!!.searchTextBackground.setBackgroundResource(R.drawable.selector_center_grey_10_button) }
        binding!!.searchList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = LinearLayoutManager::class.java.cast(recyclerView.layoutManager)
                val lastVisible = layoutManager.findLastCompletelyVisibleItemPosition()
                if (lastVisible >= totalListCount-2 ) binding!!.recyclerBottomView.visibility = View.GONE
                else binding!!.recyclerBottomView.visibility = View.VISIBLE

                if (lastVisible >= page + 1 * 10 - 3 && page < totalPageCount) {
                    page = page + 1
                    presenter!!.requestSettingUserList(page, Constants.DC_ALL,
                            if (binding!!.spinnerSelectUserText.text.toString() == getString(R.string.isync_userlist_select_all)) Constants.DC_ALL else if (binding!!.spinnerSelectUserText.text.toString() == getString(R.string.isync_userlist_select_name)) Constants.DC_NAME else if (binding!!.spinnerSelectUserText.text.toString() == getString(R.string.isync_userlist_select_departure)) Constants.DC_DEPART else Constants.DC_ALL,
                            binding!!.searchText.text.toString())
                }
            }
        })
        binding!!.searchText.setOnEditorActionListener(OnEditorActionListener { v, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                selectSearch(view)
                return@OnEditorActionListener true
            }
            false
        })
    }

    fun selectUser(view: View?) {
        dropdownKeyboardStatus(requireContext(), view)
        Handler().postDelayed({
            listPopupWindow!!.show()
        }, 100)
    }

    fun getRawResIdByName(resName: String?): Int {
        val pkgName = requireContext().packageName
        // Return 0 if not found.
        return resources.getIdentifier(resName, "raw", pkgName)
    }

    override fun errorView(resultCode: Int, resultMessage: String?) {}
    override fun responseSettingUserList(userListModel: UserListResponseModel?) {
        if(isAdded){
            if (userListModel!!.isSuccess) {
                if(page==0) settingUserAccountAdapter!!.clear()
                binding!!.emptyView.visibility = View.GONE
                totalPageCount = userListModel.data!!.totalPages
                totalListCount = userListModel.data!!.totalElements
                if(userListModel.data!!.totalElements > 0){
                    var size = if (userListModel.data!!.totalElements == 1)
                         userListModel.data!!.totalElements
                    else userListModel.data!!.totalElements-1
                    binding!!.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_information), size )
                    settingUserAccountAdapter!!.addItem(userListModel.data!!.content!!)
                    binding!!.searchList.visibility = View.VISIBLE
                }else{
                    binding!!.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_information), userListModel.data!!.totalElements )

                    binding!!.emptyView.visibility = View.VISIBLE
                    binding!!.searchList.visibility = View.GONE
                }
            } else {
                CommonUtil.setErrorMessageDialog(context, getString(R.string.home_tab_user_management_text), userListModel.message)
            }
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: SettingUserAccountContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    fun hideKeyboard(view: View?) {
        dropdownKeyboardStatus(requireContext(), view)
    }

    fun selectSearch(view: View?) {
        if (isVisible) {
            page = 0
            dropdownKeyboardStatus(requireContext(), view)
            settingUserAccountAdapter!!.clear()
            presenter!!.requestSettingUserList(page, Constants.DC_ALL,
                    if (binding!!.spinnerSelectUserText.text.toString() == getString(R.string.isync_userlist_select_all)) Constants.DC_ALL
                    else if (binding!!.spinnerSelectUserText.text.toString() == getString(R.string.isync_userlist_select_name)) Constants.DC_NAME
                    else if (binding!!.spinnerSelectUserText.text.toString() == getString(R.string.isync_userlist_select_departure)) Constants.DC_DEPART
                    else if (binding!!.spinnerSelectUserText.text.toString() == getString(R.string.isync_userlist_select_id)) Constants.DC_EMAIL
                    else Constants.DC_ALL, URLEncoder.encode(binding!!.searchText.text.toString(), "UTF-8"))
        }
    }

    fun onListAdapterClicked(mPosition: Int) {
        val editUserAccountFragment = EditUserAccountFragment()
        val bundle = Bundle()
        bundle.putString(Constants.USER_EMAIL, settingUserAccountAdapter!!.getUserId(mPosition))
        editUserAccountFragment.arguments = bundle
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.mainContent_layout, editUserAccountFragment, null)
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.commit()
    }

    override fun update(objects: Array<Any>) {
        selectSearch(view)
    }

    override fun settingPublisher(publisherListener: PublisherListener?) {
        publisher = publisherListener
        publisher!!.add(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (publisher != null) publisher!!.delete(this)
    }

    fun menuBack(view: View?) {
        menuDown(requireContext())
    }

    fun addClient(view : View?){
        //get client count
        startAddClienFragment()
    }

    fun addDepartment(view : View?){
        val createUserAccountFragment = AddDepartmentFragment()
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.mainContent_layout, createUserAccountFragment)
        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.commit()
    }

    fun startAddClienFragment(){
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
    }

    companion object {
        fun newInstance(param1: String?, param2: String?): SettingUserAccountFragment {
            val fragment = SettingUserAccountFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}