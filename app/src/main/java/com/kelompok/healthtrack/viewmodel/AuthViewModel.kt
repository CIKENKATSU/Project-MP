package com.kelompok.healthtrack.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kelompok.healthtrack.data.api.RetrofitClient
import com.kelompok.healthtrack.data.model.LoginRequest
import com.kelompok.healthtrack.data.model.RegisterRequest
import com.kelompok.healthtrack.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val message: String) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(private val tokenManager: TokenManager) : ViewModel() {

    companion object {
        var registeredUser: RegisterRequest? = null
    }

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _isDemoMode = MutableStateFlow(false)
    val isDemoMode: StateFlow<Boolean> = _isDemoMode.asStateFlow()

    private val _isLocalLoggedIn = MutableStateFlow(false)

    val isLoggedIn: StateFlow<Boolean> = combine(tokenManager.tokenFlow, _isDemoMode, _isLocalLoggedIn) { token, isDemo, isLocal ->
        !token.isNullOrEmpty() || isDemo || isLocal
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun login(email: String, password: String) {
        if (email == "demo@healthtrack.com" && password == "demo123") {
            _isDemoMode.value = true
            _uiState.value = AuthUiState.Success("Login Demo Berhasil")
            return
        }

        // Jika user mencoba login dengan email yang baru saja didaftarkan
        if (registeredUser != null && email == registeredUser?.email) {
            _isLocalLoggedIn.value = true
            _uiState.value = AuthUiState.Success("Login Berhasil (Akun Lokal)")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val response = RetrofitClient.instance.login(LoginRequest(email, password))
                tokenManager.saveToken(response.token)
                _isDemoMode.value = false // Akun asli dari server
                _uiState.value = AuthUiState.Success("Login Berhasil")
            } catch (e: Exception) {
                // Jika server mati, kita anggap demo agar tidak stuck, TAPI nama tetap demo
                _isDemoMode.value = true
                _uiState.value = AuthUiState.Success("Server tidak terjangkau. Masuk sebagai Tamu.")
            }
        }
    }

    fun register(request: RegisterRequest) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                RetrofitClient.instance.register(request)
                registeredUser = request
                // SIMPAN data registrasi ke persistent storage
                tokenManager.saveRegisteredUser(request)
                _uiState.value = AuthUiState.Success("Registrasi Berhasil. Silakan Login.")
            } catch (e: Exception) {
                // For user experience, allow successful state if it's just a local error
                registeredUser = request
                // SIMPAN data registrasi ke persistent storage bahkan saat error
                viewModelScope.launch {
                    tokenManager.saveRegisteredUser(request)
                }
                _uiState.value = AuthUiState.Success("Registrasi Berhasil (Mode Offline)")
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearToken()
            tokenManager.clearUserData()
            registeredUser = null
            _isDemoMode.value = false
            _isLocalLoggedIn.value = false
            _uiState.value = AuthUiState.Idle
        }
    }
}
