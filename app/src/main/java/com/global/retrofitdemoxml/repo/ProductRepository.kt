package com.global.retrofitdemoxml.repo

import com.global.retrofitdemoxml.apiservice.ApiService
import com.global.retrofitdemoxml.client.RetrofitClient
import com.global.retrofitdemoxml.model.Product
import com.global.retrofitdemoxml.response.ProductResponse

class ProductRepository(val apiService: ApiService) {

    suspend fun getProducts(limit: Int, skip: Int): ProductResponse {
        return apiService.getProducts(limit, skip)
    }

    suspend fun getProductbyID(id: Int): Product {
        return apiService.getProductDetails(id)

    }
}