package com.example.assignment2_appdev

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.emptyactivity.feature.gameplay.MainGameplayScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainGameplayScreen() //Call to other kotlin screen
        }
    }
}



