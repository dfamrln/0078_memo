package com.example.memo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.memo.route.DestinasiDetail
import com.example.memo.route.DestinasiEdit
import com.example.memo.route.DestinasiEntry
import com.example.memo.route.DestinasiHome
import com.example.memo.route.DestinasiKeamanan
import com.example.memo.route.DestinasiLabel
import com.example.memo.route.DestinasiLogin
import com.example.memo.route.DestinasiRegister
import com.example.memo.view.DetailCatatanScreen
import com.example.memo.view.EditCatatanScreen
import com.example.memo.view.EntryCatatanScreen
import com.example.memo.view.HomeScreen
import com.example.memo.view.KeamananScreen
import com.example.memo.view.LabelScreen
import com.example.memo.view.LoginScreen
import com.example.memo.view.RegisterScreen
import com.example.memo.viewmodel.PenyediaViewModel
import com.example.memo.viewmodel.SesiViewModel
import com.example.memo.viewmodel.StatusSesi

@Composable
fun MemoApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier,
    // Hidup selama Activity, memantau apakah sesi masih tersimpan.
    sesiViewModel: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSesi by sesiViewModel.statusSesi.collectAsStateWithLifecycle()

    Surface(modifier = modifier.fillMaxSize()) {
        if (statusSesi == StatusSesi.Memeriksa) {
            // REQ-AUTH-9: sesi tersimpan sedang dicek ke server.
            Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            HostNavigasi(
                navController = navController,
                statusSesi = statusSesi,
                onLogout = sesiViewModel::logout
            )
        }
    }
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    statusSesi: StatusSesi,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Halaman awal ditentukan sekali dari sesi yang tersimpan.
    val startDestination = rememberSaveable {
        if (statusSesi == StatusSesi.Masuk) DestinasiHome.route else DestinasiLogin.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                navigateToRegister = {
                    navController.navigate(DestinasiRegister.route) { launchSingleTop = true }
                }
            )
        }
        composable(DestinasiRegister.route) {
            RegisterScreen(
                navigateBack = { navController.popBackStack(DestinasiLogin.route, inclusive = false) }
            )
        }
        composable(DestinasiHome.route) { backStackEntry ->
            // Id label yang dikirim balik oleh halaman Label (REQ-LBL-7)
            val labelTerpilih by backStackEntry.savedStateHandle
                .getStateFlow<Int?>(DestinasiLabel.hasilFilterLabel, null)
                .collectAsState()
            HomeScreen(
                navigateToItemEntry = {
                    navController.navigate(DestinasiEntry.route) { launchSingleTop = true }
                },
                navigateToItemDetail = {
                    navController.navigate("${DestinasiDetail.route}/$it") { launchSingleTop = true }
                },
                navigateToLabel = {
                    navController.navigate(DestinasiLabel.route) { launchSingleTop = true }
                },
                navigateToKeamanan = {
                    navController.navigate(DestinasiKeamanan.route) { launchSingleTop = true }
                },
                onLogout = onLogout,
                labelDariHalamanLabel = labelTerpilih,
                onLabelDariHalamanLabelDipakai = {
                    backStackEntry.savedStateHandle[DestinasiLabel.hasilFilterLabel] = null
                }
            )
        }
        composable(DestinasiKeamanan.route) {
            KeamananScreen(
                navigateBack = { navController.popBackStack(DestinasiKeamanan.route, inclusive = true) }
            )
        }
        composable(DestinasiLabel.route) {
            LabelScreen(
                navigateBack = { navController.popBackStack(DestinasiLabel.route, inclusive = true) },
                onLabelDipilih = { idLabel ->
                    navController.previousBackStackEntry?.savedStateHandle
                        ?.set(DestinasiLabel.hasilFilterLabel, idLabel)
                    navController.popBackStack(DestinasiLabel.route, inclusive = true)
                }
            )
        }
        composable(DestinasiEntry.route) {
            EntryCatatanScreen(
                // popBackStack dengan nama route aman walaupun terpanggil dua kali.
                navigateBack = { navController.popBackStack(DestinasiEntry.route, inclusive = true) }
            )
        }
        composable(
            DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            DetailCatatanScreen(
                navigateToEditItem = {
                    navController.navigate("${DestinasiEdit.route}/$it") { launchSingleTop = true }
                },
                navigateBack = { navController.popBackStack(DestinasiHome.route, inclusive = false) }
            )
        }
        composable(
            DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) {
                type = NavType.IntType
            })
        ) {
            EditCatatanScreen(
                navigateBack = {
                    navController.popBackStack(DestinasiEdit.routeWithArgs, inclusive = true)
                }
            )
        }
    }

    // Satu tempat untuk berpindah saat login, logout, atau refresh token gagal (REQ-OTO-2).
    LaunchedEffect(statusSesi) {
        val route = navController.currentDestination?.route
        val diHalamanAuth = route == DestinasiLogin.route || route == DestinasiRegister.route
        val tujuan = when {
            statusSesi == StatusSesi.Masuk && diHalamanAuth -> DestinasiHome.route
            statusSesi == StatusSesi.Keluar && !diHalamanAuth -> DestinasiLogin.route
            else -> null
        }
        if (tujuan != null) {
            navController.navigate(tujuan) {
                // Hapus semua halaman sebelumnya agar tombol Back tidak kembali ke halaman lama.
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
}
