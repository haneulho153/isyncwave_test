package com.imedisync.isyncwave.view.bluetooth.product

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.common.util.CommonUtil
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.FragmentSelectProductBinding
import com.imedisync.isyncwave.view.bluetooth.product.adapter.SelectProductAdapter
import com.imedisync.isyncwave.view.settingMenu.guideVideo.MeasureGuideFragment
import org.json.JSONArray


class SelectProductFragment : Fragment(), SelectProductAdapter.OnListClickListener, View.OnClickListener {
    private lateinit var viewModel: SelectProductViewModel
    private lateinit var binding: FragmentSelectProductBinding
    private lateinit var productAdapter: SelectProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = FragmentSelectProductBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this).get(SelectProductViewModel::class.java)
        lifecycle.addObserver(viewModel)

        init()
        return binding.root
    }


    private fun init() {
        viewModel.requestPaymentsOrgPackages()
        viewModel.checkLiveData.observe(viewLifecycleOwner) {
            productAdapter.changeState(it.position!!, it.check)
        }

        viewModel.liveData.observe(viewLifecycleOwner) {
            if (SharedPreferencesUtil.savePaymentProductCode != null) {
                var baseCheck = JSONArray(SharedPreferencesUtil.savePaymentProductCode)

                for (i in 0 until viewModel.liveData.value!!.size) {
                    for (position in 0 until baseCheck.length()) {
                        if (viewModel.liveData.value!!.get(i).id.toString().equals(baseCheck.get(position).toString())) {
                            viewModel.liveData.value!!.get(i).checked = true
                            break
                        }
                    }
                }
            }

            productAdapter = SelectProductAdapter(viewModel.liveData, requireContext(), this)
            binding.recyclerView.layoutManager = GridLayoutManager(context, 3)
            binding.recyclerView.adapter = productAdapter
        }

        binding.confirmButton.setOnClickListener(this)
        binding.backButton.setOnClickListener(this)
    }

    private fun confirmDialog() {
        if (productAdapter.getCheckItemList().size > 0) { //선택된 아이템 리스트가 없을때
            NPMobileAlertDialog.Builder(context)
                .setLayoutView(View.inflate(context, R.layout.select_product_confirm_dialog, null))
                .setTitle(R.string.common_0008)
                .setPositiveButton(R.string.common_0002, View.OnClickListener {
                })
                .setNegativeButton(R.string.select_product_package_type_button, View.OnClickListener {
                    SharedPreferencesUtil.savePaymentProductCode = productAdapter.saveCheckItemCount().toString()
                    moveGuideFragment()
                })
                .setArrayList(productAdapter.getCheckItemList())
                .show()
        } else if (!productAdapter.getCheckItemCount()) { // 선택된 아이템 리스트의 측정횟수가 0일때
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.select_product_package_type_count_error))
        } else {
            CommonUtil.setErrorMessageDialog(context, getString(R.string.common_0008), getString(R.string.select_product_package_type_error))
        }
    }

    fun moveGuideFragment() {
        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        val mMeasureGuideFragment = MeasureGuideFragment()
        val bundle = Bundle()
        bundle.putString(Constants.BLE_SCAN_ENTER_MODE, Constants.EEG_MODE)
        mMeasureGuideFragment.arguments = bundle
        fragmentManager.beginTransaction().remove(this@SelectProductFragment).commit()
//        fragmentTransaction.addToBackStack(null)
        fragmentTransaction.add(R.id.mainContent_layout, mMeasureGuideFragment)
        fragmentTransaction.commit()
    }

    override fun onChecked(mPosition: Int, check: Boolean) {
        viewModel.dataChecked(mPosition, check)

//        if (viewModel)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.confirmButton -> confirmDialog()
            R.id.backButton -> requireActivity().onBackPressed()
        }

    }


}