package com.imedisync.isyncwave.view.settingMenu.settingPointList

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.TitleBarLayout
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentSettingPointListBinding
import com.imedisync.isyncwave.model.setting.SettingPointModel
import com.imedisync.isyncwave.view.settingMenu.settingPointList.adapter.SettingPointListAdapter

class SettingPointListFragment : Fragment(), SettingPointListContract.View, SettingPointListAdapter.OnListClickListener {
    private var binding: FragmentSettingPointListBinding? = null
    private var presenter: SettingPointListContract.Presenter? = null
    private var adapter: SettingPointListAdapter? = null
    private var totalCount = 0
    private var page = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.fragment_setting_point_list, container, false)
        binding!!.setFragment(this)
        init()
        return binding!!.getRoot()
    }

    private fun init() {
        presenter = SettingPointListPresenter(requireContext(), this)
        binding!!.titleBarLayout.initTitleBarLayout(TitleBarLayout.TITLE_BAR_LEFT_NONE, TitleBarLayout.TITLE_BAR_CENTER_TITLE, TitleBarLayout.TITLE_BAR_RIGHT_NONE,
                null, getString(R.string.setting_point_list_title), null)
        binding!!.titleBarLayout.setBackGround(ContextCompat.getColor(requireContext(), R.color.color_dbe2ed))
        binding!!.titleBarLayout.setTitleColor(ContextCompat.getColor(requireContext(), R.color.color_4e5d6a))
        binding!!.titleBarLayout.setTitleBarBackLayoutListener(activity)
        binding!!.titleBarLayout.setBackButtonImage()
        adapter = SettingPointListAdapter(context, this)
        binding!!.list.layoutManager = LinearLayoutManager(context)
        binding!!.list.adapter = adapter
        binding!!.list.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = LinearLayoutManager::class.java.cast(recyclerView.layoutManager)
                val lastVisible = layoutManager.findLastCompletelyVisibleItemPosition()
                if (lastVisible >= (page + 1) * 10 - 3 && page < totalCount) {
                    page = page + 1
                    presenter!!.requestGetPointList(page, SharedPreferencesUtil.subDoctorUID)
                }
            }
        })
        presenter!!.requestGetPointList(0, SharedPreferencesUtil.subDoctorUID)
    }

    override fun errorView(mResultCode: Int, mResultMessage: String?) {}
    override fun responseGetPointList(settingPointModel: SettingPointModel?) {
        if (settingPointModel!!.isSuccess) {
            binding!!.pointRemain.setText(settingPointModel.data!!.currentPoint.toString())
            binding!!.pointOrganizationName.setText(settingPointModel.data!!.orgName.toString())
            totalCount = settingPointModel.data!!.chargeList!!.size
            settingPointModel.data!!.chargeList?.let { adapter!!.setPointList(it) }
        }
    }

    override fun refreshFail() {
        CommonUtil.refreshTokenFailReStart(activity)
    }

    override fun setmPresenter(mPresenter: SettingPointListContract.Presenter?) {}
    override fun onListClicked(mPosition: Int) {}

    companion object {
        fun newInstance(param1: String?, param2: String?): SettingPointListFragment {
            val fragment = SettingPointListFragment()
            val args = Bundle()
            fragment.arguments = args
            return fragment
        }
    }
}