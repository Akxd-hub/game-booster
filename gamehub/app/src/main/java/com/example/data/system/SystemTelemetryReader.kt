package com.example.data.system

import android.app.ActivityManager
import android.app.AppOpsManager
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.provider.Settings
import android.view.Display
import com.example.data.model.DeviceTelemetry
import com.example.data.model.NetworkSnapshot
import com.example.data.model.PermissionStatus
import com.example.data.model.ThermalLevel
import kotlin.math.roundToInt

class SystemTelemetryReader(private val context: Context) {

  fun readTelemetry(): DeviceTelemetry {
    val batteryIntent = context.registerReceiver(
      null,
      IntentFilter(Intent.ACTION_BATTERY_CHANGED),
    )
    val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
    val batteryTempC = if (rawTemp > 0) rawTemp / 10f else 0f
    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val batteryPct = if (level >= 0 && scale > 0) ((level * 100f) / scale).roundToInt() else 0
    val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
      status == BatteryManager.BATTERY_STATUS_FULL

    val activityManager = context.getSystemService(ActivityManager::class.java)
    val memInfo = ActivityManager.MemoryInfo()
    activityManager?.getMemoryInfo(memInfo)
    val availMb = memInfo.availMem / (1024L * 1024L)
    val totalMb = memInfo.totalMem / (1024L * 1024L)

    val (thermalLevel, apiSupported) = readThermalLevel(batteryTempC)

    val displayManager = context.getSystemService(DisplayManager::class.java)
    val refreshRate = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.refreshRate?.roundToInt() ?: 60

    val model = buildString {
      val manufacturer = Build.MANUFACTURER.orEmpty()
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
      val deviceModel = Build.MODEL.orEmpty()
      if (deviceModel.startsWith(manufacturer, ignoreCase = true)) {
        append(deviceModel)
      } else {
        append(manufacturer)
        if (manufacturer.isNotBlank() && deviceModel.isNotBlank()) append(" ")
        append(deviceModel)
      }
    }.ifBlank { "Android Device" }

    return DeviceTelemetry(
      batteryTempCelsius = batteryTempC,
      batteryLevelPercent = batteryPct.coerceIn(0, 100),
      isCharging = isCharging,
      availableRamMb = availMb,
      totalRamMb = totalMb,
      isLowMemory = memInfo.lowMemory,
      thermalLevel = thermalLevel,
      thermalApiSupported = apiSupported,
      deviceModel = model,
      androidRelease = "Android ${Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT}",
      refreshRateHz = refreshRate,
      lastUpdatedMillis = System.currentTimeMillis(),
    )
  }

  private fun readThermalLevel(batteryTempC: Float): Pair<ThermalLevel, Boolean> {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val pm = context.getSystemService(PowerManager::class.java)
      if (pm != null) {
        val mapped = when (pm.currentThermalStatus) {
          PowerManager.THERMAL_STATUS_NONE -> ThermalLevel.NOMINAL
          PowerManager.THERMAL_STATUS_LIGHT -> ThermalLevel.LIGHT
          PowerManager.THERMAL_STATUS_MODERATE -> ThermalLevel.MODERATE
          PowerManager.THERMAL_STATUS_SEVERE -> ThermalLevel.SEVERE
          PowerManager.THERMAL_STATUS_CRITICAL -> ThermalLevel.CRITICAL
          PowerManager.THERMAL_STATUS_EMERGENCY,
          PowerManager.THERMAL_STATUS_SHUTDOWN -> ThermalLevel.EMERGENCY
          else -> ThermalLevel.UNKNOWN
        }
        return mapped to true
      }
    }
    val estimated = when {
      batteryTempC <= 0f -> ThermalLevel.UNKNOWN
      batteryTempC < 36f -> ThermalLevel.NOMINAL
      batteryTempC < 40f -> ThermalLevel.LIGHT
      batteryTempC < 43f -> ThermalLevel.MODERATE
      batteryTempC < 46f -> ThermalLevel.SEVERE
      else -> ThermalLevel.CRITICAL
    }
    return estimated to false
  }

  fun readPermissions(): PermissionStatus {
    val overlayGranted = Settings.canDrawOverlays(context)
    val usageGranted = checkUsageStatsAccess()
    val nm = context.getSystemService(NotificationManager::class.java)
    val dndGranted = nm?.isNotificationPolicyAccessGranted == true
    val filter = nm?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
    val (filterName, suppressing) = when (filter) {
      NotificationManager.INTERRUPTION_FILTER_PRIORITY -> "Priority Only" to true
      NotificationManager.INTERRUPTION_FILTER_ALARMS -> "Alarms Only" to true
      NotificationManager.INTERRUPTION_FILTER_NONE -> "Total Silence" to true
      else -> "All Allowed" to false
    }
    val devOptions = runCatching {
      Settings.Global.getInt(
        context.contentResolver,
        Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
        0,
      ) != 0
    }.getOrDefault(false)

    return PermissionStatus(
      overlayGranted = overlayGranted,
      usageAccessGranted = usageGranted,
      dndAccessGranted = dndGranted,
      dndFilterName = filterName,
      dndIsSuppressing = suppressing,
      developerOptionsEnabled = devOptions,
    )
  }

  @Suppress("DEPRECATION")
  private fun checkUsageStatsAccess(): Boolean {
    return runCatching {
      val appOps = context.getSystemService(AppOpsManager::class.java) ?: return false
      val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(
          AppOpsManager.OPSTR_GET_USAGE_STATS,
          Process.myUid(),
          context.packageName,
        )
      } else {
        appOps.checkOpNoThrow(
          AppOpsManager.OPSTR_GET_USAGE_STATS,
          Process.myUid(),
          context.packageName,
        )
      }
      mode == AppOpsManager.MODE_ALLOWED
    }.getOrDefault(false)
  }

  fun readNetworkSnapshot(): NetworkSnapshot {
    val cm = context.getSystemService(ConnectivityManager::class.java)
      ?: return NetworkSnapshot(transportLabel = "Unavailable", isConnected = false)
    val activeNetwork = cm.activeNetwork
      ?: return NetworkSnapshot(
        transportLabel = "Offline",
        isConnected = false,
        signalNote = "No active network connection detected.",
      )
    val caps = cm.getNetworkCapabilities(activeNetwork)
      ?: return NetworkSnapshot(transportLabel = "Unknown", isConnected = false)

    val transport = when {
      caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
      caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
      else -> "Connected"
    }
    val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    val notMetered = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    val note = when {
      !validated -> "Connected, awaiting internet validation."
      transport == "Wi-Fi" && notMetered -> "Unmetered Wi-Fi — preferred for stable ping."
      transport == "Ethernet" -> "Wired Ethernet — lowest jitter option."
      transport == "Cellular" -> "Metered mobile link — keep background sync light."
      else -> "Active connection ready."
    }
    return NetworkSnapshot(
      transportLabel = transport,
      isConnected = true,
      isValidated = validated,
      isMetered = !notMetered,
      signalNote = note,
    )
  }
}
