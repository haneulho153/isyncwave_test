package com.imedisync.isyncwave.view.resultMenu.replayChart.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.imedisync.isyncwave.R
import com.imedisync.isyncwave.databinding.ReplayEdfChartTimelineAdapterBinding
import com.imedisync.isyncwave.signal.files.StreamMarker
import org.json.JSONArray

interface OnTimestampClickListener {
    fun onStampClick(marker: StreamMarker)
}

class ReplayEdfChartTimeLineAdapter : RecyclerView.Adapter<ReplayEdfChartTimeLineAdapter.SearchResultHolder>() {
    private var listener: OnTimestampClickListener?
    private val markers = arrayListOf<StreamMarker>()

    init {
        listener = null
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchResultHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.replay_edf_chart_timeline_adapter, parent, false)
        return SearchResultHolder(view)
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: SearchResultHolder, position: Int) {
        try {
            val marker = markers[position]
            holder.binding!!.timestampRecyclerContainer.setOnClickListener {
                if (listener != null) {
                    listener!!.onStampClick(marker)
                    notifyDataSetChanged()
                }
            }
            val color = if (marker.isHighlight ) 0xFFFFEBEB.toInt() else 0x00000000
            holder.binding!!.timestampRecyclerContainer.setBackgroundColor(color)
            holder.binding!!.timestampText.text = String.format("%.2f", marker.onSet)
            holder.binding!!.timestampLabelText.text = marker.getAnnotations().first()
            val d = marker.duration
            if (d == 0.0) {
                holder.binding!!.timestampDurationText.text = ""
            } else {
                holder.binding!!.timestampDurationText.text = String.format("%.2f", marker.duration)
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setMarkers(markers: List<StreamMarker>) {
        this.markers.clear()
        this.markers.addAll(markers)
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return markers.size
    }

    fun setOnItemClickListener(listener: OnTimestampClickListener) {
        this.listener = listener
    }

    inner class SearchResultHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var binding: ReplayEdfChartTimelineAdapterBinding?
        init {
            binding = DataBindingUtil.bind(itemView)
        }
    }

    fun clear(){}
    fun setTimestampData(stampData: JSONArray) {}
}