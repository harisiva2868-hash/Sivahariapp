package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CadenceTab
import com.example.ui.CadenceViewModel
import com.example.ui.screens.BreatheScreen
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.StudioSettingsScreen
import com.example.ui.theme.CadenceTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { CadenceApp() }
  }
}

private data class NavDestinationItem(
  val tab: CadenceTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun CadenceApp(viewModel: CadenceViewModel = viewModel()) {
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val focusState by viewModel.focusState.collectAsStateWithLifecycle()
  val breathState by viewModel.breathState.collectAsStateWithLifecycle()

  var selectedTab by rememberSaveable { mutableStateOf(CadenceTab.FOCUS) }

  // Return to home Focus screen when pressing Back from secondary tabs
  BackHandler(enabled = selectedTab != CadenceTab.FOCUS) {
    selectedTab = CadenceTab.FOCUS
  }

  val shouldKeepScreenAwake =
    settings.keepScreenAwake && (focusState.isRunning || breathState.isRunning)
  val hostView = LocalView.current
  DisposableEffect(shouldKeepScreenAwake, hostView) {
    hostView.keepScreenOn = shouldKeepScreenAwake
    onDispose { hostView.keepScreenOn = false }
  }

  val navItems =
    listOf(
      NavDestinationItem(
        tab = CadenceTab.FOCUS,
        labelRes = R.string.nav_focus,
        selectedIcon = Icons.Rounded.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "nav_focus_tab",
      ),
      NavDestinationItem(
        tab = CadenceTab.BREATHE,
        labelRes = R.string.nav_breathe,
        selectedIcon = Icons.Rounded.Air,
        unselectedIcon = Icons.Outlined.Air,
        testTag = "nav_breathe_tab",
      ),
      NavDestinationItem(
        tab = CadenceTab.STUDIO,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
        testTag = "nav_studio_tab",
      ),
    )

  CadenceTheme(themePreference = settings.themePreference) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavigationRail = maxWidth >= 680.dp

      if (useNavigationRail) {
        Scaffold(
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
          Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavigationRail(
              containerColor = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxHeight().padding(vertical = 12.dp),
            ) {
              navItems.forEach { item ->
                val selected = selectedTab == item.tab
                NavigationRailItem(
                  selected = selected,
                  onClick = { selectedTab = item.tab },
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = stringResource(item.labelRes),
                    )
                  },
                  label = { Text(stringResource(item.labelRes)) },
                  colors =
                    NavigationRailItemDefaults.colors(
                      selectedIconColor = MaterialTheme.colorScheme.primary,
                      selectedTextColor = MaterialTheme.colorScheme.primary,
                      indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                      unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                  modifier = Modifier.testTag(item.testTag),
                )
              }
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
              CadenceContentHost(
                selectedTab = selectedTab,
                viewModel = viewModel,
                focusState = focusState,
                breathState = breathState,
                settings = settings,
              )
            }
          }
        }
      } else {
        Scaffold(
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
          bottomBar = {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 2.dp,
            ) {
              navItems.forEach { item ->
                val selected = selectedTab == item.tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { selectedTab = item.tab },
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = stringResource(item.labelRes),
                    )
                  },
                  label = { Text(stringResource(item.labelRes)) },
                  colors =
                    NavigationBarItemDefaults.colors(
                      selectedIconColor = MaterialTheme.colorScheme.primary,
                      selectedTextColor = MaterialTheme.colorScheme.primary,
                      indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                      unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                      unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                  modifier = Modifier.testTag(item.testTag),
                )
              }
            }
          },
        ) { innerPadding ->
          Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            CadenceContentHost(
              selectedTab = selectedTab,
              viewModel = viewModel,
              focusState = focusState,
              breathState = breathState,
              settings = settings,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CadenceContentHost(
  selectedTab: CadenceTab,
  viewModel: CadenceViewModel,
  focusState: com.example.model.FocusUiState,
  breathState: com.example.model.BreathUiState,
  settings: com.example.data.StudioSettings,
) {
  Crossfade(targetState = selectedTab, label = "cadenceTabCrossfade") { tab ->
    when (tab) {
      CadenceTab.FOCUS ->
        FocusScreen(
          state = focusState,
          onToggleTimer = viewModel::toggleFocusTimer,
          onResetTimer = viewModel::resetFocusTimer,
          onSkipPhase = viewModel::skipFocusPhase,
          onAdjustMinutes = viewModel::adjustFocusMinutes,
          onSelectPhase = viewModel::selectFocusPhase,
          onSelectPreset = viewModel::selectFocusPreset,
          onIntentionChange = viewModel::updateIntention,
        )
      CadenceTab.BREATHE ->
        BreatheScreen(
          state = breathState,
          onSelectPattern = viewModel::selectBreathPattern,
          onToggleSession = viewModel::toggleBreathSession,
          onResetSession = viewModel::resetBreathSession,
        )
      CadenceTab.STUDIO ->
        StudioSettingsScreen(
          settings = settings,
          onThemeChange = viewModel::setThemePreference,
          onFocusMinutesChange = viewModel::setFocusMinutes,
          onShortBreakChange = viewModel::setShortBreakMinutes,
          onLongBreakChange = viewModel::setLongBreakMinutes,
          onAutoAdvanceChange = viewModel::setAutoAdvance,
          onHapticsChange = viewModel::setHapticsEnabled,
          onKeepAwakeChange = viewModel::setKeepScreenAwake,
          onResetDefaults = viewModel::resetStudioDefaults,
        )
    }
  }
}
