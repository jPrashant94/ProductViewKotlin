package com.global.retrofitdemoxml

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.remember
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import com.global.retrofitdemoxml.adapter.ProductItemAdapter
import com.global.retrofitdemoxml.client.RetrofitClient
import com.global.retrofitdemoxml.databinding.ActivityMainBinding
import com.global.retrofitdemoxml.repo.ProductRepository
import com.global.retrofitdemoxml.state.ProductUiState
import com.global.retrofitdemoxml.viewmodel.ProductViewModel
import com.global.retrofitdemoxml.viewmodel.ProductViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ProductViewModel by viewModels {
        ProductViewModelFactory(RetrofitClient.api)
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var productAdapter: ProductItemAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        productAdapter = ProductItemAdapter({product ->
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra("ID", product.id)
            }
            startActivity(intent)
        })
        recyclerView = binding.recyclerView
        recyclerView.adapter = productAdapter

        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->

                    handleUIState(state)
                }
            }
            viewModel.uiState.collect { state ->

            }
        }


    }

    private fun handleUIState(state: ProductUiState) {
        binding.loadingView.root.isVisible = state is ProductUiState.Loading
        binding.errorView.root.isVisible = state is ProductUiState.Error
        binding.recyclerView.isVisible = state is ProductUiState.Success
        when (state) {

            is ProductUiState.Success -> {
                productAdapter.submitList(state.products)
            }

            is ProductUiState.Error -> {
                binding.errorView.txtError.text = (state as ProductUiState.Error).message
            }

            else -> Unit
        }
    }
}
