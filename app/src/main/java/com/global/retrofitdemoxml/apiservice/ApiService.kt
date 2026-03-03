package com.global.retrofitdemoxml.apiservice

import com.global.retrofitdemoxml.login.model.LoginRequest
import com.global.retrofitdemoxml.login.model.LoginResponse
import com.global.retrofitdemoxml.model.Product
import com.global.retrofitdemoxml.response.ProductResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("products")
    suspend fun getProducts(@Query("limit") limit: Int, @Query("skip") skip: Int): ProductResponse

    @GET("products/{id}")
    suspend fun getProductDetails(@Path("id") id: Int): Product

}