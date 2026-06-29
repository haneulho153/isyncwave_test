package com.imedisync.isyncwave.view.bluetooth.product.adapter

import android.content.Context
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.LiveData
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.Constants
import com.imedisync.isyncwave.common.util.SharedPreferencesUtil
import com.imedisync.isyncwave.databinding.AdapterSelectProductBinding
import com.imedisync.isyncwave.model.product.PaymentsOrgPackagesModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray


class SelectProductAdapter(var liveData: LiveData<MutableList<PaymentsOrgPackagesModel>>, val context: Context, onListClickListener: OnListClickListener) :
    RecyclerView.Adapter<SelectProductAdapter.SelectProductHolder>() {
    private var mOnListClickListener: OnListClickListener? = null

    init {
        mOnListClickListener = onListClickListener
    }

    interface OnListClickListener {
        fun onChecked(mPosition: Int, check: Boolean)
    }

    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SelectProductHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.adapter_select_product, parent, false)
        return SelectProductHolder(view)
    }

    override fun onBindViewHolder(holder: SelectProductHolder, position: Int) {
        holder.binding.checkBox.isChecked = false
        holder.binding.productBox.isActivated = false
        holder.binding.productBox.isEnabled = true
        holder.binding.checkBox.isEnabled = true

        var data = liveData.value?.get(position)

        var contentsText = ""
        holder.binding.title.text = data?.appearanceName
        holder.binding.count.text = data?.availableNumberOfTimes.toString()

        val product = data!!.products!!.toString()
        if(data!!.packageType!!.equals("PRE")){
            if (product.contains("EEG")) contentsText += context.resources.getString(R.string.enum_eeg_EEG) + "<br>"
            if (product.contains("3D")) contentsText += context.resources.getString(R.string.enum_3d_3D) + " / "
            if (product.contains("EGN")) contentsText += context.resources.getString(R.string.enum_egn_EGN) + "<br>"
            if (product.contains("N3R")) contentsText += context.resources.getString(R.string.enum_n3r_N3R) + " / "
            if (product.contains("EES")) contentsText += context.resources.getString(R.string.enum_ees_EES) + "<br>"
            if (product.contains("MCI")) contentsText += context.resources.getString(R.string.enum_mci_MCI) + "<br>"
            if (product.contains("AES")) contentsText += context.resources.getString(R.string.enum_aes_AES) + "<br>"
            if (product.contains("HRV")) contentsText += context.resources.getString(R.string.enum_hrv_HRV) + " / "
            if (product.contains("HRS")) contentsText += context.resources.getString(R.string.enum_hrs_HRS) + "<br>"
            if (product.contains("PHS")) contentsText += context.resources.getString(R.string.enum_phs_PHS) + "<br>"
            if (product.contains("PES")) contentsText += context.resources.getString(R.string.enum_pes_PES) + "<br>"
            if (product.contains("EDF")) contentsText += context.resources.getString(R.string.enum_edf_EDF) + "<br>"
        }else {
            if (product.contains("EEG")) contentsText += context.resources.getString(R.string.enum_eeg) + " / "
            if (product.contains("EGN")) contentsText += context.resources.getString(R.string.enum_egn) + "<br>"
            if (product.contains("3D")) contentsText += context.resources.getString(R.string.enum_3d) + " / "
            if (product.contains("N3R")) contentsText += context.resources.getString(R.string.enum_n3r) + "<br>"
            if (product.contains("MCI")) contentsText += context.resources.getString(R.string.enum_mci) + "<br>"
            if (product.contains("EES")) contentsText += context.resources.getString(R.string.enum_ees) + "<br>"
            if (product.contains("AES")) contentsText += context.resources.getString(R.string.enum_aes) + "<br>"
            if (product.contains("PES")) contentsText += context.resources.getString(R.string.enum_pes) + "<br>"
            if (product.contains("HRV")) contentsText += context.resources.getString(R.string.enum_hrv) + "<br>"
            if (product.contains("PHS")) contentsText += context.resources.getString(R.string.enum_phs) + "<br>"
            if (product.contains("HRS")) contentsText += context.resources.getString(R.string.enum_hrs) + "<br>"
            if (product.contains("EDF")) contentsText += context.resources.getString(R.string.enum_edf) + "<br>"
        }


        holder.binding.checkBox.setOnCheckedChangeListener { compoundButton, isChecked ->
            holder.binding.productBox.isActivated = isChecked
            liveData.value!!.get(position).checked = isChecked
            if (data?.id == 4 || data.id == 5 || data.id == 7 || data.id == 8 || data.id == 9 || data.id == 10) {
                blockSelectProduct(data.id!!, isChecked)
            }
        }

        holder.binding.contents.text = Html.fromHtml(contentsText, Html.FROM_HTML_MODE_LEGACY)
        holder.binding.checkBox.isChecked = data?.checked!! //체크상태저장
        holder.binding.productBox.isActivated = data?.checked!! //체크상태에 따라 selectbox 상태 변화
        holder.binding.productBox.isEnabled = data?.active!! //Basic과 Pro 중복선택 불가능
        holder.binding.checkBox.isEnabled = data?.active!!

    }

    private fun blockSelectProduct(id: Int, checked: Boolean) {
        var findId = when (id) {
            4 -> 5
            5 -> 4
            7 -> 8
            8 -> 7
            9 -> 10
            10 -> 9
            else -> 4
        }
        for (i in 0 until liveData.value?.size!!) {
            if (liveData.value?.get(i)?.id == findId) {
                liveData.value?.get(i)?.active = !checked
                CoroutineScope(Dispatchers.Main).launch {
                    notifyItemChanged(i, 1)
                }
            }
        }
    }

    fun changeState(position: Int, check: Boolean) {
        liveData.value!!.get(position).checked = check
        CoroutineScope(Dispatchers.Main).launch {
            notifyItemChanged(position)
        }

    }

    inner class SelectProductHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var binding: AdapterSelectProductBinding

        init {
            binding = DataBindingUtil.bind(itemView)!!
            if (liveData.value?.get(0)?.packageType!!.equals(Constants.PAYMENTS)) { //"PRE" 선불결제 해외사용자
                binding.countLayout.visibility = View.VISIBLE
            } else {
                binding.countLayout.visibility = View.GONE
            }
        }
    }

    fun getCheckItemList(): ArrayList<String> { //다이얼로그에 나오는 분석 타이틀
        var checkItemList = arrayListOf<String>()
        for (i in 0 until liveData.value?.size!!) {
            if (liveData.value?.get(i)?.checked!!) {
                checkItemList.add(liveData.value!!.get(i).appearanceName.toString())
            }
        }
        return checkItemList
    }

    fun saveCheckItemCount(): List<String> { //다음에 기본 체크되는 상품 아이디
        var checkItemList = arrayListOf<String>()
        for (i in 0 until liveData.value?.size!!) {
            if (liveData.value?.get(i)?.checked!!) {
                checkItemList.add(liveData.value!!.get(i).id!!.toString())
            }
        }
        return checkItemList
    }

    fun getCheckItemCount(): Boolean { //해외계정일때 측정 가능한 횟수 체크
        if (liveData.value?.get(0)!!.packageType.equals(Constants.PAYMENTS)) {
            for (i in 0 until liveData.value?.size!!) {
                if (liveData.value?.get(i)?.checked!! && liveData.value?.get(i)?.availableNumberOfTimes!! == 0) {
                    return false
                }
            }
        }
        return true
    }

    override fun getItemCount(): Int {
        return liveData.value!!.size
    }
}