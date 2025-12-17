package com.example.fitquest.module3

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.*

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun LeaderboardScreen(navController: NavHostController) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Levels", "Groups", "Weekly")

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
        ) {  innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryColor)
                    .padding(top = 16.dp)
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
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = "🏆 Leaderboard",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryColor,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )

                    Box(modifier = Modifier.size(48.dp))
                }

                // Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryColor),
                    containerColor = PrimaryColor,
                    contentColor = SecondaryColor,
                    divider = {
                        HorizontalDivider(
                            modifier = Modifier.background(SecondaryColor.copy(alpha = 0.3f)),
                            thickness = 1.dp,
                            color = SecondaryColor.copy(alpha = 0.3f)
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            modifier = Modifier.background(PrimaryColor),
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 14.sp,
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedTab == index) SecondaryColor else Color.White.copy(
                                        alpha = 0.6f
                                    )
                                )
                            }
                        )
                    }
                }

                // Content based on selected tab
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 16.dp)
                ) {
                    when (selectedTab) {
                        0 -> LevelLeaderboardContent(navController)
                        1 -> GroupLeaderboardContent(navController)
                        2 -> WeeklyLeaderboardContent(navController)
                    }
                }
            }
        }
    }
}

        @Composable
        fun LevelLeaderboardContent(navController: NavHostController) {
            var leaderboardUsers by remember { mutableStateOf<List<User>>(emptyList()) }
            var currentUserRank by remember { mutableStateOf(0) }
            var isLoading by remember { mutableStateOf(true) }
            val currentUserId = FirebaseHelper.auth.currentUser?.uid ?: ""

            LaunchedEffect(Unit) {
                try {
                    // Fetch all users
                    val snapshot = FirebaseHelper.databaseReference.child("users").get().await()
                    val users = mutableListOf<User>()
                    var rank = 0

                    snapshot.children.sortedByDescending { userSnap ->
                        val user = userSnap.getValue(User::class.java)
                        "${user?.userLevel ?: 1}".toIntOrNull() ?: 1
                    }.forEach { userSnap ->
                        val user = userSnap.getValue(User::class.java)
                        if (user != null) {
                            users.add(user)
                            rank++
                            if (user.id == currentUserId) {
                                currentUserRank = rank
                            }
                        }
                    }

                    leaderboardUsers = users.sortedWith(
                        compareBy<User> { -(it.userLevel) }
                            .thenBy { -(it.userXP) }
                    )
                    isLoading = false
                } catch (e: Exception) {
                    android.util.Log.e("LevelLeaderboard", "Error fetching leaderboard", e)
                    isLoading = false
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SecondaryColor)
                }
            } else {
                LeaderboardContent(
                    users = leaderboardUsers,
                    currentUserRank = currentUserRank,
                    scoreType = "XP",
                    getScore = { it.userXP }
                )
            }
        }

        @Composable
        fun GroupLeaderboardContent(navController: NavHostController) {
            var groupMembers by remember { mutableStateOf<List<Pair<User, Int>>>(emptyList()) } // <User, pushupCount>
            var isLoading by remember { mutableStateOf(true) }
            var groupName by remember { mutableStateOf("") }
            val currentUserId = FirebaseHelper.auth.currentUser?.uid ?: ""

            LaunchedEffect(Unit) {
                try {
                    // Fetch current user's single group
                    val currentUserSnap =
                        FirebaseHelper.databaseReference.child("users").child(currentUserId).get()
                            .await()
                    val currentUser = currentUserSnap.getValue(User::class.java)
                    val groupId = currentUser?.userGroup

                    if (groupId.isNullOrEmpty()) {
                        isLoading = false
                        return@LaunchedEffect
                    }

                    // Fetch group details and members
                    val groupSnap =
                        FirebaseHelper.databaseReference.child("groups").child(groupId).get()
                            .await()
                    val groupData = groupSnap.value as? Map<*, *>
                    groupName = (groupData?.get("name") as? String) ?: "Group Challenge"

                    val members =
                        (groupData?.get("members") as? List<*>)?.mapNotNull { it as? String }
                            ?: emptyList()

                    // Fetch active challenge ID from group
                    val activeChallengeId = (groupData?.get("activeChallengeId") as? String) ?: ""

                    // Get participants map from the active challenge
                    var participantsMap = mapOf<String, Any>()
                    if (activeChallengeId.isNotEmpty()) {
                        val challengeSnap =
                            FirebaseHelper.databaseReference.child("groupChallenges")
                                .child(activeChallengeId).get().await()
                        participantsMap =
                            (challengeSnap.child("participants").value as? Map<String, Any>)
                                ?: emptyMap()
                    }

                    // Fetch full user data for each member
                    val memberDataList = mutableListOf<Pair<User, Int>>()
                    members.forEach { memberId ->
                        val userSnap =
                            FirebaseHelper.databaseReference.child("users").child(memberId).get()
                                .await()
                        val user = userSnap.getValue(User::class.java)
                        if (user != null) {
                            val pushupCount = when (val count = participantsMap[memberId]) {
                                is Long -> count.toInt()
                                is Double -> count.toInt()
                                is Int -> count
                                else -> 0
                            }
                            memberDataList.add(Pair(user, pushupCount))
                        }
                    }

                    // Sort by push-up count descending
                    groupMembers = memberDataList.sortedByDescending { it.second }
                    isLoading = false
                } catch (e: Exception) {
                    android.util.Log.e(
                        "GroupLeaderboard",
                        "Error fetching group leaderboard: ${e.message}",
                        e
                    )
                    isLoading = false
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SecondaryColor)
                }
            } else if (groupMembers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No group data yet",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Join a group and complete the push-up challenge!",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PrimaryColor)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Group name header
                    Text(
                        text = groupName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryColor
                    )

                    // Podium Section (if at least 3 members)
                    if (groupMembers.size >= 3) {
                        PodiumSectionGroup(
                            first = groupMembers[0],
                            second = groupMembers[1],
                            third = groupMembers[2]
                        )
                    } else if (groupMembers.size == 2) {
                        PodiumSectionGroup(
                            first = groupMembers[0],
                            second = groupMembers[1],
                            third = null
                        )
                    } else if (groupMembers.size == 1) {
                        PodiumSectionGroup(
                            first = groupMembers[0],
                            second = null,
                            third = null
                        )
                    }

                    // Ranked List (4+)
                    if (groupMembers.size > 3) {
                        Text(
                            text = "All Rankings",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryColor,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(groupMembers.drop(3)) { index, (user, pushupCount) ->
                                GroupLeaderboardEntryCard(
                                    rank = index + 4,
                                    user = user,
                                    pushupCount = pushupCount,
                                    isCurrent = user.id == currentUserId
                                )
                            }
                        }
                    }
                }
            }
        }

        @Composable
        fun WeeklyLeaderboardContent(navController: NavHostController) {
            var weeklyLeaderboard by remember { mutableStateOf<List<Pair<User, Int>>>(emptyList()) }
            var isLoading by remember { mutableStateOf(true) }

            // Static weekly leaderboard data (default placeholder users with squat counts)
            val staticWeeklyData = listOf(
                Triple("Alex Champion", "💪", 287),
                Triple("Jordan Elite", "🔥", 265),
                Triple("Michael Brown", "⚡", 243),
                Triple("Sarah Johnson", "🦾", 218)
            )

            LaunchedEffect(Unit) {
                isLoading = true
                try {
                    val snapshot = FirebaseHelper.databaseReference.child("users").get().await()
                    val weeklyUsers = mutableListOf<Pair<User, Int>>()
                    val currentWeekStart = getWeekStart()
                    var hasRealData = false

                    snapshot.children.forEach { userSnap ->
                        val user = userSnap.getValue(User::class.java)
                        if (user != null) {
                            val lastChallengeDate = user.lastWeeklyChallengeDate
                            if (lastChallengeDate > 0) {
                                val challengeCalendar = Calendar.getInstance()
                                    .apply { timeInMillis = lastChallengeDate }
                                val challengeWeekStart =
                                    getWeekStart(challengeCalendar.timeInMillis)

                                if (challengeWeekStart == currentWeekStart) {
                                    val squatCount =
                                        userSnap.child("lastWeeklyChallengeSquats").value as? Long
                                            ?: 0L
                                    weeklyUsers.add(Pair(user, squatCount.toInt()))
                                    hasRealData = true
                                }
                            }
                        }
                    }

                    // If we have real data, use it; otherwise use static data
                    if (hasRealData) {
                        weeklyLeaderboard = weeklyUsers.sortedByDescending { it.second }
                    } else {
                        // Create mock users from static data for demonstration
                        val mockUsers =
                            staticWeeklyData.mapIndexed { index, (playerName, emoji, squats) ->
                                val mockUser = User(
                                    id = "static_user_$index",
                                    name = playerName,
                                    email = "user$index@fitquest.com",
                                    userLevel = (1..10).random(),
                                    userXP = (100..5000).random()
                                )
                                Pair(mockUser, squats)
                            }
                        weeklyLeaderboard = mockUsers.sortedByDescending { it.second }
                    }
                    isLoading = false
                } catch (e: Exception) {
                    android.util.Log.e("WeeklyLeaderboard", "Error fetching weekly leaderboard", e)
                    // Fallback to static data on error
                    val mockUsers =
                        staticWeeklyData.mapIndexed { index, (playerName, emoji, squats) ->
                            val mockUser = User(
                                id = "static_user_$index",
                                name = playerName,
                                email = "user$index@fitquest.com",
                                userLevel = (1..10).random(),
                                userXP = (100..5000).random()
                            )
                            Pair(mockUser, squats)
                        }
                    weeklyLeaderboard = mockUsers.sortedByDescending { it.second }
                    isLoading = false
                }
            }

            // Refresh when screen comes back into focus
            LaunchedEffect(navController.currentBackStackEntry) {
                isLoading = true
                try {
                    val snapshot = FirebaseHelper.databaseReference.child("users").get().await()
                    val weeklyUsers = mutableListOf<Pair<User, Int>>()
                    val currentWeekStart = getWeekStart()
                    var hasRealData = false

                    snapshot.children.forEach { userSnap ->
                        val user = userSnap.getValue(User::class.java)
                        if (user != null) {
                            val lastChallengeDate = user.lastWeeklyChallengeDate
                            if (lastChallengeDate > 0) {
                                val challengeCalendar = Calendar.getInstance()
                                    .apply { timeInMillis = lastChallengeDate }
                                val challengeWeekStart =
                                    getWeekStart(challengeCalendar.timeInMillis)

                                if (challengeWeekStart == currentWeekStart) {
                                    val squatCount =
                                        userSnap.child("lastWeeklyChallengeSquats").value as? Long
                                            ?: 0L
                                    weeklyUsers.add(Pair(user, squatCount.toInt()))
                                    hasRealData = true
                                }
                            }
                        }
                    }

                    if (hasRealData) {
                        weeklyLeaderboard = weeklyUsers.sortedByDescending { it.second }
                    } else {
                        val mockUsers =
                            staticWeeklyData.mapIndexed { index, (playerName, emoji, squats) ->
                                val mockUser = User(
                                    id = "static_user_$index",
                                    name = playerName,
                                    email = "user$index@fitquest.com",
                                    userLevel = (1..10).random(),
                                    userXP = (100..5000).random()
                                )
                                Pair(mockUser, squats)
                            }
                        weeklyLeaderboard = mockUsers.sortedByDescending { it.second }
                    }
                    isLoading = false
                } catch (e: Exception) {
                    android.util.Log.e("WeeklyLeaderboard", "Error refreshing leaderboard", e)
                    isLoading = false
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = SecondaryColor)
                }
            } else if (weeklyLeaderboard.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No weekly challenges completed this week yet!",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }
            } else {
                val weeklyScoreMap = weeklyLeaderboard.associate { it.first.id to it.second }
                LeaderboardContent(
                    users = weeklyLeaderboard.map { it.first },
                    currentUserRank = weeklyLeaderboard.indexOfFirst { it.first.id == FirebaseHelper.auth.currentUser?.uid } + 1,
                    scoreType = "Squats",
                    getScore = { user -> weeklyScoreMap[user.id] ?: 0 }
                )
            }
        }


@Composable
fun LeaderboardContent(
    users: List<User>,
    currentUserRank: Int,
    scoreType: String,
    getScore: (User) -> Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (users.size >= 3) {
            // Podium Section
            PodiumSection(
                first = users[0],
                second = if (users.size > 1) users[1] else null,
                third = if (users.size > 2) users[2] else null,
                scoreType = scoreType,
                getScore = getScore
            )
        }

        // Ranked List (4+)
        if (users.size > 3) {
            Text(
                text = "All Rankings",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryColor,
                modifier = Modifier.padding(top = 24.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(users.drop(3)) { index, user ->
                    LeaderboardEntryCard(
                        rank = index + 4,
                        user = user,
                        score = getScore(user),
                        scoreType = scoreType,
                        isCurrent = user.id == FirebaseHelper.auth.currentUser?.uid
                    )
                }
            }
        }
    }
}

@Composable
fun PodiumSection(
    first: User,
    second: User?,
    third: User?,
    scoreType: String,
    getScore: (User) -> Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom
    ) {
        // Silver (#2)
        if (second != null) {
            PodiumPlace(
                rank = 2,
                user = second,
                score = getScore(second),
                scoreType = scoreType,
                medalColor = Color(0xFFC0C0C0),
                modifier = Modifier.weight(1f),
                size = 80.dp
            )
        } else {
            Box(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Gold (#1) - Center and larger
        PodiumPlace(
            rank = 1,
            user = first,
            score = getScore(first),
            scoreType = scoreType,
            medalColor = Color(0xFFFFD700),
            modifier = Modifier.weight(1f),
            size = 100.dp
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Bronze (#3)
        if (third != null) {
            PodiumPlace(
                rank = 3,
                user = third,
                score = getScore(third),
                scoreType = scoreType,
                medalColor = Color(0xFFCD7F32),
                modifier = Modifier.weight(1f),
                size = 80.dp
            )
        } else {
            Box(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun PodiumPlace(
    rank: Int,
    user: User,
    score: Int,
    scoreType: String,
    medalColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Avatar Circle
        Box(
            modifier = Modifier
                .size(size)
                .background(medalColor, shape = CircleShape)
                .border(3.dp, medalColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = (user.name?.firstOrNull() ?: "U").toString().uppercase(),
                fontSize = (size.value / 2).sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Rank Badge
        Box(
            modifier = Modifier
                .background(medalColor, shape = RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#$rank",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        // Name
        Text(
            text = user.name ?: "Player",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1
        )

        // Score
        Text(
            text = "$score $scoreType",
            fontSize = 11.sp,
            color = SecondaryColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun LeaderboardEntryCard(
    rank: Int,
    user: User,
    score: Int,
    scoreType: String,
    isCurrent: Boolean = false
) {
    val rankColor = when (rank) {
        in 4..10 -> SecondaryColor
        else -> Color.White.copy(alpha = 0.7f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isCurrent) 2.dp else 0.dp,
                color = if (isCurrent) SecondaryColor else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.08f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rank
            Text(
                text = "#$rank",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = rankColor,
                modifier = Modifier.width(40.dp)
            )

            // Avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(SecondaryColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (user.name?.firstOrNull() ?: "U").toString().uppercase(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Name and Level
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name ?: "Player",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Level ${user.userLevel}",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }

            // Score
            Text(
                text = "$score $scoreType",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryColor
            )
        }
    }
}

@Composable
fun PodiumSectionGroup(
    first: Pair<User, Int>,
    second: Pair<User, Int>?,
    third: Pair<User, Int>?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Bottom
    ) {
        // Silver (#2)
        if (second != null) {
            PodiumPlaceGroup(
                rank = 2,
                user = second.first,
                pushupCount = second.second,
                medalColor = Color(0xFFC0C0C0),
                modifier = Modifier.weight(1f),
                size = 80.dp
            )
        } else {
            Box(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Gold (#1) - Center and larger
        PodiumPlaceGroup(
            rank = 1,
            user = first.first,
            pushupCount = first.second,
            medalColor = Color(0xFFFFD700),
            modifier = Modifier.weight(1f),
            size = 100.dp
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Bronze (#3)
        if (third != null) {
            PodiumPlaceGroup(
                rank = 3,
                user = third.first,
                pushupCount = third.second,
                medalColor = Color(0xFFCD7F32),
                modifier = Modifier.weight(1f),
                size = 80.dp
            )
        } else {
            Box(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun PodiumPlaceGroup(
    rank: Int,
    user: User,
    pushupCount: Int,
    medalColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Medal
        Box(
            modifier = Modifier
                .size(size)
                .background(medalColor, shape = CircleShape)
                .border(3.dp, Color.White.copy(alpha = 0.3f), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "#$rank",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "🏆",
                    fontSize = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Name
        Text(
            text = (user.name ?: "User").take(12),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Score
        Text(
            text = "💪 $pushupCount",
            fontSize = 12.sp,
            color = SecondaryColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GroupLeaderboardEntryCard(
    rank: Int,
    user: User,
    pushupCount: Int,
    isCurrent: Boolean = false
) {
    val rankColor = when (rank) {
        in 4..10 -> SecondaryColor
        else -> Color.White.copy(alpha = 0.7f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isCurrent) 2.dp else 0.dp,
                color = if (isCurrent) SecondaryColor else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.08f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rank
            Text(
                text = "#$rank",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = rankColor,
                modifier = Modifier.width(40.dp)
            )

            // Avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(SecondaryColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (user.name ?: "U").firstOrNull()?.toString() ?: "?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryColor
                )
            }

            // User info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name ?: "User",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = user.userTitle ?: "Gym Rookie",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }

            // Score
            Text(
                text = "💪 $pushupCount",
                fontSize = 12.sp,
                color = SecondaryColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun getWeekStart(millis: Long = System.currentTimeMillis()): Long {
    val calendar = Calendar.getInstance().apply { timeInMillis = millis }
    calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    return calendar.timeInMillis
}
