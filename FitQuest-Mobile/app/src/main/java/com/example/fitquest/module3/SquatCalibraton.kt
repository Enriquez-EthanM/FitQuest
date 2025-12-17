package com.example.fitquest.module3

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavController
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.google.mlkit.vision.pose.Pose
import java.util.concurrent.Executors
import kotlinx.coroutines.delay

@Composable
fun SquatCalibrationScreen(navController: NavController) {
    val context = LocalContext.current
    var cameraPermissionGranted by remember { mutableStateOf(false) }
    var testSquatCount by remember { mutableStateOf(0) }
    var bodyDetected by remember { mutableStateOf(false) }
    var isTracking by remember { mutableStateOf(false) }
    var squatDetector by remember { mutableStateOf<SquatDetector?>(null) }
    var poseOverlayView by remember { mutableStateOf<PoseOverlayView?>(null) }
    var shouldExit by remember { mutableStateOf(false) }
    var isChecklistMinimized by remember { mutableStateOf(false) }

    // Check camera permission
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        cameraPermissionGranted = isGranted
        if (isGranted) {
            isTracking = true
        }
    }

    LaunchedEffect(Unit) {
        when {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                cameraPermissionGranted = true
                isTracking = true
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    // Handle exit
    LaunchedEffect(shouldExit) {
        if (shouldExit) {
            squatDetector?.close()
            navController.navigate("home") {
                popUpTo("home") { inclusive = false }
            }
        }
    }

    // Auto-navigate to main workout when squat is detected during calibration
    LaunchedEffect(testSquatCount) {
        if (testSquatCount > 0) {
            // Wait 1 second to show the detection, then auto-navigate
            kotlinx.coroutines.delay(1000)
            squatDetector?.close()
            navController.navigate("SquatCalibration") {
                popUpTo("SquatCounter") { inclusive = false }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            squatDetector?.close()
        }
    }

    if (shouldExit) {
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryColor)
    ) {
        // Camera view
        if (cameraPermissionGranted && isTracking && !shouldExit) {
            CalibrationCamera(
                onSquatDetected = { testSquatCount++ },
                onBodyDetected = { bodyDetected = true },
                onDetectorCreated = { detector -> squatDetector = detector },
                onPoseOverlayCreated = { overlay -> poseOverlayView = overlay },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Camera permission required",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }

        // Back button and Skip button
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(16.dp)
                .zIndex(10f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    shouldExit = true
                }
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            TextButton(
                onClick = {
                    squatDetector?.close()
                    navController.navigate("SquatCounter")
                }
            ) {
                Text("Skip", color = Color.White, fontSize = 12.sp)
            }
        }

        // Calibration checklist overlay
        if (!shouldExit) {
            if (isChecklistMinimized) {
                // Minimized view
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(0.95f)
                        .background(Color.Black.copy(alpha = 0.85f), shape = RoundedCornerShape(12.dp))
                        .padding(20.dp)
                        .clickable { isChecklistMinimized = false },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "✓ ${testSquatCount}/3 Items",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "v",
                        fontSize = 24.sp,
                        color = SecondaryColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Expanded view
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(0.95f)
                        .background(Color.Black.copy(alpha = 0.85f), shape = RoundedCornerShape(12.dp))
                        .padding(28.dp)
                        .padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header with minimize button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Camera Setup Checklist",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "^",
                            fontSize = 20.sp,
                            color = SecondaryColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { isChecklistMinimized = true }
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    // Checklist items
                    ChecklistItem(
                        number = 1,
                        text = "Position yourself so your body is visible on camera",
                        isComplete = bodyDetected
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ChecklistItem(
                        number = 2,
                        text = "Do one squat on your side (face the camera sideways)",
                        isComplete = testSquatCount > 0
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ChecklistItem(
                        number = 3,
                        text = "If we detect your squat, you're ready to start!",
                        isComplete = testSquatCount > 0
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Squat counter
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Squats Detected:",
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            testSquatCount.toString(),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryColor
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (testSquatCount > 0) {
                        Text(
                            "Squat Detected! ✓ Starting workout...",
                            color = SecondaryColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text(
                            "⏳ Waiting for squat detection...",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChecklistItem(number: Int, text: String, isComplete: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isComplete) Color.Green.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.05f),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Checkbox or number
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(
                    if (isComplete) SecondaryColor else Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isComplete) {
                Text(
                    "✓",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(
                    number.toString(),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text,
            fontSize = 13.sp,
            color = Color.White,
            modifier = Modifier
                .weight(1f)
                .align(Alignment.CenterVertically)
        )
    }
}

@Composable
fun CalibrationCamera(
    onSquatDetected: () -> Unit,
    onBodyDetected: () -> Unit = {},
    onDetectorCreated: (SquatDetector) -> Unit = {},
    onPoseOverlayCreated: (PoseOverlayView) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentPose by remember { mutableStateOf<Pose?>(null) }
    var poseOverlayView by remember { mutableStateOf<PoseOverlayView?>(null) }
    var hasDetectedBody by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        try {
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder()
                                .build()
                                .also {
                                    it.setSurfaceProvider(surfaceProvider)
                                }

                            val imageAnalysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .setTargetResolution(android.util.Size(1080, 1920))
                                .build()
                                .also {
                                    val detector = SquatDetector(
                                        onSquatDetected = onSquatDetected,
                                        onPoseDetected = { pose ->
                                            currentPose = pose
                                            // Trigger body detected callback only once
                                            if (!hasDetectedBody) {
                                                hasDetectedBody = true
                                                onBodyDetected()
                                            }
                                            poseOverlayView?.setCameraFrameSize(1080, 1920)
                                            poseOverlayView?.updatePose(pose)
                                        },
                                        exerciseType = "squats"
                                    )
                                    onDetectorCreated(detector)
                                    it.setAnalyzer(
                                        Executors.newSingleThreadExecutor(),
                                        detector
                                    )
                                }

                            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                ctx as LifecycleOwner,
                                cameraSelector,
                                preview,
                                imageAnalysis
                            )
                        } catch (exc: Exception) {
                            android.util.Log.e("Calibration", "Camera binding failed", exc)
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Pose overlay
        AndroidView(
            factory = { ctx ->
                PoseOverlayView(ctx).apply {
                    poseOverlayView = this
                    onPoseOverlayCreated(this)
                    setCameraFrameSize(1080, 1920)
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
