package com.elgen.rakshak.ui.screens.wallet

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.elgen.rakshak.data.models.WalletCredit
import com.elgen.rakshak.ui.components.*
import com.elgen.rakshak.ui.theme.*

@Composable
fun WalletScreen(
    onNavigateToReimbursement: () -> Unit,
    viewModel: WalletViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            ElgenTopBar(title = "Wallet", walletPoints = uiState.wallet?.totalPoints ?: 0)
        },
        containerColor = ElgenBackground,
        bottomBar = {
            if ((uiState.wallet?.totalPoints ?: 0) >= uiState.minReimbursementPoints) {
                Box(modifier = Modifier.padding(16.dp)) {
                    GradientButton(
                        text = "Raise Reimbursement",
                        onClick = onNavigateToReimbursement,
                        modifier = Modifier.fillMaxWidth(),
                        gradient = Brush.horizontalGradient(listOf(ElgenAmber, ElgenAmberLight)),
                    )
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 16.dp),
        ) {
            item {
                // Points summary hero card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(ElgenNavy, ElgenNavyLight)))
                        .padding(24.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Available Balance",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${uiState.wallet?.totalPoints ?: 0}",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                        Text(
                            text = "points",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.7f),
                        )
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.15f),
                        ) {
                            Text(
                                text = "≈ ₹${"%.2f".format(uiState.wallet?.inrEquivalent ?: 0.0)} INR",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            if (uiState.error != null) {
                item {
                    ErrorBanner(
                        message = uiState.error!!,
                        onRetry = viewModel::retry,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }

            item {
                // Date filter row
                DateFilterRow(
                    selectedFilter = uiState.selectedFilter,
                    onFilterSelected = viewModel::onFilterSelected,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(12.dp))
            }

            item {
                if (uiState.filteredTotal > 0) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = ElgenAmberContainer),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.DateRange, null, tint = ElgenAmber, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Earned in selected period: ",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElgenSubText,
                            )
                            Text(
                                text = "${uiState.filteredTotal} pts",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ElgenAmber,
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            item {
                SectionHeader(
                    title = "Credit History",
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(8.dp))
            }

            if (uiState.isLoading) {
                items(6) { WalletCreditItemSkeleton() }
            } else if (uiState.credits.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Default.AccountBalanceWallet,
                        title = "No Transactions",
                        subtitle = "Your point credits will appear here after scanning QR codes.",
                        modifier = Modifier.padding(top = 24.dp),
                    )
                }
            } else {
                items(uiState.credits, key = { it.id }) { credit ->
                    WalletCreditItem(credit = credit)
                }
            }
        }
    }
}

@Composable
private fun DateFilterRow(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filters = listOf("This Month", "Last 3 Months", "This Year", "All Time")
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filters.forEach { filter ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) },
                label = {
                    Text(
                        text = filter,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElgenNavy,
                    selectedLabelColor = Color.White,
                    labelColor = ElgenSubText,
                ),
            )
        }
    }
}

@Composable
private fun WalletCreditItem(credit: WalletCredit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenSurface),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ElgenSuccessContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Add, null, tint = ElgenSuccess, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = credit.productName ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = ElgenOnBackground,
                )
                Text(
                    text = formatDateTime(credit.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = ElgenSubText,
                )
            }
            Text(
                text = "+${credit.points} pts",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold,
                color = ElgenSuccess,
            )
        }
    }
}

private fun formatDateTime(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return ""
    return try {
        val instant = java.time.Instant.parse(isoDate)
        instant.atZone(java.time.ZoneId.systemDefault())
            .format(java.time.format.DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a"))
    } catch (e: Exception) {
        isoDate
    }
}

@Composable
private fun WalletCreditItemSkeleton() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenSurface),
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(ElgenSurfaceVariant))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.height(14.dp).fillMaxWidth(0.55f).clip(RoundedCornerShape(4.dp)).background(ElgenSurfaceVariant))
                Box(modifier = Modifier.height(12.dp).fillMaxWidth(0.3f).clip(RoundedCornerShape(4.dp)).background(ElgenSurfaceVariant))
            }
        }
    }
}
