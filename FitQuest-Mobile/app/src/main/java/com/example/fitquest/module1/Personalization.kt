package com.example.fitquest.module1

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.module1.Components.EditProfileScreen
import com.example.fitquest.module1.Components.LogoutButton
import com.example.fitquest.module1.Components.PersonalInfoCard
import com.example.fitquest.module1.Components.ProfileHeader
import com.example.fitquest.module1.Components.ProfileStatsCard
import com.example.fitquest.module1.Components.QuickActionsCard
import com.example.fitquest.module3.WorkoutStreakManager
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.viewmodels.UserViewModel
import kotlinx.coroutines.launch

@Composable
fun Personalization(navController: NavHostController) {
    val viewModel: UserViewModel = viewModel()
    val userProfile by viewModel.userProfile
    val context = LocalContext.current

    var isEditMode by remember { mutableStateOf(false) }
    var currentStreak by remember { mutableStateOf(0) }
    
    LaunchedEffect(Unit) {
        currentStreak = WorkoutStreakManager.getCurrentStreak(context)
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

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
            if (isEditMode) {
                EditProfileScreen(
                    userProfile = userProfile,
                    onCancel = { isEditMode = false },
                    onSave = { updatedUser, newPasswordValue ->
                        viewModel.editUserProfile(
                            database = FirebaseHelper.databaseReference,
                            user = updatedUser,
                            newPassword = newPasswordValue, // pass separately
                            context = context,
                            onEditComplete = { isEditMode = false }
                        )
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PrimaryColor)
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        ProfileHeader(
                            user = userProfile,
                            onEditClick = { isEditMode = true }
                        )
                    }

                    item {
                        ProfileStatsCard(
                            workoutStreak = currentStreak,
                            user = userProfile
                        )
                    }

                    item {
                        PersonalInfoCard(user = userProfile)
                    }

                    item {
                        QuickActionsCard(
                            navController = navController,
                            user = userProfile
                        )
                    }

                    item {
                        LogoutButton(navController = navController,viewModel)
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
