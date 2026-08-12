package com.elgen.rakshak.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.elgen.rakshak.ui.theme.*

/**
 * Shared address form used by Registration and Edit Profile. PIN code drives an
 * India-Post lookup (wired up by the caller's ViewModel):
 * - On success ([isAddressAutoFilled] = true): State and District show the
 *   looked-up values and are locked. City stays an *enabled* dropdown — a
 *   pincode can cover several localities, so the user still picks the right
 *   one from [cityOptions] (the lookup's post-office names) — or picks
 *   "Other" to type a locality that isn't in that list.
 * - On failure: the caller flips [isAddressAutoFilled] back to false and
 *   blanks State/District/City, so all three fall back to manual entry —
 *   State dropdown first, then District dropdown scoped to the chosen State
 *   via [districtsByState]. City has no bundled fallback list, so it's a
 *   plain free-text field in this case.
 */
@Composable
fun AddressDetailsFields(
    addressLine1: String,
    onAddressLine1Change: (String) -> Unit,
    addressError: String?,
    addressLine2: String,
    onAddressLine2Change: (String) -> Unit,
    pinCode: String,
    onPinCodeChange: (String) -> Unit,
    pinCodeError: String?,
    isPinCodeLookupLoading: Boolean,
    state: String,
    onStateChange: (String) -> Unit,
    district: String,
    onDistrictChange: (String) -> Unit,
    city: String,
    onCityChange: (String) -> Unit,
    cityError: String?,
    cityOptions: List<String>,
    isAddressAutoFilled: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ElgenTextField(
            value = addressLine1,
            onValueChange = onAddressLine1Change,
            label = "Address Line 1 *",
            isError = addressError != null,
            errorMessage = addressError,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
        )

        ElgenTextField(
            value = addressLine2,
            onValueChange = onAddressLine2Change,
            label = "Address Line 2 (Optional)",
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
        )

        ElgenTextField(
            value = pinCode,
            onValueChange = onPinCodeChange,
            label = "PIN Code *",
            isError = pinCodeError != null,
            errorMessage = pinCodeError,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
            trailingIcon = if (isPinCodeLookupLoading) {
                {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = ElgenNavy,
                    )
                }
            } else null,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LocationDropdownField(
                label = "State *",
                value = state,
                options = indianStates,
                enabled = !isAddressAutoFilled,
                onOptionSelected = onStateChange,
                modifier = Modifier.weight(1f),
            )
            val resolvedDistrictOptions =
                if (isAddressAutoFilled) emptyList() else districtsByState[state].orEmpty()
            LocationDropdownField(
                label = "District",
                value = district,
                options = resolvedDistrictOptions,
                enabled = if (isAddressAutoFilled) false else resolvedDistrictOptions.isNotEmpty(),
                onOptionSelected = onDistrictChange,
                placeholder = if (!isAddressAutoFilled && state.isBlank()) "Select state first" else "Select district",
                modifier = Modifier.weight(1f),
            )
        }

        if (!isAddressAutoFilled) {
            // No bundled city list to drive a dropdown from once PIN lookup has failed —
            // unlike State/District, city names are too granular to curate up front.
            ElgenTextField(
                value = city,
                onValueChange = onCityChange,
                label = "City *",
                isError = cityError != null,
                errorMessage = cityError,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Done,
                ),
            )
        } else {
            // Defaults to manual entry if the current city (e.g. an existing saved profile)
            // doesn't match any of the freshly looked-up post-office names.
            var isCityManualEntry by remember(cityOptions) {
                mutableStateOf(city.isNotBlank() && cityOptions.isNotEmpty() && city !in cityOptions)
            }
            if (isCityManualEntry) {
                ElgenTextField(
                    value = city,
                    onValueChange = onCityChange,
                    label = "City *",
                    isError = cityError != null,
                    errorMessage = cityError,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                )
            } else {
                LocationDropdownField(
                    label = "City *",
                    value = city,
                    options = cityOptions,
                    enabled = cityOptions.isNotEmpty(),
                    onOptionSelected = onCityChange,
                    placeholder = "Select city",
                    isError = cityError != null,
                    errorMessage = cityError,
                    allowManualEntry = true,
                    onManualEntryRequested = {
                        isCityManualEntry = true
                        onCityChange("")
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LocationDropdownField(
    label: String,
    value: String,
    options: List<String>,
    enabled: Boolean,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    allowManualEntry: Boolean = false,
    onManualEntryRequested: () -> Unit = {},
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        ExposedDropdownMenuBox(
            expanded = expanded && enabled,
            onExpandedChange = { if (enabled) expanded = it },
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                isError = isError,
                label = { Text(label) },
                placeholder = placeholder?.let { { Text(it, color = ElgenSubText) } },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded && enabled)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = enabled),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = ElgenOnBackground,
                    unfocusedTextColor = ElgenOnBackground,
                    disabledTextColor = ElgenSubText,
                    focusedBorderColor = ElgenNavy,
                    unfocusedBorderColor = ElgenOutline,
                    disabledBorderColor = ElgenOutlineVariant,
                    disabledContainerColor = ElgenSurfaceVariant,
                    errorBorderColor = ElgenError,
                    focusedLabelColor = ElgenNavy,
                    unfocusedLabelColor = ElgenOnSurfaceVariant,
                    disabledLabelColor = ElgenSubText,
                ),
            )
            ExposedDropdownMenu(
                expanded = expanded && enabled,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 280.dp),
                containerColor = ElgenSurface,
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (option == value) ElgenNavy else ElgenOnBackground,
                                fontWeight = if (option == value) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        },
                    )
                }
                if (allowManualEntry) {
                    if (options.isNotEmpty()) ElgenDivider()
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Other (type manually)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ElgenNavy,
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                        onClick = {
                            expanded = false
                            onManualEntryRequested()
                        },
                    )
                }
            }
        }
        if (isError && !errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = ElgenError,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp),
            )
        }
    }
}
