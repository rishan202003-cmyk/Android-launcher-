package com.example.env.ui

import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import com.example.env.model.EnvDestination
import com.example.env.model.EnvUiState
import com.example.env.model.InstalledAppInfo
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun HomeTab(
  uiState: EnvUiState,
  isDarkTheme: Boolean,
  onSearchSubmit: (String) -> Unit,
  onNavigateTab: (EnvDestination) -> Unit,
  onLaunchApp: (InstalledAppInfo) -> Unit,
  onOpenHelloWorld: () -> Unit,
  onRefresh: () -> Unit,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(Unit) {
    while (true) {
      delay(30_000L)
      nowMillis = System.currentTimeMillis()
    }
  }

  val timeText = remember(nowMillis) {
    SimpleDateFormat("h:mm", Locale.getDefault()).format(Date(nowMillis))
  }
  val dateText = remember(nowMillis) {
    SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date(nowMillis))
  }
  val diagnostics = uiState.diagnostics
  val scrimTop = if (isDarkTheme) Color(0xCC0D1626) else Color(0xDDFBF6EF)
  val scrimMid = if (isDarkTheme) Color(0xAA111C2E) else Color(0xCCFFF9F2)
  val scrimBot = if (isDarkTheme) Color(0xEE111C2E) else Color(0xF0FFF9F2)

  Box(modifier = modifier.fillMaxSize()) {
    Image(
      painter = painterResource(id = R.drawable.img_env_wallpaper_1798040603956),
      contentDescription = stringResource(R.string.cd_env_wallpaper),
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(colors = listOf(scrimTop, scrimMid, scrimBot))
        )
    )

    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 620.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp),
      ) {
        // Real live status strip
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (diagnostics != null) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.72f else 0.85f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(
                      if (diagnostics.isOnline) MaterialTheme.colorScheme.tertiary
                      else MaterialTheme.colorScheme.outline
                    )
                )
                Text(
                  text = stringResource(
                    R.string.home_runtime_chip,
                    diagnostics.androidRelease,
                    diagnostics.sdkInt,
                  ),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (diagnostics != null) {
              Icon(
                imageVector = if (diagnostics.isOnline) Icons.Outlined.Wifi else Icons.Outlined.WifiOff,
                contentDescription = diagnostics.networkLabel,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(18.dp),
              )
              if (diagnostics.batteryPercent >= 0) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Icon(
                    imageVector = if (diagnostics.isCharging) {
                      Icons.Outlined.BatteryChargingFull
                    } else {
                      Icons.Outlined.BatteryStd
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(18.dp),
                  )
                  Text(
                    text = if (diagnostics.isCharging) {
                      stringResource(R.string.home_battery_charging, diagnostics.batteryPercent)
                    } else {
                      stringResource(R.string.home_battery_level, diagnostics.batteryPercent)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Android 15/16 expressive clock widget
        Text(
          text = timeText,
          style = MaterialTheme.typography.displayLarge.copy(
            fontSize = 68.sp,
            lineHeight = 72.sp,
            letterSpacing = (-2).sp,
          ),
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.testTag("home_clock_text"),
        )
        Text(
          text = dateText,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = stringResource(R.string.env_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.primary,
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Search / URL pill that opens real built-in browser
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = {
            Text(
              text = stringResource(R.string.home_search_hint),
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Outlined.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
          },
          trailingIcon = {
            IconButton(
              onClick = {
                val query = searchQuery
                searchQuery = ""
                onSearchSubmit(query)
              },
              modifier = Modifier.testTag("home_search_go_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = stringResource(R.string.nav_browser),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(28.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.82f else 0.94f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (isDarkTheme) 0.72f else 0.88f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
          ),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
          keyboardActions = KeyboardActions(
            onSearch = {
              val query = searchQuery
              searchQuery = ""
              onSearchSubmit(query)
            }
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("home_search_input"),
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Quick controls row
        Text(
          text = stringResource(R.string.home_quick_settings),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          QuickControlPill(
            label = if (isDarkTheme) stringResource(R.string.quick_light_mode) else stringResource(R.string.quick_dark_mode),
            icon = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
            active = true,
            onClick = onToggleTheme,
            modifier = Modifier
              .weight(1f)
              .testTag("quick_theme_toggle"),
          )
          QuickControlPill(
            label = stringResource(R.string.quick_open_web),
            icon = Icons.Rounded.Public,
            active = false,
            onClick = { onNavigateTab(EnvDestination.BROWSER) },
            modifier = Modifier
              .weight(1f)
              .testTag("quick_open_web"),
          )
          QuickControlPill(
            label = stringResource(R.string.quick_refresh),
            icon = Icons.Outlined.Refresh,
            active = false,
            onClick = onRefresh,
            modifier = Modifier
              .weight(1f)
              .testTag("quick_refresh"),
          )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Environment tools grid
        Text(
          text = stringResource(R.string.home_workspace_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          WorkspaceTile(
            title = stringResource(R.string.home_tool_browser),
            subtitle = stringResource(R.string.home_tool_browser_sub),
            icon = Icons.Outlined.Language,
            accent = MaterialTheme.colorScheme.primary,
            onClick = { onNavigateTab(EnvDestination.BROWSER) },
            modifier = Modifier
              .weight(1f)
              .testTag("tile_browser"),
          )
          WorkspaceTile(
            title = stringResource(R.string.home_tool_apps),
            subtitle = stringResource(R.string.home_tool_apps_sub, uiState.installedApps.size),
            icon = Icons.Outlined.Apps,
            accent = MaterialTheme.colorScheme.secondary,
            onClick = { onNavigateTab(EnvDestination.APPS) },
            modifier = Modifier
              .weight(1f)
              .testTag("tile_apps"),
          )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          WorkspaceTile(
            title = stringResource(R.string.home_tool_hello),
            subtitle = stringResource(R.string.home_tool_hello_sub),
            icon = Icons.Rounded.WavingHand,
            accent = MaterialTheme.colorScheme.tertiary,
            onClick = onOpenHelloWorld,
            modifier = Modifier
              .weight(1f)
              .testTag("tile_hello_world"),
          )
          WorkspaceTile(
            title = stringResource(R.string.home_tool_system),
            subtitle = stringResource(
              R.string.home_tool_system_sub,
              diagnostics?.sdkInt ?: 0,
            ),
            icon = Icons.Outlined.Memory,
            accent = MaterialTheme.colorScheme.primary,
            onClick = { onNavigateTab(EnvDestination.SYSTEM) },
            modifier = Modifier
              .weight(1f)
              .testTag("tile_system"),
          )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Real installed apps preview row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.home_device_apps_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp),
          )
          TextButton(
            onClick = { onNavigateTab(EnvDestination.APPS) },
            modifier = Modifier.testTag("home_see_all_apps"),
          ) {
            Text(stringResource(R.string.home_see_all))
          }
        }

        val pinnedApps = remember(uiState.installedApps) { uiState.installedApps.take(8) }
        if (pinnedApps.isEmpty()) {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = stringResource(R.string.no_device_apps_hint),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(16.dp),
            )
          }
        } else {
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
          ) {
            items(pinnedApps, key = { it.packageName }) { app ->
              PinnedAppShortcut(
                app = app,
                onClick = { onLaunchApp(app) },
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }
}

@Composable
private fun QuickControlPill(
  label: String,
  icon: ImageVector,
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = if (active) {
      MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
    },
    border = if (active) {
      null
    } else {
      BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    },
    modifier = modifier
      .height(50.dp)
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun WorkspaceTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
    tonalElevation = 2.dp,
    modifier = modifier
      .clip(RoundedCornerShape(22.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.18f),
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun PinnedAppShortcut(
  app: InstalledAppInfo,
  onClick: () -> Unit,
) {
  Column(
    modifier = Modifier
      .width(72.dp)
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 6.dp, horizontal = 4.dp)
      .testTag("pinned_app_${app.packageName}"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    AppIconBadge(icon = app.icon, label = app.label, sizeDp = 50)
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = app.label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onBackground,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
fun AppIconBadge(
  icon: Drawable?,
  label: String,
  sizeDp: Int,
  modifier: Modifier = Modifier,
) {
  val bitmap = remember(icon) {
    try {
      icon?.toBitmap(width = 96, height = 96)?.asImageBitmap()
    } catch (_: Exception) {
      null
    }
  }
  if (bitmap != null) {
    Image(
      bitmap = bitmap,
      contentDescription = label,
      contentScale = ContentScale.Crop,
      modifier = modifier
        .size(sizeDp.dp)
        .clip(RoundedCornerShape(14.dp)),
    )
  } else {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.secondaryContainer,
      modifier = modifier.size(sizeDp.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Text(
          text = label.take(1).uppercase(),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }
    }
  }
}
