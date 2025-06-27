package com.example.fitquest.navigation.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fitquest.Screens
import com.example.fitquest.ui.theme.PrimaryColor

@Composable
fun DrawerContent(onDestinationClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(280.dp)
            .background(PrimaryColor)
            .padding(top = 32.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        //e call ang function sa ubos then e sunod unsay variables gi pangayo
        Text("FitQuest", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))
        DrawerItem("Workouts", Screens.WorkoutList.screen, onDestinationClick)
        DrawerItem("Progress", Screens.Progress.screen, onDestinationClick)
        DrawerItem("Personalization", Screens.Personalization.screen, onDestinationClick)
        //DrawerItem("SMART Goals", Screens.SmartGoals.screen, onDestinationClick)
        //DrawerItem("Buddies", Screens.Buddies.screen, onDestinationClick)
        DrawerItem("Streaks", Screens.WorkoutStreakCelebration.screen, onDestinationClick)
        //Ari e sud inyo mga module navigations guys
        //e call ang function sa ubos then e sunod unsay variables gi pangayo
    }
}

@Composable
fun DrawerItem(label: String, route: String, onClick: (String) -> Unit) {
    Text(
        text = label,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(route) }
            .padding(vertical = 12.dp),
        style = MaterialTheme.typography.bodyLarge
    )
}