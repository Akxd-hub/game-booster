package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.SettingsInputComponent
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.data.model.GameHubDestination
import com.example.ui.GameHubViewModel
import com.example.ui.screens.AdvancedScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HudPreviewScreen
import com.example.ui.screens.ProfilesScreen
import com.example.ui.theme.GameHubTheme
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TelemetryCyanDim
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private data class NavTabItem(
  val destination: GameHubDestination,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val gameHubTabs = listOf(
  NavTabItem(
    destination = GameHubDestination.HOME,
    labelRes = R.string.nav_home,
    selectedIcon = Icons.Filled.Dashboard,
    unselectedIcon = Icons.Outlined.Dashboard,
    testTag = "nav_tab_home",
  ),
  NavTabItem(
    destination = GameHubDestination.PROFILES,
    labelRes = R.string.nav_profiles,
    selectedIcon = Icons.Filled.Tune,
    unselectedIcon = Icons.Outlined.Tune,
    testTag = "nav_tab_profiles",
  ),
  NavTabItem(
    destination = GameHubDestination.ADVANCED,
    labelRes = R.string.nav_advanced,
    selectedIcon = Icons.Filled.SettingsInputComponent,
    unselectedIcon = Icons.Outlined.SettingsInputComponent,
    testTag = "nav_tab_advanced",
  ),
  NavTabItem(
    destination = GameHubDestination.HUD,
    labelRes = R.string.nav_hud,
    selectedIcon = Icons.Filled.CenterFocusStrong,
    unselectedIcon = Icons.Outlined.CenterFocusStrong,
    testTag = "nav_tab_hud",
  ),
)

class MainActivity : ComponentActivity() {

  private val viewModel: GameHubViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
    )
    setContent {
      GameHubTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        // Apply keep-screen-awake preference to this window only
        LaunchedEffect(uiState.preferences.keepScreenAwake) {
          if (uiState.preferences.keepScreenAwake) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
          } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
          }
        }

        // Refresh telemetry & permission statuses on resume and every 5s while visible
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
          val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
              viewModel.refreshSystemSnapshot()
            }
          }
          lifecycleOwner.lifecycle.addObserver(observer)
          onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
        LaunchedEffect(lifecycleOwner) {
          lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
              viewModel.refreshSystemSnapshot()
              delay(5_000L)
            }
          }
        }

        GameHubApp(
          viewModel = viewModel,
        )
      }
    }
  }
}

@Composable
private fun GameHubApp(viewModel: GameHubViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    viewModel.messages.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            ObsidianBg,
            SlateSurface.copy(alpha = 0.72f),
            ObsidianBg,
          ),
        ),
      ),
  ) {
    val useNavigationRail = maxWidth >= 600.dp

    if (useNavigationRail) {
      Row(modifier = Modifier.fillMaxSize()) {
        NavigationRail(
          containerColor = SlateSurface,
          contentColor = TextPrimary,
          modifier = Modifier.fillMaxHeight(),
        ) {
          Spacer(Modifier.weight(1f))
          gameHubTabs.forEach { tab ->
            val selected = uiState.currentDestination == tab.destination
            val label = stringResource(tab.labelRes)
            NavigationRailItem(
              selected = selected,
              onClick = { viewModel.navigateTo(tab.destination) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = label,
                )
              },
              label = { Text(text = label, style = MaterialTheme.typography.labelSmall) },
              colors = NavigationRailItemDefaults.colors(
                selectedIconColor = TelemetryCyan,
                selectedTextColor = TelemetryCyan,
                indicatorColor = TelemetryCyanDim,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
              ),
              modifier = Modifier.testTag(tab.testTag),
            )
          }
          Spacer(Modifier.weight(1f))
        }
        VerticalDivider(color = HairlineBorder)
        Scaffold(
          modifier = Modifier.weight(1f),
          containerColor = androidx.compose.ui.graphics.Color.Transparent,
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = { GameHubSnackbarHost(snackbarHostState) },
        ) { innerPadding ->
          GameHubScreenHost(
            viewModel = viewModel,
            contentPadding = innerPadding,
          )
        }
      }
    } else {
      Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { GameHubSnackbarHost(snackbarHostState) },
        bottomBar = {
          NavigationBar(
            containerColor = SlateSurface,
            contentColor = TextPrimary,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars,
          ) {
            gameHubTabs.forEach { tab ->
              val selected = uiState.currentDestination == tab.destination
              val label = stringResource(tab.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.navigateTo(tab.destination) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = TelemetryCyan,
                  selectedTextColor = TelemetryCyan,
                  indicatorColor = TelemetryCyanDim,
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                ),
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        },
      ) { innerPadding ->
        GameHubScreenHost(
          viewModel = viewModel,
          contentPadding = innerPadding,
        )
      }
    }
  }
}

@Composable
private fun GameHubScreenHost(
  viewModel: GameHubViewModel,
  contentPadding: PaddingValues,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Crossfade(
    targetState = uiState.currentDestination,
    animationSpec = tween(durationMillis = 200),
    label = "gamehub_screen_crossfade",
  ) { destination ->
    when (destination) {
      GameHubDestination.HOME -> HomeScreen(
        uiState = uiState,
        onRefreshTelemetry = { viewModel.refreshSystemSnapshot(showSpinner = true) },
        onOpenAddApps = viewModel::openAddAppsSheet,
        onCloseAddApps = viewModel::closeAddAppsSheet,
        onPickerQueryChange = viewModel::updatePickerQuery,
        onTogglePickerOnlyGames = viewModel::togglePickerOnlyGames,
        onTogglePinGame = viewModel::togglePinGame,
        onRequestIcon = viewModel::requestAppIcon,
        onLaunchGame = viewModel::launchSavedGame,
        onRemoveGame = viewModel::removeSavedGame,
        onOpenProfiles = { viewModel.navigateTo(GameHubDestination.PROFILES) },
        contentPadding = contentPadding,
      )

      GameHubDestination.PROFILES -> ProfilesScreen(
        uiState = uiState,
        onSelectProfile = viewModel::selectProfile,
        onThermalAlertChange = viewModel::setThermalAlertCelsius,
        onKeepScreenAwakeChange = viewModel::setKeepScreenAwake,
        onSessionChecklistChange = viewModel::setSessionChecklistEnabled,
        onBackHome = { viewModel.navigateTo(GameHubDestination.HOME) },
        contentPadding = contentPadding,
      )

      GameHubDestination.ADVANCED -> AdvancedScreen(
        uiState = uiState,
        onSelectDns = viewModel::setSelectedDnsId,
        onToggleDnd = viewModel::toggleDnd,
        onShowMessage = viewModel::showToastMessage,
        onBackHome = { viewModel.navigateTo(GameHubDestination.HOME) },
        contentPadding = contentPadding,
      )

      GameHubDestination.HUD -> HudPreviewScreen(
        uiState = uiState,
        onShowFpsChange = viewModel::setHudShowFps,
        onShowFrameTimeChange = viewModel::setHudShowFrameTime,
        onAnimateChange = viewModel::setHudAnimatePreview,
        onTargetFpsChange = viewModel::setHudTargetFps,
        onCornerChange = viewModel::setHudCorner,
        onShowCrosshairChange = viewModel::setHudShowCrosshair,
        onCrosshairStyleChange = viewModel::setCrosshairStyle,
        onCrosshairColorChange = viewModel::setCrosshairColor,
        onCrosshairSizeChange = viewModel::setCrosshairSizeDp,
        onCrosshairOpacityChange = viewModel::setCrosshairOpacity,
        onBackHome = { viewModel.navigateTo(GameHubDestination.HOME) },
        contentPadding = contentPadding,
      )
    }
  }
}

@Composable
private fun GameHubSnackbarHost(snackbarHostState: SnackbarHostState) {
  SnackbarHost(hostState = snackbarHostState) { data ->
    Snackbar(
      snackbarData = data,
      containerColor = SlateCard,
      contentColor = TextPrimary,
      actionColor = TelemetryCyan,
      modifier = Modifier.padding(horizontal = 12.dp),
    )
  }
}
