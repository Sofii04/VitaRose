package com.example.vitarose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.vitarose.ui.navigation.VitaRoseApp
import com.example.vitarose.ui.theme.VitaRoseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VitaRoseTheme {
                VitaRoseApp()
            }
        }
    }
}
