package com.example.faceattendance

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.faceattendance.network.EmployeeResponse

class EmployeeAdapter(
    private val employees: List<EmployeeResponse>,
    private val onClick: (EmployeeResponse) -> Unit
) : RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder>() {

    inner class EmployeeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvEmployeeName)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmployeeEmail)
        val tvDept: TextView = itemView.findViewById(R.id.tvEmployeeDept)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmployeeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_employee, parent, false)
        return EmployeeViewHolder(view)
    }

    override fun onBindViewHolder(holder: EmployeeViewHolder, position: Int) {
        val emp = employees[position]

        holder.tvName.text = emp.name
        holder.tvEmail.text = emp.email
        holder.tvDept.text = emp.department

        holder.itemView.setOnClickListener {
            onClick(emp)
        }
    }

    override fun getItemCount(): Int = employees.size
}
