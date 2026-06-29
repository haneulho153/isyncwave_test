package com.imedisync.isyncwave.view.patientMenu.createPatientAccount.adapter

import android.content.Context
import android.opengl.Visibility
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.common.layout.base.BaseView
import com.imedisync.isyncwave.common.layout.widget.NPMobileAlertDialog
import com.imedisync.isyncwave.databinding.ListItemCountryAdapterBinding
import com.imedisync.isyncwave.databinding.ListItemResultPageContentsTwoAdapterBinding
import com.imedisync.isyncwave.databinding.ListItemSearchCountryAdapterBinding
import com.imedisync.isyncwave.model.doctor.CountryCodeListResponseModel
import com.imedisync.isyncwave.view.resultMenu.treatmentAnalysisPage.detail.eeg.adapter.ResultEEGAnalysisPageContentsFourthAdapter

class CountyAdapter(context: Context, itemClickListener: OnItemClickListener) : RecyclerView.Adapter<CountyAdapter.BaseViewHolder<*>>() {

    private var onClickItem = itemClickListener
    var dataList = mutableListOf<CountryCodeListResponseModel.List>()
    val adapterContext = context
    var beforeData =""

    companion object {
        private const val TYPE_TOP = 0
        private const val TYPE_ELSE = 1
    }

    interface OnItemClickListener {
        fun onItemClick(data: CountryCodeListResponseModel.List)
    }

    override fun getItemViewType(position: Int): Int {
        return TYPE_ELSE
    }

    abstract class BaseViewHolder<T>(itemView: View) : RecyclerView.ViewHolder(itemView) {
        abstract fun bind(item: Int)
    }

    inner class SearchViewHolder(itemView: View) : BaseViewHolder<Integer>(itemView) {
        var binding: ListItemSearchCountryAdapterBinding

        init {
            binding = DataBindingUtil.bind(itemView)!!
        }

        override fun bind(item: Int) {

        }
    }


    inner class CountryViewHolder(itemView: View) : BaseViewHolder<Integer>(itemView) {
        var binding: ListItemCountryAdapterBinding

        init {
            binding = DataBindingUtil.bind(itemView)!!
        }

        override fun bind(item: Int) {

            binding.countryImage.setImageResource(0)
            binding.item.setOnClickListener(null)
            binding.countryImage.visibility = View.VISIBLE

            if (dataList.size == 0) {
                binding.countryImage.visibility = View.GONE
                binding.countryName.text = adapterContext.getString(R.string.search_country_none)
                binding.countryCode.text = ""
            } else {
                binding.item.isSelected = beforeData == dataList[item].code

                Glide.with(adapterContext).load(dataList[item].flagImgUrl)
                    .error(R.drawable.tablet_profile_default_img).into(binding!!.countryImage)
                binding.countryName.text = dataList[item].name
                binding.countryCode.text = "+${dataList[item].number}"

                binding.item.setOnClickListener {
                    beforeData = dataList[item].code.toString()
                    onClickItem?.onItemClick(dataList[item])
                    notifyDataSetChanged()
                }
            }
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder<*> {
        return when (viewType) {
            TYPE_TOP -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.list_item_search_country_adapter, parent, false)
                SearchViewHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.list_item_country_adapter, parent, false)
                CountryViewHolder(view)
            }
        }
    }

    fun dataListClear() {
        this.dataList.clear()
        notifyDataSetChanged()
    }

    fun addDataList(list: ArrayList<CountryCodeListResponseModel.List>) {
        this.dataList.clear()
        this.dataList.addAll(list)
        notifyDataSetChanged()
    }


    override fun getItemCount(): Int {
        return if (dataList.isEmpty()) 1 else dataList.size
    }

    override fun onBindViewHolder(holder: BaseViewHolder<*>, position: Int) {
        when (holder) {
            is SearchViewHolder -> holder.bind(position)
            is CountryViewHolder -> holder.bind(position)
        }
    }
}