package com.elgen.rakshak.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("auth/login")
    object OtpVerify : Screen("auth/otp")
    object Register : Screen("auth/register")
    object BankSetup : Screen("auth/bank-setup")
    object AdminLogin : Screen("auth/admin-login")
    object AdminMain : Screen("admin/main")
    object Main : Screen("main")
    object Home : Screen("main/home")
    object Scan : Screen("main/scan")
    object ScanHistory : Screen("main/scan-history")
    object Profile : Screen("main/profile")
    object Wallet : Screen("main/wallet")
    object Reimbursement : Screen("main/reimbursement")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector,
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Home", Icons.Filled.Home),
    BottomNavItem(Screen.Scan, "Scan", Icons.Filled.QrCodeScanner),
    BottomNavItem(Screen.ScanHistory, "History", Icons.Filled.History),
    BottomNavItem(Screen.Profile, "Profile", Icons.Filled.Person),
)
