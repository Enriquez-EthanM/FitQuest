package com.example.fitquest.userauth

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import com.example.fitquest.ui.theme.TertiaryColor


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavHostController/*, refreshUserProfile: () -> Unit*/) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimaryColor)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {


        TextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(40.dp))
                .background(Color.White),
            colors = TextFieldDefaults.textFieldColors(
                focusedIndicatorColor = SecondaryColor,
                unfocusedIndicatorColor = SecondaryColor,
                focusedLabelColor = SecondaryColor,
                unfocusedLabelColor = SecondaryColor
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(40.dp))
                .background(Color.White),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            colors = TextFieldDefaults.textFieldColors(
                focusedIndicatorColor = SecondaryColor,
                unfocusedIndicatorColor = SecondaryColor,
                focusedLabelColor = SecondaryColor,
                unfocusedLabelColor = SecondaryColor
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        //Login Button
        Button(
            onClick = {
                val auth = FirebaseHelper.auth
                val trimmedEmail = email.trim()
                val trimmedPassword = password.trim()

                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                } else {
                    auth.signInWithEmailAndPassword(trimmedEmail, trimmedPassword)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val currentUser = auth.currentUser
                                Log.d(
                                    "LoginDebug",
                                    "User logged in: ${currentUser?.uid}"
                                ) // <-- Here
                                currentUser?.uid?.let { uid ->
                                    // Debugging the process of fetching the user profile
                                    Log.d("LoginDebug", "Fetching user profile for UID: $uid")
                                    FirebaseHelper.databaseReference
                                        .child("users")
                                        .child(uid)
                                        .get()
                                        .addOnSuccessListener { snapshot ->
                                            Log.d("LoginDebug", "Raw snapshot: ${snapshot.value}")
                                            val user = snapshot.getValue(User::class.java)
                                            Log.d("LoginDebug", "Parsed user profile: $user")
                                        }
                                        .addOnFailureListener { error ->
                                            Log.e(
                                                "LoginDebug",
                                                "Failed to fetch user profile",
                                                error
                                            )
                                        }
                                }
                                navController.navigate(Screens.Home.screen)
                                Toast.makeText(context, "Login Successful", Toast.LENGTH_SHORT)
                                    .show()
                            } else {
                                val exception = task.exception
                                val errorMessage = exception?.message ?: "An error occurred"
                                Toast.makeText(
                                    context,
                                    "Login Failed. $errorMessage",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                }
            },

            colors = ButtonDefaults.buttonColors(
                containerColor = TertiaryColor,
                contentColor = Color.White
            ),
            modifier = Modifier
                .clip(RoundedCornerShape(600.dp))
                .fillMaxWidth()
        ) {
            Text(
                text = "Login",
                color = SecondaryColor
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        //Signup Link
        TextButton(onClick = {
            navController.navigate(Screens.SignUp.screen)
        }) {
            Text("Don't have an account? Sign up", color = SecondaryColor )
        }

        /*TextButton(onClick = {
            val credentialManager = CredentialManager.create(context)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setServerClientId(context.getString(R.string.default_web_client_id))
                .setFilterByAuthorizedAccounts(false) // or true, depending on your UX
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            lifecycleOwner.lifecycleScope.launch {
                try {
                    val result = credentialManager.getCredential(
                        request = request,
                        context = context
                    )

                    val credential = result.credential
                    handleSignIn(credential)

                } catch (e: Exception) {
                    Log.e("GoogleSignIn", "Error getting credential", e)
                }
            }
        }) {
            Text("Sign in with Google", color = SKyberYellow)
        }*/

    }
}





@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    val navController = rememberNavController()
    LoginScreen(navController = navController)
}

