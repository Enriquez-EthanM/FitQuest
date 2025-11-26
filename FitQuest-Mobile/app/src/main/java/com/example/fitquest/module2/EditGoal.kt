package com.example.fitquest.module2

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.helpers.CustomTopBar
import com.example.fitquest.module2.components.GoalTypeSelection
import com.example.fitquest.module2.components.MeasurableGoalSection
import com.example.fitquest.module2.dataclass.GoalType
import com.example.fitquest.module2.viewmodels.GoalViewModel
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor

@Composable
fun EditGoal(navController: NavHostController, user: User?) {
    val context = LocalContext.current
    val goalViewModel: GoalViewModel = viewModel()
    val selectedGoal by goalViewModel.selectedGoal.collectAsState()
    val isLoading by goalViewModel.isLoading.collectAsState()

    // Get goal ID from navigation
    val navBackStackEntry = navController.currentBackStackEntry
    val goalId = navBackStackEntry?.arguments?.getString("goalId")

    Log.d("EditGoal", "Navigation arguments: ${navBackStackEntry?.arguments}")
    Log.d("EditGoal", "Goal ID extracted: $goalId")

    // Load the specific goal when goalId changes
    LaunchedEffect(goalId) {
        Log.d("EditGoal", "=== EditGoal Started ===")
        Log.d("EditGoal", "Goal ID from navigation: $goalId")

        goalId?.let { id ->
            user?.id?.let { userId ->
                Log.d("EditGoal", "Loading goal: $id for user: $userId")
                goalViewModel.loadSpecificGoal(userId, id)
            }
        }
    }

    // State variables for form fields - initialize with empty values first
    var goalType by remember { mutableStateOf(GoalType.GENERAL_FITNESS) }
    var goalTitle by remember { mutableStateOf("") }
    var goalDescription by remember { mutableStateOf("") }
    var targetValue by remember { mutableStateOf("") }
    var measurementType by remember { mutableStateOf("") }

    // Update form fields when selectedGoal changes
    LaunchedEffect(selectedGoal) {
        selectedGoal?.let { goal ->
            Log.d("EditGoal", "Updating form with goal data: ${goal.title}")
            goalType = goal.type
            goalTitle = goal.title
            goalDescription = goal.description
            targetValue = goal.targetValue.toString()
            measurementType = goal.measurementType
        }
    }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = "Edit Goal",
                navController = navController
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        }
    ) { innerPadding ->
        when {
            goalId == null -> {
                Log.d("EditGoal", "Condition: goalId is null")
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Invalid goal", color = Color.White)
                        Button(onClick = { navController.popBackStack() }) {
                            Text("Go Back")
                        }
                    }
                }
            }

            selectedGoal == null || isLoading -> {
                Log.d("EditGoal", "Condition: selectedGoal is null or loading")
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SecondaryColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Loading goal...", color = Color.White)
                    }
                }
            }

            else -> {
                Log.d("EditGoal", "Condition: Showing edit form for goal: ${selectedGoal!!.title}")
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PrimaryColor)
                        .padding(innerPadding)
                        .padding(16.dp)
                ) {
                    item {
                        GoalTypeSelection(
                            selectedType = goalType,
                            onTypeSelected = { goalType = it }
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    item {
                        CustomOutlinedTextField(
                            value = goalTitle,
                            onValueChange = { goalTitle = it },
                            label = "Goal Title",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    item {
                        CustomOutlinedTextField(
                            value = goalDescription,
                            onValueChange = { goalDescription = it },
                            label = "Description",
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    item {
                        MeasurableGoalSection(
                            targetValue = targetValue,
                            measurementType = measurementType,
                            onTargetValueChange = { targetValue = it },
                            onMeasurementTypeChange = { measurementType = it },
                            goalType = goalType
                        )

                        Spacer(modifier = Modifier.height(32.dp))
                    }

                    item {
                        Button(
                            onClick = {
                                Log.d("EditGoal", "Save button clicked")
                                if (user != null && selectedGoal != null) {
                                    val updatedGoal = selectedGoal!!.copy(
                                        type = goalType,
                                        title = goalTitle,
                                        description = goalDescription,
                                        targetValue = targetValue.toDoubleOrNull() ?: selectedGoal!!.targetValue,
                                        measurementType = measurementType
                                    )
                                    Log.d("EditGoal", "Updating goal: ${updatedGoal.title}")
                                    goalViewModel.updateGoal(updatedGoal, context)
                                    navController.popBackStack()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SecondaryColor
                            ),
                            enabled = goalTitle.isNotEmpty() && goalDescription.isNotEmpty() &&
                                    targetValue.isNotEmpty() && measurementType.isNotEmpty()
                        ) {
                            Text("Save Changes")
                        }
                    }
                }
            }
        }
    }
}