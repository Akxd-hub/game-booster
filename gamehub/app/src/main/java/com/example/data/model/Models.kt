package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ProfileBlue
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.ThermalAmber
import com.example.ui.theme.ThermalCrimson

enum class GameHubDestination(val route: String) {
  HOME("home"),
  PROFILES("profiles"),
  ADVANCED("advanced"),
  HUD("hud"),
}

enum class ThermalLevel(val label: String, val guidance: String) {
  NOMINAL("Nominal", "Operating cool — sustained performance ready."),
  LIGHT("Light", "Mild warmth under load. Airflow helps keep clocks steady."),
  MODERATE("Moderate", "Device is warming up. Consider lowering brightness or charging later."),
  SEVERE("Severe", "Throttling likely. Pause heavy titles or switch to Battery Saver tips."),
  CRITICAL("Critical", "High temperature detected. Let the device cool before continuing."),
  EMERGENCY("Emergency", "Critical thermal limit. Exit games immediately."),
  UNKNOWN("Sensor N/A", "Estimated from battery sensor on this Android version."),
}

data class DeviceTelemetry(
  val batteryTempCelsius: Float = 0f,
  val batteryLevelPercent: Int = 0,
  val isCharging: Boolean = false,
  val availableRamMb: Long = 0L,
  val totalRamMb: Long = 0L,
  val isLowMemory: Boolean = false,
  val thermalLevel: ThermalLevel = ThermalLevel.UNKNOWN,
  val thermalApiSupported: Boolean = false,
  val deviceModel: String = "",
  val androidRelease: String = "",
  val refreshRateHz: Int = 60,
  val lastUpdatedMillis: Long = 0L,
) {
  val usedRamMb: Long get() = (totalRamMb - availableRamMb).coerceAtLeast(0L)
  val usedRamFraction: Float
    get() = if (totalRamMb > 0L) (usedRamMb.toFloat() / totalRamMb.toFloat()).coerceIn(0f, 1f) else 0f
}

data class InstalledAppInfo(
  val packageName: String,
  val label: String,
  val isLikelyGame: Boolean,
  val categoryLabel: String,
)

enum class GraphicsProfilePreset(
  val title: String,
  val shortTag: String,
  val targetRefreshGuide: String,
  val recommendedAlertCelsius: Int,
  val brightnessTip: String,
  val summary: String,
  val checklist: List<String>,
) {
  BATTERY_SAVER(
    title = "Battery Saver",
    shortTag = "ECO 60Hz",
    targetRefreshGuide = "60 Hz standard",
    recommendedAlertCelsius = 38,
    brightnessTip = "40–55% manual brightness",
    summary = "Extends unplugged play time and keeps thermals calm during casual sessions.",
    checklist = listOf(
      "Set Display refresh rate to Standard / 60 Hz in system settings.",
      "Prefer medium graphics & cap in-game FPS at 30–60 FPS.",
      "Enable Battery Saver when dropping under 30% charge.",
    ),
  ),
  BALANCED(
    title = "Balanced",
    shortTag = "ADAPTIVE 90Hz",
    targetRefreshGuide = "Adaptive / 90 Hz",
    recommendedAlertCelsius = 41,
    brightnessTip = "60–75% auto-adjusted",
    summary = "Smooth everyday responsiveness without pushing battery drain or skin temperature.",
    checklist = listOf(
      "Keep Smooth / Adaptive refresh rate enabled in Display settings.",
      "Use High textures with Shadows on Medium inside most games.",
      "Avoid heavy downloads running in the background during matches.",
    ),
  ),
  PERFORMANCE(
    title = "Performance",
    shortTag = "MAX Hz",
    targetRefreshGuide = "Max supported (120/144 Hz)",
    recommendedAlertCelsius = 44,
    brightnessTip = "75–90% fixed brightness",
    summary = "Checklist tuned for competitive matches where frame pacing and low heat matter most.",
    checklist = listOf(
      "Select Peak / High refresh rate in Display settings before launching.",
      "Enable Priority Do Not Disturb to prevent heads-up banner drops.",
      "Unplug fast chargers during matches to reduce battery heat soak.",
    ),
  ),
}

data class PermissionStatus(
  val overlayGranted: Boolean = false,
  val usageAccessGranted: Boolean = false,
  val dndAccessGranted: Boolean = false,
  val dndFilterName: String = "Standard",
  val dndIsSuppressing: Boolean = false,
  val developerOptionsEnabled: Boolean = false,
)

data class NetworkSnapshot(
  val transportLabel: String = "Checking…",
  val isConnected: Boolean = false,
  val isValidated: Boolean = false,
  val isMetered: Boolean = false,
  val signalNote: String = "",
)

data class DnsProviderTip(
  val id: String,
  val name: String,
  val hostname: String,
  val ipv4: String,
  val description: String,
) {
  companion object {
    val all = listOf(
      DnsProviderTip(
        id = "cloudflare",
        name = "Cloudflare DNS",
        hostname = "1dot1dot1dot1.cloudflare-dns.com",
        ipv4 = "1.1.1.1",
        description = "Fast anycast lookups focused on low latency and privacy.",
      ),
      DnsProviderTip(
        id = "google",
        name = "Google Public DNS",
        hostname = "dns.google",
        ipv4 = "8.8.8.8",
        description = "Globally reliable fallback resolver with DoT support.",
      ),
      DnsProviderTip(
        id = "quad9",
        name = "Quad9 Security",
        hostname = "dns.quad9.net",
        ipv4 = "9.9.9.9",
        description = "Blocks known malicious domains at the DNS resolution layer.",
      ),
      DnsProviderTip(
        id = "adguard",
        name = "AdGuard DNS",
        hostname = "dns.adguard-dns.com",
        ipv4 = "94.140.14.14",
        description = "Optional tracker & ad-domain filtering for fewer redirects.",
      ),
    )
  }
}

enum class HudCorner(val label: String) {
  TOP_LEFT("Top-L"),
  TOP_RIGHT("Top-R"),
  BOTTOM_LEFT("Bot-L"),
  BOTTOM_RIGHT("Bot-R"),
}

enum class CrosshairStyle(val label: String) {
  DOT("Dot"),
  CROSS("Cross"),
  BRACKET("Bracket"),
  T_RETICLE("T-Line"),
}

enum class CrosshairColor(val label: String, val color: Color) {
  CYAN("Cyan", TelemetryCyan),
  EMERALD("Emerald", TacticalEmerald),
  AMBER("Amber", ThermalAmber),
  CRIMSON("Crimson", ThermalCrimson),
}

fun GraphicsProfilePreset.accentColor(): Color = when (this) {
  GraphicsProfilePreset.BATTERY_SAVER -> TacticalEmerald
  GraphicsProfilePreset.BALANCED -> ProfileBlue
  GraphicsProfilePreset.PERFORMANCE -> TelemetryCyan
}

data class UserPreferences(
  val activeProfile: GraphicsProfilePreset = GraphicsProfilePreset.BALANCED,
  val thermalAlertCelsius: Int = 41,
  val keepScreenAwake: Boolean = false,
  val sessionChecklistEnabled: Boolean = true,
  val selectedDnsId: String = "cloudflare",
  val hudShowFps: Boolean = true,
  val hudShowFrameTime: Boolean = true,
  val hudAnimatePreview: Boolean = true,
  val hudTargetFps: Int = 90,
  val hudCorner: HudCorner = HudCorner.TOP_LEFT,
  val hudShowCrosshair: Boolean = true,
  val crosshairStyle: CrosshairStyle = CrosshairStyle.CROSS,
  val crosshairColor: CrosshairColor = CrosshairColor.CYAN,
  val crosshairSizeDp: Float = 28f,
  val crosshairOpacity: Float = 0.9f,
)
