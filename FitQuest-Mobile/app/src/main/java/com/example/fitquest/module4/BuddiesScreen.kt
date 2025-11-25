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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.module4.theme.*
import com.example.fitquest.module4.viewmodels.UserViewModel
@Composable
fun BuddiesScreen(navController: NavController, viewModel: UserViewModel = viewModel()) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf(
        "Buddies" to Icons.Default.Group,
        "Requests" to Icons.Default.NotificationsActive,
        "Groups" to Icons.Default.Groups
    )
    var currentUserId by remember { mutableStateOf("") }
    val buddies = viewModel.buddies
    val buddyRequests = viewModel.buddyRequests
    val groups = mutableListOf<String>()
    var unreadRequestsCount by remember { mutableStateOf(0) }

    // Update last active and setup presence when screen opens
    LaunchedEffect(Unit) {
        val auth = FirebaseHelper.auth
        currentUserId = auth.currentUser?.uid ?: ""

        if (currentUserId.isNotEmpty()) {
            // Setup online presence tracking
            PresenceManager.setupPresence(currentUserId)
            
            // Update last active timestamp
            FirebaseHelper.databaseReference.child("users").child(currentUserId)
                .child("lastActive").setValue(System.currentTimeMillis())

            // Load user data
            FirebaseHelper.databaseReference.child("users").child(currentUserId).get()
                .addOnSuccessListener { snapshot ->
                    val user = snapshot.getValue(User::class.java)
                    if (user != null) {
                        viewModel.buddies.clear()
                        user.buddies.forEach { buddyId ->
                            viewModel.buddies.add(buddyId)
                        }

                        viewModel.buddyRequests.clear()
                        user.buddyRequests.forEach { requestId ->
                            viewModel.buddyRequests.add(requestId)
                        }
                        
                        // Update unread count
                        unreadRequestsCount = user.unreadBuddyRequests
                    }
                }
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
                    "Buddies",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { navController.navigate(Screens.AddBuddyScreen.screen) }) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = "Add Buddy",
                        tint = SecondaryColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Modern Tab Row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CardBackground,
                contentColor = SecondaryColor
            ) {
                tabs.forEachIndexed { index, (title, icon) ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { 
                            selectedTab = index
                            // Mark requests as read when opening Requests tab
                            if (index == 1 && currentUserId.isNotEmpty()) {
                                PresenceManager.markRequestsAsRead(currentUserId)
                                unreadRequestsCount = 0
                            }
                        },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (index == 1 && unreadRequestsCount > 0) {
                                        Badge {
                                            Text("$unreadRequestsCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = if (selectedTab == index) SecondaryColor else Color.Gray
                                )
                            }
                        },
                        text = {
                            Text(
                                title,
                                color = if (selectedTab == index) Color.White else Color.Gray,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                0 -> BuddiesTab(navController, buddies, currentUserId)
                1 -> BuddyRequestsTab(buddyRequests, viewModel, currentUserId)
                2 -> GroupsTab(groups)
            }
        }
    }
}

@Composable
fun BuddiesTab(navController: NavController, buddies: List<String>, currentUserId: String) {
    var buddyUsers by remember { mutableStateOf(mapOf<String, User>()) }

    // Fetch full user data from Firebase for each buddy ID
    LaunchedEffect(buddies) {
        val userMap = mutableMapOf<String, User>()
        buddies.forEach { userId ->
            FirebaseHelper.databaseReference.child("users").child(userId).get()
                .addOnSuccessListener { snapshot ->
                    val user = snapshot.getValue(User::class.java)
                    if (user != null) {
                        userMap[userId] = user
                        buddyUsers = userMap.toMap()
                    }
                }
                .addOnFailureListener {
                    println("Failed to fetch user: $userId")
                }
        }
    }

    if (buddies.isEmpty()) {
        // Empty state
        EmptyState(
            icon = Icons.Default.Group,
            title = "No Buddies Yet",
            message = "Find workout partners to motivate each other!",
            actionText = "Find Buddies",
            onAction = { navController.navigate(Screens.AddBuddyScreen.screen) }
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(buddies) { buddyId ->
                val user = buddyUsers[buddyId]
                if (user != null) {
                    BuddyCard(
                        user = user,
                        onRemove = {
                            removeBuddy(currentUserId, buddyId)
                        }
                    )
                } else {
                    LoadingBuddyCard()
                }
            }
        }
    }
}

@Composable
fun BuddyRequestsTab(buddyRequests: List<String>, viewModel: UserViewModel, currentUserId: String) {
    var requestUsers by remember { mutableStateOf(mapOf<String, User>()) }

    // Fetch full user data from Firebase for each buddy request ID
    LaunchedEffect(buddyRequests) {
        val userMap = mutableMapOf<String, User>()
        buddyRequests.forEach { userId ->
            FirebaseHelper.databaseReference.child("users").child(userId).get()
                .addOnSuccessListener { snapshot ->
                    val user = snapshot.getValue(User::class.java)
                    if (user != null) {
                        userMap[userId] = user
                        requestUsers = userMap.toMap()
                    }
                }
                .addOnFailureListener {
                    println("Failed to fetch user: $userId")
                }
        }
    }

    if (buddyRequests.isEmpty()) {
        EmptyState(
            icon = Icons.Default.NotificationsNone,
            title = "No Pending Requests",
            message = "You don't have any buddy requests at the moment.",
            actionText = null,
            onAction = null
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(buddyRequests) { userId ->
                val user = requestUsers[userId]
                if (user != null) {
                    BuddyRequestCard(
                        user = user,
                        onAccept = {
                            acceptBuddyRequest(
                                userId,
                                currentUserId,
                                onSuccess = {
                                    viewModel.addBuddy(userId)
                                    viewModel.buddyRequests.remove(userId)
                                }
                            )
                        },
                        onDecline = {
                            declineBuddyRequest(
                                userId,
                                currentUserId,
                                onSuccess = {
                                    viewModel.buddyRequests.remove(userId)
                                }
                            )
                        }
                    )
                } else {
                    LoadingBuddyCard()
                }
            }
        }
    }
}

@Composable
fun GroupsTab(groups: List<String>) {
    if (groups.isEmpty()) {
        EmptyState(
            icon = Icons.Default.Groups,
            title = "No Groups Yet",
            message = "Join or create a group to workout together!",
            actionText = null,
            onAction = null
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(groups) { groupName ->
                GroupItem(groupName)
            }
        }
    }
}

@Composable
fun BuddyCard(user: User, onRemove: () -> Unit) {
    var showRemoveDialog by remember { mutableStateOf(false) }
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
                ProfileAvatar(user = user, size = 56.dp)
                
                // Online status indicator (green dot)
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
                
                // Status text
                Text(
                    text = if (user.isOnline) "Online" else getRelativeTime(user.lastActive),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (user.isOnline) Color.Green else Color.Gray
                )
                
                // Shared activities indicator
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
            IconButton(onClick = { showDetailsDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "View Details",
                    tint = SecondaryColor
                )
            }
            
            // Remove button
            IconButton(onClick = { showRemoveDialog = true }) {
                Icon(
                    imageVector = Icons.Default.PersonRemove,
                    contentDescription = "Remove Buddy",
                    tint = Color.Red
                )
            }
        }
    }
    
    // Remove confirmation dialog
    if (showRemoveDialog) {
        AlertDialog(
            onDismissRequest = { showRemoveDialog = false },
            title = { Text("Remove Buddy?") },
            text = { Text("Are you sure you want to remove ${user.firstname} from your buddies?") },
            confirmButton = {
                TextButton(onClick = {
                    onRemove()
                    showRemoveDialog = false
                }) {
                    Text("Remove", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Details dialog with shared activities
    if (showDetailsDialog) {
        BuddyDetailsDialog(
            user = user,
            onDismiss = { showDetailsDialog = false }
        )
    }
}

@Composable
fun BuddyRequestCard(
    user: User,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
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
            // Profile Avatar
            ProfileAvatar(user = user, size = 56.dp)
            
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
                    text = "Wants to be your buddy",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
        
        // Action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onDecline,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Red
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Decline")
            }
            
            Button(
                onClick = onAccept,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SecondaryColor
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Accept")
            }
        }
    }
}

@Composable
fun GroupItem(name: String) {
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
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SecondaryColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Groups,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

@Composable
fun LoadingBuddyCard() {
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
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.Gray.copy(alpha = 0.3f))
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(16.dp)
                        .background(Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(12.dp)
                        .background(Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                )
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
    actionText: String?,
    onAction: (() -> Unit)?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = Color.Gray.copy(alpha = 0.3f)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        
        if (actionText != null && onAction != null) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SecondaryColor
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(actionText)
            }
        }
    }
}

@Composable
fun ProfileAvatar(user: User, size: androidx.compose.ui.unit.Dp) {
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
                .size(size)
                .clip(CircleShape)
                .border(2.dp, SecondaryColor, CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        DefaultAvatar(user, size)
    }
}

@Composable
fun DefaultAvatar(user: User, size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .size(size)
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

fun getRelativeTime(timestamp: Long): String {
    if (timestamp == 0L) return "Never active"
    
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60_000 -> "Active now"
        diff < 3600_000 -> "${diff / 60_000}m ago"
        diff < 86400_000 -> "${diff / 3600_000}h ago"
        diff < 604800_000 -> "${diff / 86400_000}d ago"
        else -> "${diff / 604800_000}w ago"
    }
}

@Composable
fun BuddyDetailsDialog(user: User, onDismiss: () -> Unit) {
    // Get current user for compatibility calculation
    var currentUser by remember { mutableStateOf<User?>(null) }
    var compatibilityScore by remember { mutableStateOf(0) }
    
    LaunchedEffect(Unit) {
        val currentUserId = FirebaseHelper.auth.currentUser?.uid ?: ""
        if (currentUserId.isNotEmpty()) {
            FirebaseHelper.databaseReference.child("users").child(currentUserId).get()
                .addOnSuccessListener { snapshot ->
                    currentUser = snapshot.getValue(User::class.java)
                    if (currentUser != null) {
                        compatibilityScore = PresenceManager.calculateCompatibility(
                            currentUser!!.workoutTypes,
                            currentUser!!.preferredWorkoutTimes,
                            currentUser!!.fitnessGoals,
                            user.workoutTypes,
                            user.preferredWorkoutTimes,
                            user.fitnessGoals
                        )
                    }
                }
        }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${user.firstname}'s Profile")
                Spacer(modifier = Modifier.width(8.dp))
                if (user.isOnline) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color.Green)
                    )
                }
            }
        },
        text = {
            Column {
                // Compatibility Score
                if (compatibilityScore > 0) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = SecondaryColor.copy(alpha = 0.2f)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Compatibility",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "$compatibilityScore%",
                                style = MaterialTheme.typography.titleLarge,
                                color = SecondaryColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // Workout Types
                if (user.workoutTypes.isNotEmpty()) {
                    Text(
                        "Workout Types",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        user.workoutTypes.take(3).forEach { type ->
                            AssistChip(
                                onClick = { },
                                label = { Text(type) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                
                // Fitness Goals
                if (user.fitnessGoals.isNotEmpty()) {
                    Text(
                        "Fitness Goals",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        user.fitnessGoals.forEach { goal ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = SecondaryColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    goal,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
                
                // Preferred Workout Times
                if (user.preferredWorkoutTimes.isNotEmpty()) {
                    Text(
                        "Active Times",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        user.preferredWorkoutTimes.sorted().joinToString(", ") { hour ->
                            when {
                                hour < 12 -> "${hour}AM"
                                hour == 12 -> "12PM"
                                else -> "${hour - 12}PM"
                            }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
                
                // Empty state
                if (user.workoutTypes.isEmpty() && user.fitnessGoals.isEmpty() && user.preferredWorkoutTimes.isEmpty()) {
                    Text(
                        "${user.firstname} hasn't set up their workout preferences yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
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

fun removeBuddy(currentUserId: String, buddyId: String) {
    // Remove buddy from current user's list
    val currentUserRef = FirebaseHelper.databaseReference.child("users").child(currentUserId)
    currentUserRef.child("buddies").get().addOnSuccessListener { snapshot ->
        val buddies = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()
        buddies.remove(buddyId)
        currentUserRef.child("buddies").setValue(buddies)
    }
    
    // Remove current user from buddy's list
    val buddyRef = FirebaseHelper.databaseReference.child("users").child(buddyId)
    buddyRef.child("buddies").get().addOnSuccessListener { snapshot ->
        val buddies = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()
        buddies.remove(currentUserId)
        buddyRef.child("buddies").setValue(buddies)
    }
}