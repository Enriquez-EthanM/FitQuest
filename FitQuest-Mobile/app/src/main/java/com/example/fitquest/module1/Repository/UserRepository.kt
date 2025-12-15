package com.example.fitquest.module1.Repository

import android.content.Context
import android.widget.Toast
import androidx.navigation.NavHostController
import com.example.fitquest.Screens
import com.example.fitquest.dataclass.User
import com.example.fitquest.viewmodels.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference

fun userRegistration(
    database: DatabaseReference,
    auth: FirebaseAuth,
    user: User,
    context: Context,
    navController: NavHostController
){
    user.id?.let {
        database.child("users").child(it).setValue(user)
        .addOnCompleteListener { dbTask ->
            if (dbTask.isSuccessful) {
                Toast.makeText(context, "Registration Successful", Toast.LENGTH_SHORT).show()
                navController.navigate(Screens.Login.screen)
            } else {
                auth.currentUser?.delete()
                Toast.makeText(context, "Failed to save user data", Toast.LENGTH_SHORT).show()
            }
        }
    }
}


fun userLogin(
    auth: FirebaseAuth,
    database: DatabaseReference,
    email: String,
    password: String,
    context: Context,
    navController: NavHostController,
    userViewModel: UserViewModel
){
    auth.signInWithEmailAndPassword(email.trim(), password.trim())
        .addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val currentUser = auth.currentUser
                currentUser?.uid?.let { uid ->
                    database.child("users").child(uid).get()
                        .addOnSuccessListener { snapshot ->
                            val user = snapshot.getValue(User::class.java)
                            if (user != null) {
                                userViewModel.updateUser(user)
                                navController.navigate(Screens.Home.screen) {
                                    popUpTo(0)
                                }
                                Toast.makeText(context, "Login Successful", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Failed to retrieve user data", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Error retrieving user data", Toast.LENGTH_SHORT).show()
                        }
                }
            } else {
                val errorMessage = task.exception?.message ?: "Login failed"
                Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
            }
        }
}


