package com.example.fitquest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fitquest.Navigation.Home
import com.example.fitquest.dataclass.User
import com.example.fitquest.ui.theme.FitQuestTheme
import com.example.fitquest.ui.theme.NavBarColor
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.White
import com.example.fitquest.userauth.LoginScreen
import com.example.fitquest.userauth.SignupScreen
import com.example.fitquest.workoutfeature.CreateWorkout
import com.example.fitquest.workoutfeature.WorkoutList
import com.google.firebase.FirebaseApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)
        enableEdgeToEdge()
        setContent {
            val uid = FirebaseHelper.auth.currentUser?.uid //Get current user globally
            val userProfile = remember { mutableStateOf<User?>(null) }//hold the user profile data
            var isLoading by remember { mutableStateOf(false) }

            LaunchedEffect(uid) {
                if (uid != null) {
                    isLoading = true
                    FirebaseHelper.databaseReference.child("users").child(uid).get()
                        .addOnSuccessListener {
                            userProfile.value = it.getValue(User::class.java)
                            isLoading = false
                        }
                        .addOnFailureListener {
                            // Handle error
                            isLoading = false
                        }
                }
            }

            // Determine the start destination based on user profile availability
            val startDestination = if (userProfile.value != null) {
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
                            Screens.CreateWorkout.screen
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

                            //Workouts Screens
                            composable(Screens.WorkoutList.screen){ WorkoutList(navController, userProfile = userProfile) }
                            composable(Screens.CreateWorkout.screen){ CreateWorkout(navController, userProfile = userProfile) }
                        }
                    }
                }
            }
        }
    }
}


data class NavItem(
    val icon: ImageVector,
    val destination: String
)

@Composable
fun BottomNavBar(navController: NavController) {
    val navItems = listOf(
        NavItem(Icons.Filled.Home, Screens.Home.screen),

    )

    val selected = remember { mutableStateOf(Icons.Default.Home) }

    BottomAppBar(
        containerColor = NavBarColor,
        modifier = Modifier
            .fillMaxWidth()
    ) {
        navItems.forEach { item ->
            IconButton(
                onClick = {
                    selected.value = item.icon
                    navController.navigate(item.destination) {
                        popUpTo(0)
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = if (selected.value == item.icon) White else Color.DarkGray
                )
            }
        }
    }
}
