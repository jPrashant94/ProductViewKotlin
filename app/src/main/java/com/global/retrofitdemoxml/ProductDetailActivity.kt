package com.global.retrofitdemoxml

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.global.retrofitdemoxml.client.RetrofitClient
import com.global.retrofitdemoxml.databinding.ActivityProductdetailBinding
import com.global.retrofitdemoxml.model.Product
import com.global.retrofitdemoxml.state.DetailUIState
import com.global.retrofitdemoxml.state.ProductUiState
import com.global.retrofitdemoxml.viewmodel.ProductDetailViewModel
import com.global.retrofitdemoxml.viewmodel.ProductViewModelFactory
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

class ProductDetailActivity : ComponentActivity() {

    lateinit var binding: ActivityProductdetailBinding
    private val viewModel: ProductDetailViewModel by viewModels {
        ProductViewModelFactory(RetrofitClient.api)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityProductdetailBinding.inflate(layoutInflater)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Apply the insets as padding to the view
            // This pushes your UI down from the status bar and up from the nav bar
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom)

            windowInsets
        }
        setContentView(binding.root)
        val productId = intent.getIntExtra("ID", -1)
        if (productId != -1) {
            viewModel.fetchProductDetail(productId)
            observeViewModel()
        } else {
            finish() // Nothing to show
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.progressCircular.isVisible = state is DetailUIState.Loading

                    when (state) {
                        is DetailUIState.Success -> showDetails(state.product)
                        is DetailUIState.Error -> showError(state.message)
                        else -> Unit
                    }
                }
            }
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this@ProductDetailActivity, message ?: "Error", Toast.LENGTH_LONG).show()
    }

    private fun showDetails(product: Product) {

        binding.txtTitle.text = product.title
        binding.txtDesc.text = product.description
        binding.txtPrice.text = product.price.toString()
        binding.txtRating.text = product.rating.toString()
        Glide.with(this).load(product.thumbnail).into(binding.imgView)
    }

}