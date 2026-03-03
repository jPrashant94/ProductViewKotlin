package com.global.retrofitdemoxml

import android.content.Intent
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
import com.global.retrofitdemoxml.client.RetrofitClient
import com.global.retrofitdemoxml.databinding.ActivityLoginBinding
import com.global.retrofitdemoxml.login.repo.AuthRepository
import com.global.retrofitdemoxml.login.session.SessionManager
import com.global.retrofitdemoxml.viewmodel.AuthViewModelFactory
import com.global.retrofitdemoxml.viewmodel.LoginUiState
import com.global.retrofitdemoxml.viewmodel.LoginViewModel
import kotlinx.coroutines.launch

class LoginActivity : ComponentActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    // Manual Factory because no Hilt
    private val viewModel: LoginViewModel by viewModels {
        AuthViewModelFactory(AuthRepository(RetrofitClient.api))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)

//        // 1. AUTO-LOGIN CHECK: If token exists, skip login
//        if (sessionManager.getAuthToken() != null) {
//            startActivity(Intent(this, MainActivity::class.java))
//            finish()
//        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Apply the insets as padding to the view
            // This pushes your UI down from the status bar and up from the nav bar
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom)

            windowInsets
        }
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            viewModel.login(
                binding.etUsername.text.toString(),
                binding.etPassword.text.toString()
            )
        }

        observeState()
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when(state) {
                        is LoginUiState.Loading -> showLoading(true)
                        is LoginUiState.Success -> {
                            sessionManager.saveAuthToken(state.token)
                            startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                            finish()
                        }
                        is LoginUiState.Error -> {
                            showLoading(false)
                            Toast.makeText(this@LoginActivity, state.message, Toast.LENGTH_SHORT).show()
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    // Helper to control UI visibility
    private fun showLoading(isLoading: Boolean) {
        binding.loginProgress.isVisible = isLoading
        binding.btnLogin.isEnabled = !isLoading // Disable button while loading
        binding.etUsername.isEnabled = !isLoading
        binding.etPassword.isEnabled = !isLoading
    }
}