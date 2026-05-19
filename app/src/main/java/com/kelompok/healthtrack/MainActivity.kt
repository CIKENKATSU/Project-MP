package com.kelompok.healthtrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kelompok.healthtrack.ui.navigation.AppNavigation
import com.kelompok.healthtrack.ui.theme.HealthTrackTheme
import com.kelompok.healthtrack.utils.TokenManager
import com.kelompok.healthtrack.viewmodel.AuthViewModel
import com.kelompok.healthtrack.viewmodel.DashboardViewModel
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val tokenManager = remember { TokenManager(context) }
            
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModelFactory(tokenManager)
            )
            val dashboardViewModel: DashboardViewModel = viewModel(
                factory = DashboardViewModelFactory(tokenManager)
            )

            HealthTrackTheme {
                AppNavigation(authViewModel, dashboardViewModel)
            }
        }
    }
}

class AuthViewModelFactory(private val tokenManager: TokenManager) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AuthViewModel(tokenManager) as T
    }
}

class DashboardViewModelFactory(private val tokenManager: TokenManager) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DashboardViewModel(tokenManager) as T
    }
}
