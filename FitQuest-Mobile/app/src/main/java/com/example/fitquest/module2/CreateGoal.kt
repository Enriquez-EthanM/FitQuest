package com.example.fitquest.module2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.helpers.CustomTopBar
import com.example.fitquest.module2.components.GoalTypeSelection
import com.example.fitquest.module2.components.MeasurableGoalSection
import com.example.fitquest.module2.dataclass.Goal
import com.example.fitquest.module2.dataclass.GoalType
import com.example.fitquest.module2.viewmodels.GoalViewModel
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.DarkSurface

@Composable
fun CreateGoal(navController: NavHostController, user: User?) {
    val context = LocalContext.current
    val goalViewModel: GoalViewModel = viewModel()

    var currentStep by remember { mutableStateOf(1) }
    var selectedGoalType by remember { mutableStateOf<GoalType?>(null) }
    var goalTitle by remember { mutableStateOf("") }
    var goalDescription by remember { mutableStateOf("") }
    var targetValue by remember { mutableStateOf("") }
    var measurementType by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CustomTopBar(
                title = "Create New Goal",
                navController = navController
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor)
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            item {
                // Step Indicator
                StepIndicator(currentStep = currentStep, totalSteps = 3)
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                when (currentStep) {
                    1 -> {
                        GoalTypeSelection(
                            selectedType = selectedGoalType,
                            onTypeSelected = { selectedGoalType = it }
                        )
                    }
                    2 -> {
                        GoalDetailsInput(
                            goalTitle = goalTitle,
                            goalDescription = goalDescription,
                            onTitleChange = { goalTitle = it },
                            onDescriptionChange = { goalDescription = it }
                        )
                    }
                    3 -> {
                        MeasurableGoalSection(
                            targetValue = targetValue,
                            measurementType = measurementType,
                            onTargetValueChange = { targetValue = it },
                            onMeasurementTypeChange = { measurementType = it },
                            goalType = selectedGoalType
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Back")
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                    }

                    Button(
                        onClick = {
                            if (currentStep < 3) {
                                currentStep++
                            } else {
                                // Create goal
                                if (user != null && selectedGoalType != null) {
                                    val goal = Goal(
                                        userId = user.id ?: "",
                                        type = selectedGoalType!!,
                                        title = goalTitle,
                                        description = goalDescription,
                                        targetValue = targetValue.toDoubleOrNull() ?: 0.0,
                                        measurementType = measurementType
                                    )
                                    goalViewModel.createGoal(goal, context) {
                                        navController.popBackStack()
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SecondaryColor
                        ),
                        enabled = when (currentStep) {
                            1 -> selectedGoalType != null
                            2 -> goalTitle.isNotEmpty() && goalDescription.isNotEmpty()
                            3 -> targetValue.isNotEmpty() && measurementType.isNotEmpty()
                            else -> false
                        }
                    ) {
                        Text(if (currentStep < 3) "Next" else "Create Goal")
                    }
                }
            }
        }
    }
}

@Composable
fun StepIndicator(currentStep: Int, totalSteps: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        repeat(totalSteps) { step ->
            val stepNumber = step + 1
            val isActive = stepNumber <= currentStep

                Card(
                modifier = Modifier.size(32.dp),
                shape = androidx.compose.foundation.shape.CircleShape,
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) SecondaryColor else CardBackground
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = if (isActive) 4.dp else 0.dp
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text(
                        text = stepNumber.toString(),
                        color = if (isActive) Color.White else Color.Gray.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun GoalDetailsInput(
    goalTitle: String,
    goalDescription: String,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit
) {
    Column {
        Text(
            text = "What's your goal?",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TertiaryColor,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Text(
            text = "Start by defining a specific goal you want to achieve",
            fontSize = 16.sp,
            color = TertiaryColor.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Remove placeholder parameter - just use label
        CustomOutlinedTextField(
            value = goalTitle,
            onValueChange = onTitleChange,
            label = "Goal Title",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Remove placeholder parameter - just use label
        CustomOutlinedTextField(
            value = goalDescription,
            onValueChange = onDescriptionChange,
            label = "Specific Description",
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Tips Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Specific Goal Tips:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TertiaryColor
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Be clear about what you want to accomplish\n• Focus on the 'What, Why, and How' of your goal\n• Avoid vague statements like 'get fit' or 'be healthier'",
                    fontSize = 14.sp,
                    color = TertiaryColor.copy(alpha = 0.8f)
                )
            }
        }
    }
}