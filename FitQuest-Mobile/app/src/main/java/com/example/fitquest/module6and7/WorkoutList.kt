package com.example.fitquest.module6and7

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.LoadingScreen
import com.example.fitquest.module6and7.functions.EmptyState
import com.example.fitquest.module6and7.functions.LoadingState
import com.example.fitquest.module6and7.functions.QuickStatsCard
import com.example.fitquest.module6and7.functions.WorkoutItem
import com.example.fitquest.module6and7.functions.WorkoutListHeader
import com.example.fitquest.module6and7.viewmodels.WorkoutViewModel
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.White
import kotlinx.coroutines.launch

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun WorkoutList(
    navController: NavHostController,
    user: User?,
    workoutViewModel: WorkoutViewModel
) {
    val workouts = workoutViewModel.workouts
    val isLoading by workoutViewModel.isLoading
    LaunchedEffect(key1 = Unit) {
        user?.id?.let { workoutViewModel.fetchWorkouts(it) }
    }

    LaunchedEffect(user?.id) {
        if (workouts.isEmpty() && !user?.id.isNullOrBlank()) {
            user!!.id?.let { workoutViewModel.fetchWorkouts(it) }
        }
    }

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
        Scaffold(//boiler plate navigation
            bottomBar = { BottomNavBar(navController = navController) },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate(Screens.CreateWorkout.screen) },
                    containerColor = SecondaryColor,
                    contentColor = White,
                    shape = RoundedCornerShape(16.dp),
                    elevation = FloatingActionButtonDefaults.elevation(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "New workout",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            floatingActionButtonPosition = FabPosition.End
        ) { innerPadding ->
            if (showLoading.value) {
                LoadingScreen(
                    loadingDuration = 2000L,
                    onLoadingComplete = { showLoading.value = false }
                )

            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PrimaryColor)
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    //jheader
                    item {
                        WorkoutListHeader(
                            workoutCount = workouts.size,
                            onMenuClick = { coroutineScope.launch { drawerState.open() } }
                        )
                    }

                    //stats card for workouts
                    if (!isLoading && workouts.isNotEmpty()) {
                        item {
                            QuickStatsCard(
                                workouts = workouts,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }

                    //states
                    when {
                        isLoading -> item { LoadingState() }
                        workouts.isEmpty() -> item { EmptyState(navController) }
                        else -> {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "All workouts",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TertiaryColor
                                    )
                                    //
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { /* Sort action */ }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SwapVert,
                                            contentDescription = "Sort",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Recent",
                                            fontSize = 13.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }

                            itemsIndexed(workouts, key = { _, w -> w.id }) { index, workout ->
                                WorkoutItem(
                                    workout = workout,
                                    navController = navController,
                                    modifier = Modifier
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                        .animateItem(fadeInSpec = null, fadeOutSpec = null),
                                    workoutViewModel = workoutViewModel
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}