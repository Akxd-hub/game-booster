package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.EnergySavingsLeaf
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GraphicsProfilePreset
import com.example.data.model.accentColor
import com.example.data.system.SystemShortcuts
import com.example.ui.GameHubUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TelemetryReadoutMedium
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.ThermalAmber

@Composable
fun ProfilesScreen(
  uiState: GameHubUiState,
  onSelectProfile: (GraphicsProfilePreset) -> Unit,
  onThermalAlertChange: (Int) -> Unit,
  onKeepScreenAwakeChange: (Boolean) -> Unit,
  onSessionChecklistChange: (Boolean) -> Unit,
  onBackHome: () -> Unit,
  contentPadding: PaddingValues,
) {
  BackHandler(onBack = onBackHome)
  val context = LocalContext.current
  val prefs = uiState.preferences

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
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = stringResource(R.string.profiles_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = stringResource(R.string.profiles_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      item {
        HonestyNoticeCard(
          text = stringResource(R.string.profiles_honesty_note),
          currentRefreshHz = uiState.telemetry.refreshRateHz,
        )
      }

      item {
        SectionHeader(
          title = "Presets",
          subtitle = "Saved locally on this device via DataStore",
        )
      }

      item {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          GraphicsProfilePreset.entries.forEach { preset ->
            ProfilePresetCard(
              preset = preset,
              isSelected = prefs.activeProfile == preset,
              showChecklist = prefs.sessionChecklistEnabled,
              onSelect = { onSelectProfile(preset) },
            )
          }
        }
      }

      item {
        SectionHeader(title = stringResource(R.string.profiles_prefs_title))
      }

      item {
        TacticalCard {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Thermal Alert Threshold",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                  text = "${prefs.thermalAlertCelsius}°C",
                  style = TelemetryReadoutMedium,
                  color = if (prefs.thermalAlertCelsius >= 44) ThermalAmber else TelemetryCyan,
                )
              }
              Text(
                text = "Highlights the Home battery temperature card when readings reach this target.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
              Slider(
                value = prefs.thermalAlertCelsius.toFloat(),
                onValueChange = { onThermalAlertChange(it.toInt()) },
                valueRange = 36f..46f,
                steps = 9,
                colors = SliderDefaults.colors(
                  thumbColor = TelemetryCyan,
                  activeTrackColor = TelemetryCyan,
                  inactiveTrackColor = SlateElevated,
                ),
                modifier = Modifier.testTag("thermal_threshold_slider"),
              )
            }

            HorizontalDivider(color = HairlineBorder)

            PreferenceSwitchRow(
              title = "Keep screen awake in GameHub",
              subtitle = "Prevents auto-sleep while monitoring telemetry.",
              checked = prefs.keepScreenAwake,
              onCheckedChange = onKeepScreenAwakeChange,
              testTag = "keep_awake_switch",
            )

            HorizontalDivider(color = HairlineBorder)

            PreferenceSwitchRow(
              title = "Show preset checklists",
              subtitle = "Display actionable tips inside the selected preset.",
              checked = prefs.sessionChecklistEnabled,
              onCheckedChange = onSessionChecklistChange,
              testTag = "checklist_toggle_switch",
            )
          }
        }
      }

      item {
        SectionHeader(
          title = stringResource(R.string.profiles_guidance_title),
          subtitle = "Open official Android settings directly",
        )
      }

      item {
        TacticalCard {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            GuidanceShortcutRow(
              icon = Icons.Filled.DisplaySettings,
              title = "Display & Refresh Rate",
              subtitle = "Current panel reports ${uiState.telemetry.refreshRateHz} Hz. Choose Smooth/Peak refresh rate inside system Display settings.",
              badgeText = "${uiState.telemetry.refreshRateHz}Hz",
              accent = TelemetryCyan,
              onClick = { SystemShortcuts.openDisplaySettings(context) },
              testTag = "open_display_settings_btn",
            )
            HorizontalDivider(color = HairlineBorder)
            GuidanceShortcutRow(
              icon = Icons.Filled.BatterySaver,
              title = "Battery & App Optimization",
              subtitle = "Review Battery Saver schedules and keep active games unrestricted from aggressive background kills.",
              badgeText = "${uiState.telemetry.batteryLevelPercent}%",
              accent = TacticalEmerald,
              onClick = { SystemShortcuts.openBatterySettings(context) },
              testTag = "open_battery_settings_btn",
            )
            HorizontalDivider(color = HairlineBorder)
            GuidanceShortcutRow(
              icon = Icons.Filled.DeveloperMode,
              title = "Developer Options",
              subtitle = "Optional system tools like Show Refresh Rate or ANGLE preferences if enabled on your device.",
              badgeText = if (uiState.permissions.developerOptionsEnabled) "ON" else "OFF",
              accent = if (uiState.permissions.developerOptionsEnabled) TacticalEmerald else TextSecondary,
              onClick = { SystemShortcuts.openDeveloperOptions(context) },
              testTag = "open_developer_settings_btn",
            )
          }
        }
      }
    }
  }
}

@Composable
private fun HonestyNoticeCard(
  text: String,
  currentRefreshHz: Int,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = ThermalAmber.copy(alpha = 0.08f),
    border = BorderStroke(1.dp, ThermalAmber.copy(alpha = 0.3f)),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = Icons.Filled.Info,
        contentDescription = null,
        tint = ThermalAmber,
        modifier = Modifier
          .padding(top = 2.dp)
          .size(18.dp),
      )
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Transparent Guidance • Panel at ${currentRefreshHz} Hz",
          style = MaterialTheme.typography.titleSmall,
          color = ThermalAmber,
        )
        Text(
          text = text,
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
        )
      }
    }
  }
}

@Composable
private fun ProfilePresetCard(
  preset: GraphicsProfilePreset,
  isSelected: Boolean,
  showChecklist: Boolean,
  onSelect: () -> Unit,
) {
  val accent = preset.accentColor()
  val borderColor by animateColorAsState(
    targetValue = if (isSelected) accent.copy(alpha = 0.75f) else HairlineBorder,
    label = "preset_border",
  )
  val icon = when (preset) {
    GraphicsProfilePreset.BATTERY_SAVER -> Icons.Filled.EnergySavingsLeaf
    GraphicsProfilePreset.BALANCED -> Icons.Filled.Tune
    GraphicsProfilePreset.PERFORMANCE -> Icons.Filled.Speed
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .clickable(onClick = onSelect)
      .testTag("profile_preset_${preset.name.lowercase()}"),
    shape = RoundedCornerShape(20.dp),
    color = if (isSelected) accent.copy(alpha = 0.09f) else SlateCard,
    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(22.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = preset.title,
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            StatusPill(text = preset.shortTag, accentColor = accent)
          }
          Text(
            text = "${preset.targetRefreshGuide} • Alert ${preset.recommendedAlertCelsius}°C",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
          )
        }
        Icon(
          imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
          contentDescription = if (isSelected) "Selected" else "Not selected",
          tint = if (isSelected) accent else TextTertiary,
          modifier = Modifier.size(24.dp),
        )
      }

      Text(
        text = preset.summary,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )

      AnimatedVisibility(visible = isSelected && showChecklist) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianBg.copy(alpha = 0.55f))
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "RECOMMENDED SYSTEM CHECKLIST • ${preset.brightnessTip.uppercase()}",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
          )
          preset.checklist.forEach { tip ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Text(
                text = "▸",
                style = MaterialTheme.typography.bodySmall,
                color = accent,
              )
              Text(
                text = tip,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun PreferenceSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
      colors = SwitchDefaults.colors(
        checkedThumbColor = ObsidianBg,
        checkedTrackColor = TelemetryCyan,
        uncheckedTrackColor = SlateElevated,
        uncheckedThumbColor = TextSecondary,
      ),
    )
  }
}

@Composable
private fun GuidanceShortcutRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  badgeText: String,
  accent: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 8.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(accent.copy(alpha = 0.14f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(20.dp),
      )
    }
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        StatusPill(text = badgeText, accentColor = accent)
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = TextSecondary,
      )
    }
    Icon(
      imageVector = Icons.AutoMirrored.Filled.OpenInNew,
      contentDescription = "Open $title",
      tint = TextSecondary,
      modifier = Modifier.size(18.dp),
    )
  }
}
