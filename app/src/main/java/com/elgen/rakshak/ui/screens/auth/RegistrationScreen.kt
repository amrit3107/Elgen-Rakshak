package com.elgen.rakshak.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.elgen.rakshak.ui.components.ElgenTextField
import com.elgen.rakshak.ui.components.GradientButton
import com.elgen.rakshak.ui.theme.*

private val indianStates = listOf(
    "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh",
    "Goa", "Gujarat", "Haryana", "Himachal Pradesh", "Jharkhand", "Karnataka",
    "Kerala", "Madhya Pradesh", "Maharashtra", "Manipur", "Meghalaya", "Mizoram",
    "Nagaland", "Odisha", "Punjab", "Rajasthan", "Sikkim", "Tamil Nadu",
    "Telangana", "Tripura", "Uttar Pradesh", "Uttarakhand", "West Bengal",
    "Delhi", "Jammu & Kashmir", "Ladakh",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    viewModel: AuthViewModel,
    onNavigateToBankSetup: () -> Unit,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    var showStateDropdown by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.registrationSuccess) {
        if (uiState.registrationSuccess) onNavigateToBankSetup()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Create Profile",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ElgenOnNavy,
                        )
                        Text(
                            text = "Step 1 of 2",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElgenOnNavy.copy(alpha = 0.7f),
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ElgenOnNavy)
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
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            // Progress indicator
            LinearProgressIndicator(
                progress = { 0.5f },
                modifier = Modifier.fillMaxWidth(),
                color = ElgenAmber,
                trackColor = ElgenOutlineVariant,
            )

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ElgenNavyContainer),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(ElgenNavy, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("👤", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Personal Information",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ElgenNavy,
                            )
                            Text(
                                text = "Fill in your details to get started",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElgenSubText,
                            )
                        }
                    }
                }

                // Full Name
                ElgenTextField(
                    value = uiState.fullName,
                    onValueChange = viewModel::onFullNameChanged,
                    label = "Full Name *",
                    isError = uiState.fullNameError != null,
                    errorMessage = uiState.fullNameError,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                )

                // Mobile (prefilled, non-editable)
                ElgenTextField(
                    value = if (uiState.mobile.isNotBlank()) "+91 ${uiState.mobile}" else "",
                    onValueChange = {},
                    label = "Mobile Number",
                    enabled = false,
                    placeholder = "+91 XXXXXXXXXX",
                )

                // Email
                ElgenTextField(
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChanged,
                    label = "Email Address (Optional)",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )

                HorizontalDivider(color = ElgenOutlineVariant)

                Text(
                    text = "Address Details",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ElgenNavy,
                )

                // Address Line 1
                ElgenTextField(
                    value = uiState.addressLine1,
                    onValueChange = viewModel::onAddressLine1Changed,
                    label = "Address Line 1 *",
                    isError = uiState.addressError != null,
                    errorMessage = uiState.addressError,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next,
                    ),
                )

                // Address Line 2
                ElgenTextField(
                    value = uiState.addressLine2,
                    onValueChange = viewModel::onAddressLine2Changed,
                    label = "Address Line 2 (Optional)",
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next,
                    ),
                )

                // City & PIN in row
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ElgenTextField(
                        value = uiState.city,
                        onValueChange = viewModel::onCityChanged,
                        label = "City *",
                        modifier = Modifier.weight(1f),
                        isError = uiState.cityError != null,
                        errorMessage = uiState.cityError,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                    )
                    ElgenTextField(
                        value = uiState.pinCode,
                        onValueChange = viewModel::onPinCodeChanged,
                        label = "PIN Code *",
                        modifier = Modifier.weight(1f),
                        isError = uiState.pinCodeError != null,
                        errorMessage = uiState.pinCodeError,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                    )
                }

                // State Dropdown
                ExposedDropdownMenuBox(
                    expanded = showStateDropdown,
                    onExpandedChange = { showStateDropdown = it },
                ) {
                    OutlinedTextField(
                        value = uiState.state,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("State *") },
                        placeholder = { Text("Select state", color = ElgenSubText) },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = showStateDropdown)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ElgenOnBackground,
                            unfocusedTextColor = ElgenOnBackground,
                            focusedBorderColor = ElgenNavy,
                            unfocusedBorderColor = ElgenOutline,
                            focusedLabelColor = ElgenNavy,
                            unfocusedLabelColor = ElgenOnSurfaceVariant,
                        ),
                    )
                    ExposedDropdownMenu(
                        expanded = showStateDropdown,
                        onDismissRequest = { showStateDropdown = false },
                        modifier = Modifier.heightIn(max = 280.dp),
                        containerColor = ElgenSurface,
                    ) {
                        indianStates.forEach { state ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = state,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (state == uiState.state) ElgenNavy else ElgenOnBackground,
                                        fontWeight = if (state == uiState.state) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    viewModel.onStateChanged(state)
                                    showStateDropdown = false
                                },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                GradientButton(
                    text = "Continue",
                    onClick = viewModel::submitRegistration,
                    isLoading = uiState.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                )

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

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
