package com.elgen.rakshak.ui.screens.home

import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.elgen.rakshak.data.models.Banner
import com.elgen.rakshak.ui.components.ElgenTopBar
import com.elgen.rakshak.ui.components.KpiCard
import com.elgen.rakshak.ui.components.NotificationBell
import com.elgen.rakshak.ui.components.SectionHeader
import com.elgen.rakshak.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToScan: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToReimbursements: () -> Unit,
    onNavigateToNotifications: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    // Re-fetch every time Home becomes the active screen again (tab switch, back navigation, app resume).
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    Scaffold(
        topBar = {
            ElgenTopBar(
                title = "Elgen Rakshak",
                walletPoints = uiState.walletPoints,
                onWalletClick = onNavigateToWallet,
                actions = {
                    NotificationBell(
                        unreadCount = uiState.unreadNotificationCount,
                        onClick = onNavigateToNotifications,
                    )
                },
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
            // Greeting strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(ElgenNavy, ElgenNavy.copy(alpha = 0.85f)),
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                Column {
                    Text(
                        text = "Hello, ${uiState.userName.ifBlank { "Carpenter" }} 👋",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Scan QR codes to earn reward points",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Banner Carousel
            if (uiState.banners.isNotEmpty()) {
                BannerCarousel(banners = uiState.banners)
                Spacer(Modifier.height(20.dp))
            }

            // Stats
            SectionHeader(
                title = "Your Stats",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KpiCard(
                    label = "Total Scans",
                    value = (uiState.stats?.totalScans ?: 0).toString(),
                    icon = Icons.Default.QrCodeScanner,
                    iconTint = ElgenNavy,
                    modifier = Modifier.weight(1f),
                )
                KpiCard(
                    label = "Total Points",
                    value = (uiState.stats?.totalPoints ?: 0).toString(),
                    icon = Icons.Default.Stars,
                    iconTint = ElgenAmber,
                    containerColor = ElgenAmberContainer.copy(alpha = 0.5f),
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(24.dp))

            // Wallet highlight
            WalletHighlightCard(
                points = uiState.walletPoints,
                onTap = onNavigateToWallet,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            Spacer(Modifier.height(24.dp))

            // Quick Links
            SectionHeader(
                title = "Quick Actions",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(12.dp))

            QuickActionsGrid(
                onScan = onNavigateToScan,
                onHistory = onNavigateToHistory,
                onWallet = onNavigateToWallet,
                onReimbursements = onNavigateToReimbursements,
                modifier = Modifier.padding(horizontal = 20.dp),
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BannerCarousel(banners: List<Banner>) {
    val pagerState = rememberPagerState { banners.size }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3500)
            pagerState.animateScrollToPage(
                page = (pagerState.currentPage + 1) % banners.size,
                animationSpec = tween(600),
            )
        }
    }

    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(horizontal = 20.dp),
            pageSpacing = 12.dp,
        ) { page ->
            BannerCard(banner = banners[page])
        }

        Spacer(Modifier.height(10.dp))

        // Page indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(banners.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(if (isSelected) 20.dp else 6.dp, 6.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) ElgenNavy else ElgenOutline),
                )
            }
        }
    }
}

@Composable
private fun BannerCard(banner: Banner) {
    val gradients = listOf(
        listOf(Color(0xFF1A3C6B), Color(0xFF2E5FA3)),
        listOf(Color(0xFFB85A05), Color(0xFFE8750A)),
        listOf(Color(0xFF1B5E20), Color(0xFF388E3C)),
    )
    val gradientIndex = banner.id.hashCode().let { Math.abs(it) % gradients.size }

    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(gradients[gradientIndex])),
        ) {
            if (banner.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = banner.imageUrl,
                    contentDescription = banner.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            // Overlay content
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp),
            ) {
                banner.title?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletHighlightCard(
    points: Int,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onTap),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(ElgenAmber, ElgenAmberLight))
                )
                .padding(20.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Wallet Balance",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                    Text(
                        text = "$points pts",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    )
                    Text(
                        text = "≈ ₹${"%.0f".format(points.toDouble())}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.White,
                )
            }
        }
    }
}

@Composable
private fun QuickActionsGrid(
    onScan: () -> Unit,
    onHistory: () -> Unit,
    onWallet: () -> Unit,
    onReimbursements: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actions = listOf(
        Triple("Scan QR", Icons.Default.QrCodeScanner, onScan),
        Triple("History", Icons.Default.History, onHistory),
        Triple("Wallet", Icons.Default.AccountBalanceWallet, onWallet),
        Triple("Reimburse", Icons.Default.RequestPage, onReimbursements),
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        actions.forEach { (label, icon, onClick) ->
            QuickActionItem(
                label = label,
                icon = icon,
                onClick = onClick,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun QuickActionItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ElgenSurface),
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElgenNavyContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = ElgenNavy,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = ElgenOnBackground,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}
