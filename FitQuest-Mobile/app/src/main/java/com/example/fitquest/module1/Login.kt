package com.example.fitquest.module1

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.fitquest.FirebaseHelper
import com.example.fitquest.R
import com.example.fitquest.Screens
import com.example.fitquest.helpers.FqPrimaryButton
import com.example.fitquest.helpers.FqTextField
import com.example.fitquest.module1.Repository.userLogin
import com.example.fitquest.ui.theme.AccentColor
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.TertiaryColor
import com.example.fitquest.ui.theme.TextSecondary
import com.example.fitquest.ui.theme.White
import com.example.fitquest.ui.theme.jakartaFont
import com.example.fitquest.viewmodels.UserViewModel

/** Logo mark and app name, shared by the login and sign-up screens. */
@Composable
fun FitQuestBrandRow() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(id = R.drawable.fitquest_logo_mark),
            contentDescription = null,
            modifier = Modifier
                .width(72.dp)
                .height(54.dp)
                .offset(y = (-8).dp),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.width(12.dp))
        Text("FitQuest", fontFamily = jakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = White)
    }
}

@Composable
fun LoginScreen(navController: NavHostController, user: UserViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordHidden by remember { mutableStateOf(true) }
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
        Spacer(Modifier.height(16.dp))
        FitQuestBrandRow()

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Welcome back", fontFamily = jakartaFont, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, color = TertiaryColor)
            Text("Log in to keep your streak going.", fontFamily = jakartaFont, fontSize = 15.sp, color = TextSecondary)
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            FqTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                placeholder = "you@example.com",
                leadingIcon = Icons.Filled.Email,
                keyboardType = KeyboardType.Email
            )
            FqTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                placeholder = "Your password",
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
            Text(
                "Forgot password?",
                fontFamily = jakartaFont,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = AccentColor,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable { navController.navigate(Screens.ForgotPassword.screen) }
                    .padding(vertical = 12.dp, horizontal = 4.dp)
            )
        }

        FqPrimaryButton(
            text = "Log in",
            onClick = {
                val trimmedEmail = email.trim()
                val trimmedPassword = password.trim()
                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(context, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                } else {
                    userLogin(
                        FirebaseHelper.auth,
                        FirebaseHelper.databaseReference,
                        trimmedEmail,
                        trimmedPassword,
                        context,
                        navController,
                        user
                    )
                }
            }
        )

        Spacer(Modifier.weight(1f, fill = false))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("New to FitQuest? ", fontFamily = jakartaFont, fontSize = 15.sp, color = TextSecondary)
            Text(
                "Create an account",
                fontFamily = jakartaFont,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = AccentColor,
                modifier = Modifier
                    .clickable { navController.navigate(Screens.SignUp.screen) }
                    .padding(vertical = 12.dp)
            )
        }
    }
}
