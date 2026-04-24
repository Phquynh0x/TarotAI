package com.example.tarorai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tarorai.ui.theme.TarorAITheme
import com.example.tarorai.viewmodel.TarotViewModel
import com.example.tarorai.viewmodel.TarotViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val application = context.applicationContext as TarotApplication
            
            val viewModel: TarotViewModel = viewModel(
                factory = TarotViewModelFactory(application.repository, application.database.historyDao())
            )
            
            TarorAITheme {
                Navigation(viewModel)
            }
        }
    }
}