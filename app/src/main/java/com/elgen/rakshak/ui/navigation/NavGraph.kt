package com.elgen.rakshak.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.elgen.rakshak.ui.screens.auth.AuthViewModel
import com.elgen.rakshak.ui.screens.auth.BankSetupScreen
import com.elgen.rakshak.ui.screens.auth.LoginScreen
import com.elgen.rakshak.ui.screens.auth.OtpVerificationScreen
import com.elgen.rakshak.ui.screens.auth.RegistrationScreen
import com.elgen.rakshak.ui.screens.main.MainScreen
import com.elgen.rakshak.ui.screens.splash.SplashScreen

@Composable
fun ElgenNavGraph(navController: NavHostController) {
    val appViewModel: AppViewModel = hiltViewModel()

    LaunchedEffect(Unit) {
        appViewModel.carpenterLogoutEvent.collect {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToMain = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToBankSetup = {
                    navController.navigate(Screen.BankSetup.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Login.route) {
            val viewModel: AuthViewModel = hiltViewModel()
            LoginScreen(
                viewModel = viewModel,
                onNavigateToOtp = { mobile ->
                    navController.navigate("${Screen.OtpVerify.route}?mobile=$mobile")
                },
            )
        }

        composable("${Screen.OtpVerify.route}?mobile={mobile}") { backStack ->
            val mobile = backStack.arguments?.getString("mobile") ?: ""
            val loginEntry = remember(backStack) {
                navController.getBackStackEntry(Screen.Login.route)
            }
            val viewModel: AuthViewModel = hiltViewModel(loginEntry)
            OtpVerificationScreen(
                mobile = mobile,
                viewModel = viewModel,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route) {
                        popUpTo(Screen.Login.route)
                    }
                },
                onNavigateToMain = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToBankSetup = {
                    navController.navigate(Screen.BankSetup.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(Screen.Register.route) { backStack ->
            val loginEntry = remember(backStack) {
                navController.getBackStackEntry(Screen.Login.route)
            }
            val viewModel: AuthViewModel = hiltViewModel(loginEntry)
            RegistrationScreen(
                viewModel = viewModel,
                onNavigateToBankSetup = {
                    navController.navigate(Screen.BankSetup.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(Screen.BankSetup.route) {
            // Login entry is already popped at this point — fresh ViewModel is correct
            val viewModel: AuthViewModel = hiltViewModel()
            BankSetupScreen(
                viewModel = viewModel,
                onNavigateToMain = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.BankSetup.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Main.route) {
            MainScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                },
                onNavigateToBankSetup = {
                    navController.navigate(Screen.BankSetup.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                },
            )
        }
    }
}
