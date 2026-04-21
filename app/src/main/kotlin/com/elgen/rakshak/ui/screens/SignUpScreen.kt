package com.elgen.rakshak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.elgen.rakshak.ui.theme.Amber40
import com.elgen.rakshak.ui.theme.Brown40
import com.elgen.rakshak.ui.theme.PointsGreen
import com.elgen.rakshak.viewmodel.AuthViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PAN_REGEX = Regex("^[A-Z]{5}[0-9]{4}[A-Z]$")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    phone: String,
    onSignedUp: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    var name by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var aadhar by remember { mutableStateOf("") }
    var pan by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf("") }
    var dobError by remember { mutableStateOf("") }
    var aadharError by remember { mutableStateOf("") }
    var panError by remember { mutableStateOf("") }
    var addressError by remember { mutableStateOf("") }

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    val authState by authViewModel.authState.collectAsState()

    fun validate(): Boolean {
        var ok = true
        nameError = when {
            name.isBlank() -> "Full name is required"; also { ok = false }
            name.trim().length < 2 -> "Name must be at least 2 characters"; also { ok = false }
            else -> ""
        }
        dobError = when {
            dob.isBlank() -> "Date of birth is required"; also { ok = false }
            else -> ""
        }
        aadharError = when {
            aadhar.isBlank() -> "Aadhar number is required"; also { ok = false }
            aadhar.length != 12 -> "Aadhar must be 12 digits"; also { ok = false }
            else -> ""
        }
        panError = when {
            pan.isBlank() -> "PAN number is required"; also { ok = false }
            !PAN_REGEX.matches(pan) -> "Enter valid PAN (e.g. ABCDE1234F)"; also { ok = false }
            else -> ""
        }
        addressError = when {
            address.isBlank() -> "Address is required"; also { ok = false }
            address.trim().length < 10 -> "Please enter a complete address"; also { ok = false }
            else -> ""
        }
        return ok
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        dob = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            .format(Date(millis))
                        dobError = ""
                    }
                    showDatePicker = false
                }) { Text("OK", color = Brown40) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Brown40, Color(0xFF4E342E)),
                    endY = 320f
                )
            )
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 0.dp)
                .padding(top = 40.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Handyman,
                contentDescription = null,
                tint = Amber40,
                modifier = Modifier.size(52.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Create Account",
                style = MaterialTheme.typography.headlineLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Join as a Carpenter",
                style = MaterialTheme.typography.bodyMedium.copy(color = Amber40)
            )
        }

        // Form card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp)
            ) {
                SectionHeader(title = "Personal Details")

                Spacer(modifier = Modifier.height(16.dp))

                // Full Name
                FormField(
                    value = name,
                    onValueChange = { name = it; nameError = "" },
                    label = "Full Name",
                    icon = Icons.Default.Person,
                    error = nameError,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Mobile (read-only)
                FormField(
                    value = "+91 $phone",
                    onValueChange = {},
                    label = "Mobile Number",
                    icon = Icons.Default.Phone,
                    error = "",
                    enabled = false
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Date of Birth — tappable, opens DatePicker
                OutlinedTextField(
                    value = dob,
                    onValueChange = {},
                    label = { Text("Date of Birth") },
                    leadingIcon = {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                    },
                    placeholder = { Text("DD/MM/YYYY") },
                    readOnly = true,
                    isError = dobError.isNotEmpty(),
                    supportingText = if (dobError.isNotEmpty()) {
                        { Text(dobError, color = MaterialTheme.colorScheme.error) }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    enabled = false,
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = if (dobError.isNotEmpty())
                            MaterialTheme.colorScheme.error
                        else
                            MaterialTheme.colorScheme.outline,
                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                SectionDivider()

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader(title = "Identity Verification")

                Spacer(modifier = Modifier.height(16.dp))

                // Aadhar
                FormField(
                    value = formatAadhar(aadhar),
                    onValueChange = {
                        val digits = it.filter(Char::isDigit)
                        if (digits.length <= 12) {
                            aadhar = digits
                            aadharError = ""
                        }
                    },
                    label = "Aadhar Number",
                    icon = Icons.Default.CreditCard,
                    error = aadharError,
                    placeholder = "XXXX XXXX XXXX",
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    ),
                    supportingHint = if (aadharError.isEmpty()) "12-digit Aadhar card number" else null
                )

                Spacer(modifier = Modifier.height(14.dp))

                // PAN
                FormField(
                    value = pan,
                    onValueChange = {
                        val filtered = it.filter { c -> c.isLetterOrDigit() }.uppercase()
                        if (filtered.length <= 10) {
                            pan = filtered
                            panError = ""
                        }
                    },
                    label = "PAN Number",
                    icon = Icons.Default.Badge,
                    error = panError,
                    placeholder = "ABCDE1234F",
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    supportingHint = if (panError.isEmpty()) "10-character PAN card number" else null
                )

                Spacer(modifier = Modifier.height(20.dp))

                SectionDivider()

                Spacer(modifier = Modifier.height(20.dp))

                SectionHeader(title = "Address")

                Spacer(modifier = Modifier.height(16.dp))

                // Address (multi-line)
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; addressError = "" },
                    label = { Text("Full Address") },
                    leadingIcon = {
                        Icon(Icons.Default.Home, contentDescription = null)
                    },
                    placeholder = { Text("House No., Street, City, State, PIN") },
                    minLines = 3,
                    maxLines = 5,
                    isError = addressError.isNotEmpty(),
                    supportingText = if (addressError.isNotEmpty()) {
                        { Text(addressError, color = MaterialTheme.colorScheme.error) }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Welcome bonus badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PointsGreen.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🎁", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.size(10.dp))
                    Column {
                        Text(
                            text = "Welcome Bonus: 200 Points",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = PointsGreen,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Awarded instantly after registration",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (validate()) {
                            authViewModel.signUp(
                                name = name.trim(),
                                phone = phone,
                                dob = dob,
                                aadhar = aadhar,
                                pan = pan,
                                address = address.trim(),
                                onSuccess = onSignedUp
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !authState.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = Brown40),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (authState.isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            "Create Account",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Your information is safe and encrypted",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.Gray,
                        fontWeight = FontWeight.Normal
                    ),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = Brown40
        )
    )
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    error: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    supportingHint: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        placeholder = if (placeholder.isNotEmpty()) ({ Text(placeholder, color = Color.LightGray) }) else null,
        singleLine = true,
        enabled = enabled,
        isError = error.isNotEmpty(),
        supportingText = when {
            error.isNotEmpty() -> ({ Text(error, color = MaterialTheme.colorScheme.error) })
            supportingHint != null -> ({ Text(supportingHint, color = Color.Gray) })
            else -> null
        },
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    )
}

private fun formatAadhar(digits: String): String {
    return buildString {
        digits.forEachIndexed { index, c ->
            if (index > 0 && index % 4 == 0) append(' ')
            append(c)
        }
    }
}
