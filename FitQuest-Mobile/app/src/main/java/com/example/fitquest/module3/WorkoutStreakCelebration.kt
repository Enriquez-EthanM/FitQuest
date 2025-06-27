package com.example.fitquest.module3

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.navigation.drawer.DrawerContent
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WorkoutStreakCelebration(navController: NavHostController, user: User?) {
    val context = LocalContext.current
    val userId = user?.id ?: return

    var streakCount by remember { mutableStateOf(0) }
    var startDaysAgo by remember { mutableStateOf(0) }
    var earnedBadges by remember { mutableStateOf(listOf<Int>()) }
    var isLoading by remember { mutableStateOf(true) }

    // Load streak and badge data once
    LaunchedEffect(Unit) {
        streakCount = WorkoutStreakManager.getCurrentStreak(context)

        // Calculate how many days ago the streak started
        val prefs = context.getSharedPreferences("WorkoutPrefs_$userId", Context.MODE_PRIVATE)
        val lastDateStr = prefs.getString("last_workout_date", null)
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val lastDate = lastDateStr?.let { formatter.parse(it) }
        if (lastDate != null) {
            val diff = Date().time - lastDate.time
            startDaysAgo = (diff / (1000 * 60 * 60 * 24)).toInt()
        }

        // Get earned badges
        WorkoutStreakManager.getEarnedBadgesFromFirebase(userId) {
            earnedBadges = it
            isLoading = false
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (streakCount == 0) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF4A5A84)),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = { navController.navigate(Screens.WorkoutList.screen) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .padding(16.dp)
                    .height(52.dp)
            ) {
                Text("Start Workout", color = Color.White, fontSize = 18.sp)
            }
        }
    } else {
        WorkoutStreakCelebrationContent(
            streakCount = streakCount,
            startDaysAgo = startDaysAgo,
            earnedBadges = earnedBadges,
            onClose = { navController.popBackStack() },
            onNavigateToLeaderboard = { navController.navigate("leaderboard") },
            navController = navController
        )
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun WorkoutStreakCelebrationContent(
    streakCount: Int,
    startDaysAgo: Int = 0,
    earnedBadges: List<Int> = emptyList(),
    onClose: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController,
    ) {
    val progress = (streakCount % 30) / 30f
    val progressColor = when {
        progress >= 0.75f -> Color(0xFF00E676)
        progress >= 0.5f -> Color(0xFFFFC107)
        else -> Color.White
    }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                onDestinationClick = { route ->
                    coroutineScope.launch { drawerState.close() }
                    navController.navigate(route)
                }
            )
        }
    ) {
        Scaffold(
            bottomBar = {
                BottomNavBar(navController = navController)
            }
        ) {  innerPadding ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(Color(0xFF4A5A84))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = "🎉 You're on Fire! 🎉",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFF6B00), RoundedCornerShape(20.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "WORKOUT STREAK",
                        fontSize = 16.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "🔥 $streakCount Days 🔥",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    LinearProgressIndicator(
                        progress = progress,
                        color = progressColor,
                        trackColor = Color.White.copy(alpha = 0.3f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )

                    if (streakCount in listOf(2, 3, 7, 14, 30)) {
                        Text(
                            text = "🏅 Badge Unlocked: $streakCount-Day Streak!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Yellow,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                if (earnedBadges.isNotEmpty()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Your Badges 🏅",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            earnedBadges.sorted().forEach { badgeDay ->
                                BadgeBox(badgeDay)
                            }
                        }
                    }
                }

                Text(
                    text = "Keep going! You're building a powerful habit. 💪",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )

                // ⬇️ Leaderboard Button
                Button(
                    onClick = onNavigateToLeaderboard,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text("🏆 View Leaderboard", color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun BadgeBox(day: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .background(Color(0xFFFFD700), RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        Text(text = "🏅", fontSize = 20.sp)
        Text(
            text = "$day-Day",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
    }
}