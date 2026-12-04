package com.example.fitquest.module6and7

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.LoadingScreen
import com.example.fitquest.module6and7.progressListTabs.LoggedWorkoutHistoryTab
import com.example.fitquest.module6and7.progressListTabs.WeeklyProgressTab
import com.example.fitquest.module6and7.viewmodels.AnalyticsViewModel
import com.example.fitquest.module6and7.viewmodels.WorkoutLogViewModel
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.White
import com.example.fitquest.ui.theme.jakartaFont
import com.example.fitquest.helpers.FqShapes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.example.fitquest.viewmodels.UserViewModel
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ProgressList(navController: NavHostController, user: User?) {
    val workoutViewModel: WorkoutViewModel = viewModel()
    val workoutLogViewModel: WorkoutLogViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()

    val analyticsViewModel: AnalyticsViewModel = viewModel(
        factory = AnalyticsViewModel.AnalyticsViewModelFactory(
            workoutLogViewModel,
            userViewModel
        )
    )

    LaunchedEffect(Unit) {
        workoutViewModel.fetchWorkouts(user?.id ?: return@LaunchedEffect)
        workoutLogViewModel.fetchWorkoutLogs(user.id)
        userViewModel.fetchUserProfile()
    }

    val userProfile = userViewModel.userProfile.value
    val selectedTab = remember { mutableStateOf(0) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val showLoading = remember { mutableStateOf(true) }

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
            bottomBar = { BottomNavBar(navController = navController) }
        ) { innerPadding ->
            if (showLoading.value) {
                LoadingScreen(
                    loadingDuration = 1000L,
                    onLoadingComplete = { showLoading.value = false }
                )
            } else {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .background(PrimaryColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .clip(FqShapes.control)
                            .background(SurfaceRaised)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Progress", "History").forEachIndexed { index, label ->
                            val isSelected = selectedTab.value == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) SecondaryColor else Color.Transparent)
                                    .clickable { selectedTab.value = index }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    fontFamily = jakartaFont,
                                    fontSize = 14.sp,
                                    color = if (isSelected) White else TextSecondary,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    //Tab functions are found in progressListTabs package
                    when (selectedTab.value) {
                        0 -> WeeklyProgressTab( // Pass important view models for liev data to use as stats and progress tracking
                            user = userProfile,
                            workoutViewModel = workoutViewModel,
                            workoutLogViewModel = workoutLogViewModel,
                            userViewModel = userViewModel,
                            analyticsViewModel = analyticsViewModel
                        )

                        1 -> LoggedWorkoutHistoryTab(
                            user = userProfile,
                            workoutLogViewModel = workoutLogViewModel
                        )
                    }
                }
            }
        }
    }
}