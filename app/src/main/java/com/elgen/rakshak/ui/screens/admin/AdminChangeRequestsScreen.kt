package com.elgen.rakshak.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentLate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.tooling.preview.Preview
import com.elgen.rakshak.data.models.AdminChangeRequest
import com.elgen.rakshak.data.models.ChangeRequestStatus
import com.elgen.rakshak.ui.components.EmptyState
import com.elgen.rakshak.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminChangeRequestsScreen(
    viewModel: AdminChangeRequestsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showRejectDialog by remember { mutableStateOf<String?>(null) }
    var showApproveDialog by remember { mutableStateOf<String?>(null) }
    var rejectNote by remember { mutableStateOf("") }
    var rejectNoteError by remember { mutableStateOf(false) }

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

    if (showApproveDialog != null) {
        AlertDialog(
            onDismissRequest = { showApproveDialog = null },
            title = { Text("Approve Request") },
            text = { Text("Are you sure you want to approve this change request?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.approve(showApproveDialog!!)
                    showApproveDialog = null
                }) {
                    Text("Approve", color = ElgenSuccess)
                }
            },
            dismissButton = {
                TextButton(onClick = { showApproveDialog = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showRejectDialog != null) {
        AlertDialog(
            onDismissRequest = {
                showRejectDialog = null
                rejectNote = ""
                rejectNoteError = false
            },
            title = { Text("Reject Request") },
            text = {
                Column {
                    Text("Provide a reason for rejection:")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rejectNote,
                        onValueChange = {
                            rejectNote = it
                            rejectNoteError = false
                        },
                        label = { Text("Rejection Note") },
                        isError = rejectNoteError,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    )
                    if (rejectNoteError) {
                        Text(
                            text = "Note is required",
                            color = ElgenError,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (rejectNote.isBlank()) {
                        rejectNoteError = true
                    } else {
                        viewModel.reject(showRejectDialog!!, rejectNote)
                        showRejectDialog = null
                        rejectNote = ""
                        rejectNoteError = false
                    }
                }) {
                    Text("Reject", color = ElgenError)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRejectDialog = null
                    rejectNote = ""
                    rejectNoteError = false
                }) {
                    Text("Cancel")
                }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Approvals",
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
                        selected = uiState.filterType == null,
                        onClick = { viewModel.setFilterType(null) },
                        label = { Text("All Types") },
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.filterType == "BANK_ACCOUNT",
                        onClick = { viewModel.setFilterType("BANK_ACCOUNT") },
                        label = { Text("Bank Account") },
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.filterType == "ADDRESS",
                        onClick = { viewModel.setFilterType("ADDRESS") },
                        label = { Text("Address") },
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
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
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElgenNavy)
                }
            } else if (uiState.items.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.AssignmentLate,
                    title = "No requests found",
                    subtitle = "There are no change requests matching your filters",
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(uiState.items) { request ->
                        ChangeRequestCard(
                            request = request,
                            isActioning = uiState.actioningId == request.id,
                            onApprove = { showApproveDialog = request.id },
                            onReject = {
                                rejectNote = ""
                                rejectNoteError = false
                                showRejectDialog = request.id
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangeRequestCard(
    request: AdminChangeRequest,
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
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TypeChip(type = request.type)
                ChangeRequestStatusBadge(status = request.status)
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = request.carpenterName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = ElgenOnBackground,
            )
            Text(
                text = request.carpenterMobile,
                style = MaterialTheme.typography.bodySmall,
                color = ElgenSubText,
            )
            Text(
                text = "Submitted: ${request.createdAt.take(10)}",
                style = MaterialTheme.typography.bodySmall,
                color = ElgenSubText,
            )

            if (request.requestedData.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                request.requestedData.entries.forEach { (key, value) ->
                    Text(
                        text = "${key.replace(Regex("([A-Z])"), " $1").trim()}: $value",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElgenOnBackground,
                    )
                }
            }

            if (request.status == ChangeRequestStatus.PENDING) {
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

@Composable
private fun TypeChip(type: String) {
    val (color, label) = when (type) {
        "BANK_ACCOUNT" -> ElgenAmber to "Bank Account"
        "ADDRESS" -> ElgenNavy to "Address"
        else -> ElgenSubText to type
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.12f),
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AdminChangeRequestsScreenPreview() {
    // Note: AdminChangeRequestsScreen requires a ViewModel.
    // Usually, in a real app, you would use a stateless version or a Mock/Fakes.
    // For this generation, we provide the skeletal structure.
    // AdminChangeRequestsScreen()
}

@Preview(showBackground = true)
@Composable
fun ChangeRequestCardPreview() {
    val request = AdminChangeRequest(
        id = "1",
        type = "BANK_ACCOUNT",
        status = ChangeRequestStatus.PENDING,
        carpenterId = "c1",
        carpenterName = "John Doe",
        carpenterMobile = "9876543210",
        requestedData = mapOf("accountNumber" to "1234567890", "ifscCode" to "SBIN0001234"),
        createdAt = "2023-10-27T10:00:00Z",
        note = null,
        reviewedAt = null
    )
    ChangeRequestCard(
        request = request,
        isActioning = false,
        onApprove = {},
        onReject = {}
    )
}

@Preview(showBackground = true)
@Composable
fun TypeChipPreview() {
    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TypeChip(type = "BANK_ACCOUNT")
        TypeChip(type = "ADDRESS")
        TypeChip(type = "OTHER")
    }
}

@Preview(showBackground = true)
@Composable
fun ChangeRequestStatusBadgePreview() {
    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChangeRequestStatusBadge(status = ChangeRequestStatus.PENDING)
        ChangeRequestStatusBadge(status = ChangeRequestStatus.APPROVED)
        ChangeRequestStatusBadge(status = ChangeRequestStatus.REJECTED)
    }
}

@Composable
private fun ChangeRequestStatusBadge(status: ChangeRequestStatus) {
    val (color, label) = when (status) {
        ChangeRequestStatus.PENDING -> ElgenWarning to "Pending"
        ChangeRequestStatus.APPROVED -> ElgenSuccess to "Approved"
        ChangeRequestStatus.REJECTED -> ElgenError to "Rejected"
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.12f),
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
