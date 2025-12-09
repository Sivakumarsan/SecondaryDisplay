package com.example.secondarydisplay.view

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.secondarydisplay.R
import com.example.secondarydisplay.model.SampleLog

class SampleLogAdapter(private val sampleLogs: List<SampleLog>) :
    RecyclerView.Adapter<SampleLogAdapter.SampleLogViewHolder>() {

    class SampleLogViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val idTextView: TextView = itemView.findViewById(R.id.sampleIdTextView)
        val nameTextView: TextView = itemView.findViewById(R.id.sampleNameTextView)
        val iterationTextView: TextView = itemView.findViewById(R.id.iterationTextView)
        val inTimeTextView: TextView = itemView.findViewById(R.id.inTimeTextView)
        val rpm1TextView: TextView = itemView.findViewById(R.id.rpm1TextView)
        val rpm2TextView: TextView = itemView.findViewById(R.id.rpm2TextView)
        val mfcTextView: TextView = itemView.findViewById(R.id.mfcTextView)
        val modeTextView: TextView = itemView.findViewById(R.id.modeTextView)
        val opTimeTextView: TextView = itemView.findViewById(R.id.opTimeTextView)
        val endTimeTextView: TextView = itemView.findViewById(R.id.endTimeTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SampleLogViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sample_log, parent, false)
        return SampleLogViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: SampleLogViewHolder, position: Int) {
        val currentItem = sampleLogs[position]

        holder.idTextView.text = currentItem.id
        holder.nameTextView.text = currentItem.sampleName
        holder.iterationTextView.text = currentItem.iteration
        holder.inTimeTextView.text = currentItem.inTime
        holder.rpm1TextView.text = currentItem.rpm1
        holder.rpm2TextView.text = currentItem.rpm2
        holder.mfcTextView.text = currentItem.mfc
        holder.modeTextView.text = currentItem.mode
        holder.opTimeTextView.text = currentItem.opTime
        holder.endTimeTextView.text = currentItem.endTime

        // Alternate row background colors for better readability
        if (position % 2 == 0) {
            holder.itemView.setBackgroundResource(R.drawable.rounded_rectangle)
        } else {
            holder.itemView.setBackgroundResource(android.R.color.white)
        }
    }

    override fun getItemCount() = sampleLogs.size
}