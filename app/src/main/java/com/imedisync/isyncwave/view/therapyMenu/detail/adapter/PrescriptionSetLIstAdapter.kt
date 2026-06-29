package com.imedisync.isyncwave.view.therapyMenu.detail.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.ListitemPrescriptionSetBinding
import com.imedisync.isyncwave.model.pbm.TherapyReservationModel
import java.util.Collections

open class PrescriptionSetLIstAdapter(private val context: Context, private val itemList: List<TherapyReservationModel.PrescriptionSet>
,  private var selectedProtocolPosition : Int)
    : RecyclerView.Adapter<PrescriptionSetLIstAdapter.ItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ListitemPrescriptionSetBinding.inflate(inflater, parent, false)
        return ItemViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return itemList.size
    }


    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {

        val currentItem = itemList[position]
        holder.bind(context , currentItem, position )
    }

    fun setSelectedProtocolPosition(index : Int){
        selectedProtocolPosition = index
    }


    inner class ItemViewHolder(private val binding: ListitemPrescriptionSetBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(context: Context, item: TherapyReservationModel.PrescriptionSet, position : Int) {

            binding.apply {

                textViewIndex.text = (position+1).toString()
                textViewTitle.text = item.label
                item.settingTime?.let {
                    val time = it / 60
                    textViewPrescriptionTime.text  = context.getString(R.string.prescription_time)+time+":00"
                }
                lineVertical.setBackgroundResource(R.drawable.line_dash)

                if(position == selectedProtocolPosition){
                    textViewIndex.background = context.getDrawable(R.drawable.selector_circle_linecircle_icon)
                    textViewIndex.isEnabled = true
                    textViewTitle.isEnabled = true
                    textViewPrescriptionTime.isEnabled = true
                }else if(position < selectedProtocolPosition){
                    textViewIndex.background = context.getDrawable(R.drawable.icon_check)
                    textViewIndex.text = ""
                    textViewTitle.setTextColor(Color.parseColor("#748A9D"))
                    textViewPrescriptionTime.setTextColor(Color.parseColor("#748A9D"))
                    lineVertical.setBackgroundResource(R.drawable.line)
                }else{
                    textViewIndex.background = context.getDrawable(R.drawable.selector_circle_linecircle_icon)
                    textViewIndex.isEnabled = false
                    textViewTitle.isEnabled = false
                    textViewPrescriptionTime.isEnabled = false
                }

                if(position == itemList.lastIndex){
                    lineVertical.visibility = View.GONE
                }else{
                    lineVertical.visibility = View.VISIBLE
                }
            }
        }
    }
}



