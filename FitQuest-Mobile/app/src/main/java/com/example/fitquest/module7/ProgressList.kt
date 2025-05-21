package com.example.fitquest.module7

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.example.fitquest.dataclass.User
import com.example.fitquest.helpers.BottomNavBar
import com.example.fitquest.ui.theme.PrimaryColor


@Composable
fun ProgressList(navController: NavHostController, user: User?){

    Scaffold(
        bottomBar = {
            BottomNavBar(navController = navController)
        }
    ){innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryColor)
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            item{

            }
        }

    }

}