package com.imedisync.isyncwave.common.layout.widget.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.AdapterSelectProductDialogListBinding

class SelectProductDialogAdapter(val item : ArrayList<String>) : RecyclerView.Adapter<SelectProductDialogAdapter.SelectProductDialogHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, position: Int): SelectProductDialogHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.adapter_select_product_dialog_list, parent, false)
        return SelectProductDialogHolder(view)
    }

    override fun onBindViewHolder(holder: SelectProductDialogHolder, position: Int) {
        holder.binding.title.text = item.get(position)
    }

    inner class SelectProductDialogHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var binding: AdapterSelectProductDialogListBinding

        init {
            binding = DataBindingUtil.bind(itemView)!!
        }
    }


    override fun getItemCount(): Int {
        return item.size
    }
}