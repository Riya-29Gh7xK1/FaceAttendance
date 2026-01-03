package com.example.faceattendance

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.faceattendance.network.EmployeeResponse
import com.example.faceattendance.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminViewEmployeesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_employees)

        val recyclerView = findViewById<RecyclerView>(R.id.rvEmployees)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val token = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("token", null)

        if (token == null) {
            Toast.makeText(this, "Session expired. Login again.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        RetrofitClient.apiService
            .getAllEmployees("Bearer $token")
            .enqueue(object : Callback<List<EmployeeResponse>> {

                override fun onResponse(
                    call: Call<List<EmployeeResponse>>,
                    response: Response<List<EmployeeResponse>>
                ) {
                    if (response.isSuccessful && response.body() != null) {

                        val employees = response.body()!!

                        recyclerView.adapter = EmployeeAdapter(employees) { emp ->

                            val intent = Intent(
                                this@AdminViewEmployeesActivity,
                                AdminEmployeeAttendanceActivity::class.java
                            )
                            intent.putExtra("employee_id", emp.employee_id)
                            intent.putExtra("name", emp.name)

                            startActivity(intent)
                        }

                    } else {
                        Toast.makeText(
                            this@AdminViewEmployeesActivity,
                            "Failed: ${response.code()}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<List<EmployeeResponse>>, t: Throwable) {
                    Toast.makeText(
                        this@AdminViewEmployeesActivity,
                        "Network error: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}
