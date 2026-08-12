@file:OptIn(ExperimentalMaterial3Api::class)

package com.elgen.rakshak.ui.screens.scanhistory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.elgen.rakshak.data.models.ScanRecord
import com.elgen.rakshak.ui.components.*
import com.elgen.rakshak.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanHistoryScreen(viewModel: ScanHistoryViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var isRefreshing by remember { mutableStateOf(false) }
    var selectedScan by remember { mutableStateOf<ScanRecord?>(null) }

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) isRefreshing = false
    }

    Scaffold(
        topBar = {
            ElgenTopBar(
                title = "Scan History",
                walletPoints = uiState.walletPoints,
            )
        },
        // Bottom dropped: this screen only ever appears as a tab under MainScreen, whose own
        // bottom nav bar already reserves/covers the system navigation bar inset. Reserving it
        // again here (the Scaffold default) would double-count it and leave a grey gap between
        // this screen's content and the nav bar.
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
        containerColor = ElgenBackground,
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                isRefreshing = true
                viewModel.refresh()
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 20.dp),
            ) {
                item {
                    // Stats summary
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        KpiCard(
                            label = uiState.selectedFilter,
                            value = "${uiState.scans.size} scans",
                            icon = Icons.Default.QrCode,
                            iconTint = ElgenNavy,
                            modifier = Modifier.weight(1f),
                        )
                        KpiCard(
                            label = "Points Earned",
                            value = "${uiState.scans.sumOf { it.pointsEarned }} pts",
                            icon = Icons.Default.Stars,
                            iconTint = ElgenAmber,
                            containerColor = ElgenAmberContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                item {
                    // Date filter
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("This Month", "Last 3 Months", "All").forEach { filter ->
                            FilterChip(
                                selected = uiState.selectedFilter == filter,
                                onClick = { viewModel.onFilterSelected(filter) },
                                label = { Text(filter, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElgenNavy,
                                    selectedLabelColor = Color.White,
                                    labelColor = ElgenSubText,
                                ),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                item {
                    SectionHeader(
                        title = "Recent Scans",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }

                if (uiState.isLoading) {
                    items(5) {
                        ScanHistoryItemSkeleton()
                    }
                } else if (uiState.scans.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Default.QrCodeScanner,
                            title = "No Scans Yet",
                            subtitle = "Start scanning QR codes on plywood sheets to earn reward points.",
                            modifier = Modifier.padding(top = 40.dp),
                        )
                    }
                } else {
                    items(uiState.scans, key = { it.id }) { scan ->
                        ScanHistoryItem(
                            scan = scan,
                            onClick = { selectedScan = scan },
                        )
                    }
                }
            }

        }
    }

    // Detail bottom sheet
    selectedScan?.let { scan ->
        ScanDetailSheet(
            scan = scan,
            onDismiss = { selectedScan = null },
        )
    }
}

@Composable
private fun ScanHistoryItem(
    scan: ScanRecord,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenSurface),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElgenNavyContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.QrCode, null, tint = ElgenNavy, modifier = Modifier.size(22.dp))
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = scan.productName ?: "Unknown Product",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ElgenOnBackground,
                    maxLines = 1,
                )
                Text(
                    text = scan.productSku ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElgenSubText,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Default.LocationOn, null, tint = ElgenSubText, modifier = Modifier.size(12.dp))
                    Text(text = scan.city ?: "", style = MaterialTheme.typography.bodySmall, color = ElgenSubText)
                    Text("·", color = ElgenSubText, style = MaterialTheme.typography.bodySmall)
                    Text(text = formatDate(scan.scannedAt ?: ""), style = MaterialTheme.typography.bodySmall, color = ElgenSubText)
                }
            }

            Spacer(Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "+${scan.pointsEarned}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = ElgenAmber,
                )
                Text(
                    text = "pts",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElgenSubText,
                )
            }
        }
    }
}

@Composable
private fun ScanHistoryItemSkeleton() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenSurface),
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(ElgenSurfaceVariant))
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.height(14.dp).fillMaxWidth(0.6f).clip(RoundedCornerShape(4.dp)).background(ElgenSurfaceVariant))
                Box(modifier = Modifier.height(12.dp).fillMaxWidth(0.4f).clip(RoundedCornerShape(4.dp)).background(ElgenSurfaceVariant))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScanDetailSheet(scan: ScanRecord, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ElgenSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(modifier = Modifier.padding(24.dp).padding(bottom = 24.dp)) {
            Text("Scan Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ElgenNavy)
            Spacer(Modifier.height(20.dp))

            DetailRow(label = "Product", value = scan.productName ?: "Unknown")
            DetailRow(label = "SKU", value = scan.productSku ?: "")
            DetailRow(label = "Scanned At", value = formatDate(scan.scannedAt ?: ""))
            DetailRow(label = "Points Earned", value = "+${scan.pointsEarned} pts", valueColor = ElgenAmber)

            if (scan.latitude != null && scan.longitude != null) {
                DetailRow(
                    label = "GPS",
                    value = "${scan.latitude.format(4)}, ${scan.longitude.format(4)}",
                )
            }

            scan.product?.description?.let {
                Spacer(Modifier.height(8.dp))
                Text("About Product", style = MaterialTheme.typography.labelMedium, color = ElgenSubText)
                Spacer(Modifier.height(4.dp))
                Text(it, style = MaterialTheme.typography.bodySmall, color = ElgenOnBackground)
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = ElgenOnBackground) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = ElgenSubText, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = valueColor, modifier = Modifier.weight(1f))
    }
    ElgenDivider()
}

private fun Double.format(decimals: Int) = "%.${decimals}f".format(this)

private fun formatDate(isoDate: String): String {
    return try {
        isoDate.substring(0, 10)
    } catch (e: Exception) {
        isoDate
    }
}
