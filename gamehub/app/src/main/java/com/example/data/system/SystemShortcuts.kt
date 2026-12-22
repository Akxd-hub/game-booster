package com.example.data.system

import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

object SystemShortcuts {

  fun openDisplaySettings(context: Context): Boolean =
    launchIntent(context, Intent(Settings.ACTION_DISPLAY_SETTINGS), Intent(Settings.ACTION_SETTINGS))

  fun openBatterySettings(context: Context): Boolean =
    launchIntent(
      context,
      Intent(Intent.ACTION_POWER_USAGE_SUMMARY),
      Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS),
      Intent(Settings.ACTION_SETTINGS),
    )

  fun openDeveloperOptions(context: Context): Boolean =
    launchIntent(
      context,
      Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS),
      Intent(Settings.ACTION_DEVICE_INFO_SETTINGS),
      Intent(Settings.ACTION_SETTINGS),
    )

  fun openOverlaySettings(context: Context): Boolean =
    launchIntent(
      context,
      Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${context.packageName}"),
      ),
      Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION),
      Intent(Settings.ACTION_SETTINGS),
    )

  fun openUsageAccessSettings(context: Context): Boolean =
    launchIntent(
      context,
      Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS),
      Intent(Settings.ACTION_SETTINGS),
    )

  fun openDndAccessSettings(context: Context): Boolean =
    launchIntent(
      context,
      Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS),
      Intent(Settings.ACTION_SOUND_SETTINGS),
      Intent(Settings.ACTION_SETTINGS),
    )

  fun openDndSystemSettings(context: Context): Boolean =
    launchIntent(
      context,
      Intent("android.settings.ZEN_MODE_SETTINGS"),
      Intent(Settings.ACTION_SOUND_SETTINGS),
      Intent(Settings.ACTION_SETTINGS),
    )

  fun openNetworkSettings(context: Context): Boolean =
    launchIntent(
      context,
      Intent(Settings.ACTION_WIRELESS_SETTINGS),
      Intent(Settings.ACTION_WIFI_SETTINGS),
      Intent(Settings.ACTION_SETTINGS),
    )

  fun openTouchAccessibilitySettings(context: Context): Boolean =
    launchIntent(
      context,
      Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
      Intent(Settings.ACTION_DISPLAY_SETTINGS),
      Intent(Settings.ACTION_SETTINGS),
    )

  fun openPointerInputSettings(context: Context): Boolean =
    launchIntent(
      context,
      Intent(Settings.ACTION_INPUT_METHOD_SETTINGS),
      Intent(Settings.ACTION_SETTINGS),
    )

  fun toggleGamingDnd(context: Context): Result<Boolean> {
    val nm = context.getSystemService(NotificationManager::class.java)
      ?: return Result.failure(IllegalStateException("Notification service unavailable"))
    if (!nm.isNotificationPolicyAccessGranted) {
      openDndAccessSettings(context)
      return Result.failure(SecurityException("Grant Do Not Disturb access first"))
    }
    return runCatching {
      val currentlySuppressing = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
      val target = if (currentlySuppressing) {
        NotificationManager.INTERRUPTION_FILTER_ALL
      } else {
        NotificationManager.INTERRUPTION_FILTER_PRIORITY
      }
      nm.setInterruptionFilter(target)
      target != NotificationManager.INTERRUPTION_FILTER_ALL
    }
  }

  fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
  }

  private fun launchIntent(context: Context, vararg candidates: Intent): Boolean {
    for (intent in candidates) {
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      if (intent.resolveActivity(context.packageManager) != null) {
        val launched = runCatching {
          context.startActivity(intent)
          true
        }.getOrDefault(false)
        if (launched) return true
      }
    }
    return false
  }
}
