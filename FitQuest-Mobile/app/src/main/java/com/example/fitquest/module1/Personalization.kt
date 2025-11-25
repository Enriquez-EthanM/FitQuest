package com.example.fitquest.module1

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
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
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.Base64Image
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.helpers.CustomOutlinedTextField
import com.example.fitquest.helpers.ImagePermissionHandler
import com.example.fitquest.helpers.ImageUtils
import com.example.fitquest.navigation.drawer.DrawerContent
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.DarkSurface
import com.example.fitquest.viewmodels.UserViewModel
import kotlinx.coroutines.launch

@Composable
fun Personalization(navController: NavHostController) {
    val viewModel: UserViewModel = viewModel()
    val userProfile by viewModel.userProfile
    val context = LocalContext.current

    var isEditMode by remember { mutableStateOf(false) }
    var hasImagePermission by remember { mutableStateOf(false) }
    var requestPermission by remember { mutableStateOf(false) }
    var newFirstname by remember { mutableStateOf("") }
    var newLastName by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var newImage by remember { mutableStateOf("") }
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

    LaunchedEffect(isEditMode) {
        if (isEditMode) {
            requestPermission = true
            newFirstname = userProfile?.firstname ?: ""
            newLastName = userProfile?.lastname ?: ""
            newEmail = userProfile?.email ?: ""
        }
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
                    AnimatedVisibility(
                        visible = isEditMode,
                        enter = fadeIn(tween(300)) + slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = tween(300)
                        ),
                        exit = fadeOut(tween(300)) + slideOutVertically(
                            targetOffsetY = { it },
                            animationSpec = tween(300)
                        )
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                //.background(Color.DarkGray.copy(alpha = 0.1f))
                                .padding(24.dp)
                        ) {
                            // image section
                            Box(
                                modifier = Modifier
                                    .size(140.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, SecondaryColor, CircleShape)
                                    .padding(3.dp)
                            ) {
                                Base64Image(
                                    base64String = userProfile?.profileImageBase64,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )

                                if (isEditMode && hasImagePermission) {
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
                                            fontSize = 14.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // Form fiedls
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CustomOutlinedTextField(
                                    value = newFirstname,
                                    onValueChange = { newFirstname = it },
                                    label = "First Name",
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Person,
                                            null,
                                            tint = SecondaryColor
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                CustomOutlinedTextField(
                                    value = newLastName,
                                    onValueChange = { newLastName = it },
                                    label = "Last Name",
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Person,
                                            null,
                                            tint = SecondaryColor
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                CustomOutlinedTextField(
                                    value = newEmail,
                                    onValueChange = { newEmail = it },
                                    label = "Email",
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Email,
                                            null,
                                            tint = SecondaryColor
                                        )
                                    },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                CustomOutlinedTextField(
                                    value = newPassword,
                                    onValueChange = { newPassword = it },
                                    label = "New Password",
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Lock,
                                            null,
                                            tint = SecondaryColor
                                        )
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

                            // save and cancel buttons
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        isEditMode = false
                                        newFirstname = ""
                                        newLastName = ""
                                        newEmail = ""
                                        newPassword = ""
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CardBackground
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 2.dp
                                    )
                                ) {
                                    Text("Cancel", fontSize = 16.sp, color = TertiaryColor, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        val updatedUser = User(
                                            id = userProfile?.id,
                                            firstname = newFirstname.ifBlank {
                                                userProfile?.firstname ?: ""
                                            },
                                            lastname = newLastName.ifBlank {
                                                userProfile?.lastname ?: ""
                                            },
                                            email = newEmail.ifBlank { userProfile?.email ?: "" },
                                            password = newPassword.ifBlank { userProfile?.password },
                                            profileImageBase64 = newImage.ifBlank { userProfile?.profileImageBase64 },
                                            dob = userProfile?.dob,
                                            gender = userProfile?.gender,
                                            role = userProfile?.role
                                        )
                                        viewModel.editUserProfile(
                                            database = FirebaseHelper.databaseReference,
                                            user = updatedUser,
                                            context = context,
                                            onEditComplete = { isEditMode = false }
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SecondaryColor
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 4.dp,
                                        pressedElevation = 8.dp
                                    )
                                ) {
                                    Text("Save", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = !isEditMode,
                        enter = fadeIn(tween(300)) + slideInVertically(
                            initialOffsetY = { -it },
                            animationSpec = tween(300)
                        ),
                        exit = fadeOut(tween(300)) + slideOutVertically(
                            targetOffsetY = { -it },
                            animationSpec = tween(300)
                        )
                    ) {
                        // user Details conentn
                        Column(
                            modifier = Modifier
                                .padding(top = 18.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(  // Profile Image
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Base64Image(
                                    base64String = userProfile?.profileImageBase64,
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(CircleShape)
                                        .border(3.dp, SecondaryColor, CircleShape)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            // firstn ame and lastname
                            Text(
                                text = "${userProfile?.firstname} ${userProfile?.lastname}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = TertiaryColor
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // edity and logout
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
                                        .background(
                                            SecondaryColor,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Profile",
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        FirebaseHelper.auth.signOut()
                                        navController.navigate(Screens.Login.screen) {
                                            popUpTo(0) // clear backstack
                                        }
                                    },
                                    modifier = Modifier
                                        .size(60.dp)
                                        .background(
                                            CardBackground,
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PowerSettingsNew,
                                        contentDescription = "Logout",
                                        tint = TertiaryColor,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            // more details
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp)
                            ) {
                                HorizontalDivider(color = CardBackground, thickness = 1.dp)

                                Text(
                                    text = "Email",
                                    fontSize = 14.sp,
                                    color = TertiaryColor,
                                    modifier = Modifier.padding(top = 12.dp)
                                )
                                Text(
                                    text = userProfile?.email ?: "N/A",
                                    fontSize = 16.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = TertiaryColor,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                HorizontalDivider(color = CardBackground, thickness = 1.dp)

                                Text(
                                    text = "Date of Birth",
                                    fontSize = 14.sp,
                                    color = TertiaryColor,
                                    modifier = Modifier.padding(top = 12.dp)
                                )
                                Text(
                                    text = userProfile?.dob ?: "N/A",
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
}
