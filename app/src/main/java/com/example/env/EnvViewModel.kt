package com.example.env

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.env.data.DeviceInspector
import com.example.env.data.UrlSanitizer
import com.example.env.model.BrowserCommand
import com.example.env.model.EnvDestination
import com.example.env.model.EnvUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EnvViewModel(application: Application) : AndroidViewModel(application) {

  private val _uiState = MutableStateFlow(EnvUiState())
  val uiState: StateFlow<EnvUiState> = _uiState.asStateFlow()

  init {
    refreshDiagnostics()
    refreshInstalledApps()
  }

  fun selectTab(tab: EnvDestination) {
    _uiState.update { it.copy(currentTab = tab) }
    if (tab == EnvDestination.SYSTEM || tab == EnvDestination.HOME) {
      refreshDiagnostics()
    }
  }

  fun refreshDiagnostics() {
    val diagnostics = DeviceInspector.readDiagnostics(getApplication())
    _uiState.update { it.copy(diagnostics = diagnostics) }
  }

  fun refreshInstalledApps() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingApps = true) }
      val apps = DeviceInspector.loadLaunchableApps(getApplication())
      _uiState.update { it.copy(installedApps = apps, isLoadingApps = false) }
    }
  }

  fun updateAppSearch(query: String) {
    _uiState.update { it.copy(appSearchQuery = query) }
  }

  fun launchInstalledApp(packageName: String, label: String) {
    val launched = DeviceInspector.launchApp(getApplication(), packageName)
    if (!launched) {
      _uiState.update {
        it.copy(snackbarMessage = "Unable to open $label on this device.")
      }
    }
  }

  fun openUrlInBrowser(rawInput: String) {
    val safeUrl = UrlSanitizer.normalizeUserInput(rawInput)
    _uiState.update { state ->
      state.copy(
        currentTab = EnvDestination.BROWSER,
        browserTargetUrl = safeUrl,
        browserUrlDisplay = safeUrl,
        browserError = null,
        browserCommand = BrowserCommand.LOAD_URL,
        browserCommandId = state.browserCommandId + 1L,
      )
    }
  }

  fun browserGoBack() {
    _uiState.update {
      it.copy(
        browserCommand = BrowserCommand.GO_BACK,
        browserCommandId = it.browserCommandId + 1L,
      )
    }
  }

  fun browserGoForward() {
    _uiState.update {
      it.copy(
        browserCommand = BrowserCommand.GO_FORWARD,
        browserCommandId = it.browserCommandId + 1L,
      )
    }
  }

  fun browserReload() {
    _uiState.update {
      it.copy(
        browserError = null,
        browserCommand = BrowserCommand.RELOAD,
        browserCommandId = it.browserCommandId + 1L,
      )
    }
  }

  fun browserGoHome() {
    _uiState.update {
      it.copy(
        browserTargetUrl = null,
        browserUrlDisplay = "",
        browserError = null,
        browserIsLoading = false,
        browserProgress = 0,
        browserCanGoBack = false,
        browserCanGoForward = false,
        browserCommand = BrowserCommand.HOME,
        browserCommandId = it.browserCommandId + 1L,
      )
    }
  }

  fun onBrowserNavigationStateChanged(
    url: String,
    canGoBack: Boolean,
    canGoForward: Boolean,
  ) {
    _uiState.update {
      it.copy(
        browserUrlDisplay = url,
        browserCanGoBack = canGoBack,
        browserCanGoForward = canGoForward,
      )
    }
  }

  fun onBrowserProgressChanged(progress: Int) {
    _uiState.update {
      it.copy(
        browserProgress = progress,
        browserIsLoading = progress in 1..99,
      )
    }
  }

  fun onBrowserError(message: String?) {
    _uiState.update {
      it.copy(
        browserError = message,
        browserIsLoading = false,
      )
    }
  }

  fun notifyBlockedScheme(message: String) {
    _uiState.update { it.copy(snackbarMessage = message) }
  }

  fun clearSnackbar() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }

  fun openHelloDialog() {
    _uiState.update { it.copy(showHelloDialog = true) }
  }

  fun dismissHelloDialog() {
    _uiState.update { it.copy(showHelloDialog = false) }
  }

  fun toggleTheme(currentlyDark: Boolean) {
    _uiState.update { it.copy(darkModeOverride = !currentlyDark) }
  }
}
