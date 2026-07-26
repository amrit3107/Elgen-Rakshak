package com.elgen.rakshak.ui.screens.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.elgen.rakshak.ui.navigation.AppViewModel
import com.elgen.rakshak.ui.screens.home.HomeScreen
import com.elgen.rakshak.ui.screens.home.HomeViewModel
import com.elgen.rakshak.ui.screens.profile.ProfileScreen
import com.elgen.rakshak.ui.screens.scan.ScanScreen
import com.elgen.rakshak.ui.screens.scanhistory.ScanHistoryScreen
import com.elgen.rakshak.ui.theme.*

data class MainNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val mainNavItems = listOf(
    MainNavItem("home", "Home", Icons.Filled.Home, Icons.Filled.Home),
    MainNavItem("scan", "Scan", Icons.Filled.QrCodeScanner, Icons.Filled.QrCodeScanner),
    MainNavItem("history", "History", Icons.Filled.History, Icons.Filled.History),
    MainNavItem("profile", "Profile", Icons.Filled.Person, Icons.Filled.Person),
)

private val mainNavRoutes = mainNavItems.map { it.route }.toSet()

@Composable
fun MainScreen(onLogout: () -> Unit, onNavigateToBankSetup: () -> Unit = {}) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val appViewModel: AppViewModel = hiltViewModel()
    val deepLinkRoute by appViewModel.deepLinkRoute.collectAsState()
    LaunchedEffect(deepLinkRoute) {
        val route = deepLinkRoute ?: return@LaunchedEffect
        when (route) {
            "profile" -> navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
            else -> navController.navigate(route) { launchSingleTop = true }
        }
        appViewModel.clearDeepLink()
    }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible = currentDestination?.route in mainNavRoutes,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            ) {
                ElgenBottomNavBar(
                    items = mainNavItems,
                    currentRoute = currentDestination?.route,
                    onItemSelected = { item ->
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
        containerColor = ElgenBackground,
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("home") {
                val viewModel: HomeViewModel = hiltViewModel()
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToScan = { navController.navigate("scan") },
                    onNavigateToHistory = { navController.navigate("history") },
                    onNavigateToWallet = { navController.navigate("wallet") },
                    onNavigateToReimbursements = { navController.navigate("reimbursement") },
                    onNavigateToNotifications = { navController.navigate("notifications") },
                )
            }
            composable("scan") {
                ScanScreen()
            }
            composable("history") {
                ScanHistoryScreen()
            }
            composable("profile") {
                ProfileScreen(
                    onLogout = onLogout,
                    onNavigateToBankSetup = onNavigateToBankSetup,
                    onNavigateToNotifications = { navController.navigate("notifications") },
                )
            }
            composable("wallet") {
                com.elgen.rakshak.ui.screens.wallet.WalletScreen(
                    onNavigateToReimbursement = { navController.navigate("reimbursement") },
                )
            }
            composable("reimbursement") {
                com.elgen.rakshak.ui.screens.reimbursement.ReimbursementScreen(
                    onRequestRaised = {
                        navController.popBackStack("home", inclusive = false)
                    },
                )
            }
            composable("notifications") {
                com.elgen.rakshak.ui.screens.notifications.NotificationsScreen(
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

@Composable
fun ElgenBottomNavBar(
    items: List<MainNavItem>,
    currentRoute: String?,
    onItemSelected: (MainNavItem) -> Unit,
) {
    NavigationBar(
        containerColor = ElgenSurface,
        tonalElevation = 8.dp,
        modifier = Modifier.shadow(8.dp),
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onItemSelected(item) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp),
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.basicMarquee(),
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ElgenNavy,
                    selectedTextColor = ElgenNavy,
                    unselectedIconColor = ElgenSubText,
                    unselectedTextColor = ElgenSubText,
                    indicatorColor = ElgenNavyContainer,
                ),
            )
        }
    }
}
