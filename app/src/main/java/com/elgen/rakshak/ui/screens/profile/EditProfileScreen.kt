package com.elgen.rakshak.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.elgen.rakshak.ui.components.AddressDetailsFields
import com.elgen.rakshak.ui.components.ElgenTextField
import com.elgen.rakshak.ui.components.ElgenTopBar
import com.elgen.rakshak.ui.components.ErrorBanner
import com.elgen.rakshak.ui.components.GradientButton
import com.elgen.rakshak.ui.components.IdDocumentsSection
import com.elgen.rakshak.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            Toast.makeText(context, "Profile updated successfully", Toast.LENGTH_SHORT).show()
            onSaved()
        }
    }

    Scaffold(
        topBar = {
            ElgenTopBar(
                title = "Edit Profile",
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
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = ElgenNavy)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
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

            ElgenTextField(
                value = if (uiState.mobile.isNotBlank()) "+91 ${uiState.mobile}" else "",
                onValueChange = {},
                label = "Mobile Number",
                enabled = false,
            )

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
                text = "Identity Documents",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = ElgenNavy,
            )

            IdDocumentsSection(
                frontImage = uiState.aadharFrontImage,
                backImage = uiState.aadharBackImage,
                onFrontPicked = viewModel::onAadharFrontPicked,
                onBackPicked = viewModel::onAadharBackPicked,
                isUploadingFront = uiState.isUploadingAadharFront,
                isUploadingBack = uiState.isUploadingAadharBack,
            )

            if (uiState.error != null) {
                ErrorBanner(message = uiState.error!!)
            }

            Spacer(Modifier.height(4.dp))

            GradientButton(
                text = "Save Changes",
                onClick = viewModel::saveProfile,
                isLoading = uiState.isSaving,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}
