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
import com.example.fitquest.ui.theme.BackgroundColor
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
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
                    loadingDuration = 2000L,
                    onLoadingComplete = { showLoading.value = false }
                )
            } else {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .background(BackgroundColor)
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab.value,
                        containerColor = PrimaryColor,
                        contentColor = SecondaryColor,
                        indicator = { tabPositions ->
                            SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab.value]),
                                height = 2.dp,
                                color = SecondaryColor
                            )
                        }
                    ) {
                        Tab(
                            selected = selectedTab.value == 0,
                            onClick = { selectedTab.value = 0 },
                            selectedContentColor = SecondaryColor,
                            unselectedContentColor = SecondaryColor.copy(alpha = 0.6f)
                        ) {
                            Text(
                                "Progress",
                                modifier = Modifier.padding(16.dp),
                                fontWeight = if (selectedTab.value == 0) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        Tab(
                            selected = selectedTab.value == 1,
                            onClick = { selectedTab.value = 1 },
                            selectedContentColor = SecondaryColor,
                            unselectedContentColor = SecondaryColor.copy(alpha = 0.6f)
                        ) {
                            Text(
                                "History",
                                modifier = Modifier.padding(16.dp),
                                fontWeight = if (selectedTab.value == 1) FontWeight.Bold else FontWeight.Normal
                            )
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