package com.elgen.rakshak.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.elgen.rakshak.data.models.AdminReimbursementItem
import com.elgen.rakshak.data.models.AdminKpis
import com.elgen.rakshak.data.models.ReimbursementStatus
import com.elgen.rakshak.data.models.AdminDashboard
import com.elgen.rakshak.ui.components.EmptyState
import com.elgen.rakshak.ui.components.LoadingOverlay
import com.elgen.rakshak.ui.components.SectionHeader
import com.elgen.rakshak.ui.components.StatusBadge
import com.elgen.rakshak.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminDashboardViewModel = hiltViewModel(),
    onLogout: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.loggedOut) {
        if (uiState.loggedOut) onLogout()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Dashboard",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ElgenOnNavy,
                        )
                    },
                    actions = {
                        IconButton(onClick = viewModel::logout) {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = "Logout",
                                tint = ElgenOnNavy,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ElgenNavy,
                        titleContentColor = ElgenOnNavy,
                        actionIconContentColor = ElgenOnNavy,
                    ),
                )
            },
            containerColor = ElgenBackground,
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    AdminGreetingCard(
                        name = uiState.adminName,
                        roles = uiState.adminRoles,
                    )
                }

                if (uiState.dashboard != null) {
                    val kpis = uiState.dashboard!!.kpis

                    item {
                        SectionHeader(title = "Overview")
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AdminKpiCard(
                                    label = "Total Carpenters",
                                    value = kpis.totalCarpenters.toString(),
                                    icon = Icons.Default.People,
                                    modifier = Modifier.weight(1f),
                                )
                                AdminKpiCard(
                                    label = "Active Carpenters",
                                    value = kpis.activeCarpenters.toString(),
                                    icon = Icons.Default.VerifiedUser,
                                    iconTint = ElgenSuccess,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AdminKpiCard(
                                    label = "Pending Approvals",
                                    value = kpis.pendingApprovals.toString(),
                                    icon = Icons.Default.PendingActions,
                                    iconTint = if (kpis.pendingApprovals > 0) ElgenAmber else ElgenNavy,
                                    modifier = Modifier.weight(1f),
                                )
                                AdminKpiCard(
                                    label = "Pending Reimb.",
                                    value = kpis.pendingReimbursements.toString(),
                                    icon = Icons.Default.AccountBalanceWallet,
                                    iconTint = if (kpis.pendingReimbursements > 0) ElgenAmber else ElgenNavy,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                AdminKpiCard(
                                    label = "Scans Today",
                                    value = kpis.totalScansToday.toString(),
                                    icon = Icons.Default.QrCodeScanner,
                                    modifier = Modifier.weight(1f),
                                )
                                AdminKpiCard(
                                    label = "Points Issued",
                                    value = kpis.totalPointsIssued.toString(),
                                    icon = Icons.Default.Star,
                                    iconTint = ElgenAmber,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    item {
                        SectionHeader(title = "Recent Reimbursements")
                    }

                    val recentReimbs = uiState.dashboard!!.recentReimbursements
                    if (recentReimbs.isEmpty()) {
                        item {
                            EmptyState(
                                icon = Icons.Default.AccountBalanceWallet,
                                title = "No reimbursements",
                                subtitle = "No recent reimbursements to display",
                            )
                        }
                    } else {
                        items(recentReimbs.take(5)) { item ->
                            RecentReimbursementRow(item = item)
                        }
                    }
                }

                if (uiState.error != null) {
                    item {
                        Text(
                            text = uiState.error!!,
                            color = ElgenError,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                }
            }
        }

        LoadingOverlay(isLoading = uiState.isLoading)
    }
}

@Preview(showBackground = true)
@Composable
fun AdminDashboardScreenPreview() {
    // This preview is limited because AdminDashboardScreen requires a ViewModel.
    // In a real scenario, one would usually hoist the state to a stateless composable
    // for better preview support, but here we provide a basic wrapper.
    Surface(color = ElgenBackground) {
        // Note: AdminDashboardScreen(onLogout = {}) cannot be easily previewed
        // because of the hiltViewModel() dependency.
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminGreetingCardPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        AdminGreetingCard(
            name = "Jane Smith",
            roles = listOf("SUPER_ADMIN", "REGIONAL_MANAGER")
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RoleChipPreview() {
    Box(
        modifier = Modifier
            .background(ElgenNavy)
            .padding(16.dp)
    ) {
        RoleChip(role = "SUPER_ADMIN")
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminKpiCardPreview() {
    Row(modifier = Modifier.padding(16.dp)) {
        AdminKpiCard(
            label = "Total Carpenters",
            value = "1,250",
            icon = Icons.Default.People,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RecentReimbursementRowPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        RecentReimbursementRow(
            item = AdminReimbursementItem(
                id = "1",
                carpenterId = "c1",
                carpenterName = "John Doe",
                carpenterMobile = "9876543210",
                pointsRequested = 500,
                inrValue = 500.0,
                status = ReimbursementStatus.PENDING,
                createdAt = "2023-10-27T10:00:00Z",
                adminNote = null,
                transactionId = null
            )
        )
    }
}
@Composable
private fun AdminGreetingCard(name: String, roles: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenNavy),
        elevation = CardDefaults.cardElevation(4.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Admin Panel",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ElgenOnNavy,
            )
            if (name.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Welcome, $name",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElgenOnNavy.copy(alpha = 0.8f),
                )
            }
            if (roles.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    roles.forEach { role ->
                        RoleChip(role = role)
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleChip(role: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ElgenOnNavy.copy(alpha = 0.15f),
    ) {
        Text(
            text = role.replace("_", " ").lowercase()
                .replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            color = ElgenOnNavy,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color = ElgenNavy,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenSurface),
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ElgenOnBackground,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = ElgenSubText,
            )
        }
    }
}

@Composable
private fun RecentReimbursementRow(item: AdminReimbursementItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenSurface),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.carpenterName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ElgenOnBackground,
                )
                Text(
                    text = "${item.pointsRequested} pts → ₹${"%.0f".format(item.inrValue)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElgenAmber,
                )
                Text(
                    text = item.createdAt.take(10),
                    style = MaterialTheme.typography.bodySmall,
                    color = ElgenSubText,
                )
            }
            StatusBadge(status = item.status)
        }
    }
}
