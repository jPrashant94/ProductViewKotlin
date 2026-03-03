package com.global.retrofitdemoxml.response

import com.global.retrofitdemoxml.model.Product

data class ProductResponse(val products: List<Product> = emptyList(), val total: Int, val skip: Int, val limit: Int)

