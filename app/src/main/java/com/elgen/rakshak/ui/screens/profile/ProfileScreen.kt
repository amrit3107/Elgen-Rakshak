package com.elgen.rakshak.ui.screens.profile

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.elgen.rakshak.BuildConfig
import com.elgen.rakshak.data.models.BankAccountStatus
import com.elgen.rakshak.ui.components.ElgenDivider
import com.elgen.rakshak.ui.components.ElgenTopBar
import com.elgen.rakshak.ui.components.GradientButton
import com.elgen.rakshak.ui.components.IdDocumentsSection
import com.elgen.rakshak.ui.theme.ElgenBackground
import com.elgen.rakshak.ui.theme.ElgenError
import com.elgen.rakshak.ui.theme.ElgenNavy
import com.elgen.rakshak.ui.theme.ElgenNavyContainer
import com.elgen.rakshak.ui.theme.ElgenOnBackground
import com.elgen.rakshak.ui.theme.ElgenOnNavy
import com.elgen.rakshak.ui.theme.ElgenSubText
import com.elgen.rakshak.ui.theme.ElgenSuccess
import com.elgen.rakshak.ui.theme.ElgenSurface
import com.elgen.rakshak.ui.theme.ElgenWarning

private fun openWhatsAppSupport(context: Context, whatsappNumber: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$whatsappNumber"))
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No app found to open WhatsApp", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    onNavigateToBankSetup: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Re-fetch every time Profile becomes the active screen again (e.g. returning from Edit Profile).
    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    Scaffold(
        topBar = {
            ElgenTopBar(
                title = "Profile",
                walletPoints = uiState.walletPoints,
                actions = {
                    IconButton(onClick = onNavigateToEditProfile) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = ElgenOnNavy
                        )
                    }
                },
            )
        },
        // Bottom dropped: this screen only ever appears as a tab under MainScreen, whose own
        // bottom nav bar already reserves/covers the system navigation bar inset. Reserving it
        // again here (the Scaffold default) would double-count it and leave a grey gap between
        // this screen's content and the nav bar.
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
        containerColor = ElgenBackground,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = ElgenNavy,
                    )
                }

                uiState.error != null && uiState.profile == null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            Icons.Default.WifiOff,
                            contentDescription = null,
                            tint = ElgenSubText,
                            modifier = Modifier.size(48.dp),
                        )
                        Text(
                            text = uiState.error!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElgenSubText,
                            textAlign = TextAlign.Center,
                        )
                        GradientButton(
                            text = "Retry",
                            onClick = viewModel::loadProfile,
                            modifier = Modifier.fillMaxWidth(0.5f),
                        )
                    }
                }

                else -> {
                    ProfileContent(
                        uiState = uiState,
                        onLogoutClick = { showLogoutDialog = true },
                        onNavigateToBankSetup = onNavigateToBankSetup,
                        onNavigateToNotifications = onNavigateToNotifications,
                    )
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = { Icon(Icons.Default.Logout, null, tint = ElgenError) },
            title = { Text("Logout", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                        onLogout()
                    },
                ) {
                    Text("Logout", color = ElgenError, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            },
            containerColor = ElgenSurface,
        )
    }
}

@Composable
private fun ProfileContent(
    uiState: ProfileUiState,
    onLogoutClick: () -> Unit,
    onNavigateToBankSetup: () -> Unit,
    onNavigateToNotifications: () -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // Header card
        /*  Box(
              modifier = Modifier
                  .fillMaxWidth()
                  .background(Brush.verticalGradient(listOf(ElgenNavy, ElgenNavyLight)))
                  .padding(24.dp),
          ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                      modifier = Modifier
                          .size(64.dp)
                          .clip(CircleShape)
                          .background(Color.White.copy(alpha = 0.2f)),
                      contentAlignment = Alignment.Center,
                  ) {
                      Text(
                          text = uiState.profile?.fullName?.firstOrNull()?.uppercase() ?: "C",
                          style = MaterialTheme.typography.headlineSmall,
                          color = Color.White,
                          fontWeight = FontWeight.ExtraBold,
                      )
                  }
                  Spacer(Modifier.width(16.dp))
                  Column {
                      Text(
                          text = uiState.profile?.fullName ?: "",
                          style = MaterialTheme.typography.titleMedium,
                          color = Color.White,
                          fontWeight = FontWeight.Bold,
                      )
                      Text(
                          text = uiState.profile?.mobile?.let { "+91 $it" } ?: "",
                          style = MaterialTheme.typography.bodySmall,
                          color = Color.White.copy(alpha = 0.8f),
                      )
                      Spacer(Modifier.height(6.dp))
                      AccountStatusChip(status = uiState.profile?.status?.name ?: "")
                  }
              }
          }

          Spacer(Modifier.height(16.dp))
  */
        // Personal Details
        ProfileSectionCard(title = "Personal Details", icon = Icons.Default.Person) {
            uiState.profile?.let { profile ->
                ProfileRow("Full Name", profile.fullName)
                ProfileRow("Mobile", "+91 ${profile.mobile}")
                profile.email?.takeIf { it.isNotBlank() }?.let { ProfileRow("Email", it) }
                if (!profile.addressLine1.isNullOrBlank()) {
                    ProfileRow(
                        "Address",
                        buildAddress(
                            profile.addressLine1,
                            profile.addressLine2,
                            profile.city,
                            profile.state,
                            profile.pinCode
                        ),
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Identity Documents
        ProfileSectionCard(title = "Identity Documents", icon = Icons.Default.Badge) {
            IdDocumentsSection(
                frontImage = uiState.profile?.aadharFrontUrl,
                backImage = uiState.profile?.aadharBackUrl,
                onFrontPicked = {},
                onBackPicked = {},
                editable = false,
            )
        }

        Spacer(Modifier.height(12.dp))

        // Bank Details
        ProfileSectionCard(title = "Bank Details", icon = Icons.Default.AccountBalance) {
            uiState.profile?.bankAccount?.let { bank ->
                ProfileRow("Account Number", bank.accountNumberMasked)
                ProfileRow("IFSC Code", bank.ifscCode)
                ProfileRow("Account Holder", bank.accountHolderName)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Status", style = MaterialTheme.typography.bodySmall, color = ElgenSubText)
                    BankStatusChip(bank.status)
                }
            } ?: run {
                Text(
                    text = "No bank account linked",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElgenSubText,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onNavigateToBankSetup,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElgenNavy,
                        contentColor = ElgenOnNavy,
                    ),
                ) {
                    Icon(
                        Icons.Default.Add,
                        null,
                        modifier = Modifier.size(16.dp),
                        tint = ElgenOnNavy
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Add Bank Account",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElgenOnNavy
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Account Actions
        ProfileSectionCard(title = "Account", icon = Icons.Default.Settings) {
            ProfileActionRow(
                icon = Icons.Default.Notifications,
                label = "Notifications",
                onClick = onNavigateToNotifications,
            )
            ElgenDivider(modifier = Modifier.padding(vertical = 2.dp))
            ProfileActionRow(
                icon = Icons.Default.Help,
                label = "Help & Support",
                onClick = { openWhatsAppSupport(context, uiState.supportWhatsappNumber) },
            )
            ElgenDivider(modifier = Modifier.padding(vertical = 2.dp))
            ProfileActionRow(
                icon = Icons.Default.Logout,
                label = "Logout",
                onClick = onLogoutClick,
                tint = ElgenError,
            )
            ElgenDivider(modifier = Modifier.padding(vertical = 2.dp))
            ProfileActionRow(
                icon = Icons.Default.DeleteOutline,
                label = "Delete Account",
                onClick = {},
                tint = ElgenSubText,
                enabled = false,
                subtitle = "Contact support to delete your account",
            )
        }

        Text(
            text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            style = MaterialTheme.typography.labelSmall,
            color = ElgenSubText,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenSurface),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ElgenNavyContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, null, tint = ElgenNavy, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ElgenNavy,
                )
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun ProfileRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = ElgenSubText)
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = ElgenOnBackground,
            fontWeight = FontWeight.Medium
        )
    }
    ElgenDivider(modifier = Modifier.padding(bottom = 2.dp))
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color = ElgenOnBackground,
    enabled: Boolean = true,
    subtitle: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            null,
            tint = if (enabled) tint else ElgenSubText,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) tint else ElgenSubText,
                fontWeight = FontWeight.Medium,
            )
            subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = ElgenSubText)
            }
        }
        if (enabled) {
            Icon(
                Icons.Default.ChevronRight,
                null,
                tint = ElgenSubText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AccountStatusChip(status: String) {
    val (color, label) = when (status) {
        "ACTIVE" -> ElgenSuccess to "Active"
        "PENDING_BANK" -> ElgenWarning to "Pending Bank"
        "PENDING_APPROVAL" -> ElgenWarning to "Pending Approval"
        "SUSPENDED" -> ElgenError to "Suspended"
        else -> ElgenSubText to "Unknown"
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.2f),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun BankStatusChip(status: BankAccountStatus) {
    val (color, label) = when (status) {
        BankAccountStatus.VERIFIED -> ElgenSuccess to "Verified"
        BankAccountStatus.PENDING -> ElgenWarning to "Pending Approval"
        BankAccountStatus.REJECTED -> ElgenError to "Rejected"
    }
    Surface(shape = RoundedCornerShape(20.dp), color = color.copy(alpha = 0.12f)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

private fun buildAddress(
    line1: String?,
    line2: String?,
    city: String?,
    state: String?,
    pin: String?
): String {
    return buildString {
        if (!line1.isNullOrBlank()) append(line1)
        if (!line2.isNullOrBlank()) append(", $line2")
        if (!city.isNullOrBlank()) append(", $city")
        if (!state.isNullOrBlank()) append(", $state")
        if (!pin.isNullOrBlank()) append(" - $pin")
    }
}
