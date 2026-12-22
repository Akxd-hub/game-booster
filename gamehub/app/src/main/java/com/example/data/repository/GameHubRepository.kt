package com.example.data.repository

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import com.example.data.local.GameHubDatabase
import com.example.data.local.GameHubPreferences
import com.example.data.local.SavedGameEntity
import com.example.data.model.CrosshairColor
import com.example.data.model.CrosshairStyle
import com.example.data.model.DeviceTelemetry
import com.example.data.model.GraphicsProfilePreset
import com.example.data.model.HudCorner
import com.example.data.model.InstalledAppInfo
import com.example.data.model.NetworkSnapshot
import com.example.data.model.PermissionStatus
import com.example.data.model.UserPreferences
import com.example.data.system.InstalledAppsHelper
import com.example.data.system.SystemTelemetryReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class GameHubRepository(context: Context) {

  private val appContext = context.applicationContext
  private val dao = GameHubDatabase.getInstance(appContext).savedGameDao()
  private val prefs = GameHubPreferences(appContext)
  private val telemetryReader = SystemTelemetryReader(appContext)
  private val appsHelper = InstalledAppsHelper(appContext)

  val savedGames: Flow<List<SavedGameEntity>> = dao.observeAll()
  val userPreferences: Flow<UserPreferences> = prefs.preferences

  suspend fun readTelemetry(): DeviceTelemetry =
    withContext(Dispatchers.IO) { telemetryReader.readTelemetry() }

  suspend fun readPermissions(): PermissionStatus =
    withContext(Dispatchers.IO) { telemetryReader.readPermissions() }

  suspend fun readNetwork(): NetworkSnapshot =
    withContext(Dispatchers.IO) { telemetryReader.readNetworkSnapshot() }

  suspend fun getInstalledApps(): List<InstalledAppInfo> =
    withContext(Dispatchers.IO) { appsHelper.queryLaunchableApps() }

  suspend fun loadAppIcon(packageName: String): ImageBitmap? =
    withContext(Dispatchers.IO) { appsHelper.loadAppIcon(packageName) }

  suspend fun pinGame(app: InstalledAppInfo) {
    dao.upsert(
      SavedGameEntity(
        packageName = app.packageName,
        displayName = app.label,
        isLikelyGame = app.isLikelyGame,
        categoryLabel = app.categoryLabel,
      )
    )
  }

  suspend fun removeGame(packageName: String) {
    dao.deleteByPackage(packageName)
  }

  suspend fun launchGame(packageName: String): Boolean {
    val ok = appsHelper.launchApp(packageName)
    if (ok) {
      dao.recordLaunch(packageName, System.currentTimeMillis())
    }
    return ok
  }

  suspend fun selectProfile(preset: GraphicsProfilePreset) = prefs.selectProfile(preset)
  suspend fun setThermalAlertCelsius(celsius: Int) = prefs.setThermalAlertCelsius(celsius)
  suspend fun setKeepScreenAwake(enabled: Boolean) = prefs.setKeepScreenAwake(enabled)
  suspend fun setSessionChecklistEnabled(enabled: Boolean) = prefs.setSessionChecklistEnabled(enabled)
  suspend fun setSelectedDnsId(id: String) = prefs.setSelectedDnsId(id)
  suspend fun setHudShowFps(enabled: Boolean) = prefs.setHudShowFps(enabled)
  suspend fun setHudShowFrameTime(enabled: Boolean) = prefs.setHudShowFrameTime(enabled)
  suspend fun setHudAnimatePreview(enabled: Boolean) = prefs.setHudAnimatePreview(enabled)
  suspend fun setHudTargetFps(fps: Int) = prefs.setHudTargetFps(fps)
  suspend fun setHudCorner(corner: HudCorner) = prefs.setHudCorner(corner)
  suspend fun setHudShowCrosshair(enabled: Boolean) = prefs.setHudShowCrosshair(enabled)
  suspend fun setCrosshairStyle(style: CrosshairStyle) = prefs.setCrosshairStyle(style)
  suspend fun setCrosshairColor(color: CrosshairColor) = prefs.setCrosshairColor(color)
  suspend fun setCrosshairSizeDp(sizeDp: Float) = prefs.setCrosshairSizeDp(sizeDp)
  suspend fun setCrosshairOpacity(opacity: Float) = prefs.setCrosshairOpacity(opacity)
}
