package com.example.hotel_exam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hotel_exam.ui.navigation.AppNavigation
import com.example.hotel_exam.ui.theme.Hotel_ExamTheme
import com.example.hotel_exam.ui.viewmodel.TripsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: TripsViewModel = viewModel()
            val settings by viewModel.settings.collectAsState()
            Hotel_ExamTheme(
                darkTheme = settings.darkTheme,
                dynamicColor = false
            ) {
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}
