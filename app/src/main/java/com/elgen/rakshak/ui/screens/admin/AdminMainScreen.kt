package com.elgen.rakshak.ui.screens.admin

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.elgen.rakshak.ui.theme.*

private data class AdminNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val adminNavItems = listOf(
    AdminNavItem("dashboard", "Dashboard", Icons.Filled.Dashboard),
    AdminNavItem("approvals", "Approvals", Icons.Filled.FactCheck),
    AdminNavItem("reimbursements", "Reimbursements", Icons.Filled.AccountBalanceWallet),
)

@Composable
fun AdminMainScreen(onLogout: () -> Unit) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = ElgenSurface,
                tonalElevation = 8.dp,
                modifier = Modifier.shadow(8.dp),
            ) {
                adminNavItems.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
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
        },
        containerColor = ElgenBackground,
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding),
        ) {
            composable("dashboard") {
                AdminDashboardScreen(onLogout = onLogout)
            }
            composable("approvals") {
                AdminChangeRequestsScreen()
            }
            composable("reimbursements") {
                AdminReimbursementsScreen()
            }
        }
    }
}
