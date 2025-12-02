package com.example.fitquest.module5

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.module5.components.PortalMenuItem

@Composable
fun LearningHubMenu(navController: NavHostController) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Learning Hub",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        // Portal buttons to submodules
        PortalMenuItem(
            title = "Exercise Guide",
            description = "Learn all common gym exercises",
            onClick = { navController.navigate(Screens.ExerciseGuideMenu.screen) }
        )

        Spacer(Modifier.height(12.dp))

//        PortalMenuItem(
//            title = "Premade Workouts",
//            description = "Browse ready-to-use workouts",
//            onClick = { navController.navigate(Screens.PremadeWorkoutsMenu.screen) }
//        )
    }
}

