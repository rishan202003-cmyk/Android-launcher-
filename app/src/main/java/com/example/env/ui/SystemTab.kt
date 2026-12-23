package com.example.env.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudQueue
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.env.model.DeviceDiagnostics

@Composable
fun SystemTab(
  diagnostics: DeviceDiagnostics?,
  isDarkTheme: Boolean,
  onRefresh: () -> Unit,
  onToggleTheme: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.system_title),
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = stringResource(R.string.system_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = onRefresh,
          modifier = Modifier.testTag("system_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = stringResource(R.string.cd_refresh_system),
          )
        }
      }

      if (diagnostics != null) {
        ElevatedCard(
          shape = MaterialTheme.shapes.large,
          colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("system_diagnostics_card"),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Outlined.Memory,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  )
                }
              }
              Column {
                Text(
                  text = stringResource(R.string.system_device_card_title),
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = diagnostics.codenameHint,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            DiagnosticRow(
              label = stringResource(R.string.system_label_os),
              value = "Android ${diagnostics.androidRelease}",
            )
            DiagnosticRow(
              label = stringResource(R.string.system_label_api),
              value = "API ${diagnostics.sdkInt}",
            )
            DiagnosticRow(
              label = stringResource(R.string.system_label_target),
              value = "SDK 37 (15/16 Ready)",
            )
            DiagnosticRow(
              label = stringResource(R.string.system_label_device),
              value = "${diagnostics.manufacturer} ${diagnostics.deviceModel}".trim(),
            )
            DiagnosticRow(
              label = stringResource(R.string.system_label_abi),
              value = diagnostics.supportedAbis,
            )
            DiagnosticRow(
              label = stringResource(R.string.system_label_memory),
              value = stringResource(
                R.string.system_memory_format,
                diagnostics.availableRamMb,
                diagnostics.totalRamMb,
              ),
            )
            DiagnosticRow(
              label = stringResource(R.string.system_label_battery),
              value = if (diagnostics.batteryPercent >= 0) {
                val suffix = if (diagnostics.isCharging) " (Charging)" else ""
                "${diagnostics.batteryPercent}%$suffix"
              } else {
                "Unavailable"
              },
            )
            DiagnosticRow(
              label = stringResource(R.string.system_label_network),
              value = diagnostics.networkLabel,
            )
          }
        }
      }

      // Honest Virtual OS & APK boundary card
      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("system_boundary_card"),
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
            )
            Text(
              text = stringResource(R.string.system_boundary_title),
              style = MaterialTheme.typography.titleMedium,
            )
          }

          Text(
            text = stringResource(R.string.system_boundary_intro),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Text(
            text = stringResource(R.string.system_real_section),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.tertiary,
          )
          BoundaryPoint(
            text = stringResource(R.string.system_real_point_1),
            icon = Icons.Outlined.CheckCircle,
            tint = MaterialTheme.colorScheme.tertiary,
          )
          BoundaryPoint(
            text = stringResource(R.string.system_real_point_2),
            icon = Icons.Outlined.CheckCircle,
            tint = MaterialTheme.colorScheme.tertiary,
          )
          BoundaryPoint(
            text = stringResource(R.string.system_real_point_3),
            icon = Icons.Outlined.CheckCircle,
            tint = MaterialTheme.colorScheme.tertiary,
          )
          BoundaryPoint(
            text = stringResource(R.string.system_real_point_4),
            icon = Icons.Outlined.CheckCircle,
            tint = MaterialTheme.colorScheme.tertiary,
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Text(
            text = stringResource(R.string.system_limit_section),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
          BoundaryPoint(
            text = stringResource(R.string.system_limit_point_1),
            icon = Icons.Outlined.CloudQueue,
            tint = MaterialTheme.colorScheme.primary,
          )
          BoundaryPoint(
            text = stringResource(R.string.system_limit_point_2),
            icon = Icons.Outlined.CloudQueue,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }

      // Theme setting card
      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (isDarkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
            Column {
              Text(
                text = stringResource(R.string.system_appearance_title),
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = stringResource(R.string.system_appearance_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(modifier = Modifier.width(12.dp))
          Switch(
            checked = isDarkTheme,
            onCheckedChange = { onToggleTheme() },
            modifier = Modifier.testTag("system_theme_switch"),
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun BoundaryPoint(
  text: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier
        .padding(top = 2.dp)
        .size(18.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
