package com.global.retrofitdemoxml.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.global.retrofitdemoxml.apiservice.ApiService
import com.global.retrofitdemoxml.client.RetrofitClient
import com.global.retrofitdemoxml.model.Product
import com.global.retrofitdemoxml.repo.ProductPagingSource
import com.global.retrofitdemoxml.repo.ProductRepository
import com.global.retrofitdemoxml.state.ProductUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed class UiEvent {
    object Logout : UiEvent()
}
class ProductViewModel(val repository: ProductRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ProductUiState>(ProductUiState.Loading)

    val uiState: MutableStateFlow<ProductUiState> = _uiState

    private val _events = MutableSharedFlow<UiEvent>()
    val events = _events.asSharedFlow()



    val productListFlow: Flow<PagingData<Product>> = Pager(
        config = PagingConfig(
            pageSize = 20,
            prefetchDistance = 2, // Starts loading next page when 2 items from bottom
            enablePlaceholders = false
        ),
        pagingSourceFactory = { ProductPagingSource(RetrofitClient.api) }
    ).flow.cachedIn(viewModelScope) // Crucial: Keeps data alive during rotation


    // Example: When an API returns 401 Unauthorized
    fun handleApiError(e: Exception) {
        if (e is HttpException && e.code() == 401) {
            viewModelScope.launch {
                _events.emit(UiEvent.Logout)
            }
        }
    }

//    init {
//        fetchProducts()
//    }


    // FOR NORMAL
//    private fun fetchProducts() {
//
//        viewModelScope.launch {
//            _uiState.value = ProductUiState.Loading
//            try {
//                val products = repository.getProducts(20, 0)
//                _uiState.value = ProductUiState.Success(products.products )
//                println("PRODUCTS=" +products.total)
//            } catch (e: Exception) {
//                _uiState.value = ProductUiState.Error(e.message ?: "Loading Error")
//                println("PRODUCTS="+e.message )
//            }
//        }
//    }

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
