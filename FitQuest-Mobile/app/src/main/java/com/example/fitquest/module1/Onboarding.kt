package com.example.fitquest.module1

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fitquest.R
import com.example.fitquest.Screens
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor

@Composable
fun Onboarding(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PrimaryColor,
                        PrimaryColor.copy(alpha = 0.95f),
                        Color(0xFF1A1F2E)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(60.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                // Logo placeholder
                Image(
                    painter = painterResource(id = R.drawable.fitquest_logo),
                    contentDescription = "FitQuest Logo",
                    modifier = Modifier
                        .size(380.dp)
                        .clip(RoundedCornerShape(24.dp))
                )

                Spacer(Modifier.height(32.dp))

//                Text(
//                    text = "FitQuest",
//                    fontSize = 48.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = TertiaryColor,
//                    letterSpacing = 2.sp
//                )

//                Spacer(Modifier.height(12.dp))

                // Text(
                //     text = "AT-HOME FITNESS",
                //     fontSize = 16.sp,
                //     fontWeight = FontWeight.Medium,
                //     color = SecondaryColor,
                //     letterSpacing = 3.sp
                // )

//                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Transform your fitness journey\nwith personalized workouts",
                    fontSize = 16.sp,
                    color = TertiaryColor.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }

            Column(Modifier.fillMaxWidth()) {
                Button(
                    onClick = { navController.navigate(Screens.SignUp.screen) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SecondaryColor,
                        contentColor = PrimaryColor
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 8.dp
                    )
                ) {
                    Text(
                        "Get Started",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(16.dp))

                OutlinedButton(
                    onClick = { navController.navigate(Screens.Login.screen) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = TertiaryColor
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        2.dp,
                        TertiaryColor.copy(alpha = 0.3f)
                    )
                ) {
                    Text(
                        "Log In",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(40.dp))
            }
        }
    }
}