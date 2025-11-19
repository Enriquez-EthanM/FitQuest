package com.example.fitquest.module1

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.fitquest.R
import com.example.fitquest.Screens

@Composable
fun Onboarding(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(16.dp))

        // Use an existing drawable for now to avoid "unresolved reference"
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        )

        Column(Modifier.fillMaxWidth()) {
            Button(
                onClick = { navController.navigate(Screens.SignUp.screen) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Get Started") }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = { navController.navigate(Screens.Login.screen) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Log In") }

            Spacer(Modifier.height(80.dp))

        }
    }
}