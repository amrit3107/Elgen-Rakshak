package com.elgen.rakshak.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.elgen.rakshak.data.models.AccountStatus
import com.elgen.rakshak.ui.components.GradientButton
import com.elgen.rakshak.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun OtpVerificationScreen(
    mobile: String,
    viewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onNavigateToMain: () -> Unit,
    onNavigateToBankSetup: () -> Unit,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    var otpValue by remember { mutableStateOf("") }
    var countdown by remember { mutableIntStateOf(30) }
    var canResend by remember { mutableStateOf(false) }
    var resendTrigger by remember { mutableIntStateOf(0) }

    // Restartable countdown — key changes on each resend
    LaunchedEffect(resendTrigger) {
        countdown = 30
        canResend = false
        while (countdown > 0) {
            delay(1000)
            countdown--
        }
        canResend = true
    }

    // Auto-submit when all 6 digits are entered
    LaunchedEffect(otpValue) {
        if (otpValue.length == 6 && !uiState.isLoading) {
            viewModel.verifyOtp(otpValue)
        }
    }

    // Navigation after OTP verified
    LaunchedEffect(uiState.otpVerified) {
        if (uiState.otpVerified) {
            when {
                uiState.registrationRequired -> onNavigateToRegister()
                uiState.accountStatus == AccountStatus.PENDING_BANK -> onNavigateToBankSetup()
                else -> onNavigateToMain()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GradientStart, GradientEnd),
                    startY = 0f,
                    endY = 500f,
                )
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 52.dp, start = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Hero
            Column(
                modifier = Modifier.padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("✉️", fontSize = 32.sp)
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "OTP Verification",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "We've sent a 6-digit code to\n+91 $mobile",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.80f),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(32.dp))

            // Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = ElgenSurface),
                elevation = CardDefaults.cardElevation(8.dp),
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Enter OTP",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ElgenNavy,
                    )
                    Spacer(Modifier.height(24.dp))

                    // OTP Input boxes
                    OtpInputField(
                        value = otpValue,
                        onValueChange = {
                            if (it.length <= 6 && it.all { c -> c.isDigit() }) {
                                otpValue = it
                            }
                        },
                    )

                    Spacer(Modifier.height(28.dp))

                    GradientButton(
                        text = "Verify OTP",
                        onClick = { viewModel.verifyOtp(otpValue) },
                        enabled = otpValue.length == 6,
                        isLoading = uiState.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(Modifier.height(20.dp))

                    // Resend
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Didn't receive the code? ",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElgenSubText,
                        )
                        if (!canResend) {
                            Text(
                                text = "Resend in ${countdown}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElgenNavy,
                                fontWeight = FontWeight.SemiBold,
                            )
                        } else {
                            TextButton(
                                onClick = {
                                    viewModel.sendOtp()
                                    resendTrigger++
                                },
                                contentPadding = PaddingValues(0.dp),
                            ) {
                                Text(
                                    text = "Resend OTP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ElgenAmber,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    if (uiState.error != null) {
                        Spacer(Modifier.height(12.dp))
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
        }
    }
}

@Composable
private fun OtpInputField(
    value: String,
    onValueChange: (String) -> Unit,
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(contentAlignment = Alignment.Center) {
        // Hidden text field for input
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier
                .focusRequester(focusRequester)
                .size(1.dp),
        )

        // Visual boxes
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            repeat(6) { index ->
                OtpDigitBox(
                    digit = value.getOrNull(index)?.toString() ?: "",
                    isFocused = value.length == index,
                    isError = false,
                    onClick = { focusRequester.requestFocus() },
                )
            }
        }
    }
}

@Composable
private fun OtpDigitBox(
    digit: String,
    isFocused: Boolean,
    isError: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = when {
        isError -> ElgenError
        isFocused -> ElgenNavy
        digit.isNotEmpty() -> ElgenNavyLight
        else -> ElgenOutline
    }
    val bgColor = when {
        digit.isNotEmpty() -> ElgenNavyContainer.copy(alpha = 0.4f)
        else -> ElgenSurface
    }

    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = digit,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = ElgenNavy,
            textAlign = TextAlign.Center,
        )
        if (isFocused && digit.isEmpty()) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(22.dp)
                    .background(ElgenNavy),
            )
        }
    }
}
