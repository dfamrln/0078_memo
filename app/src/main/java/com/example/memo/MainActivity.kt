package com.example.memo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.memo.navigation.Screen
import com.example.memo.screen.auth.AuthViewModel
import com.example.memo.screen.auth.LoginScreen
import com.example.memo.screen.auth.RegisterScreen
import com.example.memo.screen.catatan.CatatanListScreen
import com.example.memo.screen.catatan.CatatanViewModel
import com.example.memo.ui.theme.MemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MemoTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    MemoNavHost()
                }
            }
        }
    }
}

/** Pindah ke halaman Login dan hapus seluruh riwayat navigasi (REQ-OTO-2). */
private fun NavHostController.goToLogin() {
    navigate(Screen.Login.route) {
        popUpTo(graph.id) { inclusive = true }
    }
}

private fun NavHostController.goToHome() {
    navigate(Screen.CatatanList.route) {
        popUpTo(graph.id) { inclusive = true }
    }
}

@Composable
private fun MemoNavHost() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)

    // REQ-AUTH-7: refresh token gagal -> kembali ke Login
    LaunchedEffect(Unit) {
        authViewModel.sessionExpired.collect { navController.goToLogin() }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // REQ-AUTH-9: cek sesi tersimpan sebelum memilih halaman awal
        composable(Screen.Splash.route) {
            val session by authViewModel.session.collectAsStateWithLifecycle()
            LaunchedEffect(Unit) { authViewModel.checkSession() }
            LaunchedEffect(session) {
                when (session) {
                    true -> navController.goToHome()
                    false -> navController.goToLogin()
                    null -> Unit
                }
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = { navController.goToHome() },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }
        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateBackToLogin = { navController.popBackStack() }
            )
        }
        composable(Screen.CatatanList.route) {
            val catatanViewModel: CatatanViewModel = viewModel(factory = CatatanViewModel.Factory)
            CatatanListScreen(
                viewModel = catatanViewModel,
                onTambahCatatan = { /* Form catatan dikerjakan pada tahap berikutnya (REQ-CAT-1) */ },
                onLogout = { authViewModel.logout { navController.goToLogin() } }
            )
        }
    }
}
