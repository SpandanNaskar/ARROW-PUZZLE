package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.GameOverDialog
import com.example.ui.components.LevelSelectorDialog
import com.example.ui.components.PuzzleBoardCanvas
import com.example.ui.components.VictoryDialog
import com.example.ui.theme.ArrowActiveBlue
import com.example.ui.theme.ArrowHintGreen
import com.example.ui.theme.ArrowNavy
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.HeartActive
import com.example.ui.theme.HeartEmpty
import com.example.ui.theme.PuzzleBackground
import com.example.ui.theme.PuzzleCanvasBackground
import com.example.ui.theme.PuzzleSurface
import com.example.ui.theme.PuzzleSurfaceVariant
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ArrowPuzzleUiState
import com.example.viewmodel.ArrowPuzzleViewModel
import com.example.viewmodel.GameStatus

@Composable
fun PuzzleScreen(
  viewModel: ArrowPuzzleViewModel,
  onNavigateHome: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var showLevelSelector by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(uiState.statusMessage) {
    val msg = uiState.statusMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearStatusMessage()
    }
  }

  BackHandler {
    if (showLevelSelector) {
      showLevelSelector = false
    } else {
      onNavigateHome()
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = PuzzleBackground,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(PuzzleBackground),
    ) {
      val isWideLandscape = maxWidth > maxHeight && maxWidth >= 600.dp

      if (isWideLandscape) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
          Column(
            modifier = Modifier
              .widthIn(min = 240.dp, max = 320.dp)
              .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              TopHeaderBar(
                uiState = uiState,
                onBackHome = onNavigateHome,
                onLevelClick = { if (!uiState.isDailyChallenge) showLevelSelector = true },
                onOpenSettings = onOpenSettings,
              )
              StatusSubBar(uiState = uiState)
            }

            BottomActionButtons(
              uiState = uiState,
              onHintClick = viewModel::showHint,
              onEraserClick = viewModel::toggleEraserMode,
            )
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight(),
            contentAlignment = Alignment.Center,
          ) {
            BoardArea(uiState = uiState, viewModel = viewModel)
          }
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 6.dp, bottom = 14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          TopHeaderBar(
            uiState = uiState,
            onBackHome = onNavigateHome,
            onLevelClick = { if (!uiState.isDailyChallenge) showLevelSelector = true },
            onOpenSettings = onOpenSettings,
            modifier = Modifier
              .widthIn(max = 620.dp)
              .padding(horizontal = 12.dp),
          )

          Spacer(modifier = Modifier.height(6.dp))

          StatusSubBar(
            uiState = uiState,
            modifier = Modifier
              .widthIn(max = 620.dp)
              .padding(horizontal = 18.dp),
          )

          Spacer(modifier = Modifier.height(8.dp))

          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .widthIn(max = 640.dp)
              .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            BoardArea(uiState = uiState, viewModel = viewModel)

            this@Column.AnimatedVisibility(
              visible = uiState.isEraserMode,
              enter = fadeIn(),
              exit = fadeOut(),
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = ArrowActiveBlue,
                shadowElevation = 4.dp,
              ) {
                Text(
                  text = stringResource(R.string.eraser_active_hint),
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          BottomActionButtons(
            uiState = uiState,
            onHintClick = viewModel::showHint,
            onEraserClick = viewModel::toggleEraserMode,
          )
        }
      }
    }
  }

  when (uiState.gameStatus) {
    GameStatus.WON -> {
      VictoryDialog(
        levelNumber = uiState.levelNumber,
        isDailyChallenge = uiState.isDailyChallenge,
        heartsRemaining = uiState.hearts,
        coinsEarned = uiState.lastLevelCoinsEarned,
        bonusCoins = uiState.lastLevelBonusCoins,
        onNextLevel = viewModel::nextLevel,
      )
    }

    GameStatus.LOST -> {
      GameOverDialog(
        levelNumber = uiState.levelNumber,
        isDailyChallenge = uiState.isDailyChallenge,
        extraHeartInventory = uiState.extraHeartInventory,
        coins = uiState.coins,
        onRevive = viewModel::reviveWithExtraHeartOrCoins,
        onTryAgain = viewModel::restartLevel,
      )
    }

    GameStatus.PLAYING -> Unit
  }

  if (showLevelSelector) {
    LevelSelectorDialog(
      currentLevel = uiState.levelNumber,
      maxUnlockedLevel = uiState.maxUnlockedLevel,
      onSelectLevel = { level ->
        showLevelSelector = false
        viewModel.selectLevel(level)
      },
      onDismiss = { showLevelSelector = false },
    )
  }
}

@Composable
private fun BoardArea(
  uiState: ArrowPuzzleUiState,
  viewModel: ArrowPuzzleViewModel,
) {
  if (uiState.isLoading) {
    CircularProgressIndicator(color = ArrowActiveBlue)
  } else {
    PuzzleBoardCanvas(
      uiState = uiState,
      animationEvents = viewModel.animationEvents,
      onArrowTapped = viewModel::onArrowTapped,
      onExitAnimationFinished = viewModel::onArrowExitAnimationFinished,
      onBounceAnimationFinished = viewModel::onArrowBounceAnimationFinished,
    )
  }
}

@Composable
private fun TopHeaderBar(
  uiState: ArrowPuzzleUiState,
  onBackHome: () -> Unit,
  onLevelClick: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .height(48.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    IconButton(
      onClick = onBackHome,
      modifier = Modifier
        .size(48.dp)
        .testTag("back_home_button"),
    ) {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
        contentDescription = stringResource(R.string.back_home_desc),
        tint = ArrowNavy,
        modifier = Modifier.size(30.dp),
      )
    }

    val titleText = if (uiState.isDailyChallenge) {
      stringResource(R.string.daily_challenge_title)
    } else {
      stringResource(R.string.level_label, uiState.levelNumber)
    }

    Box(
      modifier = Modifier
        .clip(RoundedCornerShape(12.dp))
        .clickable(enabled = !uiState.isDailyChallenge, onClick = onLevelClick)
        .padding(horizontal = 12.dp, vertical = 6.dp)
        .testTag("level_pill_button"),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = titleText,
        style = MaterialTheme.typography.titleLarge.copy(
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
        ),
        color = ArrowNavy,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    IconButton(
      onClick = onOpenSettings,
      modifier = Modifier
        .size(48.dp)
        .testTag("game_settings_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Settings,
        contentDescription = stringResource(R.string.settings_desc),
        tint = ArrowNavy,
        modifier = Modifier.size(24.dp),
      )
    }
  }
}

@Composable
private fun StatusSubBar(
  uiState: ArrowPuzzleUiState,
  modifier: Modifier = Modifier,
) {
  val heartsDescription = stringResource(
    R.string.hearts_desc,
    uiState.hearts,
    ArrowPuzzleUiState.MAX_HEARTS,
  )
  val remainingDesc = stringResource(
    R.string.remaining_arrows_desc,
    uiState.remainingArrowsCount,
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(32.dp),
  ) {
    // Left: Small Arrow Icon + Remaining Arrows Count
    Row(
      modifier = Modifier
        .align(Alignment.CenterStart)
        .semantics { contentDescription = remainingDesc }
        .testTag("remaining_counter"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
      SmallArrowGlyph(color = ArrowNavy)
      Text(
        text = "${uiState.remainingArrowsCount}",
        style = MaterialTheme.typography.titleMedium.copy(
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp,
        ),
        color = ArrowNavy,
      )
    }

    // Center: 3 Hearts (Filled red or empty/faded outline)
    Row(
      modifier = Modifier
        .align(Alignment.Center)
        .semantics { contentDescription = heartsDescription }
        .testTag("hearts_indicator"),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      repeat(ArrowPuzzleUiState.MAX_HEARTS) { index ->
        val filled = index < uiState.hearts
        val scale by animateFloatAsState(
          targetValue = if (filled) 1f else 0.92f,
          animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
          ),
          label = "heartScale$index",
        )
        val tint by animateColorAsState(
          targetValue = if (filled) HeartActive else HeartEmpty,
          label = "heartColor$index",
        )
        Icon(
          imageVector = if (filled) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          contentDescription = null,
          tint = tint,
          modifier = Modifier
            .size(21.dp)
            .scale(scale),
        )
      }
    }

    // Right: Subtle Difficulty Pill
    Surface(
      shape = RoundedCornerShape(999.dp),
      color = PuzzleSurfaceVariant,
      border = BorderStroke(1.dp, BorderSubtle),
      modifier = Modifier
        .align(Alignment.CenterEnd)
        .testTag("difficulty_pill"),
    ) {
      Text(
        text = uiState.difficultyLabel,
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
        ),
        color = TextSecondary,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
      )
    }
  }
}

@Composable
private fun SmallArrowGlyph(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.size(16.dp)) {
    val w = size.width
    val h = size.height
    val stroke = w * 0.14f
    drawLine(
      color = color,
      start = Offset(w * 0.15f, h * 0.5f),
      end = Offset(w * 0.72f, h * 0.5f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawCircle(
      color = color,
      radius = stroke * 0.95f,
      center = Offset(w * 0.16f, h * 0.5f),
    )
    val head = Path().apply {
      moveTo(w * 0.92f, h * 0.5f)
      lineTo(w * 0.60f, h * 0.24f)
      lineTo(w * 0.60f, h * 0.76f)
      close()
    }
    drawPath(head, color = color)
  }
}

@Composable
private fun BottomActionButtons(
  uiState: ArrowPuzzleUiState,
  onHintClick: () -> Unit,
  onEraserClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val hintActive = uiState.hintArrowId != null
  val eraserActive = uiState.isEraserMode

  Row(
    modifier = modifier.padding(horizontal = 16.dp, vertical = 2.dp),
    horizontalArrangement = Arrangement.spacedBy(24.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // 1. Circular Hint Button with Small Blue Counter Badge
    Box(
      modifier = Modifier.size(62.dp),
      contentAlignment = Alignment.Center,
    ) {
      val hintBg by animateColorAsState(
        targetValue = if (hintActive) ArrowHintGreen.copy(alpha = 0.14f) else PuzzleCanvasBackground,
        label = "hintCircleBg",
      )
      val hintBorder by animateColorAsState(
        targetValue = if (hintActive) ArrowHintGreen else BorderSubtle,
        label = "hintCircleBorder",
      )

      Surface(
        shape = CircleShape,
        color = hintBg,
        border = BorderStroke(1.2.dp, hintBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
          .size(56.dp)
          .clip(CircleShape)
          .clickable(onClick = onHintClick)
          .testTag("hint_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (hintActive) Icons.Rounded.Lightbulb else Icons.Outlined.Lightbulb,
            contentDescription = stringResource(R.string.hint_label),
            tint = if (hintActive) ArrowHintGreen else ArrowActiveBlue,
            modifier = Modifier.size(26.dp),
          )
        }
      }

      // Small Blue Counter Badge
      Surface(
        shape = CircleShape,
        color = ArrowActiveBlue,
        border = BorderStroke(1.5.dp, PuzzleSurface),
        modifier = Modifier
          .align(Alignment.TopEnd)
          .offset(x = 2.dp, y = (-2).dp)
          .size(22.dp)
          .testTag("hint_counter_badge"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = if (uiState.hintInventory > 0) "${uiState.hintInventory}" else "25",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
            ),
            color = Color.White,
          )
        }
      }
    }

    // 2. Circular Eraser / Clear Tool Button
    val eraserBg by animateColorAsState(
      targetValue = if (eraserActive) ArrowActiveBlue else PuzzleCanvasBackground,
      label = "eraserBg",
    )
    val eraserBorder by animateColorAsState(
      targetValue = if (eraserActive) ArrowActiveBlue else BorderSubtle,
      label = "eraserBorder",
    )

    Surface(
      shape = CircleShape,
      color = eraserBg,
      border = BorderStroke(1.2.dp, eraserBorder),
      shadowElevation = 2.dp,
      modifier = Modifier
        .size(56.dp)
        .clip(CircleShape)
        .clickable(onClick = onEraserClick)
        .semantics { contentDescription = "Eraser tool" }
        .testTag("eraser_button"),
    ) {
      Box(contentAlignment = Alignment.Center) {
        EraserGlyph(
          tint = if (eraserActive) Color.White else ArrowActiveBlue,
          modifier = Modifier.size(25.dp),
        )
      }
    }
  }
}

@Composable
private fun EraserGlyph(
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val strokeWidth = (w * 0.085f).coerceAtLeast(2f)

    // Subtle baseline under the eraser
    drawLine(
      color = tint,
      start = Offset(w * 0.22f, h * 0.84f),
      end = Offset(w * 0.86f, h * 0.84f),
      strokeWidth = strokeWidth,
      cap = StrokeCap.Round,
    )

    // Tilted rectangular eraser body
    rotate(degrees = -35f, pivot = Offset(w * 0.48f, h * 0.48f)) {
      val left = w * 0.18f
      val top = h * 0.30f
      val width = w * 0.64f
      val height = h * 0.36f
      drawRoundRect(
        color = tint,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
      )
      drawLine(
        color = tint,
        start = Offset(left + width * 0.45f, top),
        end = Offset(left + width * 0.45f, top + height),
        strokeWidth = strokeWidth,
      )
    }
  }
}
