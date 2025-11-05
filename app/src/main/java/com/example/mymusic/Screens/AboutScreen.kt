package com.example.mymusic.Screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun AboutScreen() {
    Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
        Column {
            Row {
                Text(text = "Made by :", fontWeight = FontWeight.SemiBold)
                Text(text = "Jatin Kumar ", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Text(text = "App Name : MyMusic v1.0")
        }
    }

}