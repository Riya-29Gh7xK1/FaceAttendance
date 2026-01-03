package com.example.faceattendance.network

data class AdminAttendanceItem(
    val employee_id: String,
    val name: String,
    val department: String,
    val in_time: String?,
    val out_time: String?,
    val first_half: String,
    val second_half: String,
    val final_status: String
)
