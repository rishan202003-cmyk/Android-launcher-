package com.example.env.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import com.example.env.model.DeviceDiagnostics
import com.example.env.model.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DeviceInspector {

  fun readDiagnostics(context: Context): DeviceDiagnostics {
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    activityManager?.getMemoryInfo(memInfo)
    val totalRamMb = memInfo.totalMem / (1024L * 1024L)
    val availRamMb = memInfo.availMem / (1024L * 1024L)

    val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val batteryPercent = if (level >= 0 && scale > 0) (level * 100) / scale else -1
    val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val isCharging =
      status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL

    val (isOnline, networkLabel) = readNetworkStatus(context)

    val sdkInt = Build.VERSION.SDK_INT
    val codenameHint = when {
      sdkInt >= 37 -> "Android 17 / Next"
      sdkInt == 36 -> "Android 16 (Baklava)"
      sdkInt == 35 -> "Android 15 (Vanilla Ice Cream)"
      sdkInt == 34 -> "Android 14 (Upside Down Cake)"
      else -> "Android ${Build.VERSION.RELEASE}"
    }

    return DeviceDiagnostics(
      androidRelease = Build.VERSION.RELEASE.orEmpty().ifBlank { "Unknown" },
      sdkInt = sdkInt,
      codenameHint = codenameHint,
      deviceModel = Build.MODEL.orEmpty().ifBlank { "Android Device" },
      manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() },
      supportedAbis = Build.SUPPORTED_ABIS.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "Unknown",
      totalRamMb = totalRamMb,
      availableRamMb = availRamMb,
      batteryPercent = batteryPercent,
      isCharging = isCharging,
      networkLabel = networkLabel,
      isOnline = isOnline,
    )
  }

  private fun readNetworkStatus(context: Context): Pair<Boolean, String> {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
      ?: return false to "Unavailable"
    val network = cm.activeNetwork ?: return false to "Offline"
    val caps = cm.getNetworkCapabilities(network) ?: return false to "Offline"
    val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    return when {
      !hasInternet -> false to "No Internet"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true to "Wi-Fi"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true to "Mobile Data"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true to "Ethernet"
      else -> true to "Connected"
    }
  }

  suspend fun loadLaunchableApps(context: Context): List<InstalledAppInfo> =
    withContext(Dispatchers.IO) {
      val pm = context.packageManager
      val intent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
      }
      val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
      } else {
        @Suppress("DEPRECATION")
        pm.queryIntentActivities(intent, 0)
      }

      val ownPackage = context.packageName
      resolved
        .mapNotNull { info ->
          val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
          if (pkg == ownPackage) return@mapNotNull null
          val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifBlank { pkg }
          val icon = try {
            info.loadIcon(pm)
          } catch (_: Exception) {
            null
          }
          InstalledAppInfo(
            packageName = pkg,
            label = label,
            icon = icon,
          )
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase() }
    }

  fun launchApp(context: Context, packageName: String): Boolean {
    return try {
      val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        ?: return false
      launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(launchIntent)
      true
    } catch (_: Exception) {
      false
    }
  }
}
