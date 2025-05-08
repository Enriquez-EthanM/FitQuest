package com.example.fitquest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fitquest.Navigation.Home
import com.example.fitquest.module1.LoginScreen
import com.example.fitquest.module1.Personalization
import com.example.fitquest.module1.SignupScreen
import com.example.fitquest.module4.Progress
import com.example.fitquest.module7.CreateWorkout
import com.example.fitquest.module7.DetailWorkout
import com.example.fitquest.module7.EditWorkout
import com.example.fitquest.module7.WorkoutList
import com.example.fitquest.ui.theme.FitQuestTheme
import com.example.fitquest.ui.theme.NavBarColor
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.White
import com.example.fitquest.viewmodels.MainViewModel
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val userProfile by viewModel.userProfile
            val isLoading by viewModel.isLoading

            // Determine the start destination based on user profile availability
            val startDestination = if (userProfile != null) {
                Screens.Home.screen  // or any other screen if the user is logged in
            } else {
                Screens.Login.screen
            }

            FitQuestTheme {
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PrimaryColor),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = SecondaryColor)
                    }
                } else {
                    val navController = rememberNavController()
                    val showBottomNav = remember { mutableStateOf(true) }
                    Scaffold(
                        bottomBar = {
                            // Manages visibility of the bottom navigation bar
                            if (showBottomNav.value) {
                                BottomNavBar(navController = navController)
                            }
                        }
                    ) { innerPadding ->
                        // Main navigation and content handling, Navigation logic same as react routers
                        val currentBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = currentBackStackEntry?.destination?.route

                        // logic for showing the bottom nav when not in login or the signup screens
                        val bottomNavRoutes = listOf(
                            Screens.Home.screen,//Ari e butang ang mga screens nga ang bottom nav bar mo show sa screen
                            Screens.WorkoutList.screen,
                            Screens.CreateWorkout.screen,
                            Screens.DetailWorkout.screen,
                            Screens.EditWorkout.screen
                        )

                        showBottomNav.value = currentRoute in bottomNavRoutes

                        NavHost(
                            navController = navController,
                            startDestination = startDestination,//startDestination
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            // Auth screens
                            composable(Screens.Login.screen) { LoginScreen(navController/*, ::refreshUserProfile*/) }
                            composable(Screens.SignUp.screen) { SignupScreen(navController) }

                            //Main navigation
                            composable(Screens.Home.screen){ Home(navController) }

                            // Module 1
                            composable(Screens.Personalization.screen) {  Personalization(navController)  }
                            //Module 4
                            composable(Screens.Progress.screen) {  Progress(navController)  }
                            //Module 7
                            composable(Screens.WorkoutList.screen){ WorkoutList(navController, user = userProfile) }
                            composable(Screens.CreateWorkout.screen){ CreateWorkout(navController, user = userProfile) }
                            composable(Screens.DetailWorkout.screen){ DetailWorkout(navController, user = userProfile) }
                            composable(Screens.EditWorkout.screen){ EditWorkout(navController, user = userProfile) }
                        }
                    }
                }
            }
        }
    }
}


sealed class NavItem(
    open val destination: String
) {
    data class VectorIcon(val icon: ImageVector, override val destination: String) : NavItem(destination)
    data class PainterIcon(val icon: Painter, override val destination: String) : NavItem(destination)
}


@Composable
fun BottomNavBar(navController: NavController) {
    val navItems = listOf(
        NavItem.VectorIcon(Icons.Filled.Home, Screens.Home.screen),
        NavItem.PainterIcon(painterResource(id = R.drawable.sprint_24px), Screens.WorkoutList.screen),
        NavItem.PainterIcon(painterResource(id = R.drawable.baseline_timer_24), Screens.Progress.screen),
        NavItem.PainterIcon(painterResource(id = R.drawable.settings_accessibility_24px), Screens.Personalization.screen)
    )

    val selected = remember { mutableStateOf(Screens.Home.screen) }

    BottomAppBar(
        containerColor = NavBarColor,
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        navItems.forEach { item ->
            IconButton(
                onClick = {
                    selected.value = item.destination
                    navController.navigate(item.destination) {
                        popUpTo(0)
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                when (item) {
                    is NavItem.VectorIcon -> Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        tint = if (selected.value == item.destination) White else Color.DarkGray
                    )

                    is NavItem.PainterIcon -> Icon(
                        painter = item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        tint = if (selected.value == item.destination) White else Color.DarkGray
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTopBar(
    title: String,
    navController: NavHostController,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(NavBarColor)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBackButton) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TertiaryColor
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
        }
        Text(
            text = title.uppercase(),
            color = White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}