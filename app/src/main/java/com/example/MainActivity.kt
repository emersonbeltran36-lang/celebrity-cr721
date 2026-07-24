package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.SiuuuScreen
import com.example.ui.SiuuuViewModel
import com.example.ui.theme.SiuuuTheme

class MainActivity : ComponentActivity() {
    private val viewModel: SiuuuViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SiuuuTheme {
                SiuuuScreen(viewModel = viewModel)
            }
        }
    }
}
