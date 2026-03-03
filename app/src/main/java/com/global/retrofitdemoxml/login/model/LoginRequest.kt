package com.global.retrofitdemoxml.login.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val username: String,
    val password: String,
    val expiresInMins: Int = 60 // Optional: DummyJSON allows setting expiry
)

// The data we get back from the server
data class LoginResponse(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val gender: String,
    val image: String,
    @SerializedName("accessToken")
    val token: String? // This is the crucial part for session management
)