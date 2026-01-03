package com.example.faceattendance

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class AdminDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        // Admin management
        val btnCreateEmployee = findViewById<Button>(R.id.btnCreateEmployee)
        val btnViewEmployees = findViewById<Button>(R.id.btnViewEmployees)
        val btnViewAllAttendance = findViewById<Button>(R.id.btnViewAllAttendance)

        // Admin personal attendance
        val btnMarkMyAttendance = findViewById<Button>(R.id.btnMarkMyAttendance)
        val btnViewMyAttendance = findViewById<Button>(R.id.btnViewMyAttendance)

        // Logout
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // -------------------------
        // ADMIN MANAGEMENT
        // -------------------------
        btnCreateEmployee.setOnClickListener {
            startActivity(Intent(this, CreateEmployeeActivity::class.java))
        }

        btnViewEmployees.setOnClickListener {
            startActivity(Intent(this, AdminViewEmployeesActivity::class.java))
        }

        btnViewAllAttendance.setOnClickListener {
            startActivity(Intent(this, AdminAttendanceActivity::class.java))
        }

        // -------------------------
        // ADMIN AS EMPLOYEE
        // -------------------------
        btnMarkMyAttendance.setOnClickListener {
            startActivity(Intent(this, AdminMarkAttendanceActivity::class.java))
        }

        btnViewMyAttendance.setOnClickListener {
            startActivity(Intent(this, ViewAttendanceActivity::class.java))
        }

        // -------------------------
        // LOGOUT
        // -------------------------
        btnLogout.setOnClickListener {
            getSharedPreferences("auth", MODE_PRIVATE).edit().clear().apply()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
