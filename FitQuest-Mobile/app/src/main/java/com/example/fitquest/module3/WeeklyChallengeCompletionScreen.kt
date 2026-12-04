package com.example.fitquest.module3

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import com.example.fitquest.helpers.FqPrimaryButton
import com.example.fitquest.helpers.FqSecondaryButton
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.GoldColor
import com.example.fitquest.ui.theme.GoldSurface
import com.example.fitquest.ui.theme.SuccessColor
import com.example.fitquest.ui.theme.SuccessSurface
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.jetbrainsMonoFont
import com.example.fitquest.Screens
import kotlinx.coroutines.delay

@Composable
fun WeeklyChallengeCompletionScreen(
    navController: NavController,
    squatCount: Int = 0,
    xpEarned: Int = 0,
    userRank: Int = 1,
    previousLevel: Int = 1,
    currentLevel: Int = 1,
    totalUsersInLeaderboard: Int = 1
) {
    // Animated XP counter
    val animatedXP by animateIntAsState(
        targetValue = xpEarned,
        label = "XP Counter"
    )

    // Show confetti animation
    var showConfetti by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        delay(300)
        showConfetti = true
    }

    val rankEmoji = when {
        userRank == 1 -> "🥇"
        userRank == 2 -> "🥈"
        userRank == 3 -> "🥉"
        else -> "🏅"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Celebration Header
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(SuccessSurface)
                .border(1.dp, SuccessColor.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = SuccessColor,
                modifier = Modifier.size(52.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Challenge complete!",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TertiaryColor,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Amazing effort!",
                fontSize = 16.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }

        // XP Earned Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = GoldColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Experience earned",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = "+$animatedXP XP",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldColor,
                    fontFamily = jetbrainsMonoFont
                )

                // XP Breakdown
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            SurfaceRaised,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "$squatCount squats × 5 = ${squatCount * 5} XP",
                            fontSize = 13.sp,
                            color = TertiaryColor,
                            textAlign = TextAlign.Center
                        )

                        if (xpEarned > squatCount * 5) {
                            Text(
                                text = "+ Streak bonus: ${xpEarned - (squatCount * 5)} XP",
                                fontSize = 13.sp,
                                color = GoldColor,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Stats Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Squats Count
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            SurfaceRaised,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FitnessCenter,
                            contentDescription = null,
                            tint = SuccessColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Total squats",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                    Text(
                        text = squatCount.toString(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SuccessColor
                    )
                }

                // Level Info
                if (currentLevel > previousLevel) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                GoldSurface,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TrendingUp,
                                contentDescription = null,
                                tint = GoldColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Level up!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldColor
                            )
                        }
                        Text(
                            text = "Level $previousLevel → $currentLevel",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldColor
                        )
                    }
                }

                // Rank
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            SurfaceRaised,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Leaderboard,
                            contentDescription = null,
                            tint = AccentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Leaderboard rank",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "#$userRank",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TertiaryColor
                        )
                        Text(
                            text = rankEmoji,
                            fontSize = 22.sp
                        )
                    }
                }
            }
        }

        // Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FqPrimaryButton(
                text = "View leaderboard",
                onClick = {
                    navController.navigate(Screens.Leaderboard.screen) {
                        popUpTo(Screens.Leaderboard.screen) { inclusive = true }
                    }
                },
                icon = Icons.Filled.EmojiEvents
            )

            FqSecondaryButton(
                text = "Back to home",
                onClick = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = false }
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
