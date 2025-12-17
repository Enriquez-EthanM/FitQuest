package com.example.fitquest.module4

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import android.util.Log
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.module4.GroupRepository
import com.example.fitquest.module4.dataclass.Group
import com.example.fitquest.module4.dataclass.GroupChallenge
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import kotlinx.coroutines.tasks.await

@Composable
fun GroupDetailsScreen(navController: NavController, groupId: String) {
    var group by remember { mutableStateOf<Group?>(null) }
    var activeChallenge by remember { mutableStateOf<GroupChallenge?>(null) }
    var memberNames by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isLoading by remember { mutableStateOf(true) }
    var showLeaveDialog by remember { mutableStateOf(false) }
    val currentUserId = FirebaseHelper.auth.currentUser?.uid ?: ""

    LaunchedEffect(Unit) {
        isLoading = true
        // Fetch group
        FirebaseHelper.databaseReference.child("groups").child(groupId).get()
            .addOnSuccessListener { snapshot ->
                group = snapshot.getValue(Group::class.java)
                
                // Fetch member names
                group?.let { g ->
                    FirebaseHelper.databaseReference.child("users").get()
                        .addOnSuccessListener { usersSnapshot ->
                            val names = mutableMapOf<String, String>()
                            usersSnapshot.children.forEach { userSnap ->
                                val userId = userSnap.key ?: return@forEach
                                val name = userSnap.child("name").value as? String ?: "Unknown"
                                names[userId] = name
                            }
                            memberNames = names
                        }

                    // Fetch active challenge
                    if (g.activeChallengeId.isNotEmpty()) {
                        FirebaseHelper.databaseReference.child("groupChallenges")
                            .child(g.activeChallengeId).get()
                            .addOnSuccessListener { challengeSnap ->
                                activeChallenge = challengeSnap.getValue(GroupChallenge::class.java)
                                isLoading = false
                            }
                    } else {
                        isLoading = false
                    }
                }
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
    } else if (group != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryColor)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = group!!.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryColor,
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.size(48.dp))
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Active Challenge Card
                item {
                    if (activeChallenge != null) {
                        ActiveChallengeCard(
                            challenge = activeChallenge!!,
                            onStartChallenge = {
                                navController.navigate(
                                    Screens.GroupChallenge.createRoute(activeChallenge!!.id)
                                )
                            }
                        )
                    } else {
                        NoChallengeCard()
                    }
                }

                // Members List
                item {
                    Text(
                        text = "MEMBERS (${group!!.members.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }

                items(group!!.members) { memberId ->
                    MemberCard(
                        name = memberNames[memberId] ?: "Unknown",
                        isAdmin = memberId == group!!.createdBy,
                        isCurrentUser = memberId == currentUserId
                    )
                }

                // Action Buttons
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Leave Group Button
                        Button(
                            onClick = { showLeaveDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Leave Group", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Leave Group Confirmation Dialog
        if (showLeaveDialog) {
            AlertDialog(
                onDismissRequest = { showLeaveDialog = false },
                containerColor = PrimaryColor,
                title = {
                    Text("Leave Group?", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                },
                text = {
                    Text(
                        text = "Are you sure you want to leave this group? You can join or create another group later.",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            GroupRepository.leaveGroup(
                                groupId = groupId,
                                userId = currentUserId,
                                onSuccess = {
                                    showLeaveDialog = false
                                    navController.popBackStack()
                                },
                                onFailure = { error: String ->
                                    android.util.Log.e("GroupDetails", "Failed to leave: $error")
                                    showLeaveDialog = false
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Text("Leave")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = { showLeaveDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f))
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun ActiveChallengeCard(
    challenge: GroupChallenge,
    onStartChallenge: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "💪 ${challenge.title}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryColor
            )

            val progress = (challenge.currentCount.toDouble() / challenge.targetCount * 100).toInt()
            Text(
                text = "${challenge.currentCount}/${challenge.targetCount} (${progress}%)",
                fontSize = 14.sp,
                color = Color.White,
                modifier = Modifier.padding(top = 12.dp)
            )

            LinearProgressIndicator(
                progress = (challenge.currentCount.toFloat() / challenge.targetCount).coerceIn(0f, 1f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                color = SecondaryColor,
                trackColor = Color.White.copy(alpha = 0.2f)
            )

            Text(
                text = "XP Reward: ${challenge.totalXPReward}",
                fontSize = 13.sp,
                color = Color(0xFFFFD700),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 12.dp)
            )

            Button(
                onClick = { onStartChallenge() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Start Challenge", color = Color.White, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun NoChallengeCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "⏳ Awaiting Challenge",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "App admin will create a challenge for your group",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun MemberCard(
    name: String,
    isAdmin: Boolean,
    isCurrentUser: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "👤 $name",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                if (isAdmin) {
                    Text(
                        text = "Admin",
                        fontSize = 11.sp,
                        color = SecondaryColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (isCurrentUser) {
                    Text(
                        text = "(You)",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
fun CreateChallengeDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, description: String, targetCount: Int, xpReward: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var targetCount by remember { mutableStateOf("500") }
    var xpReward by remember { mutableStateOf("300") }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        containerColor = PrimaryColor,
        title = { Text("Create Challenge", color = Color.White) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Challenge Title") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.1f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                TextField(
                    value = targetCount,
                    onValueChange = { targetCount = it },
                    label = { Text("Target Squats") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.1f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                TextField(
                    value = xpReward,
                    onValueChange = { xpReward = it },
                    label = { Text("XP Reward") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.1f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotEmpty() && targetCount.toIntOrNull() != null && xpReward.toIntOrNull() != null) {
                        onCreate(title, description, targetCount.toInt(), xpReward.toInt())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor)
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            Button(
                onClick = { onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f))
            ) {
                Text("Cancel")
            }
        }
    )
}
