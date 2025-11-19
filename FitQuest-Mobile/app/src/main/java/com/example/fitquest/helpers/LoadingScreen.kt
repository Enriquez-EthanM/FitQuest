package com.example.fitquest.helpers


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.fitquest.ui.theme.PrimaryColor
import com.example.fitquest.ui.theme.SecondaryColor
import kotlinx.coroutines.delay

@Composable
fun LoadingScreen(
    loadingDuration: Long = 4000L, //Default 4 seconds
    onLoadingComplete: () -> Unit = {}
    ){
    val isLoading = remember {mutableStateOf(true)}
    val backgroundColor = PrimaryColor
    val indicatorColor = SecondaryColor
    LaunchedEffect(Unit){
        delay(loadingDuration)
        isLoading.value = false
        onLoadingComplete()
    }

    if(isLoading.value){
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor),
            contentAlignment = Alignment.Center
        ){
            CircularProgressIndicator(color = indicatorColor)
        }
    }
}