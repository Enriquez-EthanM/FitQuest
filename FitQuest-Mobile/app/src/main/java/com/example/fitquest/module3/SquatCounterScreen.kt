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
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fitquest.Screens
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.viewmodels.UserViewModel
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.google.mlkit.vision.pose.Pose
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun SquatCounterScreen(navController: NavController) {
    val context = LocalContext.current
    val userViewModel: UserViewModel = viewModel()
    val userProfile by userViewModel.userProfile
    
    var squatCount by remember { mutableStateOf(0) }
    var isTracking by remember { mutableStateOf(false) }
    var cameraPermissionGranted by remember { mutableStateOf(false) }
    var squatDetector by remember { mutableStateOf<SquatDetector?>(null) }
    var shouldExitDueToInactivity by remember { mutableStateOf(false) }
    var xpAwarded by remember { mutableStateOf(false) }
    var xpEarned by remember { mutableStateOf(0) }
    var userRankInLeaderboard by remember { mutableStateOf(1) }
    var previousLevel by remember { mutableStateOf(userProfile?.userLevel ?: 1) }
    var currentLevel by remember { mutableStateOf(userProfile?.userLevel ?: 1) }
    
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

    // Monitor inactivity - check every 500ms if user has been idle for 3+ seconds
    LaunchedEffect(squatDetector) {
        while (isTracking && squatDetector != null) {
            kotlinx.coroutines.delay(500)
            if (squatDetector?.isInactive() == true) {
                android.util.Log.d("SquatCounterScreen", "User inactive for 3+ seconds, exiting with score: $squatCount")
                shouldExitDueToInactivity = true
                break
            }
        }
    }

    // Handle inactivity exit - Award XP and navigate to completion screen
    LaunchedEffect(shouldExitDueToInactivity) {
        if (shouldExitDueToInactivity && !xpAwarded && userProfile != null) {
            squatDetector?.close()
            
            // Award XP if user completed at least one squat
            if (squatCount > 0) {
                val userId = userProfile!!.id ?: return@LaunchedEffect
                val currentStreak = WorkoutStreakManager.getCurrentStreak(context)
                previousLevel = userProfile!!.userLevel
                
                android.util.Log.d("SquatCounterScreen", "Starting XP Award - UserId: $userId, Level: ${userProfile!!.userLevel}, XP: ${userProfile!!.userXP}, Streak: $currentStreak, SquatCount: $squatCount")
                
                XPManager.awardXPForSquatWorkout(
                    userId = userId,
                    userStreak = currentStreak,
                    currentLevel = userProfile!!.userLevel,
                    currentXP = userProfile!!.userXP,
                    lastWeeklyChallengeDate = userProfile!!.lastWeeklyChallengeDate
                ) { xpGained, weeklyBonusAwarded ->
                    android.util.Log.d("SquatCounterScreen", "XP Award Callback - XP Gained: $xpGained, Weekly Bonus: $weeklyBonusAwarded")
                    xpEarned = xpGained
                    
                    if (weeklyBonusAwarded) {
                        android.util.Log.d("SquatCounterScreen", "Weekly Challenge Completed!")
                    }
                    
                    // Refresh user profile after XP is awarded
                    userViewModel.fetchUserProfile()
                }
            } else {
                android.util.Log.d("SquatCounterScreen", "No XP awarded - Squat count: $squatCount")
            }
            
            xpAwarded = true
            delay(2000) // Wait for Firebase update and profile refresh
            
            // Fetch user's rank in weekly leaderboard
            try {
                val snapshot = FirebaseHelper.databaseReference.child("users").get().await()
                var rankCounter = 1
                val currentUserId = userProfile?.id ?: ""
                
                snapshot.children.forEach { userSnap ->
                    val userSquats = userSnap.child("lastWeeklyChallengeSquats").value as? Long ?: 0L
                    
                    // Only count users who completed weekly challenge this week
                    if (userSquats > 0L) {
                        // Check if this week
                        val lastChallengeDate = userSnap.child("lastWeeklyChallengeDate").value as? Long ?: 0L
                        if (lastChallengeDate > 0) {
                            val challengeCalendar = Calendar.getInstance().apply { timeInMillis = lastChallengeDate }
                            val currentDate = Calendar.getInstance()
                            
                            if (challengeCalendar.get(Calendar.WEEK_OF_YEAR) == currentDate.get(Calendar.WEEK_OF_YEAR) &&
                                challengeCalendar.get(Calendar.YEAR) == currentDate.get(Calendar.YEAR)) {
                                
                                if (userSquats > squatCount) {
                                    rankCounter++
                                }
                            }
                        }
                    }
                }
                
                userRankInLeaderboard = rankCounter
                currentLevel = userProfile?.userLevel ?: previousLevel
                
                // Navigate to completion screen
                val completionRoute = Screens.WeeklyChallengeCompletion.createRoute(
                    squatCount = squatCount,
                    xpEarned = xpEarned,
                    userRank = userRankInLeaderboard,
                    previousLevel = previousLevel,
                    currentLevel = currentLevel,
                    totalUsers = snapshot.childrenCount.toInt()
                )
                
                navController.navigate(completionRoute) {
                    popUpTo(Screens.SquatCounter.screen) { inclusive = true }
                }
            } catch (e: Exception) {
                android.util.Log.e("SquatCounterScreen", "Error calculating rank: ${e.message}")
                // Fallback - just go back home
                navController.navigate("home") {
                    popUpTo("home") { inclusive = false }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            squatDetector?.close()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryColor)
    ) {
        if (cameraPermissionGranted && isTracking && !shouldExitDueToInactivity) {
            SquatDetectionCamera(
                onSquatDetected = { squatCount++ },
                onDetectorCreated = { detector -> squatDetector = detector },
                exerciseType = "squats",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Camera permission required for squat detection",
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        }

        // Header with back button and skip button (for testing)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopStart),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { 
                squatDetector?.close()
                navController.popBackStack()
            }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                "Squat Counter",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            // Skip button for testing
            TextButton(
                onClick = {
                    android.util.Log.d("SquatCounterScreen", "Skip button clicked!")
                    squatDetector?.close()
                    navController.navigate("WeeklyChallengeCompletion/15/50/3/1/1/50") {
                        popUpTo("SquatCounter") { inclusive = true }
                    }
                }
            ) {
                Text("Skip", color = Color.White, fontSize = 12.sp)
            }
        }

        // Squat counter display
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.85f))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Squat Counter",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            
            // Large squat counter display
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(SecondaryColor, shape = androidx.compose.foundation.shape.CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    squatCount.toString(),
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text(
                "Squats Completed",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Reset button
            Button(
                onClick = { squatCount = 0 },
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor),
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            ) {
                Text("Reset Counter", color = Color.White, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun SquatDetectionCamera(
    onSquatDetected: () -> Unit,
    onDetectorCreated: (SquatDetector) -> Unit = {},
    exerciseType: String = "squats",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var currentPose by remember { mutableStateOf<Pose?>(null) }
    var poseOverlayView by remember { mutableStateOf<PoseOverlayView?>(null) }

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
                                            // Set camera frame size - matching our target resolution
                                            poseOverlayView?.setCameraFrameSize(1080, 1920)
                                            poseOverlayView?.updatePose(pose)
                                        },
                                        exerciseType = exerciseType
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
                            android.util.Log.e("SquatCounter", "Camera binding failed", exc)
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Add pose overlay on top of camera
        AndroidView(
            factory = { ctx ->
                PoseOverlayView(ctx).apply {
                    poseOverlayView = this
                    // Initial default - will be updated based on actual camera resolution
                    setCameraFrameSize(1080, 1920)
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
