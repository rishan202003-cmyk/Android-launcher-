package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.env.EnvViewModel
import com.example.env.ui.EnvShellScreen
import com.example.ui.theme.HelloWorldTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val envViewModel: EnvViewModel = viewModel()
      val uiState by envViewModel.uiState.collectAsStateWithLifecycle()
      val isDarkTheme = uiState.darkModeOverride ?: isSystemInDarkTheme()

      HelloWorldTheme(darkTheme = isDarkTheme) {
        EnvShellScreen(
          viewModel = envViewModel,
          isDarkTheme = isDarkTheme,
        )
      }
    }
  }
}
