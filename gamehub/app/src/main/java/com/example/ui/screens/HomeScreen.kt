package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SavedGameEntity
import com.example.data.model.DeviceTelemetry
import com.example.data.model.GraphicsProfilePreset
import com.example.data.model.InstalledAppInfo
import com.example.data.model.ThermalLevel
import com.example.data.model.accentColor
import com.example.ui.GameHubUiState
import com.example.ui.components.AppIconAvatar
import com.example.ui.components.LivePulseDot
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineBright
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TelemetryReadoutLarge
import com.example.ui.theme.TelemetryReadoutMedium
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.ThermalAmber
import com.example.ui.theme.ThermalCrimson
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  uiState: GameHubUiState,
  onRefreshTelemetry: () -> Unit,
  onOpenAddApps: () -> Unit,
  onCloseAddApps: () -> Unit,
  onPickerQueryChange: (String) -> Unit,
  onTogglePickerOnlyGames: () -> Unit,
  onTogglePinGame: (InstalledAppInfo) -> Unit,
  onRequestIcon: (String) -> Unit,
  onLaunchGame: (SavedGameEntity) -> Unit,
  onRemoveGame: (SavedGameEntity) -> Unit,
  onOpenProfiles: () -> Unit,
  contentPadding: PaddingValues,
) {
  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 760.dp),
      contentPadding = PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = contentPadding.calculateTopPadding() + 12.dp,
        bottom = contentPadding.calculateBottomPadding() + 24.dp,
      ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        DashboardHeader(
          telemetry = uiState.telemetry,
          isRefreshing = uiState.isRefreshingTelemetry,
          onRefresh = onRefreshTelemetry,
        )
      }

      item {
        TelemetryHeroCard(
          telemetry = uiState.telemetry,
          alertThresholdCelsius = uiState.preferences.thermalAlertCelsius,
        )
      }

      item {
        ActiveProfileShortcutStrip(
          preset = uiState.preferences.activeProfile,
          alertCelsius = uiState.preferences.thermalAlertCelsius,
          onClick = onOpenProfiles,
        )
      }

      item {
        SectionHeader(
          title = stringResource(R.string.games_section_title),
          subtitle = if (uiState.savedGames.isEmpty()) {
            "Pin installed games or apps for quick launch"
          } else {
            "${uiState.savedGames.size} pinned • standard Android launch intents"
          },
          trailing = {
            FilledTonalButton(
              onClick = onOpenAddApps,
              modifier = Modifier.testTag("add_game_button"),
              colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = TelemetryCyan.copy(alpha = 0.16f),
                contentColor = TelemetryCyan,
              ),
              border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.4f)),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.games_add_button),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          },
        )
      }

      if (uiState.savedGames.isEmpty()) {
        item {
          EmptyGamesCard(onBrowseApps = onOpenAddApps)
        }
      } else {
        items(
          items = uiState.savedGames,
          key = { it.packageName },
        ) { game ->
          SavedGameCard(
            game = game,
            icon = uiState.appIcons[game.packageName],
            onLaunch = { onLaunchGame(game) },
            onRemove = { onRemoveGame(game) },
          )
        }
      }
    }
  }

  if (uiState.showAddAppsSheet) {
    InstalledAppsBottomSheet(
      apps = uiState.installedApps,
      isLoading = uiState.isLoadingApps,
      pinnedPackages = remember(uiState.savedGames) {
        uiState.savedGames.map { it.packageName }.toSet()
      },
      appIcons = uiState.appIcons,
      query = uiState.pickerQuery,
      onlyGames = uiState.pickerOnlyGames,
      onQueryChange = onPickerQueryChange,
      onToggleOnlyGames = onTogglePickerOnlyGames,
      onTogglePin = onTogglePinGame,
      onRequestIcon = onRequestIcon,
      onDismiss = onCloseAddApps,
    )
  }
}

@Composable
private fun DashboardHeader(
  telemetry: DeviceTelemetry,
  isRefreshing: Boolean,
  onRefresh: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "GAMEHUB",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        StatusPill(
          text = stringResource(R.string.status_live),
          accentColor = TacticalEmerald,
          showDot = false,
        )
        LivePulseDot(color = TacticalEmerald, size = 7.dp)
      }
      val specLine = buildString {
        if (telemetry.deviceModel.isNotBlank()) append(telemetry.deviceModel)
        if (telemetry.androidRelease.isNotBlank()) append(" • ${telemetry.androidRelease}")
        if (telemetry.refreshRateHz > 0) append(" • ${telemetry.refreshRateHz}Hz")
      }.ifBlank { stringResource(R.string.header_subtitle) }
      Text(
        text = specLine,
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = 2.dp),
      )
    }

    IconButton(
      onClick = onRefresh,
      modifier = Modifier
        .clip(RoundedCornerShape(14.dp))
        .background(SlateCard)
        .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
        .testTag("refresh_telemetry_button"),
    ) {
      if (isRefreshing) {
        CircularProgressIndicator(
          modifier = Modifier.size(18.dp),
          strokeWidth = 2.dp,
          color = TelemetryCyan,
        )
      } else {
        Icon(
          imageVector = Icons.Filled.Refresh,
          contentDescription = stringResource(R.string.cd_refresh_telemetry),
          tint = TelemetryCyan,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun TelemetryHeroCard(
  telemetry: DeviceTelemetry,
  alertThresholdCelsius: Int,
) {
  val tempAccent = when {
    telemetry.batteryTempCelsius <= 0f -> TextSecondary
    telemetry.batteryTempCelsius >= alertThresholdCelsius -> ThermalCrimson
    telemetry.batteryTempCelsius >= alertThresholdCelsius - 3 -> ThermalAmber
    else -> TelemetryCyan
  }
  val thermalColor = when (telemetry.thermalLevel) {
    ThermalLevel.NOMINAL -> TacticalEmerald
    ThermalLevel.LIGHT -> TelemetryCyan
    ThermalLevel.MODERATE -> ThermalAmber
    ThermalLevel.SEVERE, ThermalLevel.CRITICAL, ThermalLevel.EMERGENCY -> ThermalCrimson
    ThermalLevel.UNKNOWN -> TextSecondary
  }
  val ramBarColor = when {
    telemetry.isLowMemory || telemetry.usedRamFraction > 0.85f -> ThermalCrimson
    telemetry.usedRamFraction > 0.70f -> ThermalAmber
    else -> TacticalEmerald
  }
  val animatedRamFraction by animateFloatAsState(
    targetValue = telemetry.usedRamFraction,
    animationSpec = tween(durationMillis = 450),
    label = "ram_meter",
  )

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("device_telemetry_card"),
    shape = RoundedCornerShape(24.dp),
    color = SlateCard,
    border = BorderStroke(1.dp, HairlineBright),
  ) {
    Box {
      Image(
        painter = painterResource(id = R.drawable.img_telemetry_bg),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
        alpha = 0.55f,
      )
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                ObsidianBg.copy(alpha = 0.45f),
                SlateCard.copy(alpha = 0.88f),
                SlateCard.copy(alpha = 0.96f),
              ),
            ),
          ),
      )

      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // Header row
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.telemetry_title).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = TelemetryCyan,
          )
          StatusPill(
            text = telemetry.thermalLevel.label,
            accentColor = thermalColor,
            showDot = true,
          )
        }

        // Primary metrics split: Battery Temp | Available RAM
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Battery Temperature Box
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(16.dp))
              .background(ObsidianBg.copy(alpha = 0.62f))
              .border(1.dp, tempAccent.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
              .padding(14.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Thermostat,
                contentDescription = null,
                tint = tempAccent,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = stringResource(R.string.telemetry_battery_temp),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(Modifier.height(8.dp))
            Text(
              text = if (telemetry.batteryTempCelsius > 0f) {
                String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius)
              } else {
                "— °C"
              },
              style = TelemetryReadoutLarge,
              color = tempAccent,
            )
            Spacer(Modifier.height(6.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              if (telemetry.isCharging) {
                Icon(
                  imageVector = Icons.Filled.BatteryChargingFull,
                  contentDescription = "Charging",
                  tint = ThermalAmber,
                  modifier = Modifier.size(14.dp),
                )
              }
              Text(
                text = buildString {
                  append("${telemetry.batteryLevelPercent}% battery")
                  if (telemetry.isCharging) append(" • Charging")
                },
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          // Available Memory Box
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(16.dp))
              .background(ObsidianBg.copy(alpha = 0.62f))
              .border(1.dp, ramBarColor.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
              .padding(14.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Memory,
                contentDescription = null,
                tint = ramBarColor,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = stringResource(R.string.telemetry_memory),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Spacer(Modifier.height(8.dp))
            val availGb = telemetry.availableRamMb / 1024f
            val totalGb = telemetry.totalRamMb / 1024f
            Text(
              text = if (totalGb > 0f) String.format(Locale.US, "%.1f GB", availGb) else "— GB",
              style = TelemetryReadoutLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text = if (totalGb > 0f) {
                String.format(
                  Locale.US,
                  "of %.1f GB • %d%% used",
                  totalGb,
                  (telemetry.usedRamFraction * 100).toInt(),
                )
              } else {
                "Reading memory…"
              },
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Memory indicator bar
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "MEMORY PRESSURE",
              style = MaterialTheme.typography.labelSmall,
              color = TextTertiary,
            )
            if (telemetry.isLowMemory) {
              StatusPill(
                text = stringResource(R.string.telemetry_low_mem),
                accentColor = ThermalCrimson,
                icon = Icons.Filled.WarningAmber,
              )
            } else {
              Text(
                text = "${telemetry.usedRamMb} / ${telemetry.totalRamMb} MB",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
              )
            }
          }
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(SlateElevated),
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(animatedRamFraction)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(
                  Brush.horizontalGradient(
                    listOf(TelemetryCyan, ramBarColor),
                  ),
                ),
            )
          }
        }

        HorizontalDivider(color = HairlineBorder)

        // Thermal Guidance Footer
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          val alertActive = telemetry.batteryTempCelsius >= alertThresholdCelsius &&
            telemetry.batteryTempCelsius > 0f
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(RoundedCornerShape(10.dp))
              .background((if (alertActive) ThermalCrimson else thermalColor).copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = if (alertActive) Icons.Filled.WarningAmber else Icons.Filled.Thermostat,
              contentDescription = null,
              tint = if (alertActive) ThermalCrimson else thermalColor,
              modifier = Modifier.size(18.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (alertActive) {
                "Above ${alertThresholdCelsius}°C profile alert threshold"
              } else {
                "${stringResource(R.string.telemetry_thermal)}: ${telemetry.thermalLevel.label}"
              },
              style = MaterialTheme.typography.titleSmall,
              color = if (alertActive) ThermalCrimson else MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = telemetry.thermalLevel.guidance + if (telemetry.thermalApiSupported) {
                " (PowerManager)"
              } else {
                " (Battery est.)"
              },
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ActiveProfileShortcutStrip(
  preset: GraphicsProfilePreset,
  alertCelsius: Int,
  onClick: () -> Unit,
) {
  val accent = preset.accentColor()
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag("active_profile_shortcut"),
    shape = RoundedCornerShape(16.dp),
    color = SlateSurface,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.Tune,
          contentDescription = null,
          tint = accent,
          modifier = Modifier.size(18.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Profile: ${preset.title}",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = "${preset.shortTag} • Alert at ${alertCelsius}°C • Local preference",
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = "Open profiles",
        tint = accent,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}

@Composable
private fun SavedGameCard(
  game: SavedGameEntity,
  icon: ImageBitmap?,
  onLaunch: () -> Unit,
  onRemove: () -> Unit,
) {
  TacticalCard(
    modifier = Modifier.testTag("saved_game_card_${game.packageName}"),
    borderColor = if (game.isLikelyGame) TelemetryCyan.copy(alpha = 0.25f) else HairlineBorder,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AppIconAvatar(
        icon = icon,
        contentDescription = "${game.displayName} icon",
        size = 52.dp,
        isGame = game.isLikelyGame,
      )
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = game.displayName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
          )
          StatusPill(
            text = game.categoryLabel,
            accentColor = if (game.isLikelyGame) TacticalEmerald else TextSecondary,
          )
        }
        Text(
          text = game.packageName,
          style = MaterialTheme.typography.labelSmall,
          color = TextTertiary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (game.launchCount > 0) {
          Text(
            text = "Launched ${game.launchCount}x from GameHub",
            style = MaterialTheme.typography.labelSmall,
            color = TelemetryCyan.copy(alpha = 0.85f),
          )
        }
      }
    }

    Spacer(Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Button(
        onClick = onLaunch,
        modifier = Modifier
          .weight(1f)
          .height(48.dp)
          .testTag("launch_game_${game.packageName}"),
        colors = ButtonDefaults.buttonColors(
          containerColor = TelemetryCyan,
          contentColor = OnAccentDark,
        ),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.PlayArrow,
          contentDescription = stringResource(R.string.cd_launch_game),
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.games_launch),
          style = MaterialTheme.typography.labelLarge,
        )
      }

      IconButton(
        onClick = onRemove,
        modifier = Modifier
          .clip(RoundedCornerShape(14.dp))
          .background(SlateElevated)
          .border(1.dp, HairlineBorder, RoundedCornerShape(14.dp))
          .testTag("remove_game_${game.packageName}"),
      ) {
        Icon(
          imageVector = Icons.Filled.DeleteOutline,
          contentDescription = stringResource(R.string.cd_remove_game),
          tint = TextSecondary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
private fun EmptyGamesCard(onBrowseApps: () -> Unit) {
  TacticalCard(
    borderColor = HairlineBright,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 18.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(TelemetryCyan.copy(alpha = 0.12f))
          .border(1.dp, TelemetryCyan.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.SportsEsports,
          contentDescription = null,
          tint = TelemetryCyan,
          modifier = Modifier.size(32.dp),
        )
      }
      Text(
        text = stringResource(R.string.games_empty_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = stringResource(R.string.games_empty_tip),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        modifier = Modifier.padding(horizontal = 8.dp),
      )
      Spacer(Modifier.height(4.dp))
      Button(
        onClick = onBrowseApps,
        modifier = Modifier
          .height(48.dp)
          .testTag("empty_browse_apps_button"),
        colors = ButtonDefaults.buttonColors(
          containerColor = TelemetryCyan,
          contentColor = OnAccentDark,
        ),
        shape = RoundedCornerShape(14.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Add,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.games_empty_cta),
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InstalledAppsBottomSheet(
  apps: List<InstalledAppInfo>,
  isLoading: Boolean,
  pinnedPackages: Set<String>,
  appIcons: Map<String, ImageBitmap>,
  query: String,
  onlyGames: Boolean,
  onQueryChange: (String) -> Unit,
  onToggleOnlyGames: () -> Unit,
  onTogglePin: (InstalledAppInfo) -> Unit,
  onRequestIcon: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val filtered = remember(apps, query, onlyGames) {
    val trimmed = query.trim().lowercase()
    apps.filter { app ->
      val passesGameFilter = !onlyGames || app.isLikelyGame
      val passesQuery = trimmed.isEmpty() ||
        app.label.lowercase().contains(trimmed) ||
        app.packageName.lowercase().contains(trimmed)
      passesGameFilter && passesQuery
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = SlateSurface,
    contentColor = MaterialTheme.colorScheme.onBackground,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = stringResource(R.string.games_picker_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "${apps.size} launchable apps discovered",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Filled.Close,
            contentDescription = "Close",
            tint = TextSecondary,
          )
        }
      }

      OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("installed_apps_search"),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        placeholder = {
          Text(
            text = stringResource(R.string.games_picker_search),
            color = TextTertiary,
          )
        },
        leadingIcon = {
          Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = TextSecondary,
          )
        },
        trailingIcon = if (query.isNotEmpty()) {
          {
            IconButton(onClick = { onQueryChange("") }) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Clear search",
                tint = TextSecondary,
              )
            }
          }
        } else null,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = TelemetryCyan,
          unfocusedBorderColor = HairlineBorder,
          focusedContainerColor = SlateCard,
          unfocusedContainerColor = SlateCard,
          cursorColor = TelemetryCyan,
        ),
      )

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = onlyGames,
          onClick = onToggleOnlyGames,
          label = { Text(stringResource(R.string.games_picker_only_games)) },
          leadingIcon = {
            Icon(
              imageVector = if (onlyGames) Icons.Filled.Check else Icons.Filled.SportsEsports,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = TelemetryCyan.copy(alpha = 0.2f),
            selectedLabelColor = TelemetryCyan,
            selectedLeadingIconColor = TelemetryCyan,
          ),
          modifier = Modifier.testTag("picker_games_filter_chip"),
        )
        Text(
          text = "${filtered.size} shown",
          style = MaterialTheme.typography.labelSmall,
          color = TextTertiary,
        )
      }

      if (isLoading) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
          contentAlignment = Alignment.Center,
        ) {
          CircularProgressIndicator(color = TelemetryCyan)
        }
      } else if (filtered.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.games_picker_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .height(360.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(
            items = filtered,
            key = { it.packageName },
          ) { app ->
            LaunchedEffect(app.packageName) {
              onRequestIcon(app.packageName)
            }
            val isPinned = pinnedPackages.contains(app.packageName)
            Surface(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { onTogglePin(app) },
              shape = RoundedCornerShape(14.dp),
              color = if (isPinned) TelemetryCyan.copy(alpha = 0.08f) else SlateCard,
              border = BorderStroke(
                1.dp,
                if (isPinned) TelemetryCyan.copy(alpha = 0.45f) else HairlineBorder,
              ),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                AppIconAvatar(
                  icon = appIcons[app.packageName],
                  contentDescription = app.label,
                  size = 42.dp,
                  isGame = app.isLikelyGame,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Text(
                      text = app.label,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onBackground,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    if (app.isLikelyGame) {
                      StatusPill(text = "GAME", accentColor = TacticalEmerald)
                    }
                  }
                  Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                      if (isPinned) TacticalEmerald.copy(alpha = 0.16f) else SlateElevated,
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                  Text(
                    text = if (isPinned) "PINNED" else "ADD",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPinned) TacticalEmerald else TelemetryCyan,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
