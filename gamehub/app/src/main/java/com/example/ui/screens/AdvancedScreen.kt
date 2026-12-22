package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.model.DnsProviderTip
import com.example.data.system.SystemShortcuts
import com.example.ui.GameHubUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.ThermalAmber

@Composable
fun AdvancedScreen(
  uiState: GameHubUiState,
  onSelectDns: (String) -> Unit,
  onToggleDnd: () -> Unit,
  onShowMessage: (String) -> Unit,
  onBackHome: () -> Unit,
  contentPadding: PaddingValues,
) {
  BackHandler(onBack = onBackHome)
  val context = LocalContext.current
  val permissions = uiState.permissions
  val network = uiState.network
  val selectedDns = DnsProviderTip.all.find { it.id == uiState.preferences.selectedDnsId }
    ?: DnsProviderTip.all.first()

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
            text = stringResource(R.string.advanced_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = stringResource(R.string.advanced_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      // Permission Status Card
      item {
        SectionHeader(
          title = stringResource(R.string.permissions_card_title),
          subtitle = "Live Android access checks — optional and user-controlled",
        )
      }

      item {
        TacticalCard(modifier = Modifier.testTag("permissions_status_card")) {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            PermissionStatusRow(
              icon = Icons.Filled.Layers,
              title = "Display Over Other Apps",
              description = "Required only if you ever enable a real floating window. GameHub currently uses an in-app preview only.",
              granted = permissions.overlayGranted,
              onAction = { SystemShortcuts.openOverlaySettings(context) },
              testTag = "permission_overlay_btn",
            )
            HorizontalDivider(color = HairlineBorder)
            PermissionStatusRow(
              icon = Icons.Filled.BarChart,
              title = "Usage Access",
              description = "Used by launchers/assistants to detect foreground games. Optional — manual pinning works without it.",
              granted = permissions.usageAccessGranted,
              onAction = { SystemShortcuts.openUsageAccessSettings(context) },
              testTag = "permission_usage_btn",
            )
            HorizontalDivider(color = HairlineBorder)
            PermissionStatusRow(
              icon = Icons.Filled.NotificationsOff,
              title = "Do Not Disturb Policy Access",
              description = "Allows the shortcut below to toggle Priority DND cleanly before a match starts.",
              granted = permissions.dndAccessGranted,
              onAction = { SystemShortcuts.openDndAccessSettings(context) },
              testTag = "permission_dnd_btn",
            )
          }
        }
      }

      // Do Not Disturb Shortcut Card
      item {
        SectionHeader(title = stringResource(R.string.dnd_card_title))
      }

      item {
        TacticalCard(modifier = Modifier.testTag("dnd_shortcut_card")) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            val dndColor = when {
              !permissions.dndAccessGranted -> ThermalAmber
              permissions.dndIsSuppressing -> TacticalEmerald
              else -> TelemetryCyan
            }
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(dndColor.copy(alpha = 0.16f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Filled.DoNotDisturbOn,
                contentDescription = null,
                tint = dndColor,
                modifier = Modifier.size(24.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (permissions.dndAccessGranted) {
                  "Mode: ${permissions.dndFilterName}"
                } else {
                  "Access required to toggle"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
              Text(
                text = "Silence non-priority alerts while keeping alarms or starred callers reachable.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
          }

          Spacer(Modifier.height(14.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onToggleDnd,
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("toggle_dnd_button"),
              colors = ButtonDefaults.buttonColors(
                containerColor = if (permissions.dndIsSuppressing) TacticalEmerald else TelemetryCyan,
                contentColor = OnAccentDark,
              ),
              shape = RoundedCornerShape(14.dp),
            ) {
              Text(
                text = when {
                  !permissions.dndAccessGranted -> "Grant Access"
                  permissions.dndIsSuppressing -> "Disable DND"
                  else -> "Enable Priority DND"
                },
                style = MaterialTheme.typography.labelLarge,
              )
            }
            OutlinedButton(
              onClick = { SystemShortcuts.openDndSystemSettings(context) },
              modifier = Modifier
                .height(48.dp)
                .testTag("open_dnd_settings_button"),
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.dp, HairlineBorder),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open DND settings",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      // DNS & Network Tips Card
      item {
        SectionHeader(
          title = stringResource(R.string.dns_card_title),
          subtitle = "Private DNS (DNS-over-TLS) reference guide",
        )
      }

      item {
        TacticalCard(modifier = Modifier.testTag("dns_network_card")) {
          val netIcon = when (network.transportLabel) {
            "Wi-Fi" -> Icons.Filled.Wifi
            "Ethernet" -> Icons.Filled.SettingsEthernet
            "Cellular" -> Icons.Filled.SignalCellularAlt
            "Offline" -> Icons.Filled.WifiOff
            else -> Icons.Filled.Dns
          }
          val netColor = if (network.isConnected && network.isValidated) TacticalEmerald else ThermalAmber

          // Current network status banner
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(ObsidianBg.copy(alpha = 0.6f))
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = netIcon,
              contentDescription = null,
              tint = netColor,
              modifier = Modifier.size(22.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = network.transportLabel,
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                StatusPill(
                  text = if (network.isMetered) "Metered" else "Unmetered",
                  accentColor = if (network.isMetered) ThermalAmber else TelemetryCyan,
                )
              }
              Text(
                text = network.signalNote.ifBlank { "Open Network Settings to configure Private DNS." },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
              )
            }
          }

          Spacer(Modifier.height(14.dp))

          Text(
            text = "CHOOSE A REFERENCE HOSTNAME",
            style = MaterialTheme.typography.labelSmall,
            color = TextTertiary,
          )
          Spacer(Modifier.height(8.dp))

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DnsProviderTip.all.forEach { provider ->
              val isSelected = provider.id == selectedDns.id
              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { onSelectDns(provider.id) }
                  .testTag("dns_provider_${provider.id}"),
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) TelemetryCyan.copy(alpha = 0.1f) else ObsidianBg.copy(alpha = 0.45f),
                border = BorderStroke(
                  1.dp,
                  if (isSelected) TelemetryCyan.copy(alpha = 0.55f) else HairlineBorder,
                ),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Text(
                        text = provider.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isSelected) TelemetryCyan else MaterialTheme.colorScheme.onBackground,
                      )
                      Text(
                        text = provider.ipv4,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextTertiary,
                      )
                    }
                    Text(
                      text = provider.hostname,
                      fontFamily = JetBrainsMonoFamily,
                      style = MaterialTheme.typography.bodySmall,
                      color = TextPrimaryOrMuted(isSelected),
                    )
                    Text(
                      text = provider.description,
                      style = MaterialTheme.typography.bodySmall,
                      color = TextSecondary,
                    )
                  }
                  IconButton(
                    onClick = {
                      SystemShortcuts.copyToClipboard(context, provider.name, provider.hostname)
                      onShowMessage("Copied ${provider.hostname} to clipboard")
                    },
                    modifier = Modifier.testTag("copy_dns_${provider.id}"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.ContentCopy,
                      contentDescription = stringResource(R.string.cd_copy_dns),
                      tint = if (isSelected) TelemetryCyan else TextSecondary,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }

          Spacer(Modifier.height(14.dp))

          Text(
            text = "How to apply: copy a hostname above, open Network settings → Private DNS → Private DNS provider hostname, paste it, and tap Save. Note: DNS improves lookup speed/reliability but cannot reduce physical server ping.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )

          Spacer(Modifier.height(12.dp))

          OutlinedButton(
            onClick = { SystemShortcuts.openNetworkSettings(context) },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("open_network_settings_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TelemetryCyan),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.OpenInNew,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Open Network & Private DNS Settings",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TextPrimaryOrMuted(selected: Boolean): Color =
  if (selected) MaterialTheme.colorScheme.onBackground else TextSecondary

@Composable
private fun PermissionStatusRow(
  icon: ImageVector,
  title: String,
  description: String,
  granted: Boolean,
  onAction: () -> Unit,
  testTag: String,
) {
  val accent = if (granted) TacticalEmerald else ThermalAmber
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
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
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(2.dp))
        StatusPill(
          text = if (granted) "Granted" else "Not Granted",
          accentColor = accent,
          showDot = true,
        )
      }
      OutlinedButton(
        onClick = onAction,
        modifier = Modifier
          .height(48.dp)
          .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
        contentPadding = PaddingValues(horizontal = 12.dp),
      ) {
        Text(
          text = if (granted) "Review" else "Open",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
    Text(
      text = description,
      style = MaterialTheme.typography.bodySmall,
      color = TextSecondary,
    )
  }
}
