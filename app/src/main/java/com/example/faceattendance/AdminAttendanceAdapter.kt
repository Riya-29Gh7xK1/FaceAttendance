package com.example.faceattendance

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.faceattendance.network.AdminAttendanceItem

class AdminAttendanceAdapter(
    private val items: List<AdminAttendanceItem>
) : RecyclerView.Adapter<AdminAttendanceAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvIn: TextView = view.findViewById(R.id.tvIn)
        val tvOut: TextView = view.findViewById(R.id.tvOut)
        val tvFirst: TextView = view.findViewById(R.id.tvFirst)
        val tvSecond: TextView = view.findViewById(R.id.tvSecond)
        val tvFinal: TextView = view.findViewById(R.id.tvFinal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_attendance, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvName.text = "${item.name} (${item.employee_id})"
        holder.tvIn.text = "IN: ${item.in_time ?: "--"}"
        holder.tvOut.text = "OUT: ${item.out_time ?: "--"}"
        holder.tvFirst.text = "First Half: ${item.first_half}"
        holder.tvSecond.text = "Second Half: ${item.second_half}"
        holder.tvFinal.text = "Final: ${item.final_status}"
    }

    override fun getItemCount(): Int = items.size
}
