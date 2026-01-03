package com.example.faceattendance

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.faceattendance.network.AttendanceItem

class AttendanceAdapter(
    private val items: List<AttendanceItem>
) : RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder>() {

    class AttendanceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvTime: TextView = view.findViewById(R.id.tvTime)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendanceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_attendance, parent, false)
        return AttendanceViewHolder(view)
    }
    override fun onBindViewHolder(holder: AttendanceViewHolder, position: Int) {
        val item = items[position]

        val time = item.out_time ?: item.in_time ?: "--"

        holder.tvDate.text = "Date: ${item.date}"
        holder.tvTime.text = "Time: $time"
        holder.tvStatus.text = item.final_status
    }


    override fun getItemCount(): Int = items.size
}
