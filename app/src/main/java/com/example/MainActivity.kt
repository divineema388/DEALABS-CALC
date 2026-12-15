package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calculator.CalculatorScreen
import com.example.calculator.CalculatorViewModel
import com.example.ui.theme.CalculatorTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val calculatorViewModel: CalculatorViewModel = viewModel()
      val uiState by calculatorViewModel.uiState.collectAsStateWithLifecycle()
      val darkTheme = uiState.isDarkOverride ?: isSystemInDarkTheme()

      CalculatorTheme(darkTheme = darkTheme) {
        CalculatorScreen(viewModel = calculatorViewModel)
      }
    }
  }
}
