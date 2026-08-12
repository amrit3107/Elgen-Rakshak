package com.elgen.rakshak.ui.screens.scan

import android.Manifest
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.elgen.rakshak.ui.components.GradientButton
import com.elgen.rakshak.ui.theme.*
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ScanScreen(viewModel: ScanViewModel = hiltViewModel()) {
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val uiState by viewModel.uiState.collectAsState()
    var showManualEntry by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!cameraPermission.status.isGranted) {
            cameraPermission.launchPermissionRequest()
        }
    }

    // Close the manual-entry dialog once the scan resolves — the result/error sheet takes over
    LaunchedEffect(uiState.scanResult, uiState.error) {
        if (uiState.scanResult != null || uiState.error != null) {
            showManualEntry = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        if (cameraPermission.status.isGranted && uiState.scanResult == null) {
            // Camera preview
            CameraPreview(
                onQrDetected = { qrCode ->
                    if (!uiState.isScanning) viewModel.processScan(qrCode)
                },
            )

            // Scan overlay
            ScannerOverlay()

            // Top label
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 60.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "Scan QR Code",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Point your camera at a plywood QR code",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 40.dp),
                )
            }

            if (uiState.isScanning) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = ElgenAmber)
                }
            }

            // Fallback for damaged/unreadable QR codes
            TextButton(
                onClick = { showManualEntry = true },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp),
            ) {
                Icon(Icons.Default.Keyboard, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "QR damaged? Enter code manually",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        } else if (!cameraPermission.status.isGranted) {
            PermissionDeniedContent(
                onRequestPermission = { cameraPermission.launchPermissionRequest() },
                onManualEntry = { showManualEntry = true },
            )
        }

        // Scan result overlay
        uiState.scanResult?.let { result ->
            ScanResultSheet(
                result = result,
                onDismiss = viewModel::dismissResult,
            )
        }

        uiState.error?.let { error ->
            ScanErrorSheet(
                error = error,
                onDismiss = viewModel::dismissError,
            )
        }

        if (showManualEntry) {
            ManualCodeEntryDialog(
                isSubmitting = uiState.isScanning,
                onSubmit = { code -> viewModel.processScan(code) },
                onDismiss = { showManualEntry = false },
            )
        }
    }
}

@Composable
private fun CameraPreview(onQrDetected: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember { BarcodeScanning.getClient() }
    var lastScanned by remember { mutableStateOf("") }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(executor) { imageProxy ->
                            val mediaImage = imageProxy.image
                            if (mediaImage != null) {
                                val image = InputImage.fromMediaImage(
                                    mediaImage,
                                    imageProxy.imageInfo.rotationDegrees,
                                )
                                scanner.process(image)
                                    .addOnSuccessListener { barcodes ->
                                        barcodes.firstOrNull { it.valueType == Barcode.TYPE_TEXT }
                                            ?.rawValue
                                            ?.let { value ->
                                                if (value != lastScanned) {
                                                    lastScanned = value
                                                    onQrDetected(value)
                                                }
                                            }
                                    }
                                    .addOnCompleteListener { imageProxy.close() }
                            } else {
                                imageProxy.close()
                            }
                        }
                    }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis,
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun ScannerOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val scanLineOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "scan_line_offset",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Dark overlay with cutout effect
        val cutoutSize = 260.dp
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(cutoutSize)
        ) {
            // Scanner frame
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(2.dp, ElgenAmber, RoundedCornerShape(16.dp)),
            ) {
                // Corner decorations
                CornerDecoration(Alignment.TopStart, Modifier.align(Alignment.TopStart))
                CornerDecoration(Alignment.TopEnd, Modifier.align(Alignment.TopEnd))
                CornerDecoration(Alignment.BottomStart, Modifier.align(Alignment.BottomStart))
                CornerDecoration(Alignment.BottomEnd, Modifier.align(Alignment.BottomEnd))
            }

            // Scan line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .padding(horizontal = 8.dp)
                    .background(ElgenAmber.copy(alpha = 0.8f))
                    .offset(y = (scanLineOffset * 240).dp)
                    .clip(RoundedCornerShape(1.dp)),
            )
        }
    }
}

@Composable
private fun CornerDecoration(
    alignment: Alignment,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(24.dp)
            .padding(2.dp),
    ) {
        // Corner L-shape drawn using borders
        Box(
            modifier = Modifier
                .size(24.dp)
                .border(
                    width = 3.dp,
                    color = ElgenAmber,
                    shape = RoundedCornerShape(4.dp),
                ),
        )
    }
}

@Composable
private fun PermissionDeniedContent(
    onRequestPermission: () -> Unit,
    onManualEntry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ElgenBackground)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(ElgenNavyContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = null,
                tint = ElgenNavy,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Camera Permission Required",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = ElgenOnBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Please allow camera access to scan QR codes on plywood sheets.",
            style = MaterialTheme.typography.bodyMedium,
            color = ElgenSubText,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        GradientButton(
            text = "Grant Permission",
            onClick = onRequestPermission,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onManualEntry) {
            Text("Enter code manually instead", color = ElgenNavy, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ScanResultSheet(
    result: ScanResultData,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = ElgenSurface),
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(ElgenSuccessContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = ElgenSuccess,
                        modifier = Modifier.size(40.dp),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("Scan Successful!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ElgenSuccess)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = result.productName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ElgenOnBackground,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "SKU: ${result.productSku}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElgenSubText,
                )
                Spacer(Modifier.height(20.dp))
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = ElgenAmberContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Points Earned", style = MaterialTheme.typography.bodySmall, color = ElgenSubText)
                            Text(
                                "+${result.pointsAwarded} pts",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = ElgenAmber,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Balance", style = MaterialTheme.typography.bodySmall, color = ElgenSubText)
                            Text(
                                "${result.totalPoints} pts",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ElgenNavy,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                GradientButton(text = "Continue Scanning", onClick = onDismiss, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ManualCodeEntryDialog(
    isSubmitting: Boolean,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var code by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Keyboard, contentDescription = null, tint = ElgenNavy) },
        title = { Text("Enter Code Manually", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    text = "If the QR code is damaged or won't scan, type the code printed on the product.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElgenSubText,
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Product Code") },
                    singleLine = true,
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(code.trim()) },
                enabled = code.isNotBlank() && !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = ElgenNavy),
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("Submit", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Cancel") }
        },
        containerColor = ElgenSurface,
    )
}

@Composable
private fun ScanErrorSheet(error: String, onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = ElgenSurface),
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(ElgenErrorContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Error, null, tint = ElgenError, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text("Scan Failed", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ElgenError)
                Spacer(Modifier.height(8.dp))
                Text(error, style = MaterialTheme.typography.bodyMedium, color = ElgenSubText, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Text("Try Again", color = ElgenNavy)
                }
            }
        }
    }
}
