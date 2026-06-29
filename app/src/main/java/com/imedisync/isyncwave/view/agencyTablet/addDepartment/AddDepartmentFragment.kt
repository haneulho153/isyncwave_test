package com.imedisync.isyncwave.view.agencyTablet.addDepartment

import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseFragment
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.databinding.FragmentAddDepartmentBinding
import com.imedisync.isyncwave.model.BaseModel
import com.imedisync.isyncwave.model.department.DepartmentModel
import com.imedisync.isyncwave.view.agencyTablet.addDepartment.adapter.AddDepartmentAdapter
import com.imedisync.isyncwave.view.agencyTablet.addDepartmentDialog.AddDepartmentDialog
import com.imedisync.isyncwave.view.agencyTablet.createUserAccount.CreateUserAccountFragment
import com.imedisync.isyncwave.view.main.MainActivity.Companion.dropdownKeyboardStatus
import com.imedisync.isyncwave.view.main.MainActivity.Companion.menuDown

class AddDepartmentFragment : BaseFragment(), AddDepartmentContract.View, AddDepartmentAdapter.OnListClickListener {
    var binding: FragmentAddDepartmentBinding? = null
    var addDepartmentAdapter: AddDepartmentAdapter? = null
    var presenter: AddDepartmentContract.Presenter? = null
    private var totalListCount = 0
    var addDepartmentDialog: AddDepartmentDialog? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_add_department, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    private fun init() {
//        binding!!.searchResultText.text = String.format(resources.getString(R.string.setting_result_list_information), 0)
        presenter = AddDepartmentPresenter(this)
        presenter!!.requestGetDepartment()

        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE_ICON, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.button_department_text), null)
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()

        addDepartmentAdapter = AddDepartmentAdapter(context, this)
        binding!!.searchList.layoutManager = LinearLayoutManager(context)
        binding!!.searchList.adapter = addDepartmentAdapter
        binding!!.searchList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = LinearLayoutManager::class.java.cast(recyclerView.layoutManager)
                val lastVisible = layoutManager.findLastCompletelyVisibleItemPosition()
                if (lastVisible >= totalListCount-1 ) binding!!.recyclerBottomView.visibility = View.GONE
                else binding!!.recyclerBottomView.visibility = View.VISIBLE

            }
        })
    }

    override fun errorView(resultCode: Int, resultMessage: String?) {}
    override fun responseDepartmentList(result: DepartmentModel?) {
        if(isAdded){
            if (result!!.isSuccess) {
                addDepartmentAdapter!!.addItem(result.list!!)
                binding!!.searchList.visibility = View.VISIBLE
                totalListCount = result!!.list!!.size
            } else {
                CommonUtil.setErrorMessageDialog(context, getString(R.string.home_tab_user_management_text), result.message)
            }
        }
    }

    override fun responseDeleteDepartment(model: BaseModel?) {
        if(model!!.isSuccess){
            addDepartmentAdapter!!.clear()
            presenter!!.requestGetDepartment()
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.delete_user_dialog_content_success))
        }else{
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), model.message)
        }
    }

    fun showDepartmentDialog(view: View?) {
        if (SystemClock.elapsedRealtime() - CommonUtil.lastRealTime > 1000 || addDepartmentDialog == null) {
            CommonUtil.lastRealTime = SystemClock.elapsedRealtime()
            addDepartmentDialog = AddDepartmentDialog(requireContext())
            addDepartmentDialog!!.window!!.setBackgroundDrawableResource(R.color.transparent)
            addDepartmentDialog!!.show()
            addDepartmentDialog!!.setOnDismissListener {
                addDepartmentAdapter!!.clear()
                presenter!!.requestGetDepartment()
            }
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: AddDepartmentContract.Presenter?) {
        presenter = mPresenter
        presenter!!.setViewAlive(true)
    }

    fun hideKeyboard(view: View?) {
        dropdownKeyboardStatus(requireContext(), view)
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    fun menuBack(view: View?) {
        menuDown(requireContext())
    }

    fun startAddClienFragment() {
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
        fun newInstance(param1: String?, param2: String?): AddDepartmentFragment {
            val fragment = AddDepartmentFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }

    override fun onListClicked(mPosition: Int) {
        if (SystemClock.elapsedRealtime() - CommonUtil.lastRealTime > 1000 ) {
            CommonUtil.lastRealTime = SystemClock.elapsedRealtime()
            presenter!!.requestDeleteDepartment(mPosition)
        }
    }
}