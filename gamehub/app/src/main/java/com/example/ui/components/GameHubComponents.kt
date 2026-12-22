package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TextSecondary

@Composable
fun TacticalCard(
  modifier: Modifier = Modifier,
  borderColor: Color = HairlineBorder,
  containerColor: Color = SlateCard,
  content: @Composable ColumnScope.() -> Unit,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
    tonalElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      content = content,
    )
  }
}

@Composable
fun StatusPill(
  text: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
  showDot: Boolean = false,
  icon: ImageVector? = null,
) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(accentColor.copy(alpha = 0.14f))
      .border(1.dp, accentColor.copy(alpha = 0.42f), RoundedCornerShape(50))
      .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    if (showDot) {
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(accentColor),
      )
    }
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(13.dp),
      )
    }
    Text(
      text = text.uppercase(),
      style = MaterialTheme.typography.labelSmall,
      color = accentColor,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun LivePulseDot(
  color: Color = TelemetryCyan,
  size: Dp = 8.dp,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "live_pulse")
  val pulseAlpha by transition.animateFloat(
    initialValue = 1f,
    targetValue = 0.35f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1050),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_alpha",
  )
  Box(
    modifier = modifier
      .size(size)
      .alpha(pulseAlpha)
      .clip(CircleShape)
      .background(color),
  )
}

@Composable
fun SectionHeader(
  title: String,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  trailing: (@Composable () -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .width(3.dp)
            .size(width = 3.dp, height = 16.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(TelemetryCyan),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          modifier = Modifier.padding(start = 11.dp, top = 2.dp),
        )
      }
    }
    if (trailing != null) {
      Spacer(Modifier.width(8.dp))
      trailing()
    }
  }
}

@Composable
fun AppIconAvatar(
  icon: ImageBitmap?,
  contentDescription: String,
  size: Dp = 48.dp,
  isGame: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .size(size)
      .clip(RoundedCornerShape(14.dp))
      .background(SlateElevated)
      .border(
        width = 1.dp,
        color = if (isGame) TelemetryCyan.copy(alpha = 0.4f) else HairlineBorder,
        shape = RoundedCornerShape(14.dp),
      ),
    contentAlignment = Alignment.Center,
  ) {
    if (icon != null) {
      Image(
        bitmap = icon,
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxSize()
          .padding(4.dp)
          .clip(RoundedCornerShape(10.dp)),
      )
    } else {
      Icon(
        imageVector = Icons.Filled.SportsEsports,
        contentDescription = contentDescription,
        tint = if (isGame) TelemetryCyan else TextSecondary,
        modifier = Modifier.size(size * 0.5f),
      )
    }
  }
}
