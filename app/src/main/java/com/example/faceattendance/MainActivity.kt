package com.example.faceattendance


import android.widget.TextView
import androidx.core.content.ContextCompat
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.example.faceattendance.network.RetrofitClient
import com.example.faceattendance.network.LoginRequest
import com.example.faceattendance.network.LoginResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.util.Log



class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val token = prefs.getString("token", null)
        val role = prefs.getString("role", null)

        if (token != null && role != null) {
            if (role == "employee") {
                startActivity(Intent(this, EmployeeDashboardActivity::class.java))
            } else if (role == "admin") {
                startActivity(Intent(this, AdminDashboardActivity::class.java))
            }

            finish()
            return
        }


        var selectedRole = "employee"

        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        val tvEmployee = findViewById<TextView>(R.id.tvEmployee)
        val tvAdmin = findViewById<TextView>(R.id.tvAdmin)

        // Default selection: Employee
        tvEmployee.setBackgroundResource(R.drawable.toggle_selected)
        tvEmployee.setTextColor(ContextCompat.getColor(this, R.color.blue))
        tvAdmin.background = null
        tvAdmin.setTextColor(ContextCompat.getColor(this, R.color.gray))


        tvEmployee.setOnClickListener {
            selectedRole = "employee"
            tvEmployee.setBackgroundResource(R.drawable.toggle_selected)
            tvEmployee.setTextColor(ContextCompat.getColor(this, R.color.blue))

            tvAdmin.background = null
            tvAdmin.setTextColor(ContextCompat.getColor(this, R.color.gray))
        }

        tvAdmin.setOnClickListener {
            selectedRole = "admin"
            tvAdmin.setBackgroundResource(R.drawable.toggle_selected)
            tvAdmin.setTextColor(ContextCompat.getColor(this, R.color.blue))

            tvEmployee.background = null
            tvEmployee.setTextColor(ContextCompat.getColor(this, R.color.gray))
        }

        btnLogin.setOnClickListener {

            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Enter username and password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = LoginRequest(username, password)
            Log.d("LOGIN_DEBUG", "Username=$username Password=$password")

            RetrofitClient.apiService.login(request)
                .enqueue(object : Callback<LoginResponse> {

                    override fun onResponse(
                        call: Call<LoginResponse>,
                        response: Response<LoginResponse>
                    ) {
                        if (response.isSuccessful && response.body() != null) {

                            val loginResponse = response.body()!!

                            // 🔐 Save token + role
                            val prefs = getSharedPreferences("auth", MODE_PRIVATE)
                            prefs.edit()
                                .putString("token", loginResponse.token)
                                .putString("role", loginResponse.role)
                                .putString("username", loginResponse.username)
                                .apply()

                            Toast.makeText(
                                this@MainActivity,
                                "Login successful",
                                Toast.LENGTH_SHORT
                            ).show()

                            // 🚀 ROLE BASED NAVIGATION
                            if (loginResponse.role == "employee") {

                                startActivity(
                                    Intent(
                                        this@MainActivity,
                                        EmployeeDashboardActivity::class.java
                                    )
                                )

                            } else if (loginResponse.role == "admin") {

                                startActivity(
                                    Intent(
                                        this@MainActivity,
                                        AdminDashboardActivity::class.java
                                    )
                                )
                            }


                            // ✅ CLOSE LOGIN SCREEN
                            finish()

                        } else {
                            Toast.makeText(
                                this@MainActivity,
                                "Invalid credentials",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                        Log.e("LOGIN_ERROR", t.message ?: "Unknown error")
                        Toast.makeText(
                            this@MainActivity,
                            "Network error: ${t.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                })
        }



    }
}
