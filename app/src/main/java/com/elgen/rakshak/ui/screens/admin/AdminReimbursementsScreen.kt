package com.elgen.rakshak.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.elgen.rakshak.data.models.AdminReimbursementItem
import com.elgen.rakshak.data.models.ReimbursementStatus
import com.elgen.rakshak.ui.components.EmptyState
import com.elgen.rakshak.ui.components.GradientButton
import com.elgen.rakshak.ui.components.StatusBadge
import com.elgen.rakshak.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReimbursementsScreen(
    viewModel: AdminReimbursementsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showApproveSheet by remember { mutableStateOf<String?>(null) }
    var showRejectSheet by remember { mutableStateOf<String?>(null) }
    var transactionId by remember { mutableStateOf("") }
    var transactionIdError by remember { mutableStateOf(false) }
    var rejectionNote by remember { mutableStateOf("") }
    var rejectionNoteError by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    if (showApproveSheet != null) {
        ModalBottomSheet(
            onDismissRequest = {
                showApproveSheet = null
                transactionId = ""
                transactionIdError = false
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
            ) {
                Text(
                    text = "Approve Reimbursement",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ElgenOnBackground,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Enter the UTR / transaction number for this payment",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElgenSubText,
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = transactionId,
                    onValueChange = {
                        transactionId = it
                        transactionIdError = false
                    },
                    label = { Text("UTR / Transaction ID") },
                    isError = transactionIdError,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
                if (transactionIdError) {
                    Text(
                        text = "Transaction ID is required",
                        color = ElgenError,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                    )
                }
                Spacer(Modifier.height(20.dp))
                GradientButton(
                    text = "Submit",
                    onClick = {
                        if (transactionId.isBlank()) {
                            transactionIdError = true
                        } else {
                            viewModel.approve(showApproveSheet!!, transactionId)
                            showApproveSheet = null
                            transactionId = ""
                            transactionIdError = false
                        }
                    },
                    isLoading = uiState.actioningId != null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (showRejectSheet != null) {
        ModalBottomSheet(
            onDismissRequest = {
                showRejectSheet = null
                rejectionNote = ""
                rejectionNoteError = false
            },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
            ) {
                Text(
                    text = "Reject Reimbursement",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ElgenOnBackground,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Provide a reason for the rejection",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElgenSubText,
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = rejectionNote,
                    onValueChange = {
                        rejectionNote = it
                        rejectionNoteError = false
                    },
                    label = { Text("Rejection Note") },
                    isError = rejectionNoteError,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 2,
                )
                if (rejectionNoteError) {
                    Text(
                        text = "Rejection note is required",
                        color = ElgenError,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                    )
                }
                Spacer(Modifier.height(20.dp))
                GradientButton(
                    text = "Submit",
                    onClick = {
                        if (rejectionNote.isBlank()) {
                            rejectionNoteError = true
                        } else {
                            viewModel.reject(showRejectSheet!!, rejectionNote)
                            showRejectSheet = null
                            rejectionNote = ""
                            rejectionNoteError = false
                        }
                    },
                    isLoading = uiState.actioningId != null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Reimbursements",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ElgenOnNavy,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ElgenNavy,
                    titleContentColor = ElgenOnNavy,
                ),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = ElgenBackground,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = uiState.filterStatus == "PENDING",
                        onClick = { viewModel.setFilterStatus("PENDING") },
                        label = { Text("Pending") },
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.filterStatus == null,
                        onClick = { viewModel.setFilterStatus(null) },
                        label = { Text("All") },
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.filterStatus == "APPROVED",
                        onClick = { viewModel.setFilterStatus("APPROVED") },
                        label = { Text("Approved") },
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.filterStatus == "REJECTED",
                        onClick = { viewModel.setFilterStatus("REJECTED") },
                        label = { Text("Rejected") },
                    )
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElgenNavy)
                }
            } else if (uiState.items.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.AccountBalanceWallet,
                    title = "No reimbursements",
                    subtitle = "No reimbursements match this filter",
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(uiState.items) { item ->
                        ReimbursementAdminCard(
                            item = item,
                            isActioning = uiState.actioningId == item.id,
                            onApprove = {
                                transactionId = ""
                                transactionIdError = false
                                showApproveSheet = item.id
                            },
                            onReject = {
                                rejectionNote = ""
                                rejectionNoteError = false
                                showRejectSheet = item.id
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReimbursementAdminCard(
    item: AdminReimbursementItem,
    isActioning: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenSurface),
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.carpenterName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = ElgenOnBackground,
                    )
                    Text(
                        text = item.carpenterMobile,
                        style = MaterialTheme.typography.bodySmall,
                        color = ElgenSubText,
                    )
                }
                StatusBadge(status = item.status)
            }

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${item.pointsRequested} pts",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = ElgenAmber,
                )
                Text(
                    text = " → ₹${"%.0f".format(item.inrValue)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElgenOnBackground,
                )
            }

            Text(
                text = item.createdAt.take(10),
                style = MaterialTheme.typography.bodySmall,
                color = ElgenSubText,
            )

            if (item.status == ReimbursementStatus.APPROVED && item.transactionId != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Txn: ${item.transactionId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElgenSuccess,
                )
            }

            if (item.status == ReimbursementStatus.REJECTED && item.adminNote != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.adminNote,
                    style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                    color = ElgenError,
                )
            }

            if (item.status == ReimbursementStatus.PENDING) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onApprove,
                        enabled = !isActioning,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElgenSuccess),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElgenSuccess),
                        modifier = Modifier.weight(1f),
                    ) {
                        if (isActioning) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = ElgenSuccess)
                        } else {
                            Text("Approve")
                        }
                    }
                    OutlinedButton(
                        onClick = onReject,
                        enabled = !isActioning,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElgenError),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ElgenError),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Reject")
                    }
                }
            }
        }
    }
}
