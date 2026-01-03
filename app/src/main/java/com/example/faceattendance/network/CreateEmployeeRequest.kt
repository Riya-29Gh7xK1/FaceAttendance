package com.example.faceattendance.network

data class CreateEmployeeRequest(
    val employee_id: String,
    val name: String,
    val email: String,
    val phone: String,
    val department: String,
    val username: String,
    val password: String
)