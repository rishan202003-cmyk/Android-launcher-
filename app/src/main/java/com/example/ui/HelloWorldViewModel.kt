package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.ui.model.GreetingLanguage
import com.example.ui.model.HelloWorldUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HelloWorldViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(HelloWorldUiState())
  val uiState: StateFlow<HelloWorldUiState> = _uiState.asStateFlow()

  fun selectLanguage(language: GreetingLanguage) {
    _uiState.update { state ->
      state.copy(selectedLanguage = language)
    }
  }

  fun sayHello() {
    _uiState.update { state ->
      state.copy(
        waveCount = state.waveCount + 1,
        wavePulseId = state.wavePulseId + 1,
      )
    }
  }

  fun openPersonalizeDialog() {
    _uiState.update { it.copy(showPersonalizeDialog = true) }
  }

  fun dismissPersonalizeDialog() {
    _uiState.update { it.copy(showPersonalizeDialog = false) }
  }

  fun updateCustomName(name: String) {
    _uiState.update { state ->
      state.copy(
        customName = name.trim().take(32),
        showPersonalizeDialog = false,
      )
    }
  }

  fun resetCustomName() {
    _uiState.update { state ->
      state.copy(
        customName = "",
        showPersonalizeDialog = false,
      )
    }
  }

  fun toggleTheme(currentlyDark: Boolean) {
    _uiState.update { state ->
      state.copy(darkModeOverride = !currentlyDark)
    }
  }
}
