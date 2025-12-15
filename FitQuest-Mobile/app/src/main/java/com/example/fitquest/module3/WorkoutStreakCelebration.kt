package com.example.fitquest.module3

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.DarkSurface
import com.example.fitquest.ui.theme.superPixelFont
import com.example.fitquest.ui.theme.jetbrainsMonoFont
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WorkoutStreakCelebration(navController: NavHostController, user: User?) {
    val context = LocalContext.current
    val userId = user?.id ?: return

    var streakData by remember { mutableStateOf(StreakData()) }
    var calendarDays by remember { mutableStateOf(listOf<StreakCalendarDay>()) }
    var earnedBadges by remember { mutableStateOf(listOf<Int>()) }
    var isLoading by remember { mutableStateOf(true) }
    var showWeeklyChallenge by remember { mutableStateOf(false) }
    var showWeeklyChallengeButton by remember { mutableStateOf(true) }

    // Load all streak data
    LaunchedEffect(Unit) {
        isLoading = true
        streakData = WorkoutStreakManager.getAllStreaks(context)
        
        WorkoutStreakManager.getCalendarData(context, userId) { days ->
            calendarDays = days
        }

        WorkoutStreakManager.getEarnedBadgesFromFirebase(userId) { badges ->
            earnedBadges = badges
            isLoading = false
        }

        // Check if user should see weekly challenge
        XPManager.hasCompletedWeeklyChallengeThisWeek(userId) { completed ->
            showWeeklyChallenge = !completed
        }
    }

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SecondaryColor)
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            WorkoutStreakCelebrationContent(
                streakData = streakData,
                calendarDays = calendarDays,
                earnedBadges = earnedBadges,
                onContinue = { navController.navigate(Screens.WorkoutList.screen) },
                onViewGoals = { navController.navigate(Screens.SmartGoals.screen) },
                user = user,
                navController = navController
            )

            // Floating button for weekly challenge (always accessible)
            FloatingActionButton(
                onClick = { showWeeklyChallenge = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                containerColor = Color(0xFFFF6B6B),
                contentColor = Color.White
            ) {
                Text("🏆", fontSize = 24.sp)
            }
        }

        // Show Weekly Challenge Overlay
        if (showWeeklyChallenge) {
            WeeklyChallengeOverlay(
                onDismiss = { showWeeklyChallenge = false },
                onStartChallenge = {
                    showWeeklyChallenge = false
                    // For testing: skip squat detection and go directly to completion screen with 50 XP
                    navController.navigate("WeeklyChallengeCompletion/15/50/3/1/1/50") {
                        popUpTo(Screens.WorkoutStreakCelebration.screen) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
fun WorkoutStreakCelebrationContent(
    streakData: StreakData,
    calendarDays: List<StreakCalendarDay>,
    earnedBadges: List<Int>,
    onContinue: () -> Unit,
    onViewGoals: () -> Unit,
    user: User? = null,
    navController: NavHostController? = null,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PrimaryColor)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Card (NEW)
        item {
            UserProfileCard(user = user, navController = navController)
        }

        // Header
        item {
            Text(
                text = " Your Streaks! ",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 16.dp),
                        fontFamily = superPixelFont
            )
        }

        // Three Streak Cards in a Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StreakCard(
                    title = "Workout",
                    count = streakData.workoutStreak,
                    icon = Icons.Filled.FitnessCenter,
                    color = SecondaryColor,
                    modifier = Modifier.weight(1f)
                )
                StreakCard(
                    title = "Progress",
                    count = streakData.goalProgressStreak,
                    icon = Icons.Filled.TrendingUp,
                    color = Color(0xFF00E676),
                    modifier = Modifier.weight(1f)
                )
                StreakCard(
                    title = "Achieve",
                    count = streakData.achievementStreak,
                    icon = Icons.Filled.EmojiEvents,
                    color = Color(0xFFFFC107),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Calendar View
        item {
            CalendarView(calendarDays = calendarDays.takeLast(14)) // Last 2 weeks
        }

        // Progress to Next Milestone
        item {
            val maxStreak = maxOf(
                streakData.workoutStreak,
                streakData.goalProgressStreak,
                streakData.achievementStreak
            )
            NextMilestoneCard(currentStreak = maxStreak)
        }

        // Badges Grid
        if (earnedBadges.isNotEmpty()) {
            item {
                Text(
                    text = "Your Achievements",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(top = 8.dp),
                    fontFamily = superPixelFont
                )
            }
            
            item {
                BadgeGrid(earnedBadges = earnedBadges)
            }
        }

        // Motivational Message
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Text(
                    text = getMotivationalMessage(streakData),
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Action Buttons
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "START WORKOUT",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                OutlinedButton(
                    onClick = onViewGoals,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 2.dp)
                ) {
                    Text(
                        text = "VIEW GOALS",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun StreakCard(
    title: String,
    count: Int,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$count",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = jetbrainsMonoFont
            )
            Text(
                text = title,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun CalendarView(calendarDays: List<StreakCalendarDay>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Last 2 Weeks",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 12.dp),
                fontFamily = superPixelFont
            )
            
            // Day labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa").forEach { day ->
                    Text(
                        text = day,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Calendar grid (2 weeks = 2 rows of 7 days)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                calendarDays.chunked(7).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        week.forEach { day ->
                            CalendarDayBox(day = day, modifier = Modifier.weight(1f))
                        }
                        // Fill remaining spaces if week is incomplete
                        repeat(7 - week.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                LegendItem(color = SecondaryColor, label = "Workout")
                LegendItem(color = Color(0xFF00E676), label = "Progress")
                LegendItem(color = Color(0xFFFFC107), label = "Achievement")
            }
        }
    }
}

@Composable
fun CalendarDayBox(day: StreakCalendarDay, modifier: Modifier = Modifier) {
    val backgroundColor = when {
        day.hasWorkout && day.hasGoalProgress && day.hasAchievement -> Color(0xFF9C27B0) // Purple - all three
        day.hasWorkout && day.hasGoalProgress -> Color(0xFF00BCD4) // Cyan - workout + progress
        day.hasWorkout && day.hasAchievement -> Color(0xFFFF9800) // Orange - workout + achievement
        day.hasGoalProgress && day.hasAchievement -> Color(0xFF4CAF50) // Green - progress + achievement
        day.hasWorkout -> SecondaryColor
        day.hasGoalProgress -> Color(0xFF00E676)
        day.hasAchievement -> Color(0xFFFFC107)
        else -> DarkSurface.copy(alpha = 0.3f)
    }
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        if (day.hasWorkout || day.hasGoalProgress || day.hasAchievement) {
            Text(
                text = "✓",
                fontSize = 12.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun NextMilestoneCard(currentStreak: Int) {
    val milestones = listOf(2, 3, 7, 14, 30, 60, 90, 180, 365)
    val nextMilestone = milestones.firstOrNull { it > currentStreak } ?: 365
    val daysToGo = nextMilestone - currentStreak
    val progress = currentStreak.toFloat() / nextMilestone.toFloat()
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Next Milestone",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        fontFamily = superPixelFont
                    )
                    Text(
                        text = "$nextMilestone Days",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = jetbrainsMonoFont
                    )
                }
                Text(
                    text = "$daysToGo days to go!",
                    fontSize = 14.sp,
                    color = SecondaryColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = SecondaryColor,
                trackColor = DarkSurface
            )
        }
    }
}

@Composable
fun BadgeGrid(earnedBadges: List<Int>) {
    val allBadges = listOf(2, 3, 7, 14, 30, 60, 90, 180, 365)
    
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(allBadges) { badge ->
            BadgeItem(
                day = badge,
                isEarned = badge in earnedBadges
            )
        }
    }
}

@Composable
fun BadgeItem(day: Int, isEarned: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isEarned) CardBackground else DarkSurface.copy(alpha = 0.3f)
            )
            .border(
                width = if (isEarned) 2.dp else 0.dp,
                color = if (isEarned) SecondaryColor else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(8.dp)
    ) {
        Text(
            text = if (isEarned) "🏅" else "🔒",
            fontSize = 24.sp
        )
        Text(
            text = "$day",
            fontSize = 14.sp,
            fontWeight = if (isEarned) FontWeight.Bold else FontWeight.Normal,
            color = if (isEarned) Color.White else Color.White.copy(alpha = 0.4f)
        )
        Text(
            text = "days",
            fontSize = 10.sp,
            color = if (isEarned) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.3f)
        )
    }
}

fun getMotivationalMessage(streakData: StreakData): String {
    val maxStreak = maxOf(
        streakData.workoutStreak,
        streakData.goalProgressStreak,
        streakData.achievementStreak
    )
    
    return when {
        maxStreak >= 365 -> " One full year of dedication! You're unstoppable! 🎉"
        maxStreak >= 180 -> " Half a year strong! You're an inspiration! 🔥"
        maxStreak >= 90 -> " 90 days of consistency! You're crushing it! 💪"
        maxStreak >= 30 -> " A full month! You're building a powerful habit! ⭐"
        maxStreak >= 14 -> " Two weeks strong! Keep the momentum going! 🌟"
        maxStreak >= 7 -> " One week down! You're on fire! 🚀"
        maxStreak >= 3 -> " Three days! The habit is forming! 💫"
        else -> " Great start! Every journey begins with a single step! 🎯"
    }
}

@Composable
fun BadgeBox(day: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .background(CardBackground, RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        Text(text = "🏅", fontSize = 20.sp)
        Text(
            text = "$day-Day",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun UserProfileCard(user: User?, navController: NavHostController?) {
    if (user == null) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = CardBackground,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Top row: Profile picture and name + level
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Profile picture + name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                // Profile Picture Circle - CLICKABLE
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(
                            color = SecondaryColor,
                            shape = CircleShape
                        )
                        .border(
                            width = 2.dp,
                            color = SecondaryColor,
                            shape = CircleShape
                        )
                        .clip(CircleShape)
                        .clickable { navController?.navigate(Screens.Personalization.screen) },
                    contentAlignment = Alignment.Center
                ) {
                    // Placeholder for profile picture
                    if (user.profileImageBase64.isNullOrEmpty()) {
                        Text(
                            text = (user.name?.firstOrNull() ?: "U").toString().uppercase(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Name and Title
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = user.name ?: "User",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = user.userTitle,
                        fontSize = 12.sp,
                        color = SecondaryColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Level and XP
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Level ${user.userLevel}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "${user.userXP}/100 XP",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.7f),
                fontFamily = jetbrainsMonoFont
            )
        }

        // XP Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = (user.userXP / 100f).coerceIn(0f, 1f))
                    .background(
                        color = SecondaryColor,
                        shape = RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}

