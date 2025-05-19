package com.example.fitquest.module7

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.BottomNavBar
import com.example.fitquest.CustomTopBar
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.module7.dataclass.Workout
import com.example.fitquest.module7.functions.ExerciseTable
import com.example.fitquest.module7.functions.deleteWorkout
import com.example.fitquest.module7.functions.editWorkout
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.TertiaryColor

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun DetailWorkout(navController: NavHostController, user: User?) {
    val workout = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<Workout>("workouts")

    Scaffold(
        topBar = {
            CustomTopBar(
                title = workout?.name ?: "Workout Details",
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
            item{
                workout?.let {
                    WorkoutHeader(it)
                    WorkoutDescription(it)
                    WorkoutActions(it, navController)
                    WorkoutExercises(it, navController, user)
                } ?: Text(
                    text = "Workout data not found.",
                    color = Color.Red,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

fun startWorkout(workout: Workout, navController: NavHostController) {
    navController.currentBackStackEntry?.savedStateHandle?.set("workoutToStart", workout)
    navController.navigate(Screens.WorkoutSession.screen)
}
@Composable
fun WorkoutHeader(workout: Workout) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(
            text = workout.name,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TertiaryColor
        )
        Text(
            text = workout.days.joinToString(", "),
            fontSize = 14.sp,
            color = TertiaryColor,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
@Composable
fun WorkoutDescription(workout: Workout) {
    if (workout.description.isNotEmpty()) {
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(
                text = "Description",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TertiaryColor,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = workout.description,
                fontSize = 14.sp,
                color = TertiaryColor
            )
        }
    }
}
@Composable
fun WorkoutActions(workout: Workout, navController: NavHostController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { startWorkout(workout, navController) },
            modifier = Modifier
                .background(color = TertiaryColor, shape = CircleShape)
                .size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Start Workout",
                tint = PrimaryColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
@Composable
fun WorkoutExercises(workout: Workout, navController: NavHostController, user: User?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Exercises",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = TertiaryColor
        )
        Row {
            IconButton(
                onClick = { editWorkout(workout, navController) },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = TertiaryColor
                )
            }
            IconButton(
                onClick = { deleteWorkout(workout, navController, user) },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.Red
                )
            }
        }
    }

    ExerciseTable(exerciseList = workout.exercises)
}