package com.example.faceattendance

import AttendanceResponse
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.example.faceattendance.network.AttendanceRequest
import com.example.faceattendance.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminMarkAttendanceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_mark_attendance)

        val previewView = findViewById<PreviewView>(R.id.previewView)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val progressBar = findViewById<ProgressBar>(R.id.progressScan)
        val txtStatus = findViewById<TextView>(R.id.txtScanStatus)

        btnBack.setOnClickListener { finish() }

        startCamera(previewView)
        simulateFaceScan(progressBar, txtStatus)
    }

    // Fake scan animation
    private fun simulateFaceScan(progressBar: ProgressBar, txtStatus: TextView) {
        val handler = Handler(Looper.getMainLooper())
        var progress = 0

        handler.post(object : Runnable {
            override fun run() {
                if (progress <= 100) {
                    progressBar.progress = progress
                    txtStatus.text = "Scanning face... $progress%"
                    progress += 5
                    handler.postDelayed(this, 120)
                } else {
                    txtStatus.text = "Face detected ✔"
                    markAdminAttendance()
                }
            }
        })
    }

    // Camera preview
    private fun startCamera(previewView: PreviewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                val cameraSelector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    // Call ADMIN attendance API
    private fun markAdminAttendance() {

        val token = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("token", null)

        if (token == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val calendar = java.util.Calendar.getInstance()
        val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
        val punchType = if (hour < 14) "IN" else "OUT"

        val request = AttendanceRequest(type = punchType)

        RetrofitClient.apiService
            .markAttendance("Bearer $token", request)
            .enqueue(object : Callback<AttendanceResponse> {

                override fun onResponse(
                    call: Call<AttendanceResponse>,
                    response: Response<AttendanceResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {

                        val data = response.body()!!

                        val intent = Intent(
                            this@AdminMarkAttendanceActivity,
                            AttendanceSuccessActivity::class.java
                        )
                        intent.putExtra("date", data.date)
                        intent.putExtra("time", data.time)
                        val status = data.final_status ?: data.first_half ?: "UNKNOWN"
                        intent.putExtra("status", status)


                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)

                    } else {
                        Toast.makeText(
                            this@AdminMarkAttendanceActivity,
                            "Attendance already marked today",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<AttendanceResponse>, t: Throwable) {
                    Toast.makeText(
                        this@AdminMarkAttendanceActivity,
                        "Network error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}
