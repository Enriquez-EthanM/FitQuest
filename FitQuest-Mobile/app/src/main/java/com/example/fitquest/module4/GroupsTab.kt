package com.example.fitquest.module4

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.module4.dataclass.Group
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor

@Composable
fun GroupsTab(navController: NavController) {
    var userGroup by remember { mutableStateOf<Group?>(null) }
    var publicGroups by remember { mutableStateOf<List<Group>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showCreateDialog by remember { mutableStateOf(false) }
    val currentUserId = FirebaseHelper.auth.currentUser?.uid ?: ""

    LaunchedEffect(Unit) {
        isLoading = true
        // Fetch user's current group
        GroupRepository.getUserGroup(
            userId = currentUserId,
            onSuccess = { group ->
                userGroup = group
                // If user has no group, fetch public groups for suggestions
                if (group == null) {
                    GroupRepository.getPublicGroups(
                        onSuccess = { groups ->
                            publicGroups = groups
                            isLoading = false
                        },
                        onFailure = { isLoading = false }
                    )
                } else {
                    isLoading = false
                }
            },
            onFailure = { isLoading = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryColor)
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Groups",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = SecondaryColor,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = SecondaryColor)
            }
        } else if (userGroup != null) {
            // User has a group - show their group ONLY
            Text(
                text = "YOUR GROUP",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            GroupCard(
                group = userGroup!!,
                onClick = {
                    navController.navigate(Screens.GroupDetails.createRoute(userGroup!!.id))
                }
            )
        } else {
            // User has no group - show suggestions
            Text(
                text = "YOU DON'T HAVE A GROUP YET!",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Yellow,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Button(
                onClick = { showCreateDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create New Group", color = Color.White, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "GROUPS TO JOIN",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(publicGroups) { group ->
                    GroupSuggestionCard(
                        group = group,
                        currentUserId = currentUserId,
                        onRequestJoin = {
                            GroupRepository.requestToJoinGroup(
                                groupId = group.id,
                                userId = currentUserId,
                                onSuccess = {
                                    android.util.Log.d("GroupsTab", "Requested to join group")
                                },
                                onFailure = { error ->
                                    android.util.Log.e("GroupsTab", "Failed: $error")
                                }
                            )
                        }
                    )
                }
            }
        }
    }

    // Create Group Dialog
    if (showCreateDialog) {
        CreateGroupDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, description, isPublic ->
                GroupRepository.createGroup(
                    name = name,
                    description = description,
                    isPublic = isPublic,
                    userId = currentUserId,
                    onSuccess = { groupId ->
                        showCreateDialog = false
                        // Refresh groups
                        GroupRepository.getUserGroup(
                            userId = currentUserId,
                            onSuccess = { group -> userGroup = group },
                            onFailure = {}
                        )
                    },
                    onFailure = { error ->
                        android.util.Log.e("GroupsTab", "Failed to create group: $error")
                    }
                )
            }
        )
    }
}

@Composable
fun GroupCard(
    group: Group,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "💪 ${group.name}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${group.members.size}/10 members",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Text(
                    text = "→",
                    fontSize = 20.sp,
                    color = SecondaryColor
                )
            }

            if (group.activeChallengeId.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = SecondaryColor.copy(alpha = 0.3f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Active Challenge",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SecondaryColor
                )
                Text(
                    text = group.description.ifEmpty { "No description" },
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun GroupSuggestionCard(
    group: Group,
    currentUserId: String,
    onRequestJoin: () -> Unit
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
                text = "💪 ${group.name}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "${group.members.size} members",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 4.dp)
            )
            if (group.description.isNotEmpty()) {
                Text(
                    text = group.description,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 8.dp),
                    maxLines = 2
                )
            }

            Button(
                onClick = { onRequestJoin() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .height(40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Request to Join", color = Color.White, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun CreateGroupDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, description: String, isPublic: Boolean) -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    var groupDescription by remember { mutableStateOf("") }
    var isPublic by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        containerColor = PrimaryColor,
        title = {
            Text("Create New Group", color = Color.White)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Group Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.1f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                TextField(
                    value = groupDescription,
                    onValueChange = { groupDescription = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.1f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Public?", color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Switch(
                        checked = isPublic,
                        onCheckedChange = { isPublic = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (groupName.isNotEmpty()) {
                        onCreate(groupName, groupDescription, isPublic)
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
