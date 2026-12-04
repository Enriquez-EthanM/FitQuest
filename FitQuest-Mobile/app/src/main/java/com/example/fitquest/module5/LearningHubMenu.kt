package com.example.fitquest.module5

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.jakartaFont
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
            containerColor = PrimaryColor,
            bottomBar = { BottomNavBar(navController = navController) }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryColor)
                    .padding(top = 16.dp)
                    .padding(innerPadding)
            ) {

                item{
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(SurfaceRaised, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "Learning Hub",
                                modifier = Modifier.size(26.dp),
                                tint = AccentColor
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Learning hub",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TertiaryColor,
                                fontFamily = jakartaFont
                            )
                            Text(
                                text = "Master your fitness journey",
                                fontSize = 14.sp,
                                color = TextSecondary,
                                fontFamily = jakartaFont,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                item {
                    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp)) {
                        // Exercise Guide Portal
                        PortalMenuItem(
                            title = "Exercise Guide",
                            description = "Learn proper form and technique for 12+ exercises",
                            icon = Icons.Default.FitnessCenter,
                            onClick = { navController.navigate(Screens.ExerciseGuideMenu.screen) },
                            height = 120.dp
                        )
                    }
                }

                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        // Premade Workouts Portal
                        PortalMenuItem(
                            title = "Premade Workouts",
                            description = "Choose from curated workout plans",
                            icon = Icons.Default.MenuBook,
                            onClick = { navController.navigate(Screens.PremadeWorkoutsMenu.screen) },
                            height = 120.dp
                        )
                    }
                }
            }
        }
    }
}