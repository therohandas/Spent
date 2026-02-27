package com.rohan.expensetracker.ui.screens.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.media.ToneGenerator
import android.media.AudioManager
import android.util.Log
import android.widget.Toast
import java.util.concurrent.atomic.AtomicBoolean
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.rohan.expensetracker.data.local.entity.CategoryEntity
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarcodeScannerScreen(
    onNavigateBack: () -> Unit,
    viewModel: BarcodeScannerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var showManualEntryDialog by remember { mutableStateOf(false) }
    var showProductDialog by remember { mutableStateOf(false) }
    var scannedBarcode by remember { mutableStateOf("") }
    var isProductFound by remember { mutableStateOf(false) }
    var foundProductName by remember { mutableStateOf("") }
    var foundProductPrice by remember { mutableStateOf("") }
    val isScanningRef = remember { AtomicBoolean(true) }
    var isFlashOn by remember { mutableStateOf(false) }
    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }
    
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // ── Animations ──
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    
    // Scan line sweeping up/down
    val scanLineOffset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(2500, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ), label = "scanLine"
    )
    
    // Corner bracket pulse
    val cornerPulse by infiniteTransition.animateFloat(
        initialValue = 0.7f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ), label = "cornerPulse"
    )
    
    // Rotating ring animation
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(8000, easing = LinearEasing), RepeatMode.Restart
        ), label = "ring"
    )
    
    // Floating particles phase
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            tween(4000, easing = LinearEasing), RepeatMode.Restart
        ), label = "particles"
    )
    
    // Glow alpha
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ), label = "glow"
    )

    // Theme colors
    val accentColor = MaterialTheme.colorScheme.primary
    val accentLight = MaterialTheme.colorScheme.primaryContainer
    val surfaceColor = MaterialTheme.colorScheme.surface

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.4f))
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    // Flash toggle
                    IconButton(
                        onClick = {
                            isFlashOn = !isFlashOn
                            cameraControl?.enableTorch(isFlashOn)
                        },
                        modifier = Modifier
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.4f))
                    ) {
                        Icon(
                            if (isFlashOn) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                            contentDescription = "Flash",
                            tint = if (isFlashOn) Color(0xFFFFD700) else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (hasCameraPermission) {
                // ── Camera Preview ──
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            
                            val imageAnalyzer = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also { analysis ->
                                    analysis.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
                                        if (isScanningRef.get()) {
                                            processImage(imageProxy) { barcode ->
                                                if (isScanningRef.compareAndSet(true, false)) {
                                                    scannedBarcode = barcode
                                                    try {
                                                        val tg = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
                                                        tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 200)
                                                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                                            tg.release()
                                                        }, 250)
                                                    } catch (e: Exception) { /* ignore */ }
                                                    
                                                    viewModel.lookupBarcode(barcode) { product ->
                                                        if (product != null) {
                                                            isProductFound = true
                                                            foundProductName = product.productName
                                                            foundProductPrice = product.price.toString()
                                                        } else {
                                                            isProductFound = false
                                                            foundProductName = ""
                                                            foundProductPrice = ""
                                                        }
                                                        showProductDialog = true
                                                    }
                                                }
                                            }
                                        } else {
                                            imageProxy.close()
                                        }
                                    }
                                }
                            
                            try {
                                cameraProvider.unbindAll()
                                val camera = cameraProvider.bindToLifecycle(
                                    lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview, imageAnalyzer
                                )
                                cameraControl = camera.cameraControl
                            } catch (e: Exception) {
                                Log.e("BarcodeScanner", "Camera bind failed", e)
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // ── Premium Scanner Overlay ──
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val frameWidth = size.width * 0.72f
                    val frameHeight = frameWidth * 0.55f
                    val left = (size.width - frameWidth) / 2
                    val top = (size.height - frameHeight) / 2.4f
                    val cornerLen = 50f
                    val cornerStroke = 4.5f
                    val cornerRadius = 16f

                    // ── Dark vignette overlay ──
                    drawRect(color = Color.Black.copy(alpha = 0.55f))
                    
                    // Clear the scan window
                    drawRoundRect(
                        color = Color.Transparent,
                        topLeft = Offset(left, top),
                        size = Size(frameWidth, frameHeight),
                        cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                        blendMode = BlendMode.Clear
                    )

                    // ── Subtle border around clear area ──
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.15f),
                        topLeft = Offset(left, top),
                        size = Size(frameWidth, frameHeight),
                        cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                        style = Stroke(width = 1.5f)
                    )

                    // ── Animated corner brackets with gradient ──
                    val bracketAlpha = cornerPulse
                    val bracketColor = Color.White.copy(alpha = bracketAlpha)
                    val accentBracket = accentColor.copy(alpha = bracketAlpha)
                    
                    // Top-left corner
                    drawLine(bracketColor, Offset(left, top + cornerLen), Offset(left, top + cornerRadius), cornerStroke, cap = StrokeCap.Round)
                    drawLine(bracketColor, Offset(left + cornerRadius, top), Offset(left + cornerLen, top), cornerStroke, cap = StrokeCap.Round)
                    // Accent dot at corner
                    drawCircle(accentBracket, radius = 3f, center = Offset(left + 2f, top + 2f))
                    
                    // Top-right corner
                    drawLine(bracketColor, Offset(left + frameWidth - cornerLen, top), Offset(left + frameWidth - cornerRadius, top), cornerStroke, cap = StrokeCap.Round)
                    drawLine(bracketColor, Offset(left + frameWidth, top + cornerRadius), Offset(left + frameWidth, top + cornerLen), cornerStroke, cap = StrokeCap.Round)
                    drawCircle(accentBracket, radius = 3f, center = Offset(left + frameWidth - 2f, top + 2f))
                    
                    // Bottom-left corner
                    drawLine(bracketColor, Offset(left, top + frameHeight - cornerLen), Offset(left, top + frameHeight - cornerRadius), cornerStroke, cap = StrokeCap.Round)
                    drawLine(bracketColor, Offset(left + cornerRadius, top + frameHeight), Offset(left + cornerLen, top + frameHeight), cornerStroke, cap = StrokeCap.Round)
                    drawCircle(accentBracket, radius = 3f, center = Offset(left + 2f, top + frameHeight - 2f))
                    
                    // Bottom-right corner
                    drawLine(bracketColor, Offset(left + frameWidth - cornerLen, top + frameHeight), Offset(left + frameWidth - cornerRadius, top + frameHeight), cornerStroke, cap = StrokeCap.Round)
                    drawLine(bracketColor, Offset(left + frameWidth, top + frameHeight - cornerLen), Offset(left + frameWidth, top + frameHeight - cornerRadius), cornerStroke, cap = StrokeCap.Round)
                    drawCircle(accentBracket, radius = 3f, center = Offset(left + frameWidth - 2f, top + frameHeight - 2f))

                    // ── Animated scan line with gradient ──
                    val lineY = top + (frameHeight * scanLineOffset)
                    val scanLineGradient = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = 0.6f),
                            accentColor.copy(alpha = 0.9f),
                            accentColor.copy(alpha = 0.6f),
                            Color.Transparent
                        ),
                        startX = left,
                        endX = left + frameWidth
                    )
                    drawLine(
                        brush = scanLineGradient,
                        start = Offset(left + 8f, lineY),
                        end = Offset(left + frameWidth - 8f, lineY),
                        strokeWidth = 2.5f,
                        cap = StrokeCap.Round
                    )
                    
                    // Scan line glow (wider, more transparent)
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                accentColor.copy(alpha = 0.15f),
                                accentColor.copy(alpha = 0.25f),
                                accentColor.copy(alpha = 0.15f),
                                Color.Transparent
                            ),
                            startX = left,
                            endX = left + frameWidth
                        ),
                        start = Offset(left + 8f, lineY),
                        end = Offset(left + frameWidth - 8f, lineY),
                        strokeWidth = 12f,
                        cap = StrokeCap.Round
                    )

                    // ── Floating orbit dots around the frame ──
                    val centerX = left + frameWidth / 2
                    val centerY = top + frameHeight / 2
                    val orbitRadiusX = frameWidth / 2 + 20f
                    val orbitRadiusY = frameHeight / 2 + 20f
                    
                    for (i in 0 until 8) {
                        val angle = ringRotation * (PI / 180f) + (i * PI / 4f)
                        val px = centerX + (orbitRadiusX * cos(angle)).toFloat()
                        val py = centerY + (orbitRadiusY * sin(angle)).toFloat()
                        val dotAlpha = (0.2f + 0.3f * sin(particlePhase + i * 0.8f)).coerceIn(0f, 1f)
                        val dotRadius = 2f + 1.5f * sin(particlePhase + i * 1.2f).coerceIn(0f, 1f)
                        drawCircle(
                            color = accentColor.copy(alpha = dotAlpha),
                            radius = dotRadius,
                            center = Offset(px, py)
                        )
                    }

                    // ── Decorative dashed circles at opposite corners of the screen ──
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 12f), ringRotation * 0.5f)
                    drawCircle(
                        color = accentColor.copy(alpha = glowAlpha * 0.3f),
                        radius = 40f,
                        center = Offset(size.width * 0.1f, size.height * 0.15f),
                        style = Stroke(width = 1.5f, pathEffect = dashEffect)
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = glowAlpha * 0.3f),
                        radius = 30f,
                        center = Offset(size.width * 0.88f, size.height * 0.82f),
                        style = Stroke(width = 1.5f, pathEffect = dashEffect)
                    )

                    // ── Small crosshair in center of scan area ──
                    val crossLen = 10f
                    drawLine(
                        Color.White.copy(alpha = 0.3f),
                        Offset(centerX - crossLen, centerY),
                        Offset(centerX + crossLen, centerY),
                        strokeWidth = 1f
                    )
                    drawLine(
                        Color.White.copy(alpha = 0.3f),
                        Offset(centerX, centerY - crossLen),
                        Offset(centerX, centerY + crossLen),
                        strokeWidth = 1f
                    )
                }

                // ── Top status chip ──
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp)
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Pulsing dot indicator
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .alpha(cornerPulse)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                Color(0xFF4CAF50),
                                                Color(0xFF2E7D32)
                                            )
                                        )
                                    )
                            )
                            Text(
                                text = "Ready to Scan",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
                
                // ── Bottom info section ──
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Instruction text with icon
                    Surface(
                        color = Color.Black.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Filled.QrCodeScanner,
                                contentDescription = null,
                                tint = accentColor.copy(alpha = 0.8f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Align barcode within the frame",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Manual entry button
                    Button(
                        onClick = { showManualEntryDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = surfaceColor.copy(alpha = 0.9f)
                        )
                    ) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Enter Barcode Manually",
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                // ── No camera permission ──
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Camera permission required",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Please grant camera permission to scan barcodes",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                        Text("Grant Permission")
                    }
                }
            }
        }
    }
    
    // Manual Entry Dialog
    if (showManualEntryDialog) {
        ManualBarcodeDialog(
            onDismiss = { showManualEntryDialog = false },
            onSubmit = { barcode ->
                showManualEntryDialog = false
                scannedBarcode = barcode
                isScanningRef.set(false)
                viewModel.lookupBarcode(barcode) { product ->
                    if (product != null) {
                        isProductFound = true
                        foundProductName = product.productName
                        foundProductPrice = product.price.toString()
                    } else {
                        isProductFound = false
                        foundProductName = ""
                        foundProductPrice = ""
                    }
                    showProductDialog = true
                }
            }
        )
    }
    
    // Product Dialog
    if (showProductDialog) {
        val categories by viewModel.categories.collectAsState()
        ProductDialog(
            barcode = scannedBarcode,
            isProductFound = isProductFound,
            initialName = foundProductName,
            initialPrice = foundProductPrice,
            categories = categories,
            onDismiss = {
                showProductDialog = false
                isScanningRef.set(true)
            },
            onAdd = { name, price, quantity, categoryId ->
                showProductDialog = false
                viewModel.saveAndAddExpense(scannedBarcode, name, price, quantity, categoryId)
                Toast.makeText(context, "Expense added: $name", Toast.LENGTH_SHORT).show()
                isScanningRef.set(true)
            }
        )
    }
}

@Composable
private fun ManualBarcodeDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var barcode by remember { mutableStateOf("") }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "Enter Barcode",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "Type the barcode number manually",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it },
                    label = { Text("Barcode number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (barcode.isNotBlank()) onSubmit(barcode.trim()) },
                        enabled = barcode.isNotBlank(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Look Up")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductDialog(
    barcode: String,
    isProductFound: Boolean,
    initialName: String,
    initialPrice: String,
    categories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onAdd: (name: String, price: Double, quantity: Int, categoryId: Long?) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var price by remember { mutableStateOf(initialPrice) }
    var quantity by remember { mutableStateOf("1") }
    var selectedCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                // Header with status
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isProductFound) "Product Found! ✨" else "New Product",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Text(
                            text = if (isProductFound) "Auto-filled from saved products"
                                   else "Enter product details below",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                
                // Barcode chip
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "🔖 $barcode",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Product Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Price & Quantity side by side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Price") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Qty") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.5f),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Category Selector
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedCategory?.let { "${it.icon} ${it.name}" } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        placeholder = { Text("Select category (optional)") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        com.rohan.expensetracker.ui.screens.settings.CategoryIconDisplay(
                                            icon = category.icon,
                                            size = 18
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(text = category.name)
                                    }
                                },
                                onClick = {
                                    selectedCategory = category
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
                
                // Total display
                val priceVal = price.toDoubleOrNull() ?: 0.0
                val qtyVal = quantity.toIntOrNull() ?: 1
                if (priceVal > 0 && qtyVal > 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Total",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "%.2f".format(priceVal * qtyVal),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val priceValue = price.toDoubleOrNull() ?: 0.0
                            val qty = quantity.toIntOrNull() ?: 1
                            if (name.isNotBlank() && priceValue > 0) {
                                onAdd(name.trim(), priceValue, qty, selectedCategory?.id)
                            }
                        },
                        enabled = name.isNotBlank() && (price.toDoubleOrNull() ?: 0.0) > 0,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add Expense")
                    }
                }
            }
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun processImage(imageProxy: ImageProxy, onBarcodeDetected: (String) -> Unit) {
    val mediaImage = imageProxy.image
    if (mediaImage == null) {
        imageProxy.close()
        return
    }
    
    val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    val scanner = BarcodeScanning.getClient()
    
    scanner.process(inputImage)
        .addOnSuccessListener { barcodes ->
            for (barcode in barcodes) {
                barcode.rawValue?.let { value ->
                    if (value.isNotBlank()) {
                        onBarcodeDetected(value)
                        return@addOnSuccessListener
                    }
                }
            }
        }
        .addOnCompleteListener {
            imageProxy.close()
        }
}
