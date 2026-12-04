package com.example.fitquest.module1

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CalendarLocale
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.FqPrimaryButton
import com.example.fitquest.helpers.FqTextField
import com.example.fitquest.helpers.convertMillisToDate
import com.example.fitquest.module1.Repository.userRegistration
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.CardBackground
import com.example.fitquest.ui.theme.DividerColor
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.jakartaFont
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Locale


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SignupScreen(navController: NavHostController) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordHidden by remember { mutableStateOf(true) }
    var gender by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    val dateCreated = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
    val role = "gym-goer"
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryColor)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        FitQuestBrandRow()

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Create your account", fontFamily = jakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, color = TertiaryColor)
            Text("Track workouts, earn XP and climb the leaderboard.", fontFamily = jakartaFont, fontSize = 15.sp, color = TextSecondary)
        }

        // Form fields
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FqTextField(
                value = name,
                onValueChange = { name = it },
                label = "Name",
                placeholder = "Your full name",
                leadingIcon = Icons.Filled.Person
            )
            FqTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                placeholder = "you@example.com",
                leadingIcon = Icons.Filled.Email,
                keyboardType = KeyboardType.Email
            )
            SignupDatePickerField(
                label = "Date of birth",
                selectedDate = dob,
                onDateSelected = { millis -> dob = convertMillisToDate(millis) }
            )
            FqTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                placeholder = "At least 6 characters",
                leadingIcon = Icons.Filled.Lock,
                keyboardType = KeyboardType.Password,
                visualTransformation = if (passwordHidden) PasswordVisualTransformation() else VisualTransformation.None,
                trailing = {
                    IconButton(onClick = { passwordHidden = !passwordHidden }) {
                        Icon(
                            imageVector = if (passwordHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = if (passwordHidden) "Show password" else "Hide password",
                            tint = TextSecondary
                        )
                    }
                }
            )

            // Gender selection
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Gender",
                    fontFamily = jakartaFont,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                RadioButtonGenders(
                    gender = gender,
                    onGenderSelected = { gender = it }
                )
            }
        }

        FqPrimaryButton(
            text = "Create account",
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
                } else {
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
            }
        )

        // Login link
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Already have an account? ", fontFamily = jakartaFont, fontSize = 15.sp, color = TextSecondary)
            Text(
                "Log in",
                fontFamily = jakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = AccentColor,
                modifier = Modifier
                    .clickable { navController.navigate(Screens.Login.screen) }
                    .padding(vertical = 12.dp)
            )
        }
    }
}


/** Read-only date field in the same filled style as FqTextField. Opens a date picker. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupDatePickerField(
    label: String = "",
    selectedDate: String,
    onDateSelected: (Long) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = remember {
        DatePickerState(locale = CalendarLocale(Locale("en", "PH").toString()))
    }

    val datePickerColors = DatePickerDefaults.colors(
        containerColor = CardBackground,
        titleContentColor = TextSecondary,
        headlineContentColor = TertiaryColor,
        selectedDayContainerColor = SecondaryColor,
        selectedDayContentColor = Color.White,
        todayDateBorderColor = AccentColor,
        todayContentColor = AccentColor,
        dayContentColor = TertiaryColor,
        weekdayContentColor = TextSecondary,
        yearContentColor = TertiaryColor,
        selectedYearContentColor = Color.White,
        selectedYearContainerColor = SecondaryColor,
        navigationContentColor = TertiaryColor,
        dividerColor = DividerColor
    )

    // Same look as FqTextField; the whole field opens the picker
    FqTextField(
        value = selectedDate,
        onValueChange = {},
        label = label,
        placeholder = "Pick a date",
        readOnly = true,
        trailing = {
            IconButton(onClick = { showDatePicker = true }) {
                Icon(Icons.Default.DateRange, contentDescription = "Select date", tint = TextSecondary)
            }
        },
        modifier = Modifier.clickable { showDatePicker = true }
    )

    if (showDatePicker) {
        Dialog(onDismissRequest = { showDatePicker = false }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = CardBackground,
                shadowElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DatePicker(
                        state = datePickerState,
                        showModeToggle = false,
                        colors = datePickerColors
                    )
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(onClick = { showDatePicker = false }) {
                            Text("Cancel", fontFamily = jakartaFont, color = TextSecondary, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(
                            onClick = {
                                showDatePicker = false
                                datePickerState.selectedDateMillis?.let { onDateSelected(it) }
                            }
                        ) {
                            Text("OK", fontFamily = jakartaFont, color = AccentColor, fontWeight = FontWeight.Bold)
                        }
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
        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
    val containerColor by animateColorAsState(
        targetValue = if (selected) SecondaryColor else CardBackground,
        label = "container"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) Color.White else TextSecondary,
        label = "text"
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            ),
        color = containerColor,
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontFamily = jakartaFont,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 12.dp)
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
