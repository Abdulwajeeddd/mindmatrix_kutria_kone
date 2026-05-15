package com.kutirakone.core.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kutirakone.core.ui.components.OfflineBanner
import com.kutirakone.core.util.NetworkMonitor
import com.kutirakone.feature.auth.*
import com.kutirakone.feature.home.HomeScreen
import com.kutirakone.feature.ideas.IdeasScreen
import com.kutirakone.feature.map.MapScreen
import com.kutirakone.feature.swap.SwapDetailScreen
import com.kutirakone.feature.swap.SwapListScreen
import com.kutirakone.feature.upload.UploadScreen
import com.kutirakone.feature.notifications.NotificationScreen
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current.applicationContext

    // Resolve NetworkMonitor via Hilt entry point
    val networkMonitor = remember {
        EntryPointAccessors.fromApplication(
            context,
            NetworkMonitorEntryPoint::class.java
        ).networkMonitor()
    }
    val isOnline by networkMonitor.isOnline.collectAsState(initial = true)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavRoutes = listOf(Screen.Home.route, Screen.Map.route, Screen.Ideas.route, Screen.SwapList.route)
    val showBottomNav = currentRoute in bottomNavRoutes

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomNav) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Screen.Home.route,
                        onClick = { navController.navigate(Screen.Home.route) { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Screen.Map.route,
                        onClick = { navController.navigate(Screen.Map.route) { launchSingleTop = true } },
                        icon = { Icon(imageVector = Icons.Filled.Map, contentDescription = "Map") },
                        label = { Text("Map") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Screen.Ideas.route,
                        onClick = { navController.navigate(Screen.Ideas.route) { launchSingleTop = true } },
                        icon = { Icon(imageVector = Icons.Filled.Lightbulb, contentDescription = "Ideas") },
                        label = { Text("Ideas") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Screen.SwapList.route,
                        onClick = { navController.navigate(Screen.SwapList.route) { launchSingleTop = true } },
                        icon = { Icon(imageVector = Icons.Filled.SwapHoriz, contentDescription = "Swaps") },
                        label = { Text("Swaps") }
                    )
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OfflineBanner(isOffline = !isOnline)
            NavGraph(navController = navController, snackbarHostState = snackbarHostState)
        }
    }
}

@Composable
fun NavGraph(navController: NavHostController, snackbarHostState: SnackbarHostState) {
    NavHost(navController = navController, startDestination = Screen.PhoneEntry.route) {

        composable(Screen.PhoneEntry.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            val context = LocalContext.current as? ComponentActivity ?: return@composable
            LaunchedEffect(uiState) {
                when (val s = uiState) {
                    is AuthUiState.OtpSent -> {
                        navController.navigate(Screen.OtpVerify.createRoute(s.phoneNumber, s.verificationId))
                        viewModel.resetState()
                    }
                    is AuthUiState.Authenticated -> {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.PhoneEntry.route) { inclusive = true }
                        }
                    }
                    else -> {}
                }
            }
            PhoneEntryScreen(
                uiState = uiState,
                onSendOtp = { phone -> viewModel.sendOtp(phone, context) },
                onGoogleSignIn = { token -> viewModel.signInWithGoogle(token) },
                onEmailSignIn = { email, password -> viewModel.signInWithEmail(email, password) },
                onEmailRegister = { email, password -> viewModel.registerWithEmail(email, password) }
            )
        }

        composable(Screen.OtpVerify.route) { back ->
            val phone = back.arguments?.getString("phoneNumber") ?: ""
            val verificationId = back.arguments?.getString("verificationId") ?: ""
            val viewModel: AuthViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()
            val context = LocalContext.current as? ComponentActivity ?: return@composable
            LaunchedEffect(uiState) {
                if (uiState is AuthUiState.Authenticated) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.PhoneEntry.route) { inclusive = true }
                    }
                }
            }
            OtpVerifyScreen(
                phoneNumber = phone,
                uiState = uiState,
                onVerifyOtp = { code -> viewModel.verifyOtp(verificationId, code) },
                onResendOtp = { viewModel.sendOtp(phone, context) }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                snackbarHostState = snackbarHostState,
                onNavigateToUpload = { navController.navigate(Screen.Upload.route) },
                onNavigateToMap = { navController.navigate(Screen.Map.route) },
                onNavigateToNotifications = { navController.navigate(Screen.Notifications.route) },
                onNavigateToDetail = { /* TODO: listing detail */ }
            )
        }

        composable(Screen.Map.route) {
            MapScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Upload.route) {
            UploadScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Ideas.route) {
            IdeasScreen(snackbarHostState = snackbarHostState)
        }

        composable(Screen.SwapList.route) {
            SwapListScreen(
                onNavigateToDetail = { swapId ->
                    navController.navigate(Screen.SwapDetail.createRoute(swapId))
                }
            )
        }

        composable(Screen.SwapDetail.route) { back ->
            val swapId = back.arguments?.getString("swapId") ?: ""
            SwapDetailScreen(swapId = swapId, onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Notifications.route) {
            NotificationScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
