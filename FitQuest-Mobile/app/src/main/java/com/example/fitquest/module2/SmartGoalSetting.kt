package com.example.fitquest.module2

import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomTopBar
import com.example.fitquest.module2.components.AddGoalCard
import com.example.fitquest.module2.components.GoalItem
import com.example.fitquest.module2.components.UserGreetingHeader
import com.example.fitquest.module2.components.GoalFilterChips
import com.example.fitquest.module2.dataclass.GoalType
import com.example.fitquest.module2.viewmodels.GoalViewModel
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.White
import androidx.compose.material.icons.outlined.Flag
import kotlinx.coroutines.launch

@Composable
fun SmartGoalSetting(navController: NavHostController, user: User?) {
    // Use regular viewModel() - we'll pass the goal data differently
    val goalViewModel: GoalViewModel = viewModel()
    val goals by goalViewModel.goals.collectAsState()
    val isLoading by goalViewModel.isLoading.collectAsState()
    var selectedFilter by remember { mutableStateOf("All") }
    
    // Move filteredGoals inside the composable
    val filteredGoals = goals.filter { goal ->
        when (selectedFilter) {
            "All" -> true
            "Active" -> !goal.isCompleted
            "Completed" -> goal.isCompleted
            "Weight Loss" -> goal.type == GoalType.WEIGHT_LOSS
            "Muscle Gain" -> goal.type == GoalType.MUSCLE_GAIN
            "Endurance" -> goal.type == GoalType.ENDURANCE
            "Flexibility" -> goal.type == GoalType.FLEXIBILITY
            "Strength" -> goal.type == GoalType.STRENGTH
            "General Fitness" -> goal.type == GoalType.GENERAL_FITNESS
            else -> true
        }
    }

    LaunchedEffect(user?.id) {
        user?.id?.let { userId ->
            goalViewModel.loadUserGoals(userId)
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
        }
    ) {
        Scaffold(
            topBar = {
                CustomTopBar(
                    title = "Goals dashboard",
                    navController = navController,
                    showBackButton = false
                )
            },
            bottomBar = {
                BottomNavBar(navController = navController)
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { navController.navigate(Screens.CreateGoal.screen) },
                    containerColor = SecondaryColor,
                    contentColor = White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Goal")
                }
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryColor)
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    UserGreetingHeader(user = user)
                }

                item {
                    GoalFilterChips(
                        selectedFilter = selectedFilter,
                        onFilterSelected = { selectedFilter = it }
                    )
                }

                item {
                    AddGoalCard(
                        onAddGoalClick = { navController.navigate(Screens.CreateGoal.screen) }
                    )
                }

                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = SecondaryColor)
                        }
                    }
                } else if (filteredGoals.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Your goals",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = TertiaryColor
                            )

                            Text(
                                text = "${goals.count { it.isCompleted }}/${goals.size} completed",
                                fontSize = 14.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    items(filteredGoals) { goal ->
                        GoalItem(
                            goal = goal,
                            onGoalClick = {
                                goalViewModel.selectGoal(goal)
                                navController.navigate(Screens.GoalDetails.createRoute(goal.id))
                            }
                        )
                    }
                } else {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBackground)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Flag,
                                    contentDescription = null,
                                    tint = AccentColor,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "No goals yet",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TertiaryColor
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Create your first goal to get started on your fitness journey!",
                                    fontSize = 14.sp,
                                    color = TextSecondary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}