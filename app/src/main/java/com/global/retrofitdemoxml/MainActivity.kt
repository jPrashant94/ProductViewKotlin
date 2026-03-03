package com.global.retrofitdemoxml

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.LoadState
import androidx.recyclerview.widget.RecyclerView
import com.global.retrofitdemoxml.adapter.ProductPagingAdapter
import com.global.retrofitdemoxml.client.RetrofitClient
import com.global.retrofitdemoxml.databinding.ActivityMainBinding
import com.global.retrofitdemoxml.login.session.SessionManager
import com.global.retrofitdemoxml.utility.NetworkMonitor
import com.global.retrofitdemoxml.viewmodel.ProductViewModel
import com.global.retrofitdemoxml.viewmodel.ProductViewModelFactory
import com.global.retrofitdemoxml.viewmodel.UiEvent
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ProductViewModel by viewModels {
        ProductViewModelFactory(RetrofitClient.api)
    }
    private lateinit var sessionManager: SessionManager
    private lateinit var recyclerView: RecyclerView

    //    private lateinit var productAdapter: ProductItemAdapter
    private lateinit var productAdapter: ProductPagingAdapter
    private lateinit var networkMonitor: NetworkMonitor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Apply the insets as padding to the view
            // This pushes your UI down from the status bar and up from the nav bar
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom)

            windowInsets
        }
        setContentView(binding.root)

        networkMonitor = NetworkMonitor(this)
        sessionManager = SessionManager(this)

        // Example: If you have a logout button in your layout
        binding.btnLogout.setOnClickListener {
            performLogout()
        }
        setupUI()
        observeData()
        observeNetwork()
        observeEvents()
    }

    private fun observeEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    when (event) {
                        is UiEvent.Logout -> {
                            Toast.makeText(this@MainActivity, "Session Expired", Toast.LENGTH_SHORT).show()
                            performLogout() // The function we wrote earlier
                        }
                    }
                }
            }
        }

    }

    private fun performLogout() {
        // 1. Clear the encrypted session data
        sessionManager.logout()

        // 2. Navigate to LoginActivity and clear the Task Stack
        // This is CRITICAL for security. It prevents the user from
        // pressing the back button to see the product list again.
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(intent)

        // 3. Close the current activity
        finish()
    }

    private fun observeData() {
        // 1. Collect Data
        lifecycleScope.launch {

            repeatOnLifecycle(Lifecycle.State.STARTED) {
//                viewModel.uiState.collect { state ->
//
//                    handleUIState(state)
//                }

                viewModel.productListFlow.collectLatest { pagingData ->
                    productAdapter.submitData(pagingData)
                }
            }

        }

        // 2. Handle Loading States (Progress bars)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                productAdapter.loadStateFlow.collect { loadState ->
                    // 1. Check if we are currently loading the very first page
                    val isInitialLoading = loadState.source.refresh is LoadState.Loading
                    // 2. Check if the initial load failed
                    val isError = loadState.source.refresh is LoadState.Error
                    // 3. Check if we have successfully loaded data (Not loading and no error)
                    // We also check if the adapter actually has items
                    val isSuccess =
                        loadState.source.refresh is LoadState.NotLoading && productAdapter.itemCount > 0
                    // Update Visibility
                    binding.loadingView.root.isVisible = isInitialLoading
                    binding.errorView.root.isVisible = isError
                    binding.recyclerView.isVisible = isSuccess

                    // Optional: Handle the error message text
                    if (isError) {
                        val error = (loadState.source.refresh as LoadState.Error).error
                        binding.errorView.txtError.text = error.localizedMessage ?: "Unknown Error"
                    }
                }
            }
        }

    }

    private fun setupUI() {
        productAdapter = ProductPagingAdapter({ product ->
            val intent = Intent(this, ProductDetailActivity::class.java).apply {
                putExtra("ID", product.id)
            }
            startActivity(intent)
        })
        recyclerView = binding.recyclerView
        recyclerView.adapter = productAdapter


        // Retry button click
        binding.errorView.btnRetry.setOnClickListener {
            productAdapter.retry()
        }

    }

    private fun observeNetwork() {
        // Auto-retry when internet comes back
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                networkMonitor.isConnected.collect { isConnected ->
                    if (isConnected && productAdapter.itemCount == 0) {
                        productAdapter.retry()
                    }
                    // Optional: Show a "No Connection" Banner if !isConnected
                }
            }
        }
    }

//    private fun handleUIState(state: ProductUiState) {
//        binding.loadingView.root.isVisible = state is ProductUiState.Loading
//        binding.errorView.root.isVisible = state is ProductUiState.Error
//        binding.recyclerView.isVisible = state is ProductUiState.Success
//        when (state) {
//
//            is ProductUiState.Success -> {
//                productAdapter.submitList(state.products)
//            }
//
//            is ProductUiState.Error -> {
//                binding.errorView.txtError.text = (state as ProductUiState.Error).message
//            }
//
//            else -> Unit
//        }
//    }
}
