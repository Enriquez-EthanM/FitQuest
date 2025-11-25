package com.example.fitquest.module4

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.fitquest.dataclass.User
import com.example.fitquest.module4.theme.*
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
    var sentBuddyRequests by remember { mutableStateOf(mutableListOf<String>()) }
    var refreshTrigger by remember { mutableStateOf(0) }

    // Fetch all users and update last active
    LaunchedEffect(Unit, refreshTrigger) {
        // Update current user's last active
        currentUser.id?.let { userId ->
            FirebaseHelper.databaseReference.child("users").child(userId)
                .child("lastActive").setValue(System.currentTimeMillis())
        }
        
        val usersRef = FirebaseHelper.databaseReference.child("users")
        usersRef.get()
            .addOnSuccessListener { snapshot ->
                val users = snapshot.children.mapNotNull { it.getValue(User::class.java) }
                allUsers = users

                sentBuddyRequests.clear()

                val currentUserRef = FirebaseHelper.databaseReference.child("users").child(currentUser.id ?: "")
                currentUserRef.get().addOnSuccessListener { currentSnapshot ->
                    val updatedUser = currentSnapshot.getValue(User::class.java)
                    if (updatedUser != null) {
                        val targetUserIds = users.filter { user ->
                            user.buddyRequests.contains(currentUser.id)
                        }.mapNotNull { it.id }
                        sentBuddyRequests.addAll(targetUserIds)
                        refreshTrigger++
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

            userId.isNotEmpty() &&
                    currentId.isNotEmpty() &&
                    userId != currentId &&
                    (user.firstname?.contains(searchQuery, ignoreCase = true) == true ||
                            user.lastname?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    Scaffold(
        containerColor = PrimaryColor
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    "Find Buddies",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar
            SearchBar(searchQuery, onSearchQueryChange = { searchQuery = it })

            Spacer(modifier = Modifier.height(16.dp))

            // Results
            if (searchQuery.isEmpty()) {
                // Empty search state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(120.dp),
                        tint = Color.Gray.copy(alpha = 0.3f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Search for Buddies",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Start typing to find workout partners",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            } else if (searchResults.isEmpty()) {
                // No results
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonOff,
                        contentDescription = null,
                        modifier = Modifier.size(120.dp),
                        tint = Color.Gray.copy(alpha = 0.3f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "No Users Found",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Try a different search term",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(searchResults) { user ->
                        val isBuddy = currentUser.buddies.contains(user.id)
                        val hasPendingRequest = sentBuddyRequests.contains(user.id)

                        UserSearchCard(
                            user = user,
                            isBuddy = isBuddy,
                            hasPendingRequest = hasPendingRequest,
                            onAction = {
                                if (isBuddy || hasPendingRequest) {
                                    onCancelBuddy(user.id ?: "")
                                    removeBuddyRequest(currentUser.id ?: "", user.id ?: "")
                                    sentBuddyRequests.remove(user.id)
                                } else {
                                    onAddBuddy(user.id ?: "")
                                    sendBuddyRequest(currentUser.id ?: "", user.id ?: "")
                                    sentBuddyRequests.add(user.id ?: "")
                                }
                                refreshTrigger++
                            }
                        )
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
        onValueChange = onSearchQueryChange,
        placeholder = { Text("Search by name...", color = Color.Gray) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search Icon",
                tint = SecondaryColor
            )
        },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear",
                        tint = Color.Gray
                    )
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CardBackground,
            unfocusedContainerColor = CardBackground,
            disabledContainerColor = CardBackground,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            disabledTextColor = Color.Gray,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        singleLine = true
    )
}

@Composable
fun UserSearchCard(
    user: User,
    isBuddy: Boolean,
    hasPendingRequest: Boolean,
    onAction: () -> Unit
) {
    var showDetailsDialog by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Avatar with online indicator
            Box {
                val bitmap = remember(user.profileImageBase64) {
                    if (!user.profileImageBase64.isNullOrEmpty()) {
                        try {
                            val imageBytes = android.util.Base64.decode(
                                user.profileImageBase64,
                                android.util.Base64.DEFAULT
                            )
                            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                        } catch (e: Exception) {
                            null
                        }
                    } else {
                        null
                    }
                }
                
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Profile",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .border(2.dp, SecondaryColor, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    DefaultAvatarForSearch(user)
                }
                
                // Online status indicator
                if (user.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color.Green)
                            .border(2.dp, CardBackground, CircleShape)
                            .align(Alignment.BottomEnd)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // User Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${user.firstname} ${user.lastname}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (user.isOnline) "Online" else if (user.lastActive > 0) getRelativeTime(user.lastActive) else "New user",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (user.isOnline) Color.Green else Color.Gray
                )
                
                // Shared activities preview
                if (user.workoutTypes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = SecondaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = user.workoutTypes.take(2).joinToString(", "),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
            
            // Info button
            if (!isBuddy && !hasPendingRequest) {
                IconButton(onClick = { showDetailsDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "View Details",
                        tint = SecondaryColor
                    )
                }
            }
            
            // Action button
            val buttonText = when {
                isBuddy -> "Remove"
                hasPendingRequest -> "Pending"
                else -> "Add"
            }
            
            val buttonColor = when {
                isBuddy -> Color.Red
                hasPendingRequest -> Color.Gray
                else -> SecondaryColor
            }
            
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(buttonText, color = Color.White)
            }
        }
    }
    
    // Details dialog
    if (showDetailsDialog) {
        BuddyDetailsDialog(
            user = user,
            onDismiss = { showDetailsDialog = false }
        )
    }
}

@Composable
fun DefaultAvatarForSearch(user: User) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(SecondaryColor)
            .border(2.dp, SecondaryColor.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${user.firstname?.firstOrNull()?.uppercaseChar() ?: "?"}${user.lastname?.firstOrNull()?.uppercaseChar() ?: ""}",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

fun sendBuddyRequest(currentUserId: String, targetUserId: String) {
    val targetUserRef = FirebaseHelper.databaseReference.child("users").child(targetUserId)

    targetUserRef.child("buddyRequests").get().addOnSuccessListener { snapshot ->
        val buddyRequests = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()

        if (!buddyRequests.contains(currentUserId)) {
            buddyRequests.add(currentUserId)

            targetUserRef.child("buddyRequests").setValue(buddyRequests)
                .addOnSuccessListener {
                    // Increment unread count
                    targetUserRef.child("unreadBuddyRequests").get().addOnSuccessListener { countSnapshot ->
                        val currentCount = countSnapshot.getValue(Int::class.java) ?: 0
                        targetUserRef.child("unreadBuddyRequests").setValue(currentCount + 1)
                    }
                    println("Buddy request sent successfully")
                }
                .addOnFailureListener {
                    println("Failed to send buddy request: ${it.message}")
                }
        }
    }
}

fun removeBuddyRequest(currentUserId: String, targetUserId: String) {
    val targetUserRef = FirebaseHelper.databaseReference.child("users").child(targetUserId)

    targetUserRef.child("buddyRequests").get().addOnSuccessListener { snapshot ->
        val buddyRequests = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()

        if (buddyRequests.contains(currentUserId)) {
            buddyRequests.remove(currentUserId)

            targetUserRef.child("buddyRequests").setValue(buddyRequests)
                .addOnSuccessListener {
                    // Decrement unread count
                    targetUserRef.child("unreadBuddyRequests").get().addOnSuccessListener { countSnapshot ->
                        val currentCount = countSnapshot.getValue(Int::class.java) ?: 0
                        if (currentCount > 0) {
                            targetUserRef.child("unreadBuddyRequests").setValue(currentCount - 1)
                        }
                    }
                    println("Buddy request removed successfully")
                }
                .addOnFailureListener {
                    println("Failed to remove buddy request: ${it.message}")
                }
        }
    }
}