package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CrosshairColor
import com.example.data.model.CrosshairStyle
import com.example.data.model.HudCorner
import com.example.data.system.SystemShortcuts
import com.example.ui.GameHubUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineBright
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TacticalEmerald
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.ThermalAmber
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun HudPreviewScreen(
  uiState: GameHubUiState,
  onShowFpsChange: (Boolean) -> Unit,
  onShowFrameTimeChange: (Boolean) -> Unit,
  onAnimateChange: (Boolean) -> Unit,
  onTargetFpsChange: (Int) -> Unit,
  onCornerChange: (HudCorner) -> Unit,
  onShowCrosshairChange: (Boolean) -> Unit,
  onCrosshairStyleChange: (CrosshairStyle) -> Unit,
  onCrosshairColorChange: (CrosshairColor) -> Unit,
  onCrosshairSizeChange: (Float) -> Unit,
  onCrosshairOpacityChange: (Float) -> Unit,
  onBackHome: () -> Unit,
  contentPadding: PaddingValues,
) {
  BackHandler(onBack = onBackHome)
  val context = LocalContext.current
  val prefs = uiState.preferences

  var previewFps by remember(prefs.hudTargetFps) { mutableIntStateOf(prefs.hudTargetFps) }
  var previewFrameMs by remember(prefs.hudTargetFps) {
    mutableFloatStateOf(1000f / prefs.hudTargetFps.coerceAtLeast(1))
  }

  // Clearly labeled placeholder preview jitter (UI preview only)
  LaunchedEffect(prefs.hudAnimatePreview, prefs.hudTargetFps) {
    if (!prefs.hudAnimatePreview) {
      previewFps = prefs.hudTargetFps
      previewFrameMs = 1000f / prefs.hudTargetFps.coerceAtLeast(1)
      return@LaunchedEffect
    }
    val offsets = listOf(0, -1, 0, -2, 0, -1, 0, 0)
    var index = 0
    while (true) {
      val fps = (prefs.hudTargetFps + offsets[index % offsets.size]).coerceAtLeast(30)
      previewFps = fps
      previewFrameMs = 1000f / fps.toFloat()
      index++
      delay(650L)
    }
  }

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
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = stringResource(R.string.hud_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          StatusPill(
            text = stringResource(R.string.hud_preview_badge),
            accentColor = ThermalAmber,
            icon = Icons.Filled.Visibility,
          )
          Text(
            text = stringResource(R.string.hud_preview_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
          )
        }
      }

      // Live Preview Viewport
      item {
        HudPreviewStage(
          showFps = prefs.hudShowFps,
          showFrameTime = prefs.hudShowFrameTime,
          fpsValue = previewFps,
          frameTimeMs = previewFrameMs,
          corner = prefs.hudCorner,
          showCrosshair = prefs.hudShowCrosshair,
          crosshairStyle = prefs.crosshairStyle,
          crosshairColor = prefs.crosshairColor.color,
          crosshairSizeDp = prefs.crosshairSizeDp,
          crosshairOpacity = prefs.crosshairOpacity,
        )
      }

      // FPS & Frame-Time Readout Controls
      item {
        SectionHeader(
          title = "Floating Readout Controls",
          subtitle = "Placeholder preview values only",
        )
      }

      item {
        TacticalCard {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            PreferenceSwitchRow(
              title = "FPS Placeholder Pill",
              subtitle = "Shows simulated frame-rate text in the preview corner.",
              checked = prefs.hudShowFps,
              onCheckedChange = onShowFpsChange,
              testTag = "hud_fps_switch",
            )
            HorizontalDivider(color = HairlineBorder)
            PreferenceSwitchRow(
              title = "Frame-Time (ms) Placeholder",
              subtitle = "Adds frame pacing readout next to the FPS badge.",
              checked = prefs.hudShowFrameTime,
              onCheckedChange = onShowFrameTimeChange,
              testTag = "hud_frametime_switch",
            )
            HorizontalDivider(color = HairlineBorder)
            PreferenceSwitchRow(
              title = "Animate Preview Numbers",
              subtitle = "Subtle sample jitter to preview layout stability.",
              checked = prefs.hudAnimatePreview,
              onCheckedChange = onAnimateChange,
              testTag = "hud_animate_switch",
            )

            HorizontalDivider(color = HairlineBorder)

            Text(
              text = "SAMPLE TARGET FPS",
              style = MaterialTheme.typography.labelSmall,
              color = TextTertiary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(60, 90, 120).forEach { target ->
                FilterChip(
                  selected = prefs.hudTargetFps == target,
                  onClick = { onTargetFpsChange(target) },
                  label = { Text("$target FPS") },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TelemetryCyan.copy(alpha = 0.2f),
                    selectedLabelColor = TelemetryCyan,
                  ),
                  modifier = Modifier.testTag("hud_target_${target}"),
                )
              }
            }

            Text(
              text = "PREVIEW CORNER",
              style = MaterialTheme.typography.labelSmall,
              color = TextTertiary,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              HudCorner.entries.forEach { corner ->
                FilterChip(
                  selected = prefs.hudCorner == corner,
                  onClick = { onCornerChange(corner) },
                  label = { Text(corner.label) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TelemetryCyan.copy(alpha = 0.2f),
                    selectedLabelColor = TelemetryCyan,
                  ),
                  modifier = Modifier.testTag("hud_corner_${corner.name.lowercase()}"),
                )
              }
            }
          }
        }
      }

      // Crosshair Controls
      item {
        SectionHeader(
          title = "Crosshair Overlay Preview",
          subtitle = "Local reticle designer inside this viewport",
        )
      }

      item {
        TacticalCard {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            PreferenceSwitchRow(
              title = "Show Crosshair Overlay",
              subtitle = "Centered reticle rendered over the preview backdrop.",
              checked = prefs.hudShowCrosshair,
              onCheckedChange = onShowCrosshairChange,
              testTag = "hud_crosshair_switch",
            )

            HorizontalDivider(color = HairlineBorder)

            Text(
              text = "RETICLE STYLE",
              style = MaterialTheme.typography.labelSmall,
              color = TextTertiary,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CrosshairStyle.entries.forEach { style ->
                FilterChip(
                  selected = prefs.crosshairStyle == style,
                  onClick = { onCrosshairStyleChange(style) },
                  label = { Text(style.label) },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TelemetryCyan.copy(alpha = 0.2f),
                    selectedLabelColor = TelemetryCyan,
                  ),
                  modifier = Modifier.testTag("crosshair_style_${style.name.lowercase()}"),
                )
              }
            }

            Text(
              text = "RETICLE COLOR",
              style = MaterialTheme.typography.labelSmall,
              color = TextTertiary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
              CrosshairColor.entries.forEach { swatch ->
                val selected = prefs.crosshairColor == swatch
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) TextPrimary else HairlineBorder,
                      shape = CircleShape,
                    )
                    .clickable { onCrosshairColorChange(swatch) }
                    .testTag("crosshair_color_${swatch.name.lowercase()}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Box(
                    modifier = Modifier
                      .size(28.dp)
                      .clip(CircleShape)
                      .background(swatch.color),
                  )
                }
              }
            }

            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "Reticle Size",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                  text = "${prefs.crosshairSizeDp.toInt()} dp",
                  style = MaterialTheme.typography.labelMedium,
                  color = TelemetryCyan,
                )
              }
              Slider(
                value = prefs.crosshairSizeDp,
                onValueChange = onCrosshairSizeChange,
                valueRange = 16f..48f,
                colors = SliderDefaults.colors(
                  thumbColor = TelemetryCyan,
                  activeTrackColor = TelemetryCyan,
                  inactiveTrackColor = SlateElevated,
                ),
                modifier = Modifier.testTag("crosshair_size_slider"),
              )
            }

            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = "Reticle Opacity",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                  text = "${(prefs.crosshairOpacity * 100).toInt()}%",
                  style = MaterialTheme.typography.labelMedium,
                  color = TelemetryCyan,
                )
              }
              Slider(
                value = prefs.crosshairOpacity,
                onValueChange = onCrosshairOpacityChange,
                valueRange = 0.35f..1.0f,
                colors = SliderDefaults.colors(
                  thumbColor = TelemetryCyan,
                  activeTrackColor = TelemetryCyan,
                  inactiveTrackColor = SlateElevated,
                ),
                modifier = Modifier.testTag("crosshair_opacity_slider"),
              )
            }
          }
        }
      }

      // Touch-Sensitivity Notes Card
      item {
        SectionHeader(
          title = stringResource(R.string.hud_touch_card_title),
          subtitle = "Practical non-root responsiveness checklist",
        )
      }

      item {
        TacticalCard(modifier = Modifier.testTag("touch_sensitivity_notes_card")) {
          val notes = listOf(
            "If using tempered glass, check Display settings for \"Touch sensitivity\" or \"Screen protector mode\" (device-dependent).",
            "Disable multi-finger screenshot or edge-swipe gestures during ranked matches to avoid accidental pauses.",
            "Lower Touch & Hold delay in Accessibility only if long-press menus feel sluggish outside games.",
            "Wipe screen oils before competitive sessions; moisture or sweat causes phantom taps and missed flicks.",
          )
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.TouchApp,
                contentDescription = null,
                tint = TacticalEmerald,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = "Hardware & Gesture Notes",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
              )
            }
            notes.forEach { tip ->
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Text(
                  text = "•",
                  color = TelemetryCyan,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = tip,
                  style = MaterialTheme.typography.bodySmall,
                  color = TextSecondary,
                )
              }
            }
            Spacer(Modifier.height(4.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              OutlinedButton(
                onClick = { SystemShortcuts.openTouchAccessibilitySettings(context) },
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("open_accessibility_btn"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TelemetryCyan),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "Accessibility",
                  style = MaterialTheme.typography.labelLarge,
                )
              }
              OutlinedButton(
                onClick = { SystemShortcuts.openPointerInputSettings(context) },
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("open_input_settings_btn"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HairlineBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TelemetryCyan),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "Input",
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HudPreviewStage(
  showFps: Boolean,
  showFrameTime: Boolean,
  fpsValue: Int,
  frameTimeMs: Float,
  corner: HudCorner,
  showCrosshair: Boolean,
  crosshairStyle: CrosshairStyle,
  crosshairColor: Color,
  crosshairSizeDp: Float,
  crosshairOpacity: Float,
) {
  val pillAlignment = when (corner) {
    HudCorner.TOP_LEFT -> Alignment.TopStart
    HudCorner.TOP_RIGHT -> Alignment.TopEnd
    HudCorner.BOTTOM_LEFT -> Alignment.BottomStart
    HudCorner.BOTTOM_RIGHT -> Alignment.BottomEnd
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .aspectRatio(16f / 9.5f)
      .testTag("hud_preview_stage"),
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.dp, HairlineBright),
    color = ObsidianBg,
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      Image(
        painter = painterResource(id = R.drawable.img_hud_backdrop),
        contentDescription = stringResource(R.string.cd_hud_backdrop),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                ObsidianBg.copy(alpha = 0.25f),
                Color.Transparent,
                ObsidianBg.copy(alpha = 0.45f),
              ),
            ),
          ),
      )

      // Subtle corner "PREVIEW" watermark opposite the FPS pill if bottom-right is free
      val watermarkAlignment = if (corner == HudCorner.BOTTOM_RIGHT) {
        Alignment.BottomStart
      } else {
        Alignment.BottomEnd
      }
      Text(
        text = "PREVIEW STAGE",
        style = MaterialTheme.typography.labelSmall,
        color = TextPrimary.copy(alpha = 0.45f),
        modifier = Modifier
          .align(watermarkAlignment)
          .padding(12.dp),
      )

      // Floating FPS / Frame-Time placeholder pill
      AnimatedVisibility(
        visible = showFps || showFrameTime,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier
          .align(pillAlignment)
          .padding(12.dp),
      ) {
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianBg.copy(alpha = 0.78f))
            .border(1.dp, TelemetryCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("hud_fps_pill"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "SIM",
            style = MaterialTheme.typography.labelSmall,
            color = ThermalAmber,
            fontWeight = FontWeight.Bold,
          )
          if (showFps) {
            Text(
              text = "$fpsValue FPS",
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = TacticalEmerald,
            )
          }
          if (showFrameTime) {
            Text(
              text = String.format(Locale.US, "%.1fms", frameTimeMs),
              fontFamily = JetBrainsMonoFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
              color = TelemetryCyan,
            )
          }
        }
      }

      // Centered Crosshair Overlay
      AnimatedVisibility(
        visible = showCrosshair,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.align(Alignment.Center),
      ) {
        Canvas(
          modifier = Modifier
            .size(crosshairSizeDp.dp)
            .testTag("hud_crosshair_canvas"),
        ) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val half = size.minDimension / 2f
          val stroke = 2.dp.toPx()
          val outlineStroke = 3.6.dp.toPx()
          val tint = crosshairColor.copy(alpha = crosshairOpacity)
          val outline = Color.Black.copy(alpha = crosshairOpacity * 0.55f)
          val gap = half * 0.28f

          when (crosshairStyle) {
            CrosshairStyle.DOT -> {
              drawCircle(color = outline, radius = stroke * 1.45f, center = Offset(cx, cy))
              drawCircle(color = tint, radius = stroke * 1.0f, center = Offset(cx, cy))
            }

            CrosshairStyle.CROSS -> {
              val lines = listOf(
                Offset(cx - half, cy) to Offset(cx - gap, cy),
                Offset(cx + gap, cy) to Offset(cx + half, cy),
                Offset(cx, cy - half) to Offset(cx, cy - gap),
                Offset(cx, cy + gap) to Offset(cx, cy + half),
              )
              lines.forEach { (start, end) ->
                drawLine(outline, start, end, strokeWidth = outlineStroke, cap = StrokeCap.Round)
                drawLine(tint, start, end, strokeWidth = stroke, cap = StrokeCap.Round)
              }
              drawCircle(color = tint, radius = 1.6.dp.toPx(), center = Offset(cx, cy))
            }

            CrosshairStyle.BRACKET -> {
              val arm = half * 0.36f
              val b = half * 0.85f
              val segments = listOf(
                // Top-left
                Offset(cx - b, cy - b) to Offset(cx - b + arm, cy - b),
                Offset(cx - b, cy - b) to Offset(cx - b, cy - b + arm),
                // Top-right
                Offset(cx + b, cy - b) to Offset(cx + b - arm, cy - b),
                Offset(cx + b, cy - b) to Offset(cx + b, cy - b + arm),
                // Bottom-left
                Offset(cx - b, cy + b) to Offset(cx - b + arm, cy + b),
                Offset(cx - b, cy + b) to Offset(cx - b, cy + b - arm),
                // Bottom-right
                Offset(cx + b, cy + b) to Offset(cx + b - arm, cy + b),
                Offset(cx + b, cy + b) to Offset(cx + b, cy + b - arm),
              )
              segments.forEach { (s, e) ->
                drawLine(outline, s, e, strokeWidth = outlineStroke, cap = StrokeCap.Round)
                drawLine(tint, s, e, strokeWidth = stroke, cap = StrokeCap.Round)
              }
              drawCircle(color = tint, radius = 1.8.dp.toPx(), center = Offset(cx, cy))
            }

            CrosshairStyle.T_RETICLE -> {
              val lines = listOf(
                Offset(cx - half, cy) to Offset(cx - gap, cy),
                Offset(cx + gap, cy) to Offset(cx + half, cy),
                Offset(cx, cy + gap) to Offset(cx, cy + half),
              )
              lines.forEach { (start, end) ->
                drawLine(outline, start, end, strokeWidth = outlineStroke, cap = StrokeCap.Round)
                drawLine(tint, start, end, strokeWidth = stroke, cap = StrokeCap.Round)
              }
              drawCircle(color = tint, radius = 1.6.dp.toPx(), center = Offset(cx, cy))
            }
          }
        }
      }
    }
  }
}
