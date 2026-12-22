package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CrosshairColor
import com.example.data.model.CrosshairStyle
import com.example.data.model.GraphicsProfilePreset
import com.example.data.model.HudCorner
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameHubDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "gamehub_preferences"
)

class GameHubPreferences(private val context: Context) {

  private object Keys {
    val activeProfile = stringPreferencesKey("active_profile")
    val thermalAlertCelsius = intPreferencesKey("thermal_alert_celsius")
    val keepScreenAwake = booleanPreferencesKey("keep_screen_awake")
    val sessionChecklist = booleanPreferencesKey("session_checklist")
    val selectedDnsId = stringPreferencesKey("selected_dns_id")

    val hudShowFps = booleanPreferencesKey("hud_show_fps")
    val hudShowFrameTime = booleanPreferencesKey("hud_show_frame_time")
    val hudAnimatePreview = booleanPreferencesKey("hud_animate_preview")
    val hudTargetFps = intPreferencesKey("hud_target_fps")
    val hudCorner = stringPreferencesKey("hud_corner")
    val hudShowCrosshair = booleanPreferencesKey("hud_show_crosshair")
    val crosshairStyle = stringPreferencesKey("crosshair_style")
    val crosshairColor = stringPreferencesKey("crosshair_color")
    val crosshairSizeDp = floatPreferencesKey("crosshair_size_dp")
    val crosshairOpacity = floatPreferencesKey("crosshair_opacity")
  }

  val preferences: Flow<UserPreferences> = context.gameHubDataStore.data.map { prefs ->
    UserPreferences(
      activeProfile = prefs[Keys.activeProfile]
        ?.let { runCatching { GraphicsProfilePreset.valueOf(it) }.getOrNull() }
        ?: GraphicsProfilePreset.BALANCED,
      thermalAlertCelsius = prefs[Keys.thermalAlertCelsius] ?: 41,
      keepScreenAwake = prefs[Keys.keepScreenAwake] ?: false,
      sessionChecklistEnabled = prefs[Keys.sessionChecklist] ?: true,
      selectedDnsId = prefs[Keys.selectedDnsId] ?: "cloudflare",
      hudShowFps = prefs[Keys.hudShowFps] ?: true,
      hudShowFrameTime = prefs[Keys.hudShowFrameTime] ?: true,
      hudAnimatePreview = prefs[Keys.hudAnimatePreview] ?: true,
      hudTargetFps = prefs[Keys.hudTargetFps] ?: 90,
      hudCorner = prefs[Keys.hudCorner]
        ?.let { runCatching { HudCorner.valueOf(it) }.getOrNull() }
        ?: HudCorner.TOP_LEFT,
      hudShowCrosshair = prefs[Keys.hudShowCrosshair] ?: true,
      crosshairStyle = prefs[Keys.crosshairStyle]
        ?.let { runCatching { CrosshairStyle.valueOf(it) }.getOrNull() }
        ?: CrosshairStyle.CROSS,
      crosshairColor = prefs[Keys.crosshairColor]
        ?.let { runCatching { CrosshairColor.valueOf(it) }.getOrNull() }
        ?: CrosshairColor.CYAN,
      crosshairSizeDp = prefs[Keys.crosshairSizeDp] ?: 28f,
      crosshairOpacity = prefs[Keys.crosshairOpacity] ?: 0.9f,
    )
  }

  suspend fun selectProfile(preset: GraphicsProfilePreset) {
    context.gameHubDataStore.edit { prefs ->
      prefs[Keys.activeProfile] = preset.name
      prefs[Keys.thermalAlertCelsius] = preset.recommendedAlertCelsius
    }
  }

  suspend fun setThermalAlertCelsius(celsius: Int) {
    context.gameHubDataStore.edit { it[Keys.thermalAlertCelsius] = celsius.coerceIn(36, 46) }
  }

  suspend fun setKeepScreenAwake(enabled: Boolean) {
    context.gameHubDataStore.edit { it[Keys.keepScreenAwake] = enabled }
  }

  suspend fun setSessionChecklistEnabled(enabled: Boolean) {
    context.gameHubDataStore.edit { it[Keys.sessionChecklist] = enabled }
  }

  suspend fun setSelectedDnsId(id: String) {
    context.gameHubDataStore.edit { it[Keys.selectedDnsId] = id }
  }

  suspend fun setHudShowFps(enabled: Boolean) {
    context.gameHubDataStore.edit { it[Keys.hudShowFps] = enabled }
  }

  suspend fun setHudShowFrameTime(enabled: Boolean) {
    context.gameHubDataStore.edit { it[Keys.hudShowFrameTime] = enabled }
  }

  suspend fun setHudAnimatePreview(enabled: Boolean) {
    context.gameHubDataStore.edit { it[Keys.hudAnimatePreview] = enabled }
  }

  suspend fun setHudTargetFps(fps: Int) {
    context.gameHubDataStore.edit { it[Keys.hudTargetFps] = fps }
  }

  suspend fun setHudCorner(corner: HudCorner) {
    context.gameHubDataStore.edit { it[Keys.hudCorner] = corner.name }
  }

  suspend fun setHudShowCrosshair(enabled: Boolean) {
    context.gameHubDataStore.edit { it[Keys.hudShowCrosshair] = enabled }
  }

  suspend fun setCrosshairStyle(style: CrosshairStyle) {
    context.gameHubDataStore.edit { it[Keys.crosshairStyle] = style.name }
  }

  suspend fun setCrosshairColor(color: CrosshairColor) {
    context.gameHubDataStore.edit { it[Keys.crosshairColor] = color.name }
  }

  suspend fun setCrosshairSizeDp(sizeDp: Float) {
    context.gameHubDataStore.edit { it[Keys.crosshairSizeDp] = sizeDp.coerceIn(16f, 48f) }
  }

  suspend fun setCrosshairOpacity(opacity: Float) {
    context.gameHubDataStore.edit { it[Keys.crosshairOpacity] = opacity.coerceIn(0.35f, 1.0f) }
  }
}
