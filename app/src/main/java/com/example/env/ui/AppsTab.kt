package com.example.env.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.env.model.EnvDestination
import com.example.env.model.EnvUiState
import com.example.env.model.InstalledAppInfo

@Composable
fun AppsTab(
  uiState: EnvUiState,
  onSearchChange: (String) -> Unit,
  onRefresh: () -> Unit,
  onLaunchApp: (InstalledAppInfo) -> Unit,
  onNavigateTab: (EnvDestination) -> Unit,
  onOpenHelloWorld: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val filteredApps = remember(uiState.installedApps, uiState.appSearchQuery) {
    val q = uiState.appSearchQuery.trim()
    if (q.isEmpty()) uiState.installedApps
    else uiState.installedApps.filter {
      it.label.contains(q, ignoreCase = true) ||
        it.packageName.contains(q, ignoreCase = true)
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp)
        .padding(horizontal = 20.dp),
    ) {
      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.apps_title),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = stringResource(R.string.apps_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onRefresh,
          modifier = Modifier.testTag("apps_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = stringResource(R.string.cd_refresh_apps),
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      OutlinedTextField(
        value = uiState.appSearchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text(stringResource(R.string.apps_search_hint)) },
        leadingIcon = {
          Icon(imageVector = Icons.Outlined.Search, contentDescription = null)
        },
        trailingIcon = {
          if (uiState.appSearchQuery.isNotEmpty()) {
            IconButton(
              onClick = { onSearchChange("") },
              modifier = Modifier.testTag("apps_clear_search_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Clear,
                contentDescription = stringResource(R.string.cd_clear_search),
                modifier = Modifier.size(18.dp),
              )
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("apps_search_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 86.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        if (uiState.appSearchQuery.isBlank()) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
              text = stringResource(R.string.apps_builtin_section),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onBackground,
              modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
            )
          }

          item {
            BuiltInAppCell(
              label = stringResource(R.string.nav_browser),
              icon = Icons.Outlined.Language,
              tint = MaterialTheme.colorScheme.primary,
              onClick = { onNavigateTab(EnvDestination.BROWSER) },
              tag = "builtin_app_browser",
            )
          }
          item {
            BuiltInAppCell(
              label = stringResource(R.string.home_tool_hello),
              icon = Icons.Rounded.WavingHand,
              tint = MaterialTheme.colorScheme.tertiary,
              onClick = onOpenHelloWorld,
              tag = "builtin_app_hello",
            )
          }
          item {
            BuiltInAppCell(
              label = stringResource(R.string.nav_system),
              icon = Icons.Outlined.Memory,
              tint = MaterialTheme.colorScheme.secondary,
              onClick = { onNavigateTab(EnvDestination.SYSTEM) },
              tag = "builtin_app_system",
            )
          }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
          Text(
            text = stringResource(R.string.apps_device_section, filteredApps.size),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
          )
        }

        when {
          uiState.isLoadingApps -> {
            item(span = { GridItemSpan(maxLineSpan) }) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 32.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.size(12.dp))
                Text(
                  text = stringResource(R.string.apps_loading),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          filteredApps.isEmpty() -> {
            item(span = { GridItemSpan(maxLineSpan) }) {
              Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = if (uiState.appSearchQuery.isNotBlank()) {
                    stringResource(R.string.apps_empty_search, uiState.appSearchQuery)
                  } else {
                    stringResource(R.string.no_device_apps_hint)
                  },
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(20.dp),
                  textAlign = TextAlign.Center,
                )
              }
            }
          }

          else -> {
            items(filteredApps, key = { it.packageName }) { app ->
              Column(
                modifier = Modifier
                  .clip(RoundedCornerShape(16.dp))
                  .clickable { onLaunchApp(app) }
                  .padding(vertical = 8.dp, horizontal = 4.dp)
                  .testTag("drawer_app_${app.packageName}"),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                AppIconBadge(icon = app.icon, label = app.label, sizeDp = 52)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = app.label,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onBackground,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun BuiltInAppCell(
  label: String,
  icon: ImageVector,
  tint: Color,
  onClick: () -> Unit,
  tag: String,
) {
  Column(
    modifier = Modifier
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 8.dp, horizontal = 4.dp)
      .testTag(tag),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = tint.copy(alpha = 0.16f),
      border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
      modifier = Modifier.size(52.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = tint,
          modifier = Modifier.size(26.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onBackground,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}
