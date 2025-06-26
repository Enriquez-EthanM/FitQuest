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
import androidx.navigation.NavController
import com.example.fitquest.dataclass.User
import com.example.fitquest.module4.theme.OrangeColor
import com.example.fitquest.module4.theme.GrayColor
import com.example.fitquest.FirebaseHelper

@Composable
fun AddBuddyScreen(
    navController: NavController,
    currentUser: User,
    onAddBuddy: (String) -> Unit,
    onCancelBuddy: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var allUsers by remember { mutableStateOf(listOf<User>()) }
    // Keep track of sent buddy requests
    var sentBuddyRequests by remember { mutableStateOf(mutableListOf<String>()) }
    // Force recomposition when state changes
    var refreshTrigger by remember { mutableStateOf(0) } // Add this line

    // Fetch all users and sent buddy requests from Firebase
    LaunchedEffect(Unit, refreshTrigger) {
        val usersRef = FirebaseHelper.databaseReference.child("users")
        usersRef.get()
            .addOnSuccessListener { snapshot ->
                val users = snapshot.children.mapNotNull { it.getValue(User::class.java) }
                allUsers = users

                // Clear before repopulating
                sentBuddyRequests.clear()

                // Get updated current user data to see their own sent requests
                val currentUserRef = FirebaseHelper.databaseReference.child("users").child(currentUser.id ?: "")
                currentUserRef.get().addOnSuccessListener { currentSnapshot ->
                    val updatedUser = currentSnapshot.getValue(User::class.java)
                    if (updatedUser != null) {
                        // Get users who have a buddy request from current user
                        val targetUserIds = users.filter { user ->
                            user.buddyRequests.contains(currentUser.id)
                        }.mapNotNull { it.id }
                        sentBuddyRequests.addAll(targetUserIds)
                        refreshTrigger++ // Force recomposition with updated data
                    }
                }
            }
            .addOnFailureListener {
                println("Failed to fetch users")
            }
    }

    val searchResults = remember(searchQuery, allUsers, currentUser.id) {
        allUsers.filter { user ->
            val userId = user.id ?: ""
            val currentId = currentUser.id ?: ""

            // Only include users that aren't the current user
            userId.isNotEmpty() &&
                    currentId.isNotEmpty() &&
                    userId != currentId &&
                    (user.firstname?.contains(searchQuery, ignoreCase = true) == true ||
                            user.lastname?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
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
            Text("Add Buddies", style = MaterialTheme.typography.titleLarge, color = OrangeColor)
        }
        Spacer(modifier = Modifier.height(16.dp))
        SearchBar(searchQuery, onSearchQueryChange = { searchQuery = it })
        Spacer(modifier = Modifier.height(16.dp))

        searchResults.forEach { user ->
            val isBuddy = currentUser.buddies.contains(user.id)
            val hasPendingRequest = sentBuddyRequests.contains(user.id)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(8.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    Text("${user.firstname} ${user.lastname}",
                        modifier = Modifier.weight(1f),
                        color = GrayColor)
                    Button(
                        onClick = {
                            if (isBuddy || hasPendingRequest) {
                                onCancelBuddy(user.id ?: "")
                                removeBuddyRequest(currentUser.id ?: "", user.id ?: "")
                                sentBuddyRequests.remove(user.id)
                            } else {
                                onAddBuddy(user.id ?: "")
                                sendBuddyRequest(currentUser.id ?: "", user.id ?: "")
                                sentBuddyRequests.add(user.id ?: "")
                            }
                            // Force refresh
                            refreshTrigger++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeColor)
                    ) {
                        val buttonText = when {
                            isBuddy -> "Remove"
                            hasPendingRequest -> "Cancel"
                            else -> "Add"
                        }
                        Text(buttonText, color = Color.White)
                    }
                }
            }
        }
    }
}
@Composable
fun SearchBar(searchQuery: String, onSearchQueryChange: (String) -> Unit) {
    TextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,  // This must be called with the new query value
        placeholder = { Text("Search...") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search Icon",
                tint = OrangeColor
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            disabledTextColor = Color.Gray
        )
    )
}

fun sendBuddyRequest(currentUserId: String, targetUserId: String) {
    val targetUserRef = FirebaseHelper.databaseReference.child("users").child(targetUserId)

    // First get the current buddyRequests list
    targetUserRef.child("buddyRequests").get().addOnSuccessListener { snapshot ->
        val buddyRequests = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()

        // Add the new request if it doesn't exist
        if (!buddyRequests.contains(currentUserId)) {
            buddyRequests.add(currentUserId)

            // Update the entire list
            targetUserRef.child("buddyRequests").setValue(buddyRequests)
                .addOnSuccessListener {
                    println("Buddy request sent successfully")
                }
                .addOnFailureListener {
                    println("Failed to send buddy request: ${it.message}")
                }
        }
    }
}

// Update removeBuddyRequest to provide better feedback
fun removeBuddyRequest(currentUserId: String, targetUserId: String) {
    val targetUserRef = FirebaseHelper.databaseReference.child("users").child(targetUserId)

    // First get the current buddyRequests list
    targetUserRef.child("buddyRequests").get().addOnSuccessListener { snapshot ->
        val buddyRequests = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()

        // Remove the request
        if (buddyRequests.contains(currentUserId)) {
            buddyRequests.remove(currentUserId)

            // Update the entire list
            targetUserRef.child("buddyRequests").setValue(buddyRequests)
                .addOnSuccessListener {
                    println("Buddy request removed successfully")
                }
                .addOnFailureListener {
                    println("Failed to remove buddy request: ${it.message}")
                }
        }
    }
}