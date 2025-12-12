package com.example.fitquest.module5

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.module5.components.PremadeWorkoutMenuItem
import com.example.fitquest.module5.repo.PremadeWorkoutRepository
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.DarkSurface
import kotlinx.coroutines.launch
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.DarkSurface

@Composable
fun PremadeWorkoutsMenu(navController: NavHostController) {
    val premadeWorkouts = PremadeWorkoutRepository.getAllPremadeWorkouts()
    var searchQuery by remember { mutableStateOf("") }
    var selectedDifficulty by remember { mutableStateOf<String?>(null) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val filteredWorkouts = remember(searchQuery, selectedDifficulty) {
        premadeWorkouts.filter { premade ->
            val matchesSearch = if (searchQuery.isEmpty()) true else {
                premade.workout.name.contains(searchQuery, ignoreCase = true) ||
                premade.workout.description.contains(searchQuery, ignoreCase = true) ||
                premade.difficulty.contains(searchQuery, ignoreCase = true)
            }
            val matchesDifficulty = selectedDifficulty == null || premade.difficulty == selectedDifficulty
            matchesSearch && matchesDifficulty
        }
    }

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
        Scaffold(bottomBar = { BottomNavBar(navController = navController) }) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryColor)
                    .padding(innerPadding)
                    .padding(top = 16.dp)
            ) {
        item {
            // Header with back button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(SecondaryColor, Color(0xFF00E676))
                        )
                    )
                    .padding(vertical = 16.dp, horizontal = 16.dp)
            ) {
                // Back button and title row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { coroutineScope.launch { drawerState.open() } },
                        modifier = Modifier
                            .height(40.dp)
                            .padding(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = Color.White
                        )
                    }
                    Text(
                        text = "Premade Workouts",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Text(
                    text = "${filteredWorkouts.size} plans",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 8.dp, start = 56.dp)
                )
            }
        }

        item {
            // Search field
            Column(modifier = Modifier.padding(16.dp)) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search workouts...", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = SecondaryColor,
                            modifier = Modifier.height(20.dp)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = SecondaryColor,
                        unfocusedLabelColor = SecondaryColor.copy(alpha = 0.6f),
                        focusedIndicatorColor = SecondaryColor,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = SecondaryColor
                    )
                )
            }
        }

        item {
            // Difficulty filter tabs
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "FILTER BY DIFFICULTY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
                ) {
                    // "All" difficulty button
                    DifficultyChip(
                        label = "All",
                        isSelected = selectedDifficulty == null,
                        onClick = { selectedDifficulty = null }
                    )
                    
                    // Individual difficulty level buttons
                    listOf("Basic", "Intermediate", "Advanced").forEach { difficulty ->
                        DifficultyChip(
                            label = difficulty,
                            isSelected = selectedDifficulty == difficulty,
                            onClick = { selectedDifficulty = difficulty }
                        )
                    }
                }
            }
        }

        item {
            if (filteredWorkouts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No workouts found",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            } else {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "AVAILABLE PLANS (${filteredWorkouts.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }

        items(filteredWorkouts) { premade ->
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                PremadeWorkoutMenuItem(
                    workout = premade.workout,
                    difficulty = premade.difficulty
                ) {
                    navController.navigate(Screens.PremadeWorkoutsDetails.passId(premade.workout.id))
                }
            }
        }

        item {
            Column(modifier = Modifier.height(24.dp)) {
                // Spacer
            }
        }
            }
        }
    }
}

@Composable
fun DifficultyChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clickable(onClick = onClick)
            .background(
                color = if (isSelected) SecondaryColor else DarkSurface,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) Color.Black else Color.White
        )
    }
}