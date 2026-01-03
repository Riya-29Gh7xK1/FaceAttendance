package com.example.faceattendance

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.content.Intent
import com.example.faceattendance.network.RetrofitClient
import com.example.faceattendance.network.EmployeeResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EmployeeDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employee_dashboard)

        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val tvEmployeeId = findViewById<TextView>(R.id.tvEmployeeId)
        val btnLogout = findViewById<Button>(R.id.btnLogout)


        val btnMarkAttendance = findViewById<Button>(R.id.btnMarkAttendance)
        val btnViewAttendance = findViewById<Button>(R.id.btnViewAttendance)
        val btnViewProfile = findViewById<Button>(R.id.btnViewProfile)

        // 🔹 Read token
        val token = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("token", null)

        if (token == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        // 🔹 Call backend
        RetrofitClient.apiService
            .getEmployeeProfile("Bearer $token")
            .enqueue(object : Callback<EmployeeResponse> {

                override fun onResponse(
                    call: Call<EmployeeResponse>,
                    response: Response<EmployeeResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val employee = response.body()!!

                        tvWelcome.text = "Welcome, ${employee.username}"
                        tvEmployeeId.text = "Employee ID: ${employee.employee_id}"



                        if (response.code() == 401) {
                            // Token expired or invalid
                            val prefs = getSharedPreferences("auth", MODE_PRIVATE)
                            prefs.edit().clear().apply()

                            startActivity(Intent(this@EmployeeDashboardActivity, MainActivity::class.java))
                            finish()
                            return
                        }


                    }
                }

                override fun onFailure(call: Call<EmployeeResponse>, t: Throwable) {
                    Toast.makeText(
                        this@EmployeeDashboardActivity,
                        "Failed to load profile",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })

        // Buttons (unchanged)
        btnMarkAttendance.setOnClickListener {
            startActivity(Intent(this, MarkAttendanceActivity::class.java))
        }

        btnViewAttendance.setOnClickListener {
            val intent = Intent(
                this@EmployeeDashboardActivity,
                ViewAttendanceActivity::class.java
            )
            startActivity(intent)
        }

        btnViewProfile.setOnClickListener {
            Toast.makeText(this, "View Profile clicked", Toast.LENGTH_SHORT).show()
        }
        btnLogout.setOnClickListener {

            // 🔐 Clear saved JWT/session
            val prefs = getSharedPreferences("auth", MODE_PRIVATE)
            prefs.edit().clear().apply()

            // 🚪 Go back to Login
            val intent = Intent(this, MainActivity::class.java)
            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
        }


    }
}
