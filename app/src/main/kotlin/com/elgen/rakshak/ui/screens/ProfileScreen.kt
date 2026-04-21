package com.elgen.rakshak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.elgen.rakshak.data.model.BankTransferRequest
import com.elgen.rakshak.ui.theme.Amber40
import com.elgen.rakshak.ui.theme.Brown40
import com.elgen.rakshak.ui.theme.PointsGreen
import com.elgen.rakshak.viewmodel.AuthViewModel
import com.elgen.rakshak.viewmodel.HomeViewModel
import kotlinx.coroutines.delay

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    onLogout: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val state by homeViewModel.profileState.collectAsState()
    var showBankDialog by remember { mutableStateOf(false) }
    var showTransferDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var snackbarMsg by remember { mutableStateOf("") }

    LaunchedEffect(snackbarMsg) {
        if (snackbarMsg.isNotEmpty()) {
            delay(3000)
            snackbarMsg = ""
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F0EB))
                .verticalScroll(rememberScrollState())
        ) {
            // Profile Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Brown40, Color(0xFF4E342E))
                        )
                    )
                    .padding(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .background(Amber40.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(72.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = state.userName.ifEmpty { "Carpenter" },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "+91 ${state.userPhone}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    // Points pill
                    Box(
                        modifier = Modifier
                            .background(Amber40, RoundedCornerShape(20.dp))
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${state.walletPoints} Points  •  ≈ ₹${state.walletPoints / 10}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bank Account Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Brown40)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Bank Account",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        IconButton(onClick = { showBankDialog = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Brown40)
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    if (state.bankAccount.isEmpty()) {
                        Text(
                            "No bank account linked",
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { showBankDialog = true }) {
                            Text("+ Add Bank Account", color = Brown40, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        ProfileDetailRow("Account No.", maskAccount(state.bankAccount))
                        ProfileDetailRow("IFSC Code", state.ifscCode)
                        ProfileDetailRow("Account Holder", state.accountHolderName)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Transfer to Bank
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalance, contentDescription = null, tint = PointsGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Redeem Points",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Transfer your earned points to your bank account.\n1 Point = ₹0.10",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (state.bankAccount.isEmpty()) {
                                showBankDialog = true
                            } else {
                                showTransferDialog = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        enabled = state.walletPoints > 0 && !state.isTransferring,
                        colors = ButtonDefaults.buttonColors(containerColor = PointsGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (state.isTransferring) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                "Transfer to Bank",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Logout
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                TextButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null, tint = Color.Red)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Logout", color = Color.Red, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        if (snackbarMsg.isNotEmpty()) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) { Text(snackbarMsg) }
        }
    }

    if (showBankDialog) {
        BankDetailsDialog(
            currentAccount = state.bankAccount,
            currentIfsc = state.ifscCode,
            currentHolder = state.accountHolderName,
            onDismiss = { showBankDialog = false },
            onSave = { account, ifsc, holder ->
                homeViewModel.saveBankDetails(account, ifsc, holder)
                showBankDialog = false
                snackbarMsg = "Bank details saved successfully!"
            }
        )
    }

    if (showTransferDialog) {
        TransferDialog(
            walletPoints = state.walletPoints,
            onDismiss = { showTransferDialog = false },
            onTransfer = { points ->
                showTransferDialog = false
                homeViewModel.transferToBank(
                    BankTransferRequest(
                        points = points,
                        accountNumber = state.bankAccount,
                        ifscCode = state.ifscCode,
                        accountHolderName = state.accountHolderName
                    )
                ) { success, message ->
                    snackbarMsg = message
                }
            }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        authViewModel.logout { onLogout() }
                    }
                ) { Text("Logout", color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun BankDetailsDialog(
    currentAccount: String,
    currentIfsc: String,
    currentHolder: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var account by remember { mutableStateOf(currentAccount) }
    var ifsc by remember { mutableStateOf(currentIfsc) }
    var holder by remember { mutableStateOf(currentHolder) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bank Account Details") },
        text = {
            Column {
                OutlinedTextField(
                    value = holder,
                    onValueChange = { holder = it },
                    label = { Text("Account Holder Name") },
                    leadingIcon = { Icon(Icons.Default.Person, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = account,
                    onValueChange = { if (it.all(Char::isDigit)) account = it },
                    label = { Text("Account Number") },
                    leadingIcon = { Icon(Icons.Default.AccountBalance, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = ifsc,
                    onValueChange = { if (it.length <= 11) ifsc = it.uppercase() },
                    label = { Text("IFSC Code") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (account.isNotEmpty() && ifsc.isNotEmpty() && holder.isNotEmpty()) {
                        onSave(account, ifsc, holder)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Brown40)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun TransferDialog(
    walletPoints: Int,
    onDismiss: () -> Unit,
    onTransfer: (Int) -> Unit
) {
    var pointsInput by remember { mutableStateOf("") }
    val minTransfer = 100

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Transfer to Bank") },
        text = {
            Column {
                Text(
                    "Available: $walletPoints points (≈ ₹${walletPoints / 10})",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                )
                Text(
                    "Minimum transfer: $minTransfer points",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = pointsInput,
                    onValueChange = {
                        if (it.all(Char::isDigit) && (it.toIntOrNull() ?: 0) <= walletPoints)
                            pointsInput = it
                    },
                    label = { Text("Points to Transfer") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = {
                        val pts = pointsInput.toIntOrNull() ?: 0
                        Text("= ₹${pts / 10}")
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pts = pointsInput.toIntOrNull() ?: 0
                    if (pts >= minTransfer) onTransfer(pts)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PointsGreen),
                enabled = (pointsInput.toIntOrNull() ?: 0) >= minTransfer
            ) { Text("Transfer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun maskAccount(account: String): String {
    if (account.length < 4) return account
    return "****${account.takeLast(4)}"
}
