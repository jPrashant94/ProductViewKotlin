package com.global.retrofitdemoxml.state

import com.global.retrofitdemoxml.model.Product

sealed class DetailUIState {
    object Loading : DetailUIState()
    data class Success(val product: Product) : DetailUIState()
    data class Error(val message: String) : DetailUIState()
}