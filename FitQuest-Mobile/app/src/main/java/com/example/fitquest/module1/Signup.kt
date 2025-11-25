package com.example.fitquest.module1

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.DatePickerField
import com.example.fitquest.helpers.convertMillisToDate
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.CardBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupScreen(navController: NavHostController){
    var firstname by remember { mutableStateOf ("") }
    var lastname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf( "") }
    var address by remember { mutableStateOf("") }
    var phonenumber by remember { mutableStateOf( "") }

    //Date of Birth
    var dob by remember { mutableStateOf("") }
    val role = "gym-goer"
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryColor)
            .padding(12.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ){

        Column(
            modifier = Modifier
                .width(480.dp)
                .padding(20.dp)
                .weight(1f),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally

        ){

            Text(
                text = "Create Account",
                color = TertiaryColor,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ){
                TextField(
                    value = firstname,
                    onValueChange = { firstname = it },
                    label = { Text("First Name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBackground),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CardBackground,
                        unfocusedContainerColor = CardBackground,
                        focusedIndicatorColor = SecondaryColor,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedLabelColor = SecondaryColor,
                        unfocusedLabelColor = TertiaryColor.copy(alpha = 0.7f),
                        focusedTextColor = TertiaryColor,
                        unfocusedTextColor = TertiaryColor
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                TextField(
                    value = lastname,
                    onValueChange = { lastname = it },
                    label = { Text("Last Name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBackground),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CardBackground,
                        unfocusedContainerColor = CardBackground,
                        focusedIndicatorColor = SecondaryColor,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedLabelColor = SecondaryColor,
                        unfocusedLabelColor = TertiaryColor.copy(alpha = 0.7f),
                        focusedTextColor = TertiaryColor,
                        unfocusedTextColor = TertiaryColor
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            TextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBackground),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedIndicatorColor = SecondaryColor,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedLabelColor = SecondaryColor,
                    unfocusedLabelColor = TertiaryColor.copy(alpha = 0.7f),
                    focusedTextColor = TertiaryColor,
                    unfocusedTextColor = TertiaryColor
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            TextField(
                value = phonenumber,
                onValueChange = { phonenumber = it },
                label = { Text("Phone Number") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBackground),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedIndicatorColor = SecondaryColor,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedLabelColor = SecondaryColor,
                    unfocusedLabelColor = TertiaryColor.copy(alpha = 0.7f),
                    focusedTextColor = TertiaryColor,
                    unfocusedTextColor = TertiaryColor
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            TextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Address") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBackground),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedIndicatorColor = SecondaryColor,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedLabelColor = SecondaryColor,
                    unfocusedLabelColor = TertiaryColor.copy(alpha = 0.7f),
                    focusedTextColor = TertiaryColor,
                    unfocusedTextColor = TertiaryColor
                )
            )

            Spacer(modifier = Modifier.height(15.dp))

            //Date of birth field here
            DatePickerField(
                label = "Date of Birth",
                selectedDate = dob,
                onDateSelected = { millis ->
                    dob = convertMillisToDate(millis)
                }
            )

            Spacer(modifier = Modifier.height(15.dp))

            TextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBackground),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CardBackground,
                    unfocusedContainerColor = CardBackground,
                    focusedIndicatorColor = SecondaryColor,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedLabelColor = SecondaryColor,
                    unfocusedLabelColor = TertiaryColor.copy(alpha = 0.7f),
                    focusedTextColor = TertiaryColor,
                    unfocusedTextColor = TertiaryColor
                )
            )

            Spacer(modifier = Modifier.height(15.dp))

            RadioButtonGenders(
                modifier = Modifier.padding(16.dp),
                gender = gender,
                onGenderSelected = { gender = it }
            )

            Spacer(modifier = Modifier.height(2.dp))

            //Signup button
            Button(
                onClick = {
                    val auth = FirebaseHelper.auth//get auth from firebase singleton
                    val database = FirebaseHelper.databaseReference//Firebase Realtime db reference gikan sa singleton file

                    // Basic validation
                    if (firstname.isEmpty() || lastname.isEmpty() || email.isEmpty() ||
                        password.isEmpty() || dob.isEmpty() || gender.isEmpty()) {
                        Toast.makeText(context, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
                    } else {
                        // 1. create Firebase Auth account
                        auth.createUserWithEmailAndPassword(email.trim(), password.trim())
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    val currentUser = auth.currentUser
                                    val uid = currentUser?.uid

                                    if (uid != null) {
                                        //2. user profile  creation and save to Realtime DB using UID as key
                                        val user = User(
                                            id = uid,
                                            firstname = firstname,
                                            lastname = lastname,
                                            email = email,
                                            password = password,
                                            dob = dob,
                                            gender = gender,
                                            role = role,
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
                    containerColor = SecondaryColor,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .fillMaxWidth()
                    .height(56.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 8.dp
                )
            ) {
                Text(
                    text = "Sign Up",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Log in",
                color = TertiaryColor,
                fontSize = 15.sp,
                modifier = Modifier
                    .clickable {
                        navController.navigate(Screens.Login.screen)
                    }
            )

        }//End of main Column layout

    }
}

///for genders
@Composable
fun RadioButtonGenders(
    gender: String,
    onGenderSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val radioOptions = listOf("Male", "Female", "Others")
    // Note that Modifier.selectableGroup() is essential to ensure correct accessibility behavior
    Row(
        modifier.selectableGroup()
    ) {
        radioOptions.forEach { text ->
            Row(
                Modifier
                    .width(100.dp)
                    .height(30.dp)
                    .selectable(
                        selected = (text == gender),
                        onClick = { onGenderSelected(text) },
                        role = Role.RadioButton
                    )
                    .padding(horizontal = 5.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically

            ) {
                RadioButton(
                    selected = (text == gender),
                    onClick = null ,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = SecondaryColor,
                        unselectedColor = SecondaryColor,
                    )
                )

                Text(
                    text = text,
                    color = SecondaryColor,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .padding(start = 4.dp)
                )

            }
        }
    }
}