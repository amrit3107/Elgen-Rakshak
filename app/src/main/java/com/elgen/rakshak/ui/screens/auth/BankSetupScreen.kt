package com.elgen.rakshak.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.elgen.rakshak.ui.components.ElgenTextField
import com.elgen.rakshak.ui.components.GradientButton
import com.elgen.rakshak.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankSetupScreen(
    viewModel: AuthViewModel,
    onNavigateToMain: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAccountNumber by remember { mutableStateOf(false) }
    var showConfirmAccountNumber by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.bankSubmitSuccess) {
        if (uiState.bankSubmitSuccess) onNavigateToMain()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Bank Account Setup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ElgenOnNavy,
                        )
                        Text(
                            text = "Step 2 of 2",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElgenOnNavy.copy(alpha = 0.7f),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ElgenNavy),
            )
        },
        containerColor = ElgenBackground,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            LinearProgressIndicator(
                progress = { 1.0f },
                modifier = Modifier.fillMaxWidth(),
                color = ElgenAmber,
                trackColor = ElgenOutlineVariant,
            )

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Info card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ElgenAmberContainer),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = ElgenAmber,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Bank Verification Required",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ElgenAmberDark,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Your bank account will be verified by our admin team within 24-48 hours before you can start earning points.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElgenAmberDark.copy(alpha = 0.8f),
                            )
                        }
                    }
                }

                // Account Number
                OutlinedTextField(
                    value = uiState.accountNumber,
                    onValueChange = viewModel::onAccountNumberChanged,
                    label = { Text("Account Number *") },
                    isError = uiState.bankAccountError != null,
                    singleLine = true,
                    visualTransformation = if (showAccountNumber) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Next,
                    ),
                    trailingIcon = {
                        IconButton(onClick = { showAccountNumber = !showAccountNumber }) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Toggle visibility",
                                tint = ElgenSubText,
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElgenNavy,
                        unfocusedBorderColor = ElgenOutline,
                        errorBorderColor = ElgenError,
                        focusedLabelColor = ElgenNavy,
                    ),
                )

                // Confirm Account Number
                OutlinedTextField(
                    value = uiState.confirmAccountNumber,
                    onValueChange = viewModel::onConfirmAccountNumberChanged,
                    label = { Text("Confirm Account Number *") },
                    isError = uiState.bankAccountError != null,
                    singleLine = true,
                    visualTransformation = if (showConfirmAccountNumber) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Next,
                    ),
                    trailingIcon = {
                        IconButton(onClick = { showConfirmAccountNumber = !showConfirmAccountNumber }) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Toggle visibility",
                                tint = ElgenSubText,
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElgenNavy,
                        unfocusedBorderColor = ElgenOutline,
                        errorBorderColor = ElgenError,
                        focusedLabelColor = ElgenNavy,
                    ),
                )

                if (uiState.bankAccountError != null) {
                    Text(
                        text = uiState.bankAccountError!!,
                        color = ElgenError,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }

                // IFSC
                ElgenTextField(
                    value = uiState.ifscCode,
                    onValueChange = viewModel::onIfscCodeChanged,
                    label = "IFSC Code *",
                    placeholder = "e.g. SBIN0001234",
                    isError = uiState.bankIfscError != null,
                    errorMessage = uiState.bankIfscError,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Next,
                    ),
                )

                // Account Holder Name
                ElgenTextField(
                    value = uiState.accountHolderName,
                    onValueChange = viewModel::onAccountHolderNameChanged,
                    label = "Account Holder Name *",
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                )

                // Security note
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(ElgenNavyContainer)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = ElgenNavy,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Your bank details are encrypted and stored securely. They will only be used for reimbursement payments.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElgenNavy,
                    )
                }

                Spacer(Modifier.height(8.dp))

                GradientButton(
                    text = "Submit for Verification",
                    onClick = viewModel::submitBankAccount,
                    isLoading = uiState.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                )

                TextButton(
                    onClick = onNavigateToMain,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Skip for now",
                        color = ElgenSubText,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }

                if (uiState.error != null) {
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = ElgenErrorContainer),
                    ) {
                        Text(
                            text = uiState.error!!,
                            color = ElgenError,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
        }
    }
}
