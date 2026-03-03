package com.global.retrofitdemoxml.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.global.retrofitdemoxml.apiservice.ApiService
import com.global.retrofitdemoxml.repo.ProductRepository
import com.global.retrofitdemoxml.state.ProductUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class ProductViewModel(val repository: ProductRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductUiState>(ProductUiState.Loading)

    val uiState: MutableStateFlow<ProductUiState> = _uiState

    init {
        fetchProducts()
    }

    private fun fetchProducts() {

        viewModelScope.launch {
            _uiState.value = ProductUiState.Loading
            try {
                val products = repository.getProducts(20, 0)
                _uiState.value = ProductUiState.Success(products.products )
                println("PRODUCTS=" +products.total)
            } catch (e: Exception) {
                _uiState.value = ProductUiState.Error(e.message ?: "Loading Error")
                println("PRODUCTS="+e.message )
            }
        }
    }

}

class ProductViewModelFactory(private val apiService: ApiService) : ViewModelProvider.Factory {
    private val repository = ProductRepository(apiService)
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(ProductViewModel::class.java) ->
                ProductViewModel(repository) as T
            modelClass.isAssignableFrom(ProductDetailViewModel::class.java) ->
                ProductDetailViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
