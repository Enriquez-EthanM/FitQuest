package com.example.fitquest.navigation.drawer

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fitquest.R
import com.example.fitquest.Screens
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.DarkSurface
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.DividerColor
import com.example.fitquest.ui.theme.TextSecondary

@Composable
fun DrawerContent(onDestinationClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(300.dp)
            .background(DarkSurface)
            .padding(vertical = 24.dp)
    ) {
        // Header: logo mark and name
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.fitquest_logo_mark),
                contentDescription = null,
                modifier = Modifier
                    .width(56.dp)
                    .height(42.dp)
                    .offset(y = (-6).dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "FitQuest",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        }
        
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = DividerColor
        )
        
        Spacer(Modifier.height(8.dp))
        
        // Menu Items
        DrawerItem(
            label = "Workouts",
            icon = Icons.Filled.FitnessCenter,
            route = Screens.WorkoutList.screen,
            onClick = onDestinationClick
        )
        DrawerItem(
            label = "Progress",
            icon = Icons.Filled.TrendingUp,
            route = Screens.Progress.screen,
            onClick = onDestinationClick
        )
        DrawerItem(
            label = "SMART Goals",
            icon = Icons.Filled.TrackChanges,
            route = Screens.SmartGoals.screen,
            onClick = onDestinationClick
        )
        DrawerItem(
            label = "Buddies",
            icon = Icons.Filled.Group,
            route = Screens.Buddies.screen,
            onClick = onDestinationClick
        )
        DrawerItem(
            label = "Groups",
            icon = Icons.Filled.Group,
            route = Screens.Groups.screen,
            onClick = onDestinationClick
        )
        DrawerItem(
            label = "Profile",
            icon = Icons.Filled.Person,
            route = Screens.Personalization.screen,
            onClick = onDestinationClick
        )
        DrawerItem(
            label = "Learning Hub",
            icon = Icons.Filled.Book,
            route = Screens.LearningHubMenu.screen,
            onClick = onDestinationClick
        )
        DrawerItem(
            label = "Leaderboard",
            icon = Icons.Filled.TrendingUp,
            route = Screens.Leaderboard.screen,
            onClick = onDestinationClick
        )
    }
}

@Composable
fun DrawerItem(
    label: String,
    icon: ImageVector,
    route: String,
    onClick: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick(route) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
    }
}