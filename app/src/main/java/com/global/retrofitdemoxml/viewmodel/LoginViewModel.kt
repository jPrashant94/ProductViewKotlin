package com.global.retrofitdemoxml.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.global.retrofitdemoxml.login.repo.AuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException


sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    data class Success(val token: String) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}



class LoginViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()


    fun login(username: String, password: String) {
        if (username.isEmpty() || password.isEmpty()) {
            _uiState.value = LoginUiState.Error("Fields cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                val response = repository.login(username, password)

                response.onSuccess { data ->
                    val receivedToken = data.token
                    if (!receivedToken.isNullOrEmpty()) {
                        _uiState.value = LoginUiState.Success(receivedToken)
                    } else {
                        _uiState.value = LoginUiState.Error("Server did not provide a valid session token.")
                    }
                }.onFailure { error ->
                    _uiState.value = LoginUiState.Error(error.message ?: "Login Failed")
                    Log.e("LOGIN_ERROR", "Reason: ", error)
                }


            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error("Invalid Credentials")
                println("LOGIN_ERROR==="+e.message)
            }
        }
    }


}

class AuthViewModelFactory(private val repository: AuthRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}