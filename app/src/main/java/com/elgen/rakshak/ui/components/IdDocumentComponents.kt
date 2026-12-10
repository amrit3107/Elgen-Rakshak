package com.elgen.rakshak.ui.components

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.elgen.rakshak.ui.theme.ElgenNavy
import com.elgen.rakshak.ui.theme.ElgenOnNavy
import com.elgen.rakshak.ui.theme.ElgenOutlineVariant
import com.elgen.rakshak.ui.theme.ElgenSubText
import com.elgen.rakshak.ui.theme.ElgenSurface
import com.elgen.rakshak.ui.theme.ElgenSurfaceVariant
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.io.File

/**
 * Pair of Aadhar front/back upload tiles. [frontImage]/[backImage] accept either a locally
 * picked [Uri] (pending/just-uploaded preview) or a remote URL [String] already on the
 * carpenter's profile — both are valid Coil models. When [editable] is false (read-only
 * profile view) the tiles have no camera/edit affordance and only open the pager viewer.
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun IdDocumentsSection(
    frontImage: Any?,
    backImage: Any?,
    onFrontPicked: (Uri) -> Unit,
    onBackPicked: (Uri) -> Unit,
    modifier: Modifier = Modifier,
    editable: Boolean = true,
    isUploadingFront: Boolean = false,
    isUploadingBack: Boolean = false,
) {
    var viewerStartIndex by remember { mutableStateOf<Int?>(null) }
    val viewerImages = remember(frontImage, backImage) { listOfNotNull(frontImage, backImage) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        DocumentUploadTile(
            modifier = Modifier.weight(1f),
            label = "Aadhar Front",
            image = frontImage,
            editable = editable,
            isUploading = isUploadingFront,
            onPicked = onFrontPicked,
            onViewImage = { viewerStartIndex = 0 },
        )
        DocumentUploadTile(
            modifier = Modifier.weight(1f),
            label = "Aadhar Back",
            image = backImage,
            editable = editable,
            isUploading = isUploadingBack,
            onPicked = onBackPicked,
            onViewImage = { viewerStartIndex = if (frontImage != null) 1 else 0 },
        )
    }

    viewerStartIndex?.let { startIndex ->
        DocumentImageViewerDialog(
            images = viewerImages,
            initialPage = startIndex,
            onDismiss = { viewerStartIndex = null },
        )
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun DocumentUploadTile(
    modifier: Modifier,
    label: String,
    image: Any?,
    editable: Boolean,
    isUploading: Boolean,
    onPicked: (Uri) -> Unit,
    onViewImage: () -> Unit,
) {
    val context = LocalContext.current
    var showPickerSheet by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    val takePictureLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) pendingCameraUri?.let(onPicked)
        pendingCameraUri = null
    }
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri -> uri?.let(onPicked) }

    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = ElgenSubText)
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, ElgenOutlineVariant, RoundedCornerShape(12.dp))
                .background(ElgenSurfaceVariant)
                .clickable {
                    when {
                        image != null -> onViewImage()
                        editable -> showPickerSheet = true
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            if (image != null) {
                AsyncImage(
                    model = image,
                    contentDescription = label,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddAPhoto, null, tint = ElgenSubText, modifier = Modifier.size(26.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (editable) "Upload" else "Not uploaded",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElgenSubText,
                    )
                }
            }

            if (isUploading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                    )
                }
            }

            if (editable && image != null) {
                IconButton(
                    onClick = { showPickerSheet = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(ElgenNavy),
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Change $label",
                        tint = ElgenOnNavy,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }

    if (showPickerSheet) {
        DocumentSourcePickerSheet(
            onDismiss = { showPickerSheet = false },
            onCameraSelected = {
                showPickerSheet = false
                if (cameraPermissionState.status.isGranted) {
                    val uri = createImageCaptureUri(context)
                    pendingCameraUri = uri
                    takePictureLauncher.launch(uri)
                } else {
                    cameraPermissionState.launchPermissionRequest()
                }
            },
            onGallerySelected = {
                showPickerSheet = false
                galleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DocumentSourcePickerSheet(
    onDismiss: () -> Unit,
    onCameraSelected: () -> Unit,
    onGallerySelected: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = ElgenSurface) {
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Text(
                text = "Upload Document",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
            PickerSheetRow(Icons.Default.CameraAlt, "Take Photo", onCameraSelected)
            PickerSheetRow(Icons.Default.PhotoLibrary, "Choose from Gallery", onGallerySelected)
        }
    }
}

@Composable
private fun PickerSheetRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = ElgenNavy, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun DocumentImageViewerDialog(
    images: List<Any>,
    initialPage: Int,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { images.size })
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                AsyncImage(
                    model = images[page],
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(8.dp),
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
            if (images.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    repeat(images.size) { index ->
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (index == pagerState.currentPage) Color.White
                                    else Color.White.copy(alpha = 0.4f),
                                ),
                        )
                    }
                }
            }
        }
    }
}

private fun createImageCaptureUri(context: Context): Uri {
    val imagesDir = File(context.cacheDir, "captured_images").apply { mkdirs() }
    val file = File(imagesDir, "aadhar_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}
