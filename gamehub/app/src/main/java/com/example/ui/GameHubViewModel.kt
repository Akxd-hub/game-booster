package com.example.ui

import android.app.Application
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SavedGameEntity
import com.example.data.model.CrosshairColor
import com.example.data.model.CrosshairStyle
import com.example.data.model.DeviceTelemetry
import com.example.data.model.GameHubDestination
import com.example.data.model.GraphicsProfilePreset
import com.example.data.model.HudCorner
import com.example.data.model.InstalledAppInfo
import com.example.data.model.NetworkSnapshot
import com.example.data.model.PermissionStatus
import com.example.data.model.UserPreferences
import com.example.data.repository.GameHubRepository
import com.example.data.system.SystemShortcuts
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameHubUiState(
  val currentDestination: GameHubDestination = GameHubDestination.HOME,
  val telemetry: DeviceTelemetry = DeviceTelemetry(),
  val isRefreshingTelemetry: Boolean = false,
  val savedGames: List<SavedGameEntity> = emptyList(),
  val installedApps: List<InstalledAppInfo> = emptyList(),
  val isLoadingApps: Boolean = false,
  val appIcons: Map<String, ImageBitmap> = emptyMap(),
  val preferences: UserPreferences = UserPreferences(),
  val permissions: PermissionStatus = PermissionStatus(),
  val network: NetworkSnapshot = NetworkSnapshot(),
  val showAddAppsSheet: Boolean = false,
  val pickerQuery: String = "",
  val pickerOnlyGames: Boolean = false,
)

class GameHubViewModel(application: Application) : AndroidViewModel(application) {

  private val repository = GameHubRepository(application)

  private val _uiState = MutableStateFlow(GameHubUiState())
  val uiState: StateFlow<GameHubUiState> = _uiState.asStateFlow()

  private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val messages: SharedFlow<String> = _messages.asSharedFlow()

  init {
    viewModelScope.launch {
      repository.savedGames.collect { games ->
        _uiState.update { it.copy(savedGames = games) }
        games.forEach { loadIconIfMissing(it.packageName) }
      }
    }
    viewModelScope.launch {
      repository.userPreferences.collect { prefs ->
        _uiState.update { it.copy(preferences = prefs) }
      }
    }
    refreshSystemSnapshot()
  }

  fun navigateTo(destination: GameHubDestination) {
    _uiState.update { it.copy(currentDestination = destination) }
    if (destination == GameHubDestination.ADVANCED || destination == GameHubDestination.HOME) {
      refreshSystemSnapshot()
    }
  }

  fun refreshSystemSnapshot(showSpinner: Boolean = false) {
    viewModelScope.launch {
      if (showSpinner) _uiState.update { it.copy(isRefreshingTelemetry = true) }
      val telemetry = repository.readTelemetry()
      val permissions = repository.readPermissions()
      val network = repository.readNetwork()
      _uiState.update {
        it.copy(
          telemetry = telemetry,
          permissions = permissions,
          network = network,
          isRefreshingTelemetry = false,
        )
      }
    }
  }

  fun openAddAppsSheet() {
    _uiState.update { it.copy(showAddAppsSheet = true, pickerQuery = "") }
    loadInstalledApps()
  }

  fun closeAddAppsSheet() {
    _uiState.update { it.copy(showAddAppsSheet = false) }
  }

  fun updatePickerQuery(query: String) {
    _uiState.update { it.copy(pickerQuery = query) }
  }

  fun togglePickerOnlyGames() {
    _uiState.update { it.copy(pickerOnlyGames = !it.pickerOnlyGames) }
  }

  private fun loadInstalledApps() {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoadingApps = true) }
      val apps = repository.getInstalledApps()
      _uiState.update { it.copy(installedApps = apps, isLoadingApps = false) }
      apps.take(40).forEach { loadIconIfMissing(it.packageName) }
    }
  }

  fun requestAppIcon(packageName: String) {
    loadIconIfMissing(packageName)
  }

  private fun loadIconIfMissing(packageName: String) {
    if (_uiState.value.appIcons.containsKey(packageName)) return
    viewModelScope.launch {
      val icon = repository.loadAppIcon(packageName) ?: return@launch
      _uiState.update { state ->
        if (state.appIcons.containsKey(packageName)) state
        else state.copy(appIcons = state.appIcons + (packageName to icon))
      }
    }
  }

  fun togglePinGame(app: InstalledAppInfo) {
    viewModelScope.launch {
      val exists = _uiState.value.savedGames.any { it.packageName == app.packageName }
      if (exists) {
        repository.removeGame(app.packageName)
        _messages.tryEmit("Removed ${app.label}")
      } else {
        repository.pinGame(app)
        loadIconIfMissing(app.packageName)
        _messages.tryEmit("Pinned ${app.label} to GameHub")
      }
    }
  }

  fun removeSavedGame(game: SavedGameEntity) {
    viewModelScope.launch {
      repository.removeGame(game.packageName)
      _messages.tryEmit("Removed ${game.displayName}")
    }
  }

  fun launchSavedGame(game: SavedGameEntity) {
    viewModelScope.launch {
      val launched = repository.launchGame(game.packageName)
      if (!launched) {
        _messages.tryEmit("Unable to launch ${game.displayName}. It may be uninstalled.")
      }
    }
  }

  fun selectProfile(preset: GraphicsProfilePreset) {
    viewModelScope.launch {
      repository.selectProfile(preset)
      _messages.tryEmit("Profile saved: ${preset.title}")
    }
  }

  fun setThermalAlertCelsius(celsius: Int) {
    viewModelScope.launch { repository.setThermalAlertCelsius(celsius) }
  }

  fun setKeepScreenAwake(enabled: Boolean) {
    viewModelScope.launch { repository.setKeepScreenAwake(enabled) }
  }

  fun setSessionChecklistEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setSessionChecklistEnabled(enabled) }
  }

  fun setSelectedDnsId(id: String) {
    viewModelScope.launch { repository.setSelectedDnsId(id) }
  }

  fun toggleDnd() {
    val result = SystemShortcuts.toggleGamingDnd(getApplication())
    result.onSuccess { isEnabled ->
      val msg = if (isEnabled) "Priority Do Not Disturb enabled" else "Do Not Disturb turned off"
      _messages.tryEmit(msg)
      refreshSystemSnapshot()
    }.onFailure { err ->
      _messages.tryEmit(err.message ?: "Open DND access settings to allow toggling")
    }
  }

  fun setHudShowFps(enabled: Boolean) {
    viewModelScope.launch { repository.setHudShowFps(enabled) }
  }

  fun setHudShowFrameTime(enabled: Boolean) {
    viewModelScope.launch { repository.setHudShowFrameTime(enabled) }
  }

  fun setHudAnimatePreview(enabled: Boolean) {
    viewModelScope.launch { repository.setHudAnimatePreview(enabled) }
  }

  fun setHudTargetFps(fps: Int) {
    viewModelScope.launch { repository.setHudTargetFps(fps) }
  }

  fun setHudCorner(corner: HudCorner) {
    viewModelScope.launch { repository.setHudCorner(corner) }
  }

  fun setHudShowCrosshair(enabled: Boolean) {
    viewModelScope.launch { repository.setHudShowCrosshair(enabled) }
  }

  fun setCrosshairStyle(style: CrosshairStyle) {
    viewModelScope.launch { repository.setCrosshairStyle(style) }
  }

  fun setCrosshairColor(color: CrosshairColor) {
    viewModelScope.launch { repository.setCrosshairColor(color) }
  }

  fun setCrosshairSizeDp(sizeDp: Float) {
    viewModelScope.launch { repository.setCrosshairSizeDp(sizeDp) }
  }

  fun setCrosshairOpacity(opacity: Float) {
    viewModelScope.launch { repository.setCrosshairOpacity(opacity) }
  }

  fun showToastMessage(message: String) {
    _messages.tryEmit(message)
  }
}
