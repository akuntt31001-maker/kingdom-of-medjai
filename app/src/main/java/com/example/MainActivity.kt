package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.medjai.core.KingdomViewModel
import com.example.medjai.ui.KingdomScreen
import com.example.ui.theme.KingdomOfMedjaiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KingdomOfMedjaiTheme {
                val kingdomViewModel: KingdomViewModel = viewModel()
                KingdomScreen(viewModel = kingdomViewModel)
            }
        }
    }
}
