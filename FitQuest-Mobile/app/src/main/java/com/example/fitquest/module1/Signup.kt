package com.example.fitquest.module1

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.convertMillisToDate
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SignupScreen(navController: NavHostController) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    val dateCreated = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
    val role = "gym-goer"
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = PrimaryColor
                ),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 24.dp, horizontal = 8.dp)
                ) {
                    Text(
                        text = "Create Account",
                        color = SecondaryColor,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Signup to get started",
                        color = SecondaryColor.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Form Fields
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SignupOutlinedTextField(
                    value = name,
                    onValueChange = {name = it},
                    label = "Name",

                )

                SignupOutlinedTextField(
                    value = email,
                    onValueChange = {email = it},
                    label = "Email Address",
                    keyboardType = KeyboardType.Email
                )

                // Date of Birth
                SignupDatePickerField(
                    label = "Date of Birth",
                    selectedDate = dob,
                    onDateSelected = { millis ->
                        dob = convertMillisToDate(millis)
                    }
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SecondaryColor,
                        unfocusedBorderColor =  SecondaryColor.copy(alpha = 0.3f),
                        focusedLabelColor = SecondaryColor,
                        unfocusedLabelColor = SecondaryColor.copy(alpha = 0.3f),
                        cursorColor = SecondaryColor,
                        focusedTextColor = SecondaryColor,
                        unfocusedTextColor = SecondaryColor.copy(alpha = 0.3f)
                    )
                )

                // Gender Selection

                    Text(
                        text = "Gender",
                        color = SecondaryColor.copy(alpha = 0.7f),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    RadioButtonGenders(
                        gender = gender,
                        onGenderSelected = { gender = it }
                    )

            }

            Spacer(modifier = Modifier.height(32.dp))

            // Sign Up Button
            Button(
                onClick = {
                    val auth = FirebaseHelper.auth
                    val database = FirebaseHelper.databaseReference

                    if (name.isEmpty() || email.isEmpty() ||
                        password.isEmpty() || dob.isEmpty() || gender.isEmpty()) {
                        Toast.makeText(context, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
                    } else if (!isUserAtLeast18(dob)) {
                        Toast.makeText(
                            context,
                            "You must be at least 18 years old to sign up.",
                            Toast.LENGTH_LONG
                        ).show()
                    }else {
                        auth.createUserWithEmailAndPassword(email.trim(), password.trim())
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    val currentUser = auth.currentUser
                                    val uid = currentUser?.uid

                                    if (uid != null) {
                                        val user = User(
                                            id = uid,
                                            name = name,
                                            email = email,
                                            password = password,
                                            dob = dob,
                                            gender = gender,
                                            role = role,
                                            userCreated = dateCreated,
                                        )
                                        userRegistration(database, auth, user, context, navController)
                                    }
                                } else {
                                    val errorMessage = task.exception?.message ?: "Registration failed."
                                    Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                                }
                            }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = TertiaryColor,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 8.dp
                )
            ) {
                Text(
                    text = "Sign Up",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Login Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already have an account? ",
                    color = SecondaryColor.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Log in",
                    color = SecondaryColor,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.clickable {
                        navController.navigate(Screens.Login.screen)
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}


@Composable
fun SignupOutlinedTextField(
    modifier: Modifier = Modifier.fillMaxWidth(),
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    focusedColor: Color = SecondaryColor,
    unfocusedColor: Color = SecondaryColor.copy(alpha = 0.3f)
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier,
        shape = shape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = focusedColor,
            unfocusedBorderColor = unfocusedColor,
            focusedLabelColor = focusedColor,
            unfocusedLabelColor = unfocusedColor.copy(alpha = 0.6f),
            cursorColor = focusedColor,
            focusedTextColor = focusedColor,
            unfocusedTextColor = unfocusedColor
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupDatePickerField(
    label: String = "",
    selectedDate: String,
    onDateSelected: (Long) -> Unit,
    focusedColor: Color = SecondaryColor,
    unfocusedColor: Color = SecondaryColor.copy(alpha = 0.3f)
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    OutlinedTextField(
        value = selectedDate,
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        trailingIcon = {
            IconButton(onClick = { showDatePicker = !showDatePicker })
            {
                Icon(Icons.Default.DateRange, contentDescription = "Select date")
            }
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = focusedColor,
            unfocusedBorderColor = unfocusedColor,
            focusedLabelColor = focusedColor,
            unfocusedLabelColor = unfocusedColor.copy(alpha = 0.6f),
            cursorColor = focusedColor,
            focusedTextColor = focusedColor,
            unfocusedTextColor = unfocusedColor
        )
    )

    if (showDatePicker) {
        Popup(
            alignment = Alignment.Center,
            onDismissRequest = { showDatePicker = false }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .shadow(4.dp, RoundedCornerShape(8.dp))
                    .background(PrimaryColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DatePicker(
                        state = datePickerState,
                        showModeToggle = false,
                        colors = DatePickerDefaults.colors(
                            titleContentColor = SecondaryColor,
                            headlineContentColor = SecondaryColor,
                            selectedDayContainerColor = TertiaryColor,
                            selectedDayContentColor = Color.White,
                            todayDateBorderColor = SecondaryColor,
                            todayContentColor = SecondaryColor,
                            dayContentColor = SecondaryColor,
                            weekdayContentColor = SecondaryColor.copy(alpha = 0.7f),
                            yearContentColor = SecondaryColor,
                            selectedYearContentColor = Color.White,
                            selectedYearContainerColor = TertiaryColor,
                            navigationContentColor = SecondaryColor,
                            dividerColor = SecondaryColor.copy(alpha = 0.2f)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            showDatePicker = false
                            datePickerState.selectedDateMillis?.let { onDateSelected(it) }
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("OK")
                    }
                }
            }
        }
    }
}

///for genders
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RadioButtonGenders(
    gender: String,
    onGenderSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val radioOptions = listOf("Male", "Female", "Others")

    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        radioOptions.forEach { text ->
            GenderOption(
                text = text,
                selected = text == gender,
                onClick = { onGenderSelected(text) }
            )
        }
    }
}

@Composable
private fun GenderOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedColor by animateColorAsState(
        targetValue = if (selected) SecondaryColor else SecondaryColor.copy(alpha = 0.6f),
        label = "color"
    )

    val animatedBorderWidth by animateDpAsState(
        targetValue = if (selected) 2.dp else 1.dp,
        label = "border"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            ),
        color = if (selected) SecondaryColor.copy(alpha = 0.12f) else Color.Transparent,
        border = BorderStroke(animatedBorderWidth, animatedColor),
        shape = RoundedCornerShape(22.dp)
    ) {
        Text(
            text = text,
            color = animatedColor,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .animateContentSize()
        )
    }
}
//nice of google to have a modular function to check for age
@RequiresApi(Build.VERSION_CODES.O)
fun isUserAtLeast18(dobString: String): Boolean {
    return try {
        val dob = LocalDate.parse(dobString, DateTimeFormatter.ISO_DATE)
        val today = LocalDate.now()
        val age = Period.between(dob, today).years
        age >= 18
    } catch (e: Exception) {
        false
    }
}

