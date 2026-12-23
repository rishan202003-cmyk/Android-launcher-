package com.example.env.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.env.EnvViewModel
import com.example.env.model.EnvDestination
import com.example.ui.HelloWorldScreen
import com.example.ui.HelloWorldViewModel

private data class NavItemSpec(
  val destination: EnvDestination,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val EnvNavItems = listOf(
  NavItemSpec(EnvDestination.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
  NavItemSpec(EnvDestination.APPS, R.string.nav_apps, Icons.Filled.Apps, Icons.Outlined.Apps, "nav_apps"),
  NavItemSpec(EnvDestination.BROWSER, R.string.nav_browser, Icons.Filled.Language, Icons.Outlined.Language, "nav_browser"),
  NavItemSpec(EnvDestination.SYSTEM, R.string.nav_system, Icons.Filled.Memory, Icons.Outlined.Memory, "nav_system"),
)

@Composable
fun EnvShellScreen(
  viewModel: EnvViewModel,
  isDarkTheme: Boolean,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.clearSnackbar()
  }

  BackHandler(enabled = uiState.currentTab != EnvDestination.HOME && !uiState.showHelloDialog) {
    viewModel.selectTab(EnvDestination.HOME)
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    if (useRail) {
      Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
      ) { innerPadding ->
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            Spacer(modifier = Modifier.height(12.dp))
            EnvNavItems.forEach { item ->
              val selected = uiState.currentTab == item.destination
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(item.destination) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelRes),
                  )
                },
                label = { Text(stringResource(item.labelRes)) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }

          EnvTabContent(
            uiState = uiState,
            viewModel = viewModel,
            isDarkTheme = isDarkTheme,
            modifier = Modifier.weight(1f),
          )
        }
      }
    } else {
      Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
          ) {
            EnvNavItems.forEach { item ->
              val selected = uiState.currentTab == item.destination
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectTab(item.destination) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = stringResource(item.labelRes),
                  )
                },
                label = { Text(stringResource(item.labelRes)) },
                modifier = Modifier.testTag(item.testTag),
              )
            }
          }
        },
      ) { innerPadding ->
        EnvTabContent(
          uiState = uiState,
          viewModel = viewModel,
          isDarkTheme = isDarkTheme,
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        )
      }
    }
  }

  if (uiState.showHelloDialog) {
    val helloVm: HelloWorldViewModel = viewModel()
    val helloState by helloVm.uiState.collectAsStateWithLifecycle()

    Dialog(
      onDismissRequest = viewModel::dismissHelloDialog,
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(
        modifier = Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing),
        color = MaterialTheme.colorScheme.background,
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Spacer(modifier = Modifier.weight(1f))
            TextButton(
              onClick = viewModel::dismissHelloDialog,
              modifier = Modifier.testTag("close_hello_dialog_button"),
            ) {
              Text(stringResource(R.string.system_close_dialog))
            }
          }
          HelloWorldScreen(
            uiState = helloState,
            isDarkTheme = isDarkTheme,
            onSelectLanguage = helloVm::selectLanguage,
            onSayHello = helloVm::sayHello,
            onOpenPersonalize = helloVm::openPersonalizeDialog,
            onDismissPersonalize = helloVm::dismissPersonalizeDialog,
            onUpdateName = helloVm::updateCustomName,
            onResetName = helloVm::resetCustomName,
            onToggleTheme = { viewModel.toggleTheme(isDarkTheme) },
          )
        }
      }
    }
  }
}

@Composable
private fun EnvTabContent(
  uiState: com.example.env.model.EnvUiState,
  viewModel: EnvViewModel,
  isDarkTheme: Boolean,
  modifier: Modifier = Modifier,
) {
  when (uiState.currentTab) {
    EnvDestination.HOME -> HomeTab(
      uiState = uiState,
      isDarkTheme = isDarkTheme,
      onSearchSubmit = viewModel::openUrlInBrowser,
      onNavigateTab = viewModel::selectTab,
      onLaunchApp = { viewModel.launchInstalledApp(it.packageName, it.label) },
      onOpenHelloWorld = viewModel::openHelloDialog,
      onRefresh = {
        viewModel.refreshDiagnostics()
        viewModel.refreshInstalledApps()
      },
      onToggleTheme = { viewModel.toggleTheme(isDarkTheme) },
      modifier = modifier,
    )

    EnvDestination.APPS -> AppsTab(
      uiState = uiState,
      onSearchChange = viewModel::updateAppSearch,
      onRefresh = viewModel::refreshInstalledApps,
      onLaunchApp = { viewModel.launchInstalledApp(it.packageName, it.label) },
      onNavigateTab = viewModel::selectTab,
      onOpenHelloWorld = viewModel::openHelloDialog,
      modifier = modifier,
    )

    EnvDestination.BROWSER -> BrowserTab(
      uiState = uiState,
      onNavigateUrl = viewModel::openUrlInBrowser,
      onBack = viewModel::browserGoBack,
      onForward = viewModel::browserGoForward,
      onReload = viewModel::browserReload,
      onHome = viewModel::browserGoHome,
      onNavStateChanged = viewModel::onBrowserNavigationStateChanged,
      onProgressChanged = viewModel::onBrowserProgressChanged,
      onError = viewModel::onBrowserError,
      onBlockedScheme = viewModel::notifyBlockedScheme,
      modifier = modifier,
    )

    EnvDestination.SYSTEM -> SystemTab(
      diagnostics = uiState.diagnostics,
      isDarkTheme = isDarkTheme,
      onRefresh = viewModel::refreshDiagnostics,
      onToggleTheme = { viewModel.toggleTheme(isDarkTheme) },
      modifier = modifier,
    )
  }
}
