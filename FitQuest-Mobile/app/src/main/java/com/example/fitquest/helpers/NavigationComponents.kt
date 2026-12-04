package com.example.fitquest.helpers

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.fitquest.R
import com.example.fitquest.Screens
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.NavBarColor
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SurfaceRaised
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.White
import com.example.fitquest.ui.theme.jakartaFont

sealed class NavItem(
    open val destination: String,
    open val label: String
) {
    data class VectorIcon(val icon: ImageVector, override val destination: String, override val label: String) : NavItem(destination, label)
    data class PainterIcon(val icon: Painter, override val destination: String, override val label: String) : NavItem(destination, label)
}

@Composable
fun BottomNavBar(navController: NavController) {

    val navItems = listOf(
        NavItem.VectorIcon(Icons.Filled.Home, Screens.Home.screen, "Home"),
        NavItem.PainterIcon(painterResource(id = R.drawable.sprint_24px), Screens.WorkoutList.screen, "Workouts"),
        NavItem.VectorIcon(Icons.Filled.MenuBook, Screens.LearningHubMenu.screen, "Learn"),
        NavItem.VectorIcon(Icons.Filled.TrackChanges, Screens.SmartGoals.screen, "Goals"),
        NavItem.PainterIcon(painterResource(id = R.drawable.baseline_timer_24), Screens.Progress.screen, "Progress")
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = NavBarColor,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        navItems.forEach { item ->
            val selected = currentRoute.equals(item.destination, ignoreCase = true)
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.destination) {
                        popUpTo(0)
                    }
                },
                icon = {
                    when (item) {
                        is NavItem.VectorIcon -> Icon(item.icon, contentDescription = null, modifier = Modifier.size(24.dp))
                        is NavItem.PainterIcon -> Icon(item.icon, contentDescription = null, modifier = Modifier.size(24.dp))
                    }
                },
                label = {
                    Text(
                        item.label,
                        fontFamily = jakartaFont,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AccentColor,
                    selectedTextColor = White,
                    indicatorColor = SurfaceRaised,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTopBar(
    title: String,
    navController: NavHostController,
    showBackButton: Boolean = true,
    onMenuClick: (() -> Unit)? = null
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                color = White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(
                    onClick = { navController.popBackStack() }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TertiaryColor
                    )
                }
            }
        },
        actions = {
            if (onMenuClick != null) {
                IconButton(
                    onClick = onMenuClick
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Menu",
                        tint = White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = PrimaryColor,
            scrolledContainerColor = PrimaryColor
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
