package com.example.fitquest.module2

import android.util.Log
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.example.fitquest.module2.components.ProgressChart
import com.example.fitquest.module2.dataclass.GoalProgress
import com.example.fitquest.module2.viewmodels.GoalViewModel
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.ErrorColor
import com.example.fitquest.ui.theme.SuccessColor
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.White
import com.example.fitquest.helpers.FqProgressBar
import java.text.SimpleDateFormat
import java.util.*
import com.example.fitquest.module2.components.EnhancedProgressChart
import com.example.fitquest.module2.components.GoalAchievementCard
import com.example.fitquest.module2.dataclass.GoalType

@Composable
fun GoalDetails(navController: NavHostController, user: User?) {
    val goalViewModel: GoalViewModel = viewModel()
    val selectedGoal by goalViewModel.selectedGoal.collectAsState()
    val goalProgress by goalViewModel.goalProgress.collectAsState()
    val context = LocalContext.current
    val isLoading by goalViewModel.isLoading.collectAsState()
    
    
    val navBackStackEntry = navController.currentBackStackEntry
    val goalId = navBackStackEntry?.arguments?.getString("goalId")

    Log.d("GoalDetails", "Navigation arguments: ${navBackStackEntry?.arguments}")
    Log.d("GoalDetails", "Goal ID extracted: $goalId")
    
    
    var showAddProgressDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(goalId) {
        Log.d("GoalDetails", "=== GoalDetails Started ===")
        Log.d("GoalDetails", "Goal ID from navigation: $goalId")
        
        goalId?.let { id ->
            user?.id?.let { userId ->
                Log.d("GoalDetails", "Loading goal: $id for user: $userId")
                goalViewModel.loadSpecificGoal(userId, id)
            }
        }
    }

    LaunchedEffect(selectedGoal) {
        Log.d("GoalDetails", "=== GoalDetails State ===")
        Log.d("GoalDetails", "Selected goal: ${selectedGoal?.title ?: "null"}")
        Log.d("GoalDetails", "Is loading: $isLoading")
        Log.d("GoalDetails", "Progress entries: ${goalProgress.size}")
        
        selectedGoal?.let { goal ->
            user?.id?.let { userId ->
                goalViewModel.loadGoalProgress(userId, goal.id)
            }
        }
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = selectedGoal?.title ?: "Goal Details",
                navController = navController,
                showBackButton = true
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddProgressDialog = true },
                containerColor = SecondaryColor,
                contentColor = White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Progress")
            }
        }
    ) { innerPadding ->
        when {
            selectedGoal == null -> {
                Log.d("GoalDetails", "Condition: selectedGoal is null")
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No goal selected", color = TertiaryColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { navController.popBackStack() },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor, contentColor = White)
                        ) {
                            Text("Go back", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            
            isLoading -> {
                Log.d("GoalDetails", "Condition: isLoading = true")
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SecondaryColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Loading goal details...", color = TextSecondary)
                        
                        // Add debug button to force exit loading
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { 
                                Log.d("GoalDetails", "Force exit loading clicked")
                                navController.popBackStack() 
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceRaised, contentColor = TertiaryColor)
                        ) {
                            Text("Back")
                        }
                    }
                }
            }
            
            else -> {
                Log.d("GoalDetails", "Condition: Showing goal content")
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PrimaryColor)
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Goal Details Card
                    item {
                        GoalDetailsCard(
                            goal = selectedGoal!!,
                            onEditClick = {
                                goalViewModel.selectGoal(selectedGoal!!)
                                navController.navigate(Screens.EditGoal.createRoute(selectedGoal!!.id))
                            },
                            onDeleteClick = { showDeleteDialog = true }
                        )
                    }
                    
                    // Achievement Card (only if goal is achieved)
                    item {
                        GoalAchievementCard(
                            goal = selectedGoal!!,
                            onMarkComplete = {
                                val completedGoal = selectedGoal!!.copy(isCompleted = true)
                                goalViewModel.updateGoal(completedGoal, context)
                            }
                        )
                    }

                    // Enhanced Progress Chart
                    item {
                        EnhancedProgressChart(
                            goal = selectedGoal!!,
                            progressList = goalProgress
                        )
                    }
                    
                    // Progress History Section
                    if (goalProgress.isNotEmpty()) {
                        item {
                            Text(
                                text = "Progress history",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TertiaryColor
                            )
                        }
                        
                        items(goalProgress.reversed()) { progress ->
                            ProgressItem(progress = progress)
                        }
                    }
                }
            }
        }
    }

    // Add Progress Dialog
    if (showAddProgressDialog && selectedGoal != null) {
        AddProgressDialog(
            goal = selectedGoal!!,
            onDismiss = { showAddProgressDialog = false },
            onConfirm = { value, note ->
                val progress = GoalProgress(
                    goalId = selectedGoal!!.id,
                    value = value,
                    note = note
                )
                user?.id?.let { userId ->
                    goalViewModel.addProgress(progress, userId, context)
                }
                showAddProgressDialog = false
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && selectedGoal != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = CardBackground,
            titleContentColor = TertiaryColor,
            textContentColor = TextSecondary,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Delete goal", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete this goal? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        user?.id?.let { userId ->
                            goalViewModel.deleteGoal(userId, selectedGoal!!.id, context)
                        }
                        showDeleteDialog = false
                        navController.popBackStack()
                    }
                ) {
                    Text("Delete", color = ErrorColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun GoalDetailsCard(
    goal: com.example.fitquest.module2.dataclass.Goal,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = goal.type.displayName,
                        fontSize = 14.sp,
                        color = AccentColor,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = goal.title,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TertiaryColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = goal.description,
                        fontSize = 16.sp,
                        color = TextSecondary
                    )
                }
                
                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = TertiaryColor
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = ErrorColor
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val progress = if (goal.targetValue > 0) {
                (goal.currentValue / goal.targetValue).toFloat().coerceAtMost(1.0f)
            } else {
                0f
            }
            
            FqProgressBar(
                progress = progress,
                color = if (goal.isCompleted) SuccessColor else SecondaryColor,
                height = 8.dp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${goal.currentValue.toInt()}/${goal.targetValue.toInt()} ${goal.measurementType}",
                    fontSize = 14.sp,
                    color = TertiaryColor,
                    fontWeight = FontWeight.Medium
                )
                
                val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                Text(
                    text = "Target: ${dateFormat.format(Date(goal.targetDate))}",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun ProgressItem(progress: GoalProgress) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Progress: ${progress.value}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TertiaryColor
                )
                if (progress.note.isNotEmpty()) {
                    Text(
                        text = progress.note,
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
            
            val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
            Text(
                text = dateFormat.format(Date(progress.timestamp)),
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun AddProgressDialog(
    goal: com.example.fitquest.module2.dataclass.Goal,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var value by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBackground,
        titleContentColor = TertiaryColor,
        textContentColor = TextSecondary,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Add progress", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("Progress value") },
                    placeholder = { Text("Enter progress in ${goal.measurementType}") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = progressFieldColors()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    colors = progressFieldColors()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val progressValue = value.toDoubleOrNull()
                    if (progressValue != null) {
                        onConfirm(progressValue, note)
                    }
                },
                enabled = value.toDoubleOrNull() != null
            ) {
                Text("Add", color = if (value.toDoubleOrNull() != null) AccentColor else TextSecondary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun progressFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SecondaryColor,
    unfocusedBorderColor = SurfaceRaised,
    focusedTextColor = TertiaryColor,
    unfocusedTextColor = TertiaryColor,
    focusedLabelColor = AccentColor,
    unfocusedLabelColor = TextSecondary,
    focusedPlaceholderColor = TextSecondary,
    unfocusedPlaceholderColor = TextSecondary,
    cursorColor = SecondaryColor
)