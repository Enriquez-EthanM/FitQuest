package com.example.fitquest.module5

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.module5.components.ExerciseGuideMenuItem
import com.example.fitquest.module5.repo.ExerciseGuideRepository

@Composable
fun ExerciseGuideMenu(navController: NavHostController) {
    val pages = remember { ExerciseGuideRepository.getAllPages() }

    LazyColumn(modifier = Modifier.padding(16.dp)) {
        items(pages) { page ->
            ExerciseGuideMenuItem(page = page) {
                navController.navigate(Screens.ExerciseGuideDetails.passId(page.id))
            }
        }
    }
}