package com.example.fitquest.module5

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.DrawerValue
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.module5.components.PortalMenuItem
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.superPixelFont
import kotlinx.coroutines.launch

@Composable
fun LearningHubMenu(navController: NavHostController) {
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
            bottomBar = { BottomNavBar(navController = navController) }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryColor)
                    .padding(top = 16.dp)
                    .padding(innerPadding)
            ) {
                item {
                    // Header with gradient background
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(SecondaryColor, Color(0xFF00E676))
                                )
                            )
                            .padding(vertical = 20.dp, horizontal = 16.dp)
                    ) {
                        // Hamburger menu button at top
                        IconButton(
                            onClick = { coroutineScope.launch { drawerState.open() } },
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu",
                                tint = Color.White,
                                modifier = Modifier.height(28.dp)
                            )
                        }
                        
                        // Content centered
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "Learning Hub",
                                modifier = Modifier
                                    .height(48.dp)
                                    .fillMaxWidth(0.3f),
                                tint = Color.White
                            )
                            Text(
                                text = "Learning Hub",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(top = 12.dp),
                                fontFamily = superPixelFont
                            )
                            Text(
                                text = "Master your fitness journey",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Exercise Guide Portal
                        PortalMenuItem(
                            title = "Exercise Guide",
                            description = "Learn proper form and technique for 12+ exercises",
                            icon = Icons.Default.FitnessCenter,
                            onClick = { navController.navigate(Screens.ExerciseGuideMenu.screen) },
                            height = 160.dp
                        )
                    }
                }

                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        // Premade Workouts Portal
                        PortalMenuItem(
                            title = "Premade Workouts",
                            description = "Choose from curated workout plans",
                            icon = Icons.Default.MenuBook,
                            onClick = { navController.navigate(Screens.PremadeWorkoutsMenu.screen) },
                            height = 160.dp
                        )
                    }
                }
            }
        }
    }
}