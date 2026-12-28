package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.AppTheme
import com.example.util.Formatters
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

data class BarcodeScanFeedback(
    val message: String,
    val isSuccess: Boolean,
    val scannedCode: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

/**
 * Full-screen CameraX + on-device ML Kit Barcode & QR Code scanner dialog.
 * Works 100% offline with runtime CAMERA permission handling, torch toggle,
 * single-shot capture (item editor), or continuous checkout scanning (home screen).
 */
@Composable
fun BarcodeScannerDialog(
    title: String,
    subtitle: String,
    continuous: Boolean,
    cartCount: Int = 0,
    usePersianDigits: Boolean = true,
    scanFeedback: BarcodeScanFeedback? = null,
    onOpenInvoices: (() -> Unit)? = null,
    onBarcodeScanned: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val p = AppTheme.palette
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val latestOnScanned by rememberUpdatedState(onBarcodeScanned)
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionRequestedOnce by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var showManualInput by remember { mutableStateOf(false) }
    var manualCode by remember { mutableStateOf("") }
    var cameraError by remember { mutableStateOf<String?>(null) }

    var lastCode by remember { mutableStateOf("") }
    var lastCodeTime by remember { mutableLongStateOf(0L) }
    var singleShotDone by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionRequestedOnce = true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun handleDetectedCode(raw: String) {
        val clean = raw.trim()
        if (clean.isEmpty()) return
        val now = System.currentTimeMillis()
        if (continuous) {
            if (clean == lastCode && (now - lastCodeTime) < 1600L) return
            if ((now - lastCodeTime) < 450L) return
            lastCode = clean
            lastCodeTime = now
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            latestOnScanned(clean)
        } else {
            if (singleShotDone) return
            singleShotDone = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            latestOnScanned(clean)
            latestOnDismiss()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0B0E))
        ) {
            if (hasCameraPermission && cameraError == null) {
                BarcodeCameraPreview(
                    torchEnabled = torchEnabled,
                    onHasFlashUnitChanged = { hasFlashUnit = it },
                    onCameraError = { cameraError = it },
                    onCodeDetected = { handleDetectedCode(it) }
                )

                // Dark translucent scrim with clear viewfinder cutout + corner brackets + animated laser
                ScannerReticleOverlay(accentColor = p.primary)
            } else {
                // Permission denied / camera unavailable fallback
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(p.background)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(p.accentContainer)
                                .border(1.dp, p.primary.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCodeScanner,
                                contentDescription = null,
                                tint = p.primary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Text(
                            text = if (cameraError != null) "خطا در راه‌اندازی دوربین" else "نیاز به دسترسی دوربین",
                            style = MaterialTheme.typography.titleMedium,
                            color = p.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = cameraError
                                ?: "برای اسکن بارکد و QR کد، لطفاً مجوز استفاده از دوربین را فعال کنید. در غیر این صورت می‌توانید کد را دستی وارد کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (cameraError == null) {
                                YellowPrimaryButton(
                                    text = if (permissionRequestedOnce) "تنظیمات برنامه" else "اجازه دسترسی",
                                    onClick = {
                                        if (permissionRequestedOnce) {
                                            runCatching {
                                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                    data = Uri.fromParts("package", context.packageName, null)
                                                }
                                                context.startActivity(intent)
                                            }
                                        } else {
                                            permissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    }
                                )
                            }
                            OledOutlinedButton(
                                text = "ورود دستی کد",
                                onClick = { showManualInput = true },
                                borderColor = p.border,
                                contentColor = p.textPrimary
                            )
                        }
                    }
                }
            }

            // Top bar: Close, title, Torch & Manual input buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xAA111318),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("scanner_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "بستن اسکنر",
                            tint = Color.White
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasCameraPermission && hasFlashUnit && cameraError == null) {
                    Surface(
                        shape = CircleShape,
                        color = if (torchEnabled) p.primary else Color(0xAA111318),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                torchEnabled = !torchEnabled
                            },
                            modifier = Modifier.testTag("scanner_torch_button")
                        ) {
                            Icon(
                                imageVector = if (torchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                                contentDescription = if (torchEnabled) "خاموش کردن چراغ قوه" else "روشن کردن چراغ قوه",
                                tint = if (torchEnabled) p.onPrimary else Color.White
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (showManualInput) p.primary else Color(0xAA111318),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showManualInput = !showManualInput
                        },
                        modifier = Modifier.testTag("scanner_manual_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Keyboard,
                            contentDescription = "ورود دستی بارکد",
                            tint = if (showManualInput) p.onPrimary else Color.White
                        )
                    }
                }
            }

            // Bottom panel: Live scan feedback + optional manual input + quick invoice jump
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedVisibility(
                    visible = scanFeedback != null,
                    enter = fadeIn(tween(90)),
                    exit = fadeOut(tween(90))
                ) {
                    scanFeedback?.let { fb ->
                        val bg = if (fb.isSuccess) Color(0xE6113322) else Color(0xE6401518)
                        val stroke = if (fb.isSuccess) Color(0xFF22C55E) else Color(0xFFEF4444)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = BorderStroke(1.dp, stroke),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scanner_feedback_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (fb.isSuccess) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = stroke,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = fb.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "کد: ${fb.scannedCode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = showManualInput) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = p.surfaceSolid,
                        border = BorderStroke(1.dp, p.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FactorOutlinedTextField(
                                value = manualCode,
                                onValueChange = { manualCode = it },
                                label = { Text("کد بارکد یا QR") },
                                singleLine = true,
                                shape = RoundedCornerShape(p.wellRadius),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = p.primary,
                                    unfocusedBorderColor = p.border,
                                    focusedLabelColor = p.primary,
                                    unfocusedLabelColor = p.textSecondary,
                                    focusedTextColor = p.textPrimary,
                                    unfocusedTextColor = p.textPrimary,
                                    cursorColor = p.primary,
                                    focusedContainerColor = p.well,
                                    unfocusedContainerColor = p.well
                                ),
                                forceLtr = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("scanner_manual_input")
                            )
                            YellowPrimaryButton(
                                text = "ثبت",
                                enabled = manualCode.isNotBlank(),
                                onClick = {
                                    val code = manualCode.trim()
                                    manualCode = ""
                                    showManualInput = false
                                    handleDetectedCode(code)
                                },
                                testTag = "scanner_manual_submit_button"
                            )
                        }
                    }
                }

                if (continuous && onOpenInvoices != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = {
                                onDismiss()
                                onOpenInvoices()
                            },
                            shape = RoundedCornerShape(p.buttonRadius),
                            color = p.primary,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("scanner_open_invoice_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = p.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (cartCount > 0) {
                                        "مشاهده فاکتور (${Formatters.formatNumber(cartCount, usePersianDigits)})"
                                    } else {
                                        "باز کردن فاکتور"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = p.onPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "بارکد یا QR کد را داخل کادر قرار دهید",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun BarcodeCameraPreview(
    torchEnabled: Boolean,
    onHasFlashUnitChanged: (Boolean) -> Unit,
    onCameraError: (String) -> Unit,
    onCodeDetected: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnDetected by rememberUpdatedState(onCodeDetected)
    val latestOnFlash by rememberUpdatedState(onHasFlashUnitChanged)
    val latestOnError by rememberUpdatedState(onCameraError)

    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build()
        BarcodeScanning.getClient(options)
    }
    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(torchEnabled, cameraRef) {
        cameraRef?.let { cam ->
            if (cam.cameraInfo.hasFlashUnit()) {
                cam.cameraControl.enableTorch(torchEnabled)
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)
        var providerRef: ProcessCameraProvider? = null

        val listener = Runnable {
            runCatching {
                val cameraProvider = cameraProviderFuture.get()
                providerRef = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                            val mediaImage = imageProxy.image
                            if (mediaImage == null) {
                                imageProxy.close()
                                return@setAnalyzer
                            }
                            val inputImage = InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )
                            barcodeScanner.process(inputImage)
                                .addOnSuccessListener { barcodes ->
                                    val firstValue = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
                                    if (!firstValue.isNullOrBlank()) {
                                        latestOnDetected(firstValue)
                                    }
                                }
                                .addOnCompleteListener {
                                    imageProxy.close()
                                }
                        }
                    }

                cameraProvider.unbindAll()
                val camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis
                )
                cameraRef = camera
                latestOnFlash(camera.cameraInfo.hasFlashUnit())
            }.onFailure { err ->
                latestOnError("دسترسی به دوربین ناموفق بود: ${err.localizedMessage ?: "خطای ناشناخته"}")
            }
        }
        cameraProviderFuture.addListener(listener, mainExecutor)

        onDispose {
            runCatching { providerRef?.unbindAll() }
            runCatching { barcodeScanner.close() }
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun ScannerReticleOverlay(accentColor: Color) {
    val infinite = rememberInfiniteTransition(label = "scanner_laser")
    val laserPos by infinite.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_pos"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val boxSize = size.minDimension * 0.68f
        val left = (size.width - boxSize) / 2f
        val top = (size.height - boxSize) / 2f - size.height * 0.04f
        val corner = 22.dp.toPx()

        val cutoutPath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(left, top, left + boxSize, top + boxSize),
                    cornerRadius = CornerRadius(corner, corner)
                )
            )
        }
        clipPath(cutoutPath, clipOp = ClipOp.Difference) {
            drawRect(Color(0xA6000000))
        }

        // Corner brackets
        val strokeW = 4.dp.toPx()
        val bracketLen = 30.dp.toPx()
        // Top-left
        drawLine(accentColor, Offset(left, top + corner), Offset(left, top + corner + bracketLen), strokeW, StrokeCap.Round)
        drawLine(accentColor, Offset(left + corner, top), Offset(left + corner + bracketLen, top), strokeW, StrokeCap.Round)
        // Top-right
        drawLine(accentColor, Offset(left + boxSize, top + corner), Offset(left + boxSize, top + corner + bracketLen), strokeW, StrokeCap.Round)
        drawLine(accentColor, Offset(left + boxSize - corner, top), Offset(left + boxSize - corner - bracketLen, top), strokeW, StrokeCap.Round)
        // Bottom-left
        drawLine(accentColor, Offset(left, top + boxSize - corner), Offset(left, top + boxSize - corner - bracketLen), strokeW, StrokeCap.Round)
        drawLine(accentColor, Offset(left + corner, top + boxSize), Offset(left + corner + bracketLen, top + boxSize), strokeW, StrokeCap.Round)
        // Bottom-right
        drawLine(accentColor, Offset(left + boxSize, top + boxSize - corner), Offset(left + boxSize, top + boxSize - corner - bracketLen), strokeW, StrokeCap.Round)
        drawLine(accentColor, Offset(left + boxSize - corner, top + boxSize), Offset(left + boxSize - corner - bracketLen, top + boxSize), strokeW, StrokeCap.Round)

        // Subtle scan line
        val y = top + boxSize * laserPos
        drawRect(
            color = accentColor.copy(alpha = 0.72f),
            topLeft = Offset(left + 16.dp.toPx(), y),
            size = Size(boxSize - 32.dp.toPx(), 2.5.dp.toPx())
        )
    }
}
