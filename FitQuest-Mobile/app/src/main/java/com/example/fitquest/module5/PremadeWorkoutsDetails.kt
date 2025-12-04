package com.example.fitquest.module5

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.module5.components.DifficultyBadge
import com.example.fitquest.module5.components.PremadeExerciseCard
import com.example.fitquest.module5.repo.PremadeWorkoutRepository

@Composable
fun PremadeWorkoutsDetails(premadeWorkoutId: String ,navController : NavHostController){
    val workout = PremadeWorkoutRepository.getPremadeWorkoutById(premadeWorkoutId)

    if (workout == null) {
        Text("Workout not found.")
        return
    }

    Scaffold{ padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = workout.workout.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            DifficultyBadge(workout.difficulty)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text =  workout.workout.description,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(24.dp))


            //Exercises Section
            Text(
                "Exercises",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            workout.workout.exercises.forEach { exercise ->
                PremadeExerciseCard(exercise)
                Spacer(modifier = Modifier.height(12.dp))
            }


            //button to add this workout to user workout
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    //
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Start Workout", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

}