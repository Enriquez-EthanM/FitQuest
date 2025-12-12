package com.example.fitquest.navigation

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.superPixelFont
import com.example.fitquest.Screens
import kotlinx.coroutines.launch

import com.example.fitquest.dataclass.User
import com.example.fitquest.module3.WorkoutStreakCelebration
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.fitquest.R
import androidx.compose.ui.layout.ContentScale



@Composable
fun Home(
    navController: NavHostController,
    user: User?, // Pass user here
    showCelebration: Boolean = true // Optional flag
) {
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
        },
        scrimColor = Color.Black.copy(alpha = 0.32f)
    ) {
        Scaffold(
            bottomBar = {
                BottomNavBar(navController = navController)
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryColor)
                    .padding(innerPadding)
            ) {
                // Header with FitQuest Logo and Menu Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryColor)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Menu Button on the left
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                if (drawerState.isClosed) {
                                    drawerState.open()
                                } else {
                                    drawerState.close()
                                }
                            }
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "Open Menu",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "FITQUEST",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = superPixelFont
                    )

                    // Leaderboard Button on the right
                    IconButton(
                        onClick = {
                            navController.navigate(Screens.Leaderboard.screen)
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = "Leaderboard",
                            tint = SecondaryColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                // Main Content
                if (showCelebration && user != null) {
                    WorkoutStreakCelebration(navController = navController, user = user)
                } else {
                    // TODO: Place your actual Home content here
                }
            }
        }
    }
}
