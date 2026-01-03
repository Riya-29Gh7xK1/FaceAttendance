package com.example.faceattendance.network

import AttendanceResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path




interface ApiService {

    @POST("login")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    @GET("employee/me")
    fun getEmployeeProfile(
        @Header("Authorization") token: String
    ): Call<EmployeeResponse>

    @POST("attendance/mark")
    fun markAttendance(
        @Header("Authorization") token: String,
        @Body request: AttendanceRequest
    ): Call<AttendanceResponse>

    @GET("attendance/my")
    fun getMyAttendance(
        @Header("Authorization") token: String
    ): Call<List<AttendanceItem>>

    @POST("admin/create-employee")
    fun createEmployee(
        @Header("Authorization") token: String,
        @Body request: CreateEmployeeRequest
    ): Call<CreateEmployeeResponse>

    @GET("admin/employees")
    fun getAllEmployees(
        @Header("Authorization") token: String
    ): Call<List<EmployeeResponse>>

    @GET("admin/employee/{id}/attendance")
    fun getEmployeeAttendance(
        @Header("Authorization") token: String,
        @Path("id") empId: String
    ): Call<List<AttendanceItem>>

    @GET("attendance/admin")
    fun getAdminAttendance(
        @Header("Authorization") token: String
    ): Call<List<AdminAttendanceItem>>

}
