package com.example.fitquest.Navigation

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.fitquest.CustomTopBar
import com.example.fitquest.Screens
import com.example.fitquest.ui.theme.PrimaryColor


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun Home(navController: NavHostController){

    Scaffold(
        topBar = {
            CustomTopBar(
                title = "Home",
                navController = navController,
                showBackButton = false,
            )
        }
    ){ innerPadding ->
       Column(
           modifier = Modifier
           .background(PrimaryColor)
           .fillMaxSize(),
           verticalArrangement = Arrangement.Center,
           horizontalAlignment = Alignment.CenterHorizontally
       ){
           Button(
               onClick ={navController.navigate(Screens.WorkoutList.screen)},
                modifier = Modifier
                     .height(100.dp)
                     .fillMaxWidth()
                     .padding(15.dp)
           ){
                Text("Create A workout")
           }
       }
    }
}