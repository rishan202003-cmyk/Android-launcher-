package com.example.env.model

import android.graphics.drawable.Drawable

enum class EnvDestination(val route: String) {
  HOME("home"),
  APPS("apps"),
  BROWSER("browser"),
  SYSTEM("system"),
}

data class InstalledAppInfo(
  val packageName: String,
  val label: String,
  val icon: Drawable?,
)

data class DeviceDiagnostics(
  val androidRelease: String,
  val sdkInt: Int,
  val codenameHint: String,
  val deviceModel: String,
  val manufacturer: String,
  val supportedAbis: String,
  val totalRamMb: Long,
  val availableRamMb: Long,
  val batteryPercent: Int,
  val isCharging: Boolean,
  val networkLabel: String,
  val isOnline: Boolean,
)

data class BrowserBookmark(
  val title: String,
  val url: String,
  val domainLabel: String,
)

val DefaultBookmarks: List<BrowserBookmark> = listOf(
  BrowserBookmark("Google", "https://www.google.com", "google.com"),
  BrowserBookmark("Android Dev", "https://developer.android.com", "developer.android.com"),
  BrowserBookmark("Wikipedia", "https://www.wikipedia.org", "wikipedia.org"),
  BrowserBookmark("GitHub", "https://github.com", "github.com"),
  BrowserBookmark("MDN Web", "https://developer.mozilla.org", "developer.mozilla.org"),
)

data class EnvUiState(
  val currentTab: EnvDestination = EnvDestination.HOME,
  val installedApps: List<InstalledAppInfo> = emptyList(),
  val isLoadingApps: Boolean = false,
  val appSearchQuery: String = "",
  val diagnostics: DeviceDiagnostics? = null,
  val browserTargetUrl: String? = null,
  val browserUrlDisplay: String = "",
  val browserCanGoBack: Boolean = false,
  val browserCanGoForward: Boolean = false,
  val browserProgress: Int = 0,
  val browserIsLoading: Boolean = false,
  val browserError: String? = null,
  val browserCommandId: Long = 0L,
  val browserCommand: BrowserCommand = BrowserCommand.NONE,
  val showHelloDialog: Boolean = false,
  val darkModeOverride: Boolean? = true,
  val snackbarMessage: String? = null,
)

enum class BrowserCommand {
  NONE,
  LOAD_URL,
  GO_BACK,
  GO_FORWARD,
  RELOAD,
  HOME,
}
