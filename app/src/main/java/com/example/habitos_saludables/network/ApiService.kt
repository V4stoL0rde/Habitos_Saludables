package com.example.habitos_saludables.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("/register")
    suspend fun registerUser(@Body request: RegisterRequest): Response<UserResponse>

    @POST("/login")
    suspend fun loginUser(@Body request: LoginRequest): Response<UserResponse>
}