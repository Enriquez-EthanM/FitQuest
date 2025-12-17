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
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.module4.theme.*
import com.example.fitquest.module4.viewmodels.BuddyViewModel
import com.example.fitquest.navigation.drawer.DrawerContent
import kotlinx.coroutines.launch

@Composable
fun BuddiesScreen(navController: NavController, viewModel: BuddyViewModel = viewModel()) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf(
        "Buddies" to Icons.Default.Group,
        "Requests" to Icons.Default.NotificationsActive,
        "Groups" to Icons.Default.Groups
    )
    var currentUserId by remember { mutableStateOf("") }
    var buddies by remember { mutableStateOf(listOf<String>()) }
    var buddyRequests by remember { mutableStateOf(listOf<String>()) }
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

            // Fetch initial data immediately
            FirebaseHelper.databaseReference.child("users").child(currentUserId).get()
                .addOnSuccessListener { snapshot ->
                    val user = snapshot.getValue(User::class.java)
                    if (user != null) {
                        val newBuddies = user.buddies.filter { it.isNotEmpty() }
                        buddies = newBuddies

                        val newRequests = user.buddyRequests.filter { it.isNotEmpty() }
                        buddyRequests = newRequests

                        unreadRequestsCount = user.unreadBuddyRequests
                    }
                }
        }
    }

    // Set up Firebase listener for real-time updates
    DisposableEffect(currentUserId) {
        val userRef = FirebaseHelper.databaseReference.child("users").child(currentUserId)
        val listener = object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val user = snapshot.getValue(User::class.java)
                if (user != null) {
                    // Update buddies list - only update if changed
                    val newBuddies = user.buddies.filter { it.isNotEmpty() }
                    if (buddies != newBuddies) {
                        buddies = newBuddies
                    }

                    // Update buddy requests list - only update if changed
                    val newRequests = user.buddyRequests.filter { it.isNotEmpty() }
                    if (buddyRequests != newRequests) {
                        buddyRequests = newRequests
                    }

                    // Update unread count
                    unreadRequestsCount = user.unreadBuddyRequests
                }
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                println("Firebase listener cancelled: ${error.message}")
            }
        }

        if (currentUserId.isNotEmpty()) {
            userRef.addValueEventListener(listener)
        }

        // Clean up listener when composable is disposed
        onDispose {
            userRef.removeEventListener(listener)
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            DrawerContent(
                onDestinationClick = { route ->
                    coroutineScope.launch { drawerState.close() }
                    navController.navigate(route)
                }
            )
        },
        scrimColor = Color.Black.copy(alpha = 0.32f)
    ) {
        Scaffold(
            bottomBar = {
                BottomNavBar(navController = navController)
            }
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
                    Row {
                        // Workout Reminders button with badge
                        var unreadRemindersCount by remember { mutableStateOf(0) }

                        LaunchedEffect(currentUserId) {
                            if (currentUserId.isNotEmpty()) {
                                FirebaseHelper.databaseReference.child("users").child(currentUserId)
                                    .child("unreadWorkoutReminders").get()
                                    .addOnSuccessListener { snapshot ->
                                        unreadRemindersCount =
                                            snapshot.getValue(Int::class.java) ?: 0
                                    }
                            }
                        }

                        BadgedBox(
                            badge = {
                                if (unreadRemindersCount > 0) {
                                    Badge { Text("$unreadRemindersCount") }
                                }
                            }
                        ) {
                            IconButton(onClick = {
                                // TODO: Add WorkoutReminders screen to navigation graph
                                // navController.navigate(Screens.WorkoutReminders.screen)
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Workout Reminders",
                                    tint = SecondaryColor
                                )
                            }
                        }

                        IconButton(onClick = { navController.navigate(Screens.AddBuddyScreen.screen) }) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = "Add Buddy",
                                tint = SecondaryColor
                            )
                        }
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
                    0 -> BuddiesTab(
                        navController,
                        buddies,
                        currentUserId,
                        onBuddyRemoved = { removedId ->
                            buddies = buddies.filter { it != removedId }
                        }
                    )

                    1 -> BuddyRequestsTab(
                        buddyRequests,
                        currentUserId,
                        onRequestAccepted = { userId ->
                            buddyRequests = buddyRequests.filter { it != userId }
                            buddies = buddies + userId
                        },
                        onRequestDeclined = { userId ->
                            buddyRequests = buddyRequests.filter { it != userId }
                        }
                    )

                    2 -> GroupsTab(navController)
                }
            }
        }
    }
}

@Composable
fun BuddiesTab(
    navController: NavController,
    buddies: List<String>,
    currentUserId: String,
    onBuddyRemoved: (String) -> Unit
) {
    var buddyUsers by remember { mutableStateOf(mapOf<String, User>()) }
    var isLoadingUsers by remember { mutableStateOf(buddies.isNotEmpty()) }

    // Keep buddyUsers in sync with buddies list - fetch all user data
    LaunchedEffect(buddies) {
        if (buddies.isEmpty()) {
            buddyUsers = emptyMap()
            isLoadingUsers = false
        } else {
            isLoadingUsers = true
            val userMap = mutableMapOf<String, User>()
            var completedCount = 0

            buddies.forEach { userId ->
                if (userId.isNotEmpty()) {
                    FirebaseHelper.databaseReference.child("users").child(userId).get()
                        .addOnSuccessListener { snapshot ->
                            val user = snapshot.getValue(User::class.java)
                            if (user != null) {
                                userMap[userId] = user
                            }
                            completedCount++
                            // Update UI when all users are loaded
                            if (completedCount == buddies.count { it.isNotEmpty() }) {
                                buddyUsers = userMap.toMap()
                                isLoadingUsers = false
                            }
                        }
                        .addOnFailureListener {
                            println("Failed to fetch user: $userId")
                            completedCount++
                            // Still update even if one fails
                            if (completedCount == buddies.count { it.isNotEmpty() }) {
                                buddyUsers = userMap.toMap()
                                isLoadingUsers = false
                            }
                        }
                }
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
    } else if (isLoadingUsers) {
        // Show loading state only while fetching
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SecondaryColor)
        }
    } else {
        // Create a snapshot of the list to avoid concurrent modification
        val buddiesList = remember(buddies.size) {
            buddies.toList()
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                count = buddiesList.size,
                key = { index -> buddiesList.getOrNull(index) ?: "unknown-$index" }
            ) { index ->
                val buddyId = buddiesList.getOrNull(index) ?: return@items
                val user = buddyUsers[buddyId]
                if (user != null) {
                    BuddyCard(
                        user = user,
                        onRemove = {
                            // Update UI immediately
                            onBuddyRemoved(buddyId)

                            // Then sync to Firebase
                            removeBuddy(currentUserId, buddyId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BuddyRequestsTab(
    buddyRequests: List<String>,
    currentUserId: String,
    onRequestAccepted: (String) -> Unit,
    onRequestDeclined: (String) -> Unit
) {
    var requestUsers by remember { mutableStateOf(mapOf<String, User>()) }

    // Fetch full user data from Firebase for each buddy request ID
    LaunchedEffect(buddyRequests) {
        if (buddyRequests.isEmpty()) {
            requestUsers = emptyMap()
        } else {
            val userMap = mutableMapOf<String, User>()
            var completedCount = 0

            buddyRequests.forEach { userId ->
                if (userId.isNotEmpty()) {
                    FirebaseHelper.databaseReference.child("users").child(userId).get()
                        .addOnSuccessListener { snapshot ->
                            val user = snapshot.getValue(User::class.java)
                            if (user != null) {
                                userMap[userId] = user
                            }
                            completedCount++
                            if (completedCount == buddyRequests.count { it.isNotEmpty() }) {
                                requestUsers = userMap.toMap()
                            }
                        }
                        .addOnFailureListener {
                            println("Failed to fetch user: $userId")
                            completedCount++
                            if (completedCount == buddyRequests.count { it.isNotEmpty() }) {
                                requestUsers = userMap.toMap()
                            }
                        }
                }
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
        // Create a snapshot of the list to avoid concurrent modification
        val requestsList = remember(buddyRequests.size) {
            buddyRequests.toList()
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                count = requestsList.size,
                key = { index -> requestsList.getOrNull(index) ?: "unknown-$index" }
            ) { index ->
                val userId = requestsList.getOrNull(index) ?: return@items
                val user = requestUsers[userId]
                if (user != null) {
                    BuddyRequestCard(
                        user = user,
                        onAccept = {
                            // Update UI immediately
                            onRequestAccepted(userId)

                            // Then sync to Firebase
                            acceptBuddyRequest(
                                userId,
                                currentUserId,
                                onSuccess = {
                                    // Already updated in UI above
                                }
                            )
                        },
                        onDecline = {
                            // Update UI immediately
                            onRequestDeclined(userId)

                            // Then sync to Firebase
                            declineBuddyRequest(
                                userId,
                                currentUserId,
                                onSuccess = {
                                    // Already updated in UI above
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
    var workoutStreak by remember { mutableStateOf(0) }
    var showReminderSent by remember { mutableStateOf(false) }
    val currentUserId = FirebaseHelper.auth.currentUser?.uid ?: ""

    // Load buddy's workout streak from Firebase
    LaunchedEffect(user.id) {
        user.id?.let { userId ->
            FirebaseHelper.databaseReference.child("users").child(userId)
                .child("streakData").child("streakCount").get()
                .addOnSuccessListener { snapshot ->
                    workoutStreak = snapshot.getValue(Int::class.java) ?: 0
                }
        }
    }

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
                    text = "${user.name}",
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

                // Workout Streak Display
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (workoutStreak > 0) Color(0xFFFF6B35) else Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$workoutStreak day streak",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (workoutStreak > 0) SecondaryColor else Color.Gray,
                        fontWeight = if (workoutStreak > 0) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            // Remind to Workout button
            IconButton(
                onClick = {
                    user.id?.let { buddyId ->
                        sendWorkoutReminder(currentUserId, buddyId)
                        showReminderSent = true
                    }
                }
            ) {
                Icon(
                    imageVector = if (showReminderSent) Icons.Default.CheckCircle else Icons.Default.Notifications,
                    contentDescription = "Remind to Workout",
                    tint = if (showReminderSent) Color.Green else SecondaryColor
                )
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
            text = { Text("Are you sure you want to remove ${user.name} from your buddies?") },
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
                    text = "${user.name} ",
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
            text = "${user.name?.firstOrNull()?.uppercaseChar() ?: "?"}",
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
                Text("${user.name}'s Profile")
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
                        "${user.name} hasn't set up their workout preferences yet.",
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
    if (requesterId.isEmpty() || currentUserId.isEmpty()) {
        println("Invalid IDs: requesterId=$requesterId, currentUserId=$currentUserId")
        return
    }

    // 1. Add the requester to current user's buddies
    val currentUserRef = FirebaseHelper.databaseReference.child("users").child(currentUserId)

    currentUserRef.child("buddies").get().addOnSuccessListener { snapshot ->
        val buddies = snapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()

        // Add requester to buddies if not already there
        if (!buddies.contains(requesterId)) {
            buddies.add(requesterId)
        }

        // Remove from buddy requests
        currentUserRef.child("buddyRequests").get().addOnSuccessListener { reqSnapshot ->
            val requests = reqSnapshot.children.mapNotNull { it.getValue(String::class.java) }.toMutableList()
            requests.remove(requesterId)

            // Update both fields together
            currentUserRef.updateChildren(mapOf(
                "buddies" to buddies,
                "buddyRequests" to requests
            )).addOnSuccessListener {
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
    if (requesterId.isEmpty() || currentUserId.isEmpty()) {
        println("Invalid IDs: requesterId=$requesterId, currentUserId=$currentUserId")
        return
    }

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
    if (currentUserId.isEmpty() || buddyId.isEmpty()) {
        println("Invalid IDs: currentUserId=$currentUserId, buddyId=$buddyId")
        return
    }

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

fun sendWorkoutReminder(fromUserId: String, toUserId: String) {
    // Get sender's name
    FirebaseHelper.databaseReference.child("users").child(fromUserId).get()
        .addOnSuccessListener { snapshot ->
            val fromUser = snapshot.getValue(User::class.java)
            val fromName = fromUser?.name ?: "Your buddy"

            // Create reminder ID
            val reminderId = FirebaseHelper.databaseReference.push().key ?: return@addOnSuccessListener

            // Create reminder data
            val reminder = mapOf(
                "id" to reminderId,
                "fromUserId" to fromUserId,
                "fromUserName" to fromName,
                "toUserId" to toUserId,
                "message" to "$fromName is reminding you to workout! 💪",
                "timestamp" to System.currentTimeMillis(),
                "isRead" to false,
                "type" to "workout_reminder"
            )

            // Save reminder to Firebase
            FirebaseHelper.databaseReference.child("workoutReminders").child(reminderId)
                .setValue(reminder)

            // Add to user's reminder list
            val userRef = FirebaseHelper.databaseReference.child("users").child(toUserId)
            userRef.child("workoutReminders").get().addOnSuccessListener { reminderSnapshot ->
                val reminders = reminderSnapshot.children.mapNotNull {
                    it.getValue(String::class.java)
                }.toMutableList()

                reminders.add(reminderId)

                // Get current unread count for the receiver
                userRef.child("unreadWorkoutReminders").get().addOnSuccessListener { unreadSnapshot ->
                    val currentUnread = unreadSnapshot.getValue(Int::class.java) ?: 0

                    userRef.updateChildren(mapOf(
                        "workoutReminders" to reminders,
                        "unreadWorkoutReminders" to currentUnread + 1
                    ))
                }
            }
        }
    }