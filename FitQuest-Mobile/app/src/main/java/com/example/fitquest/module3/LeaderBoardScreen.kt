package com.example.fitquest.module3

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.dataclass.User
import kotlinx.coroutines.tasks.await

/*@Composable
fun LeaderboardScreen(navController: NavHostController) {
    val currentUserId = FirebaseHelper.auth.currentUser?.uid ?: ""
    var buddyUsers by remember { mutableStateOf<List<User>>(emptyList()) }

    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            val currentUserSnap = FirebaseHelper.databaseReference.child("users").child(currentUserId).get().await()
            val currentUser = currentUserSnap.getValue(User::class.java)

            val allUsers = mutableListOf<User>()
            currentUser?.let {
                val updatedCurrentUser = it.copy(
                    badges = getBadgesForUser(currentUserId)
                )
                allUsers.add(updatedCurrentUser)

                val buddyIds = it.buddies ?: emptyList()
                for (buddyId in buddyIds) {
                    val buddySnap = FirebaseHelper.databaseReference.child("users").child(buddyId).get().await()
                    val buddy = buddySnap.getValue(User::class.java)
                    if (buddy != null) {
                        val updatedBuddy = buddy.copy(
                            badges = getBadgesForUser(buddyId)
                        )
                        allUsers.add(updatedBuddy)
                    }
                }
            }

            buddyUsers = allUsers.sortedByDescending { it.badges.size }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF4A5A84))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Back button row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { navController.popBackStack() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6B00))
            ) {
                Text("Back", color = Color.White)
            }
            Text(
                text = "🏆 Friends Leaderboard",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD700)
            )
            Spacer(modifier = Modifier.width(60.dp))
        }

        if (buddyUsers.isEmpty()) {
            CircularProgressIndicator(color = Color.White)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(buddyUsers) { index, buddy ->
                    LeaderboardCard(buddy, index + 1)
                }
            }
        }
    }
}

suspend fun getBadgesForUser(userId: String): List<String> {
    return try {
        val snapshot = FirebaseHelper.databaseReference
            .child("users").child(userId).child("streakData").child("badges")
            .get().await()
        snapshot.children.mapNotNull { it.key }
    } catch (e: Exception) {
        emptyList()
    }
}

@Composable
fun LeaderboardCard(user: User, rank: Int) {
    val rankColor = when (rank) {
        1 -> Color(0xFFFFD700)
        2 -> Color(0xFFC0C0C0)
        3 -> Color(0xFFCD7F32)
        else -> Color.White
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFF6B00))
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
                Text(
                    text = "${user.firstname} ${user.lastname}",
                    color = Color.White,
                    fontSize = 18.sp
                )
                Text(
                    text = "${user.badges.size} Badges",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }
    }
}
*/
