package com.example.fitquest.helpers

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.fitquest.R
import com.example.fitquest.Screens
import com.example.fitquest.ui.theme.NavBarColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.White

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
        NavItem.VectorIcon(Icons.Filled.MenuBook, Screens.LearningHubMenu.screen),
        NavItem.VectorIcon(Icons.Filled.TrackChanges, Screens.SmartGoals.screen),
        NavItem.PainterIcon(painterResource(id = R.drawable.baseline_timer_24), Screens.Progress.screen)
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    BottomAppBar(
        containerColor = NavBarColor,
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
    ) {
        navItems.forEach { item ->
            IconButton(
                onClick = {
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
                        tint = if (currentRoute == item.destination) White else Color.DarkGray
                    )

                    is NavItem.PainterIcon -> Icon(
                        painter = item.icon,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        tint = if (currentRoute == item.destination) White else Color.DarkGray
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
    showBackButton: Boolean = true,
    onMenuClick: (() -> Unit)? = null
) {
    TopAppBar(
        title = {
            Text(
                text = title.uppercase(),
                color = White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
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
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = NavBarColor
        ),
        modifier = Modifier
            .height(70.dp)
            .fillMaxWidth(),
    )
}