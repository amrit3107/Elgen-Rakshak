package com.elgen.rakshak.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.elgen.rakshak.ui.screens.admin.AdminAuthViewModel
import com.elgen.rakshak.ui.screens.admin.AdminMainScreen
import com.elgen.rakshak.ui.screens.auth.AdminLoginScreen
import com.elgen.rakshak.ui.screens.auth.AuthViewModel
import com.elgen.rakshak.ui.screens.auth.BankSetupScreen
import com.elgen.rakshak.ui.screens.auth.LoginScreen
import com.elgen.rakshak.ui.screens.auth.OtpVerificationScreen
import com.elgen.rakshak.ui.screens.auth.RegistrationScreen
import com.elgen.rakshak.ui.screens.main.MainScreen
import com.elgen.rakshak.ui.screens.splash.SplashScreen

@Composable
fun ElgenNavGraph(navController: NavHostController) {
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
            // Root AuthViewModel — OTP and Register screens share this same instance
            val viewModel: AuthViewModel = hiltViewModel()
            LoginScreen(
                viewModel = viewModel,
                onNavigateToOtp = { mobile ->
                    navController.navigate("${Screen.OtpVerify.route}?mobile=$mobile")
                },
                onNavigateToAdminLogin = {
                    navController.navigate(Screen.AdminLogin.route)
                },
            )
        }

        composable(Screen.AdminLogin.route) {
            val viewModel: AdminAuthViewModel = hiltViewModel()
            AdminLoginScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onLoginSuccess = {
                    navController.navigate(Screen.AdminMain.route) {
                        popUpTo(Screen.Login.route)
                    }
                },
            )
        }

        composable(Screen.AdminMain.route) {
            AdminMainScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.AdminMain.route) { inclusive = true }
                    }
                },
            )
        }

        composable("${Screen.OtpVerify.route}?mobile={mobile}") { backStack ->
            val mobile = backStack.arguments?.getString("mobile") ?: ""
            // Scope to Login entry so mobile/otpSent state is already populated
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
            // Same ViewModel instance as Login/OTP — mobile and form state are shared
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
