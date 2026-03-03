package com.global.retrofitdemoxml.login.repo

import com.global.retrofitdemoxml.apiservice.ApiService
import com.global.retrofitdemoxml.login.model.LoginRequest
import com.global.retrofitdemoxml.login.model.LoginResponse

class AuthRepository(private val apiService: ApiService) {
    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return try {
            val request = LoginRequest(username = username, password = password)
            val response = apiService.login(request)
            Result.success(response)
        } catch (e: Exception) {
            // You can log errors here or handle specific HTTP codes
            Result.failure(e)
        }
    }
}