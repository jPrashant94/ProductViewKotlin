package com.global.retrofitdemoxml.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.global.retrofitdemoxml.repo.ProductRepository
import com.global.retrofitdemoxml.state.DetailUIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class ProductDetailViewModel(private val repository: ProductRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUIState>(DetailUIState.Loading)

    val uiState: MutableStateFlow<DetailUIState> = _uiState


    fun fetchProductDetail(id: Int) {
        if (_uiState.value is DetailUIState.Success) return
        viewModelScope.launch {
            _uiState.value = DetailUIState.Loading
            try {
                val product = repository.getProductbyID(id)
                _uiState.value = DetailUIState.Success(product)
            } catch (e: Exception) {
                _uiState.value = DetailUIState.Error(e.message ?: "Loading Error")
            }
        }

    }

}