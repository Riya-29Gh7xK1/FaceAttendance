package com.example.faceattendance

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.faceattendance.network.AttendanceItem
import com.example.faceattendance.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminEmployeeAttendanceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_employee_attendance)

        val tvName = findViewById<TextView>(R.id.tvName)   // ✅ fixed
        val recyclerView = findViewById<RecyclerView>(R.id.rvAttendance)

        recyclerView.layoutManager = LinearLayoutManager(this)

        val empId = intent.getStringExtra("employee_id")
        val name = intent.getStringExtra("name")

        tvName.text = "Attendance for $name"

        val token = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("token", null)

        if (token == null || empId == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        RetrofitClient.apiService
            .getEmployeeAttendance("Bearer $token", empId)
            .enqueue(object : Callback<List<AttendanceItem>> {

                override fun onResponse(
                    call: Call<List<AttendanceItem>>,
                    response: Response<List<AttendanceItem>>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        recyclerView.adapter = AttendanceAdapter(response.body()!!)
                    } else {
                        Toast.makeText(
                            this@AdminEmployeeAttendanceActivity,
                            "Failed: ${response.code()}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<List<AttendanceItem>>, t: Throwable) {
                    Toast.makeText(
                        this@AdminEmployeeAttendanceActivity,
                        "Network error: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}
