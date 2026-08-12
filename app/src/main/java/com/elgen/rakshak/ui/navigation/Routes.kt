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
    object Main : Screen("main")
    object Home : Screen("main/home")
    object Scan : Screen("main/scan")
    object ScanHistory : Screen("main/scan-history")
    object Profile : Screen("main/profile")
    object Wallet : Screen("main/wallet")
    object Reimbursement : Screen("main/reimbursement")
}
