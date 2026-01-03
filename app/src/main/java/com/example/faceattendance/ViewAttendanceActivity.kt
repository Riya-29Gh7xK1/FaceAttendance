package com.example.faceattendance

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.faceattendance.network.AttendanceItem
import com.example.faceattendance.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ViewAttendanceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_attendance)

        val recyclerView = findViewById<RecyclerView>(R.id.rvAttendance)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val token = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("token", null)

        if (token == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        RetrofitClient.apiService
            .getMyAttendance("Bearer $token")
            .enqueue(object : Callback<List<AttendanceItem>> {

                override fun onResponse(
                    call: Call<List<AttendanceItem>>,
                    response: Response<List<AttendanceItem>>
                ) {
                    if (response.isSuccessful && response.body() != null) {

                        // 🔍 DEBUG TOAST — ADD THIS EXACTLY HERE
                        Toast.makeText(
                            this@ViewAttendanceActivity,
                            "Records: ${response.body()!!.size}",
                            Toast.LENGTH_SHORT
                        ).show()

                        val adapter = AttendanceAdapter(response.body()!!)
                        recyclerView.adapter = adapter   // 🔴 THIS LINE IS CRITICAL

                    } else {
                        Toast.makeText(
                            this@ViewAttendanceActivity,
                            "No attendance found",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<List<AttendanceItem>>, t: Throwable) {
                    Toast.makeText(
                        this@ViewAttendanceActivity,
                        "Failed to load attendance",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}
