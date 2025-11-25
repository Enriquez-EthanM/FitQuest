package com.example.fitquest.module4

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.module4.theme.OrangeColor
import com.example.fitquest.module4.theme.GrayColor
import com.example.fitquest.module4.viewmodels.UserViewModel
@Composable
fun BuddiesScreen(navController: NavController, viewModel: UserViewModel = viewModel()) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Buddies", "Buddy Requests", "Groups")
    var currentUserId by remember { mutableStateOf("") }
    val buddies = viewModel.buddies
    val buddyRequests = viewModel.buddyRequests
    val groups = mutableListOf<String>()

    // Load user data from Firebase when screen opens
    LaunchedEffect(Unit) {
        val auth = FirebaseHelper.auth
        currentUserId = auth.currentUser?.uid ?: ""

        if (currentUserId.isNotEmpty()) {
            // Load user data
            FirebaseHelper.databaseReference.child("users").child(currentUserId).get()
                .addOnSuccessListener { snapshot ->
                    val user = snapshot.getValue(User::class.java)
                    if (user != null) {
                        // Update ViewModel with Firebase data
                        viewModel.buddies.clear()
                        user.buddies.forEach { buddyId ->
                            viewModel.buddies.add(buddyId)
                        }

                        viewModel.buddyRequests.clear()
                        user.buddyRequests.forEach { requestId ->
                            viewModel.buddyRequests.add(requestId)
                        }
                    }
                }
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = { navController.popBackStack() },
                colors = ButtonDefaults.buttonColors(containerColor = OrangeColor)
            ) {
                Text("Back", color = Color.White)
            }
            Text(
                "Buddies",
                style = MaterialTheme.typography.titleLarge,
                color = OrangeColor
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = GrayColor,
            contentColor = OrangeColor
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, color = if (selectedTab == index) OrangeColor else Color.White) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> BuddiesTab(navController, buddies)
            1 -> BuddyRequestsTab(buddyRequests, viewModel)
            2 -> GroupsTab(groups)
        }
        }
    }
}

@Composable
fun BuddiesTab(navController: NavController, buddies: List<String>) {
    var userNames by remember { mutableStateOf(mapOf<String, String>()) }

    // Fetch user names from Firebase for each buddy ID
    LaunchedEffect(buddies) {
        val userMap = mutableMapOf<String, String>()
        buddies.forEach { userId ->
            FirebaseHelper.databaseReference.child("users").child(userId).get()
                .addOnSuccessListener { snapshot ->
                    val user = snapshot.getValue(User::class.java)
                    if (user != null) {
                        userMap[userId] = "${user.firstname} ${user.lastname}"
                        // Update the state with new name
                        userNames = userMap.toMap()
                    }
                }
                .addOnFailureListener {
                    println("Failed to fetch user: $userId")
                }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Your Buddies", style = MaterialTheme.typography.bodyLarge, color = OrangeColor)
            Button(
                onClick = { navController.navigate(Screens.AddBuddyScreen.screen) },
                colors = ButtonDefaults.buttonColors(containerColor = OrangeColor)
            ) {
                Text("Add Buddy", color = Color.White)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        buddies.forEach { buddyId ->
            val displayName = userNames[buddyId] ?: "Loading..."
            FriendItem(displayName)
        }
    }
}

@Composable
fun BuddyRequestsTab(buddyRequests: List<String>, viewModel: UserViewModel) {
    var userNames by remember { mutableStateOf(mapOf<String, String>()) }
    // Store the current user ID
    var currentUserId by remember { mutableStateOf("") }

    // Get current user ID
    LaunchedEffect(Unit) {
        val auth = FirebaseHelper.auth
        currentUserId = auth.currentUser?.uid ?: ""
    }

    // Fetch user names from Firebase for each buddy request ID
    LaunchedEffect(buddyRequests) {
        val userMap = mutableMapOf<String, String>()
        buddyRequests.forEach { userId ->
            FirebaseHelper.databaseReference.child("users").child(userId).get()
                .addOnSuccessListener { snapshot ->
                    val user = snapshot.getValue(User::class.java)
                    if (user != null) {
                        userMap[userId] = "${user.firstname} ${user.lastname}"
                        // Update the state with new name
                        userNames = userMap.toMap()
                    }
                }
                .addOnFailureListener {
                    println("Failed to fetch user: $userId")
                }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Buddy Requests", style = MaterialTheme.typography.bodyLarge, color = OrangeColor)
        Spacer(modifier = Modifier.height(8.dp))
        buddyRequests.forEach { userId ->
            val displayName = userNames[userId] ?: "Loading..."
            FriendRequestItem(
                name = displayName,
                onAccept = {
                    // Accept the buddy request
                    acceptBuddyRequest(
                        userId,
                        currentUserId,
                        onSuccess = {
                            // Update local UI state
                            viewModel.addBuddy(userId)
                            viewModel.buddyRequests.remove(userId)
                        }
                    )
                },
                onDecline = {
                    // Decline the buddy request
                    declineBuddyRequest(
                        userId,
                        currentUserId,
                        onSuccess = {
                            // Update local UI state
                            viewModel.buddyRequests.remove(userId)
                        }
                    )
                }
            )
        }
    }
}

@Composable
fun GroupsTab(groups: List<String>) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("Your Groups", style = MaterialTheme.typography.bodyLarge, color = OrangeColor)
        Spacer(modifier = Modifier.height(8.dp))
        groups.forEach { groupName ->
            GroupItem(groupName)
        }
    }
}

@Composable
fun FriendItem(name: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Text(name, modifier = Modifier.weight(1f), color = Color.Black)
        }
    }
}

@Composable
fun FriendRequestItem(
    name: String,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Text(name, modifier = Modifier.weight(1f), color = Color.Black)
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Green)
            ) {
                Text("Accept", color = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onDecline,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Decline", color = Color.White)
            }
        }
    }
}

@Composable
fun GroupItem(name: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Text(name, modifier = Modifier.weight(1f), color = Color.Black)
        }
    }
}

fun acceptBuddyRequest(requesterId: String, currentUserId: String, onSuccess: () -> Unit) {
    // 1. Add the requester to current user's buddies
    val currentUserRef = FirebaseHelper.databaseReference.child("users").child(currentUserId)

    currentUserRef.child("buddies").get().addOnSuccessListener { snapshot ->
        val buddies = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()

        // Add requester to buddies if not already there
        if (!buddies.contains(requesterId)) {
            buddies.add(requesterId)
            currentUserRef.child("buddies").setValue(buddies)
        }

        // Remove from buddy requests
        currentUserRef.child("buddyRequests").get().addOnSuccessListener { reqSnapshot ->
            val requests = reqSnapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()
            requests.remove(requesterId)
            currentUserRef.child("buddyRequests").setValue(requests)
                .addOnSuccessListener {
                    onSuccess()
                }
        }
    }

    // 2. Add current user to requester's buddies
    val requesterRef = FirebaseHelper.databaseReference.child("users").child(requesterId)
    requesterRef.child("buddies").get().addOnSuccessListener { snapshot ->
        val buddies = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()

        // Add current user to requester's buddies if not already there
        if (!buddies.contains(currentUserId)) {
            buddies.add(currentUserId)
            requesterRef.child("buddies").setValue(buddies)
        }
    }
}

fun declineBuddyRequest(requesterId: String, currentUserId: String, onSuccess: () -> Unit) {
    // Simply remove from buddy requests
    val currentUserRef = FirebaseHelper.databaseReference.child("users").child(currentUserId)

    currentUserRef.child("buddyRequests").get().addOnSuccessListener { snapshot ->
        val requests = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()
        requests.remove(requesterId)
        currentUserRef.child("buddyRequests").setValue(requests)
            .addOnSuccessListener {
                onSuccess()
            }
    }
}