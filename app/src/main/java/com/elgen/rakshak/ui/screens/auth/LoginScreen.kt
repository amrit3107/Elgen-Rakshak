package com.elgen.rakshak.ui.screens.auth

import android.app.Activity
import android.content.IntentSender
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elgen.rakshak.R
import com.elgen.rakshak.ui.components.ElgenTextField
import com.elgen.rakshak.ui.components.GradientButton
import com.elgen.rakshak.ui.theme.*
import com.google.android.gms.auth.api.identity.GetPhoneNumberHintIntentRequest
import com.google.android.gms.auth.api.identity.Identity

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToOtp: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    LaunchedEffect(uiState.otpSent) {
        if (uiState.otpSent) {
            onNavigateToOtp(uiState.mobile)
        }
    }

    // Google phone number hint — offers to autofill the mobile field from the device's SIM
    val phoneHintLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let { data ->
                try {
                    val hint = Identity.getSignInClient(context).getPhoneNumberFromIntent(data)
                    val number = hint.filter { it.isDigit() }.takeLast(10)
                    viewModel.onMobileChanged(number)
                    if (number.length == 10) {
                        focusManager.clearFocus()
                        viewModel.sendOtp()
                    }
                } catch (e: Exception) {
                    // No hint available — user can still type the number manually
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        Identity.getSignInClient(context)
            .getPhoneNumberHintIntent(GetPhoneNumberHintIntentRequest.builder().build())
            .addOnSuccessListener { pendingIntent ->
                try {
                    phoneHintLauncher.launch(IntentSenderRequest.Builder(pendingIntent.intentSender).build())
                } catch (e: IntentSender.SendIntentException) {
                    // Ignore — falls back to manual entry
                }
            }
            .addOnFailureListener {
                // Play Services unavailable or no hint — falls back to manual entry
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GradientStart, GradientEnd),
                    startY = 0f,
                    endY = 600f,
                )
            ),
    ) {
        // Top decorative area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Hero section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 72.dp, bottom = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Logo
                Image(
                    painter = painterResource(id = R.drawable.logo_elgen),
                    contentDescription = "Elgen Rakshak",
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(24.dp)),
                )
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "Elgen Rakshak",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Your Trusted Loyalty Partner",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center,
                )
            }

            // Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 28.dp, bottomEnd = 28.dp),
                colors = CardDefaults.cardColors(containerColor = ElgenSurface),
                elevation = CardDefaults.cardElevation(8.dp),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                ) {
                    Text(
                        text = "Welcome Back!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = ElgenNavy,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Enter your mobile number to continue",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElgenSubText,
                    )
                    Spacer(Modifier.height(28.dp))

                    // Mobile field
                    OutlinedTextField(
                        value = uiState.mobile,
                        onValueChange = viewModel::onMobileChanged,
                        label = { Text("Mobile Number") },
                        placeholder = { Text("10-digit mobile number", color = ElgenSubText) },
                        leadingIcon = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp),
                            ) {
                                Text(
                                    text = "+91",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ElgenNavy,
                                )
                                VerticalDivider(
                                    modifier = Modifier
                                        .height(20.dp)
                                        .padding(horizontal = 8.dp),
                                    color = ElgenOutline,
                                )
                            }
                        },
                        isError = uiState.mobileError != null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                viewModel.sendOtp()
                            },
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ElgenOnBackground,
                            unfocusedTextColor = ElgenOnBackground,
                            focusedBorderColor = ElgenNavy,
                            unfocusedBorderColor = ElgenOutline,
                            errorBorderColor = ElgenError,
                            focusedLabelColor = ElgenNavy,
                            cursorColor = ElgenNavy,
                        ),
                    )
                    if (uiState.mobileError != null) {
                        Text(
                            text = uiState.mobileError!!,
                            color = ElgenError,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 12.dp, top = 4.dp),
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    GradientButton(
                        text = "Send OTP",
                        onClick = { focusManager.clearFocus(); viewModel.sendOtp() },
                        isLoading = uiState.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (uiState.error != null) {
                        Spacer(Modifier.height(16.dp))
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

            Spacer(Modifier.height(32.dp))

            Text(
                text = "By continuing, you agree to our\nTerms of Service & Privacy Policy",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
