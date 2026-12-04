package com.example.ucp2pam_0221.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam_0221.TernakApplication
import com.example.ucp2pam_0221.view.DetailHewanScreen
import com.example.ucp2pam_0221.view.EditHewanScreen
import com.example.ucp2pam_0221.view.EntryHewanScreen
import com.example.ucp2pam_0221.view.HomeScreen
import com.example.ucp2pam_0221.view.LoginScreen
import com.example.ucp2pam_0221.view.RegisterScreen

@Composable
fun PetaNavigasi(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val sessionManager = remember(context) {
        (context.applicationContext as TernakApplication).container.sessionManager
    }
    val session by sessionManager.session.collectAsState()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val startDestination = remember {
        if (sessionManager.getToken().isNullOrBlank()) DestinasiLogin.route else DestinasiHome.route
    }

    // Proteksi route: jika session hilang/expired, paksa kembali ke layar Login
    LaunchedEffect(session.isLoggedIn, currentRoute) {
        val isPublicRoute = currentRoute == DestinasiLogin.route || currentRoute == DestinasiRegister.route
        if (!session.isLoggedIn && currentRoute != null && !isPublicRoute) {
            navController.navigate(DestinasiLogin.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiHome.route) { entry ->
            val needRefresh by entry.savedStateHandle
                .getStateFlow("refresh_hewan", false)
                .collectAsState()

            HomeScreen(
                needRefresh = needRefresh,
                onRefreshConsumed = { entry.savedStateHandle["refresh_hewan"] = false },
                onNavigateToEntry = {
                    navController.navigate(DestinasiEntry.route)
                },
                onNavigateToDetail = { hewanId ->
                    navController.navigate("${DestinasiDetail.route}/$hewanId")
                },
                onNavigateToEdit = { hewanId ->
                    navController.navigate("${DestinasiEdit.route}/$hewanId")
                }
            )
        }

        composable(DestinasiEntry.route) {
            EntryHewanScreen(
                onNavigateBack = { navController.popBackStack() },
                onSavedSuccess = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_hewan", true)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.hewanIdArg) {
                type = NavType.IntType
            })
        ) { entry ->
            val needRefresh by entry.savedStateHandle
                .getStateFlow("refresh_detail", false)
                .collectAsState()

            DetailHewanScreen(
                needRefresh = needRefresh,
                onRefreshConsumed = { entry.savedStateHandle["refresh_detail"] = false },
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { hewanId ->
                    navController.navigate("${DestinasiEdit.route}/$hewanId")
                },
                onDeletedSuccess = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_hewan", true)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.hewanIdArg) {
                type = NavType.IntType
            })
        ) {
            EditHewanScreen(
                onNavigateBack = { navController.popBackStack() },
                onSavedSuccess = {
                    navController.previousBackStackEntry?.savedStateHandle?.set("refresh_detail", true)
                    navController.getBackStackEntry(DestinasiHome.route)
                        .savedStateHandle["refresh_hewan"] = true
                    navController.popBackStack()
                }
            )
        }
    }
}
