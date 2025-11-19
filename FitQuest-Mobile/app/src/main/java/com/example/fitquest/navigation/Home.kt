package com.example.fitquest.navigation

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.Base64Image
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.module6and7.functions.DayIndicator
import com.example.fitquest.module6and7.functions.getCurrentWeekBounds
import com.example.fitquest.module6and7.functions.getDayOfWeekFromTimestamp
import com.example.fitquest.module6and7.viewmodels.WorkoutLogViewModel
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.PrimaryColor
import kotlinx.coroutines.launch


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun Home(
    navController: NavHostController,
    user: User?,
) {
    val workoutLogViewModel: WorkoutLogViewModel = viewModel()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val (startOfWeek, endOfWeek) = getCurrentWeekBounds()
    val daysOfWeek = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val completedDaysThisWeek = workoutLogViewModel.logs// Fetch and Filter completed workouts this week only
        .filter { it.completed && it.timestamp in startOfWeek..endOfWeek }
        .map { getDayOfWeekFromTimestamp(it.timestamp) }
        .distinct()

    LaunchedEffect(user?.id) {
        user?.id?.let {
            workoutLogViewModel.fetchWorkoutLogs(it)
        } ?: Log.d("Error", "Ethan pls put proper debug log diri later")
    }
    val showLoading = remember { mutableStateOf(true) }
    if (showLoading.value) {
        com.example.fitquest.helpers.LoadingScreen(
            loadingDuration = 2000L,
            onLoadingComplete = { showLoading.value = false }
        )
        return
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
        Scaffold(
            bottomBar = {
                BottomNavBar(navController = navController)
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .background(PrimaryColor)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Image section
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .border(2.dp, PrimaryColor, CircleShape)
                                .background(PrimaryColor)
                                .padding(4.dp)
                        ) {
                            Base64Image(
                                base64String = user?.profileImageBase64.orEmpty(),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Text(
                            text = user?.name.orEmpty(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    daysOfWeek.forEach { day ->
                        val completed = completedDaysThisWeek.contains(day)
                        DayIndicator(day = day, completed = completed)
                    }
                }
            }
        }
    }
}