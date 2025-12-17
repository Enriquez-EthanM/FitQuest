package com.example.fitquest.module4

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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavController
import android.util.Log
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.module3.SquatDetector
import com.example.fitquest.module3.PoseOverlayView
import com.example.fitquest.module4.dataclass.GroupChallenge
import com.example.fitquest.module4.dataclass.MemberChallengeStats
import com.example.fitquest.module4.GroupRepository
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.google.mlkit.vision.pose.Pose
import kotlinx.coroutines.delay
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun GroupChallengeScreen(navController: NavController, challengeId: String) {
    val context = LocalContext.current
    var challenge by remember { mutableStateOf<GroupChallenge?>(null) }
    var memberStats by remember { mutableStateOf<Map<String, MemberChallengeStats>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(true) }
    val currentUserId = FirebaseHelper.auth.currentUser?.uid ?: ""
    var isDetecting by remember { mutableStateOf(false) }
    var isShowingCompletion by remember { mutableStateOf(false) }  // NEW: Show completion screen
    var squatCount by remember { mutableStateOf(0) }
    var currentUserStats by remember { mutableStateOf<MemberChallengeStats?>(null) }
    var selectedExercise by remember { mutableStateOf("squats") }
    var squatDetector by remember { mutableStateOf<SquatDetector?>(null) }
    var inactivityTimer by remember { mutableStateOf(0L) }
    var lastSquatTime by remember { mutableStateOf(System.currentTimeMillis()) }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Log.w("GroupChallenge", "Camera permission denied")
        }
    }

    LaunchedEffect(Unit) {
        isLoading = true
        FirebaseHelper.databaseReference.child("groupChallenges").child(challengeId).get()
            .addOnSuccessListener { snapshot ->
                challenge = snapshot.getValue(GroupChallenge::class.java)
                
                if (challenge != null) {
                    // Load group members to build leaderboard dynamically
                    FirebaseHelper.databaseReference.child("groups").child(challenge!!.groupId).get()
                        .addOnSuccessListener { groupSnapshot ->
                            val groupMembers = mutableListOf<String>()
                            groupSnapshot.child("members").children.forEach { child ->
                                val memberId = child.value as? String
                                if (memberId != null) {
                                    groupMembers.add(memberId)
                                }
                            }
                            
                            // Fetch each member's personal stats for this challenge
                            val stats = mutableMapOf<String, MemberChallengeStats>()
                            var completedCount = 0
                            
                            groupMembers.forEach { userId ->
                                FirebaseHelper.databaseReference
                                    .child("users").child(userId)
                                    .child("memberStats").child(challengeId).get()
                                    .addOnSuccessListener { userSnapshot ->
                                        val userMemberStats = userSnapshot.getValue(MemberChallengeStats::class.java)
                                        
                                        // If memberStats doesn't exist, try to load from challenge participants (historical data)
                                        val finalStats = if (userMemberStats != null) {
                                            userMemberStats
                                        } else {
                                            val participantCount = challenge!!.participants[userId] ?: 0
                                            MemberChallengeStats(
                                                userId = userId,
                                                squats = 0,
                                                pushups = participantCount,
                                                totalCount = participantCount
                                            )
                                        }
                                        stats[userId] = finalStats
                                        completedCount++
                                        
                                        // Once all members loaded, update UI
                                        if (completedCount == groupMembers.size) {
                                            memberStats = stats.toMap()
                                            currentUserStats = stats[currentUserId]
                                            isLoading = false
                                        }
                                    }
                            }
                            
                            // Handle case where group has no members
                            if (groupMembers.isEmpty()) {
                                memberStats = emptyMap()
                                isLoading = false
                            }
                        }
                }
            }
    }

    // Inactivity timer for ending detection - monitors detector's isInactive() state
    LaunchedEffect(squatDetector, isDetecting) {
        while (isDetecting && squatDetector != null) {
            delay(500)
            // ONLY trigger auto-stop if user has completed at least 1 rep AND gone idle
            if (squatCount > 0 && squatDetector?.isInactive() == true) {
                android.util.Log.d("GroupChallenge", "User inactive for 5+ seconds, auto-saving $squatCount reps")
                
                // Auto-log and end detection
                val baseStats = currentUserStats ?: MemberChallengeStats(
                    userId = currentUserId,
                    squats = 0,
                    pushups = 0,
                    totalCount = 0
                )
                
                val updatedSquats = if (selectedExercise == "squats") baseStats.squats + squatCount else baseStats.squats
                val updatedPushups = if (selectedExercise == "pushups") baseStats.pushups + squatCount else baseStats.pushups
                val currentStats = MemberChallengeStats(
                    userId = baseStats.userId,
                    squats = updatedSquats,
                    pushups = updatedPushups,
                    totalCount = updatedSquats + updatedPushups
                )
                
                android.util.Log.d("GroupChallenge", "Saving to Firebase: ${selectedExercise} count = $squatCount")
                
                // Only add to group progress if it's push-ups
                if (selectedExercise == "pushups") {
                    GroupRepository.logSquatsToChallenge(
                        challengeId = challengeId,
                        userId = currentUserId,
                        squatCount = squatCount,
                        onSuccess = {
                            android.util.Log.d("GroupChallenge", "Successfully saved $squatCount to Firebase")
                            
                            // Save to user's personal challenge stats
                            FirebaseHelper.databaseReference
                                .child("users").child(currentUserId)
                                .child("memberStats").child(challengeId)
                                .setValue(currentStats)
                                .addOnSuccessListener {
                                    currentUserStats = currentStats
                                    squatDetector?.close()
                                    isShowingCompletion = true
                                    
                                    // Refresh leaderboard by reloading all members' stats
                                    FirebaseHelper.databaseReference.child("groups").child(challenge!!.groupId).get()
                                        .addOnSuccessListener { groupSnapshot ->
                                            val groupMembers = mutableListOf<String>()
                                            groupSnapshot.child("members").children.forEach { child ->
                                                val memberId = child.value as? String
                                                if (memberId != null) {
                                                    groupMembers.add(memberId)
                                                }
                                            }
                                            
                                            val updatedStats = mutableMapOf<String, MemberChallengeStats>()
                                            var loadedCount = 0
                                            
                                            groupMembers.forEach { userId ->
                                                FirebaseHelper.databaseReference
                                                    .child("users").child(userId)
                                                    .child("memberStats").child(challengeId).get()
                                                    .addOnSuccessListener { userSnapshot ->
                                                        val userMemberStats = userSnapshot.getValue(MemberChallengeStats::class.java)
                                                            ?: MemberChallengeStats(
                                                                userId = userId,
                                                                squats = 0,
                                                                pushups = 0,
                                                                totalCount = 0
                                                            )
                                                        updatedStats[userId] = userMemberStats
                                                        loadedCount++
                                                        
                                                        if (loadedCount == groupMembers.size) {
                                                            memberStats = updatedStats.toMap()
                                                        }
                                                    }
                                            }
                                        }
                                }
                        },
                        onFailure = { error ->
                            android.util.Log.e("GroupChallenge", "Failed to save: $error")
                            squatDetector?.close()
                            isShowingCompletion = true
                        }
                    )
                } else {
                    // Squats only update user personal stats, not group progress
                    FirebaseHelper.databaseReference
                        .child("users").child(currentUserId)
                        .child("memberStats").child(challengeId)
                        .setValue(currentStats)
                        .addOnSuccessListener {
                            currentUserStats = currentStats
                            squatDetector?.close()
                            isShowingCompletion = true
                        }
                }
                isDetecting = false  // Stop detection loop
            }
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize().background(PrimaryColor), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = SecondaryColor)
        }
    } else if (challenge != null) {
        if (isShowingCompletion) {
            // Completion screen - show result briefly before returning
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryColor),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        "✅ SAVED!",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryColor
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "You completed $squatCount ${if (selectedExercise == "squats") "squats" else "push-ups"}",
                        fontSize = 20.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                    Button(
                        onClick = {
                            isShowingCompletion = false
                            squatCount = 0
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to Challenge", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (isDetecting) {
            // Squat Detection Screen
            SquatDetectionScreen(
                onSquatDetected = {
                    squatCount++
                    lastSquatTime = System.currentTimeMillis()
                },
                onDetectorCreated = { detector ->
                    squatDetector = detector
                },
                onBack = {
                    isDetecting = false
                    squatDetector?.close()
                    squatCount = 0
                },
                onSkip = {
                    isDetecting = false
                    squatDetector?.close()
                    squatCount = 0
                },
                currentCount = squatCount,
                exerciseType = selectedExercise
            )
        } else {
            // Main Challenge View
            Column(modifier = Modifier.fillMaxSize().background(PrimaryColor)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text("💪 GROUP CHALLENGE", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SecondaryColor, modifier = Modifier.weight(1f))
                    Box(modifier = Modifier.size(48.dp))
                }

                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(challenge!!.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(challenge!!.description, fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.padding(top = 8.dp))
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
                    ) {
                        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("GROUP PROGRESS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.7f))
                            val progress = if (challenge!!.targetCount > 0) (challenge!!.currentCount.toDouble() / challenge!!.targetCount * 100).toInt().coerceIn(0, 100) else 0
                            
                            Text("${challenge!!.currentCount}/${challenge!!.targetCount}", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = SecondaryColor, modifier = Modifier.padding(vertical = 12.dp))
                            LinearProgressIndicator(progress = (challenge!!.currentCount.toFloat() / maxOf(challenge!!.targetCount, 1)).coerceIn(0f, 1f), modifier = Modifier.fillMaxWidth().height(8.dp), color = SecondaryColor, trackColor = Color.White.copy(alpha = 0.2f))
                            Text("$progress% Complete", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(top = 12.dp))
                            Text("🏆 Reward: ${challenge!!.totalXPReward} XP", fontSize = 12.sp, color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
                        }
                    }

                    if (currentUserStats != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("YOUR STATS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.7f))
                                Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("💪 Push-ups", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                                        Text("${currentUserStats!!.pushups}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SecondaryColor)
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            selectedExercise = "pushups"
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                isDetecting = true
                            } else {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("💪 START PUSH-UPS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    Text("🏅 GROUP LEADERBOARD", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.7f), modifier = Modifier.padding(top = 8.dp))

                    memberStats.values.sortedByDescending { it.totalCount }.forEachIndexed { index, memberStat ->
                        GroupLeaderboardCard(rank = index + 1, memberStat = memberStat, isCurrentUser = memberStat.userId == currentUserId)
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun GroupLeaderboardCard(
    rank: Int,
    memberStat: MemberChallengeStats,
    isCurrentUser: Boolean
) {
    var memberName by remember { mutableStateOf("Loading...") }

    LaunchedEffect(memberStat.userId) {
        FirebaseHelper.databaseReference.child("users").child(memberStat.userId).child("name").get()
            .addOnSuccessListener { snapshot ->
                memberName = snapshot.value as? String ?: "Unknown"
            }
    }

    val medalEmoji = when (rank) {
        1 -> "🥇"
        2 -> "🥈"
        3 -> "🥉"
        else -> "  "
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isCurrentUser) 2.dp else 0.dp,
                color = if (isCurrentUser) SecondaryColor else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            ),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentUser) SecondaryColor.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.08f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = medalEmoji,
                    fontSize = 18.sp
                )
                Text(
                    text = "#$rank",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.width(28.dp)
                )
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = memberName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = "💪 ${memberStat.pushups}",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "${memberStat.totalCount}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryColor
                )
                if (isCurrentUser) {
                    Text(
                        text = "You",
                        fontSize = 10.sp,
                        color = SecondaryColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Data class for member challenge stats
data class MemberChallengeStats(
    val userId: String = "",
    var squats: Int = 0,
    var pushups: Int = 0,
    var totalCount: Int = 0
)

@Composable
fun SquatDetectionScreen(
    onSquatDetected: () -> Unit,
    onDetectorCreated: (SquatDetector) -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    currentCount: Int,
    exerciseType: String
) {
    val context = LocalContext.current
    var currentPose by remember { mutableStateOf<Pose?>(null) }
    var bodyDetected by remember { mutableStateOf(false) }
    var showChecklist by remember { mutableStateOf(true) }
    var isChecklistMinimized by remember { mutableStateOf(false) }
    var isPermissionDenied by remember { mutableStateOf(false) }
    var shouldExit by remember { mutableStateOf(false) }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            isPermissionDenied = true
        }
    }

    if (shouldExit) {
        onBack()
        return
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (isPermissionDenied) {
        Box(
            modifier = Modifier.fillMaxSize().background(PrimaryColor),
            contentAlignment = Alignment.Center
        ) {
            Text("Camera permission required", color = Color.White, fontSize = 16.sp)
        }
    } else {
        Box(modifier = Modifier.fillMaxSize().background(PrimaryColor)) {
            SquatDetectionCamera(
                onSquatDetected = onSquatDetected,
                onDetectorCreated = onDetectorCreated,
                onPoseDetected = { pose ->
                    currentPose = pose
                    bodyDetected = pose != null
                },
                exerciseType = exerciseType,
                modifier = Modifier.fillMaxSize()
            )

            // Header with back and skip buttons
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .zIndex(10f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { shouldExit = true }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    if (exerciseType == "squats") "🦵 SQUAT DETECTION" else "💪 PUSH-UP DETECTION",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryColor
                )
                TextButton(onClick = { onSkip() }) {
                    Text("Skip", color = Color.White, fontSize = 12.sp)
                }
            }

            // Checklist overlay
            if (!shouldExit) {
                if (isChecklistMinimized) {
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
                            "✓ $currentCount Detected",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text("v", fontSize = 24.sp, color = SecondaryColor, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth(0.95f)
                            .background(Color.Black.copy(alpha = 0.85f), shape = RoundedCornerShape(12.dp))
                            .padding(28.dp)
                            .padding(bottom = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "FORM CHECKLIST",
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

                        ChecklistItem(1, "Position yourself so your full body is visible", bodyDetected)
                        Spacer(modifier = Modifier.height(12.dp))
                        ChecklistItem(2, "Start ${if (exerciseType == "squats") "doing squats" else "doing push-ups"} when ready", currentCount > 0)
                        Spacer(modifier = Modifier.height(12.dp))
                        ChecklistItem(3, "Stop moving for 5 seconds to auto-submit", currentCount > 0)
                        Spacer(modifier = Modifier.height(24.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    if (exerciseType == "squats") "🦵" else "💪",
                                    fontSize = 24.sp
                                )
                                Text("Detected:", fontSize = 14.sp, color = Color.White, modifier = Modifier.padding(top = 8.dp))
                                Text(
                                    "$currentCount",
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondaryColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SquatDetectionCamera(
    onSquatDetected: () -> Unit,
    onDetectorCreated: (SquatDetector) -> Unit,
    onPoseDetected: (Pose?) -> Unit = {},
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
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(surfaceProvider)
                            }

                            val detector = SquatDetector(
                                onSquatDetected = onSquatDetected,
                                onPoseDetected = { pose ->
                                    currentPose = pose
                                    onPoseDetected(pose)
                                    // Update skeleton overlay
                                    poseOverlayView?.setCameraFrameSize(1080, 1920)
                                    poseOverlayView?.updatePose(pose)
                                },
                                exerciseType = exerciseType
                            )
                            onDetectorCreated(detector)

                            val imageAnalysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .setTargetResolution(android.util.Size(1080, 1920))
                                .build()
                                .also {
                                    it.setAnalyzer(Executors.newSingleThreadExecutor(), detector)
                                }

                            val cameraSelector = CameraSelector.Builder()
                                .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                                .build()

                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                ctx as LifecycleOwner,
                                cameraSelector,
                                preview,
                                imageAnalysis
                            )
                        } catch (exc: Exception) {
                            Log.e("SquatDetection", "Camera binding failed", exc)
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Add pose skeleton overlay on top of camera
        AndroidView(
            factory = { ctx ->
                PoseOverlayView(ctx).apply {
                    poseOverlayView = this
                    setCameraFrameSize(1080, 1920)
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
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
                Text("✓", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            } else {
                Text(number.toString(), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text,
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

