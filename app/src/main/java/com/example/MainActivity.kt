package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.HomeScreen
import com.example.ui.PuzzleScreen
import com.example.ui.SplashScreen
import com.example.ui.components.SettingsModal
import com.example.ui.components.TrophiesModal
import com.example.ui.theme.ArrowPuzzleTheme
import com.example.ui.theme.PuzzleBackground
import com.example.viewmodel.AppDestination
import com.example.viewmodel.ArrowPuzzleViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(
        scrim = PuzzleBackground.toArgb(),
        darkScrim = PuzzleBackground.toArgb(),
      ),
      navigationBarStyle = SystemBarStyle.light(
        scrim = PuzzleBackground.toArgb(),
        darkScrim = PuzzleBackground.toArgb(),
      ),
    )
    setContent {
      ArrowPuzzleTheme {
        val puzzleViewModel: ArrowPuzzleViewModel = viewModel()
        val uiState by puzzleViewModel.uiState.collectAsStateWithLifecycle()

        var showTrophiesModal by remember { mutableStateOf(false) }
        var showSettingsModal by remember { mutableStateOf(false) }
        val homeSnackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(uiState.destination, uiState.statusMessage) {
          if (uiState.destination == AppDestination.HOME && uiState.statusMessage != null) {
            homeSnackbarHostState.showSnackbar(uiState.statusMessage!!)
            puzzleViewModel.clearStatusMessage()
          }
        }

        AnimatedContent(
          targetState = uiState.destination,
          transitionSpec = {
            fadeIn(animationSpec = tween(280)) togetherWith fadeOut(animationSpec = tween(220))
          },
          label = "destinationTransition",
        ) { destination ->
          when (destination) {
            AppDestination.SPLASH -> {
              SplashScreen(onSplashFinished = puzzleViewModel::onSplashFinished)
            }

            AppDestination.HOME -> {
              Box(modifier = Modifier.fillMaxSize()) {
                HomeScreen(
                  uiState = uiState,
                  onNewGameClick = { puzzleViewModel.startPlayingFromHome() },
                  onDailyChallengeClick = { puzzleViewModel.startDailyChallenge() },
                  onTournamentClick = { showTrophiesModal = true },
                )

                SnackbarHost(
                  hostState = homeSnackbarHostState,
                  modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 96.dp),
                )
              }
            }

            AppDestination.GAME -> {
              PuzzleScreen(
                viewModel = puzzleViewModel,
                onNavigateHome = puzzleViewModel::returnHome,
                onOpenSettings = { showSettingsModal = true },
              )
            }
          }
        }

        if (showTrophiesModal) {
          TrophiesModal(
            uiState = uiState,
            onDismiss = { showTrophiesModal = false },
          )
        }

        if (showSettingsModal) {
          SettingsModal(
            soundEnabled = uiState.soundEnabled,
            hapticsEnabled = uiState.hapticsEnabled,
            unlockedSkins = uiState.unlockedSkins,
            selectedSkin = uiState.selectedSkin,
            coins = uiState.coins,
            onToggleSound = puzzleViewModel::toggleSound,
            onToggleHaptics = puzzleViewModel::toggleHaptics,
            onSkinClick = puzzleViewModel::onSkinClicked,
            onRestartLevel = if (uiState.destination == AppDestination.GAME) {
              {
                showSettingsModal = false
                puzzleViewModel.restartLevel()
              }
            } else {
              null
            },
            onDismiss = { showSettingsModal = false },
          )
        }
      }
    }
  }
}
