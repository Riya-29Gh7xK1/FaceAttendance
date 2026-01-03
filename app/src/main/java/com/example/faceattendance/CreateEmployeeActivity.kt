package com.example.faceattendance

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.faceattendance.network.CreateEmployeeRequest
import com.example.faceattendance.network.CreateEmployeeResponse
import com.example.faceattendance.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CreateEmployeeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_employee)

        val etEmpId = findViewById<EditText>(R.id.etEmployeeId)
        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etDept = findViewById<EditText>(R.id.etDepartment)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnCreate = findViewById<Button>(R.id.btnCreateEmployee)

        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val token = prefs.getString("token", null)

        btnCreate.setOnClickListener {

            if (token == null) {
                Toast.makeText(this, "Login expired. Please login again.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val request = CreateEmployeeRequest(
                etEmpId.text.toString().trim(),
                etName.text.toString().trim(),
                etEmail.text.toString().trim(),
                etPhone.text.toString().trim(),
                etDept.text.toString().trim(),
                etUsername.text.toString().trim(),
                etPassword.text.toString().trim()
            )

            RetrofitClient.apiService
                .createEmployee("Bearer $token", request)
                .enqueue(object : Callback<CreateEmployeeResponse> {
                    override fun onResponse(
                        call: Call<CreateEmployeeResponse>,
                        response: Response<CreateEmployeeResponse>
                    ) {
                        if (response.isSuccessful) {
                            Toast.makeText(
                                this@CreateEmployeeActivity,
                                response.body()?.message ?: "Employee created successfully",
                                Toast.LENGTH_LONG
                            ).show()
                            finish()
                        } else if (response.code() == 401 || response.code() == 403) {
                            Toast.makeText(
                                this@CreateEmployeeActivity,
                                "Session expired or not authorized. Please login again.",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                this@CreateEmployeeActivity,
                                "Failed: ${response.errorBody()?.string()}",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                    }

                    override fun onFailure(call: Call<CreateEmployeeResponse>, t: Throwable) {
                        Toast.makeText(
                            this@CreateEmployeeActivity,
                            "Network error: ${t.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
        }
    }
}
