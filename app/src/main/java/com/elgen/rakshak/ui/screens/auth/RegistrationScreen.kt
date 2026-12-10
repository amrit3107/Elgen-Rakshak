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
import com.elgen.rakshak.ui.components.AddressDetailsFields
import com.elgen.rakshak.ui.components.ElgenTextField
import com.elgen.rakshak.ui.components.ElgenTopBar
import com.elgen.rakshak.ui.components.GradientButton
import com.elgen.rakshak.ui.components.IdDocumentsSection
import com.elgen.rakshak.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    viewModel: AuthViewModel,
    onNavigateToBankSetup: () -> Unit,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.registrationSuccess) {
        if (uiState.registrationSuccess) onNavigateToBankSetup()
    }

    Scaffold(
        topBar = {
            ElgenTopBar(
                title = "Create Profile",
                subtitle = "Step 1 of 2",
                showWalletBadge = false,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = ElgenOnNavy)
                    }
                },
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

                AddressDetailsFields(
                    addressLine1 = uiState.addressLine1,
                    onAddressLine1Change = viewModel::onAddressLine1Changed,
                    addressError = uiState.addressError,
                    addressLine2 = uiState.addressLine2,
                    onAddressLine2Change = viewModel::onAddressLine2Changed,
                    pinCode = uiState.pinCode,
                    onPinCodeChange = viewModel::onPinCodeChanged,
                    pinCodeError = uiState.pinCodeError,
                    isPinCodeLookupLoading = uiState.isPinCodeLookupLoading,
                    state = uiState.state,
                    onStateChange = viewModel::onStateChanged,
                    district = uiState.district,
                    onDistrictChange = viewModel::onDistrictChanged,
                    city = uiState.city,
                    onCityChange = viewModel::onCityChanged,
                    cityError = uiState.cityError,
                    cityOptions = uiState.cityOptions,
                    isAddressAutoFilled = uiState.isAddressAutoFilled,
                )

                HorizontalDivider(color = ElgenOutlineVariant)

                Text(
                    text = "Identity Verification",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ElgenNavy,
                )

                IdDocumentsSection(
                    frontImage = uiState.aadharFrontUri,
                    backImage = uiState.aadharBackUri,
                    onFrontPicked = viewModel::onAadharFrontPicked,
                    onBackPicked = viewModel::onAadharBackPicked,
                )

                if (uiState.aadharError != null) {
                    Text(
                        text = uiState.aadharError!!,
                        color = ElgenError,
                        style = MaterialTheme.typography.bodySmall,
                    )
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
