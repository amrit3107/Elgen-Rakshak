package com.elgen.rakshak.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Otp : Screen("otp/{phone}") {
        fun createRoute(phone: String) = "otp/$phone"
    }
    object SignUp : Screen("signup/{phone}") {
        fun createRoute(phone: String) = "signup/$phone"
    }
    object Main : Screen("main")
}

sealed class BottomTab(val route: String) {
    object Home : BottomTab("tab_home")
    object Scan : BottomTab("tab_scan")
    object Profile : BottomTab("tab_profile")
}
