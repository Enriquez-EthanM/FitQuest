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
import androidx.compose.material.icons.filled.PlayArrow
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
import com.example.fitquest.helpers.FqAvatar
import com.example.fitquest.helpers.FqLevelCard
import com.example.fitquest.helpers.FqPrimaryButton
import com.example.fitquest.helpers.FqProgressBar
import com.example.fitquest.helpers.FqSecondaryButton
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.GoldColor
import com.example.fitquest.ui.theme.GoldSurface
import com.example.fitquest.ui.theme.SuccessColor
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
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
                containerColor = GoldColor,
                contentColor = PrimaryColor,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = "Weekly challenge")
            }
        }

        // Show Weekly Challenge Overlay
        if (showWeeklyChallenge) {
            WeeklyChallengeOverlay(
                onDismiss = { showWeeklyChallenge = false },
                onStartChallenge = {
                    showWeeklyChallenge = false
                    navController.navigate(Screens.SquatCounter.screen) {
                        popUpTo(Screens.WorkoutStreakCelebration.screen) { inclusive = false }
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
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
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
                text = "Your streaks",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TertiaryColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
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
                    color = AccentColor,
                    modifier = Modifier.weight(1f)
                )
                StreakCard(
                    title = "Progress",
                    count = streakData.goalProgressStreak,
                    icon = Icons.Filled.TrendingUp,
                    color = SuccessColor,
                    modifier = Modifier.weight(1f)
                )
                StreakCard(
                    title = "Achieve",
                    count = streakData.achievementStreak,
                    icon = Icons.Filled.EmojiEvents,
                    color = GoldColor,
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
                    text = "Your achievements",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TertiaryColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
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
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardBackground)
            ) {
                Text(
                    text = getMotivationalMessage(streakData),
                    fontSize = 14.sp,
                    color = TertiaryColor,
                    lineHeight = 21.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                )
            }
        }

        // Action Buttons
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FqPrimaryButton(
                    text = "Start workout",
                    onClick = onContinue,
                    icon = Icons.Filled.PlayArrow
                )
                FqSecondaryButton(
                    text = "View goals",
                    onClick = onViewGoals,
                    modifier = Modifier.fillMaxWidth()
                )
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
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "$count",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontFamily = jetbrainsMonoFont
            )
            Text(
                text = if (count == 1) "$title · day" else "$title · days",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun CalendarView(calendarDays: List<StreakCalendarDay>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Last 2 weeks",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TertiaryColor,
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
                        color = TextSecondary,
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
                LegendItem(color = SuccessColor, label = "Progress")
                LegendItem(color = GoldColor, label = "Achievement")
            }
        }
    }
}

@Composable
fun CalendarDayBox(day: StreakCalendarDay, modifier: Modifier = Modifier) {
    val backgroundColor = when {
        day.hasWorkout && day.hasGoalProgress && day.hasAchievement -> GoldColor // best day: all three
        day.hasWorkout && day.hasGoalProgress -> SuccessColor // workout + progress
        day.hasWorkout && day.hasAchievement -> GoldColor.copy(alpha = 0.75f) // workout + achievement
        day.hasGoalProgress && day.hasAchievement -> SuccessColor.copy(alpha = 0.75f) // progress + achievement
        day.hasWorkout -> SecondaryColor
        day.hasGoalProgress -> SuccessColor.copy(alpha = 0.55f)
        day.hasAchievement -> GoldColor.copy(alpha = 0.55f)
        else -> SurfaceRaised
    }
    
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(3.dp)
            .clip(RoundedCornerShape(10.dp))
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
            fontSize = 11.sp,
            color = TextSecondary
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
        shape = RoundedCornerShape(20.dp),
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
                        text = "Next milestone",
                        fontSize = 13.sp,
                        color = TextSecondary,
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
                    text = if (daysToGo == 1) "1 day to go" else "$daysToGo days to go",
                    fontSize = 14.sp,
                    color = GoldColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            FqProgressBar(
                progress = progress,
                color = GoldColor,
                height = 10.dp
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
                if (isEarned) GoldSurface else CardBackground
            )
            .border(
                width = if (isEarned) 1.dp else 0.dp,
                color = if (isEarned) GoldColor.copy(alpha = 0.5f) else Color.Transparent,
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
            color = if (isEarned) GoldColor else TextSecondary.copy(alpha = 0.6f)
        )
        Text(
            text = "days",
            fontSize = 10.sp,
            color = if (isEarned) TertiaryColor.copy(alpha = 0.8f) else TextSecondary.copy(alpha = 0.5f)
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
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Greeting row: avatar (opens profile settings), name and title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { navController?.navigate(Screens.Personalization.screen) }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FqAvatar(name = user.name, size = 52.dp, color = SecondaryColor)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Welcome back,",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Text(
                    text = user.name ?: "User",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }

        // Level, title and XP toward the next level (gold = rewards)
        FqLevelCard(
            level = user.userLevel,
            title = user.userTitle,
            xp = user.userXP
        )
    }
}
