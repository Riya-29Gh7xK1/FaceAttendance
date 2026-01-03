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

class MarkAttendanceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mark_attendance)

        val previewView = findViewById<PreviewView>(R.id.previewView)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val progressBar = findViewById<ProgressBar>(R.id.progressScan)
        val txtStatus = findViewById<TextView>(R.id.txtScanStatus)

        btnBack.setOnClickListener {
            finish()
        }

        startCamera(previewView)
        simulateFaceScan(progressBar, txtStatus)
    }

    private fun simulateFaceScan(
        progressBar: ProgressBar,
        txtStatus: TextView
    ) {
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
                    markAttendance()
                }
            }
        })
    }

    private fun startCamera(previewView: PreviewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build()
                preview.setSurfaceProvider(previewView.surfaceProvider)

                // Try FRONT camera first, fallback to BACK
                val cameraSelector = try {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } catch (e: Exception) {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview
                )

            } catch (e: Exception) {
                // Emulator has no camera → just show fake UI
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun markAttendance() {

        val calendar = java.util.Calendar.getInstance()
        val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)

// Before 2 PM → IN, After 2 PM → OUT
        val punchType = if (hour < 14) "IN" else "OUT"

        val token = getSharedPreferences("auth", MODE_PRIVATE)
            .getString("token", null)

        if (token == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val request = AttendanceRequest(
            type = punchType
        )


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
                            this@MarkAttendanceActivity,
                            AttendanceSuccessActivity::class.java
                        )

                        intent.putExtra("date", data.date)
                        intent.putExtra("time", data.time)
                        val status = data.final_status ?: data.first_half ?: "UNKNOWN"
                        intent.putExtra("status", status)

                        startActivity(intent)

                        // DO NOT finish immediately — allow success screen to open
                        finish()

                    } else {
                        Toast.makeText(
                            this@MarkAttendanceActivity,
                            "Attendance already marked today",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<AttendanceResponse>, t: Throwable) {
                    Toast.makeText(
                        this@MarkAttendanceActivity,
                        "Network error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}
