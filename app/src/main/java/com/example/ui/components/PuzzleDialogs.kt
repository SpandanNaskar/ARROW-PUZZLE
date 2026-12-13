package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.game.LevelGenerator
import com.example.ui.theme.ArrowActiveBlue
import com.example.ui.theme.ArrowBlockedRed
import com.example.ui.theme.ArrowHintGreen
import com.example.ui.theme.ArrowNavy
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoinGold
import com.example.ui.theme.HeartActive
import com.example.ui.theme.HeartEmpty
import com.example.ui.theme.PuzzleSurface
import com.example.ui.theme.PuzzleSurfaceVariant
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ArrowPuzzleUiState

@Composable
fun VictoryDialog(
  levelNumber: Int,
  isDailyChallenge: Boolean,
  heartsRemaining: Int,
  coinsEarned: Int,
  bonusCoins: Int,
  onNextLevel: () -> Unit,
) {
  Dialog(
    onDismissRequest = {},
    properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = PuzzleSurface,
      tonalElevation = 6.dp,
      shadowElevation = 12.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("victory_dialog"),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 28.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(ArrowHintGreen.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = ArrowHintGreen,
            modifier = Modifier.size(36.dp),
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
          text = stringResource(R.string.victory_title),
          style = MaterialTheme.typography.headlineMedium,
          color = ArrowNavy,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = if (isDailyChallenge) {
            stringResource(R.string.daily_challenge_title) + " cleared!"
          } else {
            stringResource(R.string.level_label, levelNumber) + " cleared!"
          },
          style = MaterialTheme.typography.bodyLarge,
          color = TextSecondary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          repeat(ArrowPuzzleUiState.MAX_HEARTS) { index ->
            val filled = index < heartsRemaining
            Icon(
              imageVector = if (filled) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
              contentDescription = null,
              tint = if (filled) HeartActive else HeartEmpty,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Coin Reward Pill
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = CoinGold.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.4f)),
          modifier = Modifier.testTag("victory_coins_badge"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.MonetizationOn,
              contentDescription = null,
              tint = CoinGold,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = if (bonusCoins > 0) {
                "+${coinsEarned + bonusCoins} Coins (+$bonusCoins Perfect!)"
              } else {
                "+$coinsEarned Coins"
              },
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = ArrowNavy,
            )
          }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
          onClick = onNextLevel,
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = ArrowActiveBlue,
            contentColor = Color.White,
          ),
          contentPadding = PaddingValues(vertical = 14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("next_level_button"),
        ) {
          Text(
            text = if (isDailyChallenge) {
              stringResource(R.string.level_label, levelNumber)
            } else {
              stringResource(R.string.next_level)
            },
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }
    }
  }
}

@Composable
fun GameOverDialog(
  levelNumber: Int,
  isDailyChallenge: Boolean,
  extraHeartInventory: Int,
  coins: Int,
  onRevive: () -> Unit,
  onTryAgain: () -> Unit,
) {
  val canRevive = extraHeartInventory > 0 || coins >= ArrowPuzzleUiState.REVIVE_COST_COINS
  val retryLabel = if (isDailyChallenge) {
    stringResource(R.string.try_again)
  } else {
    stringResource(R.string.try_again) + " (Lv $levelNumber)"
  }

  Dialog(
    onDismissRequest = {},
    properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = PuzzleSurface,
      tonalElevation = 6.dp,
      shadowElevation = 12.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("game_over_dialog"),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 28.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(ArrowBlockedRed.copy(alpha = 0.12f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.HeartBroken,
            contentDescription = null,
            tint = ArrowBlockedRed,
            modifier = Modifier.size(34.dp),
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
          text = stringResource(R.string.game_over_title),
          style = MaterialTheme.typography.headlineMedium,
          color = ArrowNavy,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
          text = stringResource(R.string.game_over_subtitle),
          style = MaterialTheme.typography.bodyLarge,
          color = TextSecondary,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(22.dp))

        if (canRevive) {
          Button(
            onClick = onRevive,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = ArrowBlockedRed,
              contentColor = Color.White,
            ),
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("revive_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Favorite,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (extraHeartInventory > 0) {
                stringResource(R.string.revive_extra_heart)
              } else {
                stringResource(R.string.revive_coins, ArrowPuzzleUiState.REVIVE_COST_COINS)
              },
              style = MaterialTheme.typography.titleMedium,
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedButton(
            onClick = onTryAgain,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("try_again_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              tint = ArrowNavy,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = retryLabel,
              style = MaterialTheme.typography.titleMedium,
              color = ArrowNavy,
            )
          }
        } else {
          Button(
            onClick = onTryAgain,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = ArrowNavy,
              contentColor = Color.White,
            ),
            contentPadding = PaddingValues(vertical = 14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("try_again_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = retryLabel,
              style = MaterialTheme.typography.titleMedium,
            )
          }
        }
      }
    }
  }
}

@Composable
fun LevelSelectorDialog(
  currentLevel: Int,
  maxUnlockedLevel: Int,
  onSelectLevel: (Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val displayCount = maxOf(100, ((maxUnlockedLevel + 19) / 20) * 20)
  val levels = (1..displayCount).toList()

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = PuzzleSurface,
      shadowElevation = 12.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("level_selector_dialog"),
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.level_select_title),
            style = MaterialTheme.typography.titleLarge,
            color = ArrowNavy,
          )
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_level_selector"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Close",
              tint = TextSecondary,
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 56.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp),
        ) {
          items(levels) { level ->
            val unlocked = level <= maxUnlockedLevel
            val isCurrent = level == currentLevel
            val grid = LevelGenerator.gridSizeForLevel(level)

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = when {
                isCurrent -> ArrowActiveBlue
                unlocked -> PuzzleSurfaceVariant
                else -> PuzzleSurface
              },
              border = if (isCurrent) null else BorderStroke(1.dp, BorderSubtle),
              modifier = Modifier
                .height(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(enabled = unlocked) { onSelectLevel(level) }
                .testTag("level_tile_$level"),
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
              ) {
                if (unlocked) {
                  Text(
                    text = "$level",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isCurrent) Color.White else ArrowNavy,
                  )
                  Text(
                    text = "${grid}×${grid}",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isCurrent) Color.White.copy(alpha = 0.85f) else TextSecondary,
                  )
                } else {
                  Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Level $level locked",
                    tint = TextSecondary.copy(alpha = 0.45f),
                    modifier = Modifier.size(16.dp),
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
