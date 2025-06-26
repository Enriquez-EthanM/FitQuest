package com.example.fitquest.module3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

@Composable
fun LeaderboardScreen(navController: NavHostController) {
    val staticLeaderboard = listOf(
        LeaderboardEntry("user1", "Andre", 5),
        LeaderboardEntry("user2", "Mika", 4),
        LeaderboardEntry("user3", "Zed", 3),
        LeaderboardEntry("user4", "Lia", 2),
        LeaderboardEntry("user5", "Kai", 1),
    )

    val sortedLeaderboard = staticLeaderboard.sortedByDescending { it.badgeCount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF4A5A84))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "🏆 Badge Leaderboard",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(sortedLeaderboard) { index, user ->
                LeaderboardCard(user, index + 1)
            }
        }
    }
}

@Composable
fun LeaderboardCard(user: LeaderboardEntry, rank: Int) {
    val rankColor = when (rank) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFFFC107) // Yellow-orange
        3 -> Color(0xFFFFA500) // Orange
        else -> Color.White
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFF6B00)) // Orange card background
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#$rank",
                color = rankColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(50.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = user.displayName, color = Color.White, fontSize = 18.sp)
                Text(text = "${user.badgeCount} Badges", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
            }
        }
    }
}
