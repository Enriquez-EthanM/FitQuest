package com.example.fitquest.module1.Components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.Base64Image
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.helpers.ImagePermissionHandler
import com.example.fitquest.helpers.ImageUtils
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.DarkSurface
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.viewmodels.UserViewModel

@Composable
fun ProfileHeader(
    user: User?,
    onEditClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile image with gradient border
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(SecondaryColor, Color(0xFF00E676))
                        ),
                        shape = CircleShape
                    )
                    .padding(4.dp)
            ) {
                Base64Image(
                    base64String = user?.profileImageBase64,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(DarkSurface)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Name
            Text(
                text = user?.name?.takeIf { !it.isNullOrBlank() } ?: "User Name",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Email
            Text(
                text = user?.email ?: "No email",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Edit Profile Button
            Button(
                onClick = onEditClick,
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit Profile", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun ProfileStatsCard(
    workoutStreak: Int,
    user: User?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Quick Stats",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    icon = Icons.Filled.FitnessCenter,
                    value = "$workoutStreak",
                    label = "Day Streak",
                    color = SecondaryColor
                )
                StatItem(
                    icon = Icons.Filled.TrackChanges,
                    value = "0",
                    label = "Active Goals",
                    color = Color(0xFF00E676)
                )
                StatItem(
                    icon = Icons.Filled.Group,
                    value = "${user?.buddies?.size ?: 0}",
                    label = "Buddies",
                    color = Color(0xFFFFC107)
                )
            }
        }
    }
}

@Composable
fun StatItem(
    icon: ImageVector,
    value: String,
    label: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun PersonalInfoCard(user: User?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Personal Information",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            InfoRow(
                icon = Icons.Filled.Email,
                label = "Email",
                value = user?.email ?: "Not set"
            )

            Spacer(modifier = Modifier.height(12.dp))

            InfoRow(
                icon = Icons.Filled.CalendarToday,
                label = "Date of Birth",
                value = user?.dob ?: "Not set"
            )

            Spacer(modifier = Modifier.height(12.dp))

            InfoRow(
                icon = Icons.Filled.Person,
                label = "Gender",
                value = user?.gender ?: "Not set"
            )

            Spacer(modifier = Modifier.height(12.dp))

            InfoRow(
                icon = Icons.Filled.FitnessCenter,
                label = "Weight",
                value = if (user?.weight != null && user.weight > 0) "${user.weight} kg" else "Not set"
            )

            Spacer(modifier = Modifier.height(12.dp))

            InfoRow(
                icon = Icons.Filled.Person,
                label = "Height",
                value = if (user?.height != null && user.height > 0) "${user.height} cm" else "Not set"
            )
        }
    }
}

@Composable
fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = SecondaryColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
            Text(
                text = value,
                fontSize = 14.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun QuickActionsCard(
    navController: NavHostController,
    user: User?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Quick Actions",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            ActionButton(
                icon = Icons.Filled.TrackChanges,
                text = "My Goals",
                onClick = { navController.navigate(Screens.SmartGoals.screen) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            ActionButton(
                icon = Icons.Filled.FitnessCenter,
                text = "Workout History",
                onClick = { navController.navigate(Screens.Progress.screen) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            ActionButton(
                icon = Icons.Filled.Group,
                text = "My Buddies",
                onClick = { navController.navigate(Screens.Buddies.screen) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            ActionButton(
                icon = Icons.Filled.TrendingUp,
                text = "Achievements",
                onClick = { /* Navigate to achievements */ }
            )
        }
    }
}

@Composable
fun ActionButton(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSurface.copy(alpha = 0.5f))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = SecondaryColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = "Go",
            tint = Color.White.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun LogoutButton(navController: NavHostController, viewModel: UserViewModel) {
    Button(
        onClick = {
            FirebaseHelper.auth.signOut()
            viewModel.clearUserData()
            navController.navigate(Screens.Login.screen) {
                popUpTo(0)
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3B30)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.PowerSettingsNew,
            contentDescription = "Logout",
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Logout", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun EditProfileScreen(
    userProfile: User?,
    onCancel: () -> Unit,
    onSave: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasImagePermission by remember { mutableStateOf(false) }
    var requestPermission by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf(userProfile?.name ?: "") }
    var newPassword by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf(userProfile?.email ?: "") }
    var newImage by remember { mutableStateOf("") }
    var newDob by remember { mutableStateOf(userProfile?.dob ?: "") }
    var newGender by remember { mutableStateOf(userProfile?.gender ?: "") }
    var newWeight by remember { mutableStateOf(userProfile?.weight?.toString() ?: "") }
    var newHeight by remember { mutableStateOf(userProfile?.height?.toString() ?: "") }
    var genderDropdownExpanded by remember { mutableStateOf(false) }
    val genderOptions = listOf("Male", "Female", "Other", "Prefer not to say")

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

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PrimaryColor)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Edit Profile",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }

        item {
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
        }

        item {
            // Account Section
            Text(
                text = "Account Information",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = SecondaryColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        item {
            // Form Fields - Account
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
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
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            // Personal Information Section
            Text(
                text = "Personal Information",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = SecondaryColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        item {
            // Form Fields - Personal
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                CustomOutlinedTextField(
                    value = newDob,
                    onValueChange = { newDob = it },
                    label = "Date of Birth (DD/MM/YYYY)",
                    leadingIcon = {
                        Icon(Icons.Default.CalendarToday, null, tint = SecondaryColor)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.fillMaxWidth()
                )

                // Gender Dropdown
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { genderDropdownExpanded = true }
                    ) {
                        CustomOutlinedTextField(
                            value = newGender,
                            onValueChange = { },
                            label = "Gender",
                            leadingIcon = {
                                Icon(Icons.Default.Person, null, tint = SecondaryColor)
                            },
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    DropdownMenu(
                        expanded = genderDropdownExpanded,
                        onDismissRequest = { genderDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        genderOptions.forEach { gender ->
                            DropdownMenuItem(
                                text = { Text(gender, color = Color.White) },
                                onClick = {
                                    newGender = gender
                                    genderDropdownExpanded = false
                                },
                                modifier = Modifier.background(DarkSurface)
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            // Physical Metrics Section
            Text(
                text = "Physical Metrics",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = SecondaryColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        item {
            // Weight and Height
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CustomOutlinedTextField(
                    value = newWeight,
                    onValueChange = { newWeight = it },
                    label = "Weight (kg)",
                    leadingIcon = {
                        Icon(Icons.Default.FitnessCenter, null, tint = SecondaryColor)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )

                CustomOutlinedTextField(
                    value = newHeight,
                    onValueChange = { newHeight = it },
                    label = "Height (cm)",
                    leadingIcon = {
                        Icon(Icons.Default.Person, null, tint = SecondaryColor)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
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
                            password = newPassword.ifBlank { userProfile?.password },
                            profileImageBase64 = newImage.ifBlank { userProfile?.profileImageBase64 },
                            dob = newDob.ifBlank { userProfile?.dob ?: "" },
                            gender = newGender.ifBlank { userProfile?.gender ?: "" },
                            weight = newWeight.toIntOrNull() ?: userProfile?.weight ?: 0,
                            height = newHeight.toIntOrNull() ?: userProfile?.height ?: 0,
                            role = userProfile?.role
                        )
                        onSave(updatedUser)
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

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
