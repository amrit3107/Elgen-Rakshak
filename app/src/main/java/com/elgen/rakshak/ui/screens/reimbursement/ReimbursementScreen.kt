package com.elgen.rakshak.ui.screens.reimbursement

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.elgen.rakshak.data.models.Reimbursement
import com.elgen.rakshak.data.models.ReimbursementStatus
import com.elgen.rakshak.ui.components.*
import com.elgen.rakshak.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReimbursementScreen(
    viewModel: ReimbursementViewModel = hiltViewModel(),
    onRequestRaised: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    var showRaiseDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(uiState.successMessage) {
        val message = uiState.successMessage ?: return@LaunchedEffect
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        viewModel.consumeSuccessMessage()
        showRaiseDialog = false
        onRequestRaised()
    }

    Scaffold(
        topBar = {
            ElgenTopBar(title = "Reimbursements", walletPoints = uiState.availablePoints)
        },
        floatingActionButton = {
            if (uiState.availablePoints >= uiState.minReimbursementPoints) {
                ExtendedFloatingActionButton(
                    onClick = { showRaiseDialog = true },
                    containerColor = ElgenAmber,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.RequestPage, contentDescription = null) },
                    text = { Text("Raise Request", fontWeight = FontWeight.SemiBold) },
                )
            }
        },
        containerColor = ElgenBackground,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp),
        ) {
            item {
                // Total earnings banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(listOf(ElgenSuccess, Color(0xFF43A047))))
                        .padding(20.dp),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Total Approved",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "₹${"%.2f".format(uiState.totalApproved)}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                        )
                        Text(
                            text = "${uiState.approvedCount} payments approved",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f),
                        )
                    }
                }
            }

            if (uiState.error != null && !showRaiseDialog) {
                item {
                    ErrorBanner(
                        message = uiState.error!!,
                        onRetry = viewModel::retry,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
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
                Spacer(Modifier.height(16.dp))
            }

            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Requests (${uiState.reimbursements.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = ElgenOnBackground,
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            if (uiState.isLoading) {
                items(4) { ReimbursementItemSkeleton() }
            } else if (uiState.reimbursements.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Default.RequestPage,
                        title = "No Reimbursement Requests",
                        subtitle = "Once you have at least ${uiState.minReimbursementPoints} wallet points, you can raise a reimbursement request here.",
                        modifier = Modifier.padding(top = 32.dp),
                    )
                }
            } else {
                items(uiState.reimbursements, key = { it.id }) { reimbursement ->
                    ReimbursementItem(reimbursement = reimbursement)
                }
            }
        }
    }

    if (showRaiseDialog) {
        RaiseReimbursementDialog(
            availablePoints = uiState.availablePoints,
            isLoading = uiState.isRaising,
            error = uiState.error,
            onConfirm = { points -> viewModel.raiseReimbursement(points) },
            onDismiss = {
                showRaiseDialog = false
                viewModel.consumeError()
            },
        )
    }
}

@Composable
private fun ReimbursementItem(reimbursement: Reimbursement) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenSurface),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "${reimbursement.pointsRequested} pts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ElgenNavy,
                    )
                    Text(
                        text = "≈ ₹${"%.2f".format(reimbursement.inrValue)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElgenSubText,
                    )
                }
                StatusBadge(status = reimbursement.status)
            }

            Spacer(Modifier.height(10.dp))
            ElgenDivider()
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DateRange, null, tint = ElgenSubText, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Raised: ${formatDate(reimbursement.createdAt ?: "")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElgenSubText,
                    )
                }
                if (reimbursement.status == ReimbursementStatus.APPROVED && reimbursement.transactionId != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = ElgenSuccess, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "TXN: ${reimbursement.transactionId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElgenSuccess,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            if (reimbursement.status == ReimbursementStatus.REJECTED && !reimbursement.adminNote.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = ElgenErrorContainer),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(Icons.Default.Info, null, tint = ElgenError, modifier = Modifier.size(14.dp).padding(top = 2.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = reimbursement.adminNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = ElgenError,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReimbursementItemSkeleton() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenSurface),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Box(modifier = Modifier.height(18.dp).fillMaxWidth(0.3f).clip(RoundedCornerShape(4.dp)).background(ElgenSurfaceVariant))
                Box(modifier = Modifier.height(22.dp).width(70.dp).clip(RoundedCornerShape(20.dp)).background(ElgenSurfaceVariant))
            }
            Box(modifier = Modifier.height(14.dp).fillMaxWidth(0.4f).clip(RoundedCornerShape(4.dp)).background(ElgenSurfaceVariant))
        }
    }
}

@Composable
private fun RaiseReimbursementDialog(
    availablePoints: Int,
    isLoading: Boolean,
    error: String?,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.RequestPage, null, tint = ElgenAmber) },
        title = { Text("Raise Reimbursement", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Redeem your $availablePoints points",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElgenOnBackground,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "= ₹${"%.0f".format(availablePoints.toDouble())}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = ElgenAmber,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Amount will be credited to your verified bank account within 3-5 business days.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElgenSubText,
                    textAlign = TextAlign.Center,
                )
                if (error != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = ElgenError,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(availablePoints) },
                colors = ButtonDefaults.buttonColors(containerColor = ElgenAmber),
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Confirm", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = ElgenSurface,
    )
}

private fun formatDate(isoDate: String): String {
    return try { isoDate.substring(0, 10) } catch (e: Exception) { isoDate }
}
