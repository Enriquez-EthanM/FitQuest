package com.example.fitquest.module1

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.Base64Image
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.ImagePermissionHandler
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import kotlinx.coroutines.launch

@Composable
fun Personalization(navController: NavHostController, user: User?) {
    var isEditMode = false
    var hasImagePermission by remember { mutableStateOf(false) }
    var requestPermission by remember { mutableStateOf(false) }

    LaunchedEffect(isEditMode) {
        if (isEditMode) requestPermission = true
    }

    if (requestPermission) {
        ImagePermissionHandler(
            onPermissionGranted = {
                hasImagePermission = true
                requestPermission = false
            },
            onPermissionDenied = {
                hasImagePermission = false
                requestPermission = false
            }
        )
    }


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
            bottomBar = {
                BottomNavBar(navController = navController)
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PrimaryColor)
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    if (isEditMode) {
                        Spacer(modifier = Modifier.height(32.dp))
                        Box(  // Profile Image
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Base64Image(
                                base64String = user?.profileImageBase64,
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Color.White, CircleShape)
                            )
                        }

                        if (isEditMode && hasImagePermission) {
                            // Show image picker trigger, for example:
                            Button(onClick = { /* launch image picker */ }) {
                                Text("Change Profile Image")
                            }
                        }

                    } else {
                        Spacer(modifier = Modifier.height(32.dp))
                        Box(  // Profile Image
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Base64Image(
                                base64String = user?.profileImageBase64,
                                modifier = Modifier
                                    .size(120.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Color.White, CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Name
                        Text(
                            text = "${user?.firstname} ${user?.lastname}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = TertiaryColor
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Action Buttons (Edit & Logout)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    isEditMode = true
                                },
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(Color.DarkGray, shape = RoundedCornerShape(16.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Profile",
                                    tint = PrimaryColor,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    FirebaseHelper.auth.signOut()
                                    navController.navigate(Screens.Login.screen) {
                                        popUpTo(0) // Clear back stack
                                    }
                                },
                                modifier = Modifier
                                    .size(60.dp)
                                    .background(Color.DarkGray, shape = RoundedCornerShape(16.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PowerSettingsNew,
                                    contentDescription = "Logout",
                                    tint = PrimaryColor,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // User Details
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                        ) {
                            HorizontalDivider(color = Color.Gray)

                            Text(
                                text = "Email",
                                fontSize = 14.sp,
                                color = TertiaryColor,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                            Text(
                                text = user?.email ?: "N/A",
                                fontSize = 16.sp,
                                fontStyle = FontStyle.Italic,
                                color = TertiaryColor,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            HorizontalDivider(color = Color.Gray)

                            Text(
                                text = "Workout Approach",
                                fontSize = 14.sp,
                                color = TertiaryColor,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                            Text(
                                text = "Coach - Client System",
                                fontSize = 16.sp,
                                fontStyle = FontStyle.Italic,
                                color = TertiaryColor,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            HorizontalDivider(color = Color.Gray)
                        }

                        Spacer(modifier = Modifier.height(64.dp))
                    }
                }
            }
        }
    }
}