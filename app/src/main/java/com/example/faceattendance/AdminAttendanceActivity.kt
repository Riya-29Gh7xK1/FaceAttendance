package com.example.faceattendance

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.faceattendance.network.AdminAttendanceItem
import com.example.faceattendance.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminAttendanceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_attendance)

        val recycler = findViewById<RecyclerView>(R.id.recyclerAttendance)
        recycler.layoutManager = LinearLayoutManager(this)

        val token = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("token", null)

        RetrofitClient.apiService
            .getAdminAttendance("Bearer $token")
            .enqueue(object : Callback<List<AdminAttendanceItem>> {
                override fun onResponse(
                    call: Call<List<AdminAttendanceItem>>,
                    response: Response<List<AdminAttendanceItem>>
                ) {
                    if (response.isSuccessful) {
                        recycler.adapter = AdminAttendanceAdapter(response.body()!!)
                    }
                }

                override fun onFailure(call: Call<List<AdminAttendanceItem>>, t: Throwable) {
                    Toast.makeText(this@AdminAttendanceActivity, "Error loading attendance", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
