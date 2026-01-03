package com.example.faceattendance

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AttendanceSuccessActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance_success)

        val tvDate = findViewById<TextView>(R.id.tvDate)
        val tvTime = findViewById<TextView>(R.id.tvTime)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val btnDashboard = findViewById<Button>(R.id.btnDashboard)

        val date = intent.getStringExtra("date") ?: "--"
        val time = intent.getStringExtra("time") ?: "--"
        val status = intent.getStringExtra("status")

        tvDate.text = "Date: $date"
        tvTime.text = "Time: $time"
        tvStatus.text = "Status: $status"


        // Disable auto focus jump
        btnDashboard.isFocusable = false
        btnDashboard.isFocusableInTouchMode = false

        btnDashboard.setOnClickListener {
            val role = getSharedPreferences("auth", MODE_PRIVATE)
                .getString("role", "")

            if (role == "admin") {
                startActivity(Intent(this, AdminDashboardActivity::class.java))
            } else {
                startActivity(Intent(this, EmployeeDashboardActivity::class.java))
            }

            finish()
        }
    }
}
