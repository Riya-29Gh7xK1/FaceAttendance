package com.example.faceattendance.network

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    @SerializedName("access_token")
    val token: String,
    val role: String,
    val username: String
)
