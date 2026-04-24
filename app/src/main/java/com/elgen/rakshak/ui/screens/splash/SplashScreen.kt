package com.elgen.rakshak.ui.screens.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.elgen.rakshak.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToMain: () -> Unit,
    onNavigateToBankSetup: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel(),
) {
    val authState by viewModel.authState.collectAsState()
    var visible by remember { mutableStateOf(false) }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(800),
        label = "splash_alpha",
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.8f,
        animationSpec = tween(800),
        label = "splash_scale",
    )

    LaunchedEffect(Unit) {
        delay(200)
        visible = true
        delay(2000)
        when (authState) {
            SplashAuthState.NOT_LOGGED_IN -> onNavigateToLogin()
            SplashAuthState.PENDING_BANK -> onNavigateToBankSetup()
            SplashAuthState.ACTIVE -> onNavigateToMain()
            SplashAuthState.LOADING -> { /* wait */ }
        }
    }

    LaunchedEffect(authState) {
        if (authState != SplashAuthState.LOADING && visible) {
            delay(500)
            when (authState) {
                SplashAuthState.NOT_LOGGED_IN -> onNavigateToLogin()
                SplashAuthState.PENDING_BANK -> onNavigateToBankSetup()
                SplashAuthState.ACTIVE -> onNavigateToMain()
                else -> Unit
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ElgenNavyDark, ElgenNavy, GradientEnd),
                )
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Background pattern dots
        repeat(5) { i ->
            Box(
                modifier = Modifier
                    .size((80 + i * 60).dp)
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.02f + i * 0.01f)),
            )
        }

        Column(
            modifier = Modifier
                .scale(scale)
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Logo
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ER",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "Elgen Rakshak",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Your Trusted Loyalty Partner",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(48.dp))

            // Loading indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(3) { i ->
                    var dotAlpha by remember { mutableStateOf(0.3f) }
                    val animDotAlpha by animateFloatAsState(
                        targetValue = dotAlpha,
                        animationSpec = tween(400),
                        label = "dot_$i",
                    )
                    LaunchedEffect(Unit) {
                        delay(i * 200L)
                        while (true) {
                            dotAlpha = 1f
                            delay(400)
                            dotAlpha = 0.3f
                            delay(800)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = animDotAlpha)),
                    )
                }
            }
        }

        Text(
            text = "Powered by Elgen Industries",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.4f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp),
        )
    }
}
