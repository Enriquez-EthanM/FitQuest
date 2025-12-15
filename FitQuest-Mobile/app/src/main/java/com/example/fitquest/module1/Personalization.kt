package com.example.fitquest.module1

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.Base64Image
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.helpers.ImagePermissionHandler
import com.example.fitquest.helpers.ImageUtils
import com.example.fitquest.module1.Components.LogoutButton
import com.example.fitquest.module1.Components.PersonalInfoCard
import com.example.fitquest.module1.Components.ProfileHeader
import com.example.fitquest.module1.Components.ProfileStatsCard
import com.example.fitquest.module1.Components.QuickActionsCard
import com.example.fitquest.module3.WorkoutStreakManager
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.viewmodels.UserViewModel
import kotlinx.coroutines.launch

@Composable
fun Personalization(navController: NavHostController) {
    val viewModel: UserViewModel = viewModel()
    val userProfile by viewModel.userProfile
    val context = LocalContext.current

    var isEditMode by remember { mutableStateOf(false) }
    var currentStreak by remember { mutableStateOf(0) }
    
    LaunchedEffect(Unit) {
        currentStreak = WorkoutStreakManager.getCurrentStreak(context)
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
            if (isEditMode) {
                EditProfileScreen(
                    userProfile = userProfile,
                    onCancel = { isEditMode = false },
                    onSave = { updatedUser, newPasswordValue ->
                        viewModel.editUserProfile(
                            database = FirebaseHelper.databaseReference,
                            user = updatedUser,
                            newPassword = newPasswordValue, // pass separately
                            context = context,
                            onEditComplete = { isEditMode = false }
                        )
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PrimaryColor)
                        .padding(innerPadding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        ProfileHeader(
                            user = userProfile,
                            onEditClick = { isEditMode = true }
                        )
                    }

                    item {
                        ProfileStatsCard(
                            workoutStreak = currentStreak,
                            user = userProfile
                        )
                    }

                    item {
                        PersonalInfoCard(user = userProfile)
                    }

                    item {
                        QuickActionsCard(
                            navController = navController,
                            user = userProfile
                        )
                    }

                    item {
                        LogoutButton(navController = navController,viewModel)
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun EditProfileScreen(
    userProfile: User?,
    onCancel: () -> Unit,
    onSave: (User, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasImagePermission by remember { mutableStateOf(false) }
    var requestPermission by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf(userProfile?.name ?: "") }
    var newPassword by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf(userProfile?.email ?: "") }
    var newImage by remember { mutableStateOf("") }
    var newGender by remember { mutableStateOf(userProfile?.gender)}


    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            context.contentResolver.openInputStream(selectedUri)?.use { inputStream ->
                val bitmap = BitmapFactory.decodeStream(inputStream)
                newImage = ImageUtils.bitmapToBase64(bitmap)
            }
        }
    }

    LaunchedEffect(Unit) {
        requestPermission = true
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PrimaryColor)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Edit Profile",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        // Profile Image
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .border(3.dp, SecondaryColor, CircleShape)
                .padding(3.dp)
        ) {
            Base64Image(
                base64String = if (newImage.isNotEmpty()) newImage else userProfile?.profileImageBase64,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )

            if (hasImagePermission) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Change\nPhoto",
                        color = Color.White,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Form Fields
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CustomOutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = "First Name",
                leadingIcon = {
                    Icon(Icons.Default.Person, null, tint = SecondaryColor)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth()
            )

            CustomOutlinedTextField(
                value = newEmail,
                onValueChange = { newEmail = it },
                label = "Email",
                leadingIcon = {
                    Icon(Icons.Default.Email, null, tint = SecondaryColor)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            CustomOutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = "New Password (optional)",
                leadingIcon = {
                    Icon(Icons.Default.Lock, null, tint = SecondaryColor)
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Gender",
                color = TertiaryColor.copy(alpha = 0.8f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            RadioButtonGenders(
                gender = newGender ?: "",
                onGenderSelected = { newGender = it }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CardBackground),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    val updatedUser = User(
                        id = userProfile?.id,
                        name = newName.ifBlank { userProfile?.name ?: "" },
                        email = newEmail.ifBlank { userProfile?.email ?: "" },
                        profileImageBase64 = newImage.ifBlank { userProfile?.profileImageBase64 },
                        dob = userProfile?.dob,
                        gender = newGender ?: userProfile?.gender       ,
                        role = userProfile?.role
                    )
                    onSave(updatedUser, newPassword)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

