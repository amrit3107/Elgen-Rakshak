package com.elgen.rakshak.ui.navigation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
import com.elgen.rakshak.ui.theme.ElgenAmber
import com.elgen.rakshak.ui.theme.ElgenError
import com.elgen.rakshak.ui.theme.ElgenNavy
import com.elgen.rakshak.ui.theme.ElgenSurface

@Composable
fun ElgenNavGraph(navController: NavHostController) {
    val appViewModel: AppViewModel = hiltViewModel()
    val context = LocalContext.current
    val updateState by appViewModel.updateState.collectAsState()

    LaunchedEffect(Unit) {
        appViewModel.carpenterLogoutEvent.collect {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    when (updateState.severity) {
        UpdateSeverity.FORCE -> ForceUpdateDialog(onUpdateClick = { openPlayStore(context) })
        UpdateSeverity.FLEXIBLE -> FlexibleUpdateDialog(
            onUpdateClick = { openPlayStore(context) },
            onDismiss = appViewModel::dismissFlexibleUpdate,
        )
        UpdateSeverity.NONE -> Unit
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

@Composable
private fun ForceUpdateDialog(onUpdateClick: () -> Unit) {
    AlertDialog(
        // Non-cancelable: there is no way to dismiss this without updating.
        onDismissRequest = {},
        icon = { Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = ElgenError) },
        title = { Text("Update Required", fontWeight = FontWeight.Bold) },
        text = { Text("A new version of Elgen Rakshak is required to continue using the app. Please update to proceed.") },
        confirmButton = {
            Button(
                onClick = onUpdateClick,
                colors = ButtonDefaults.buttonColors(containerColor = ElgenNavy),
            ) {
                Text("Update Now", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = ElgenSurface,
    )
}

@Composable
private fun FlexibleUpdateDialog(onUpdateClick: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = ElgenAmber) },
        title = { Text("Update Available", fontWeight = FontWeight.Bold) },
        text = { Text("A new version of Elgen Rakshak is available with the latest improvements and fixes.") },
        confirmButton = {
            Button(
                onClick = onUpdateClick,
                colors = ButtonDefaults.buttonColors(containerColor = ElgenAmber),
            ) {
                Text("Update Now", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Later") }
        },
        containerColor = ElgenSurface,
    )
}

private fun openPlayStore(context: Context) {
    val packageName = context.packageName
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
    } catch (e: ActivityNotFoundException) {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")),
        )
    }
}
