package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.model.ArrowSkin
import com.example.ui.theme.ArrowActiveBlue
import com.example.ui.theme.ArrowHintGreen
import com.example.ui.theme.ArrowNavy
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoinGold
import com.example.ui.theme.HeartActive
import com.example.ui.theme.PuzzleSurface
import com.example.ui.theme.PuzzleSurfaceVariant
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ArrowPuzzleUiState

@Composable
fun ThemesModal(
  coins: Int,
  unlockedSkins: Set<ArrowSkin>,
  selectedSkin: ArrowSkin,
  onSkinClick: (ArrowSkin) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = PuzzleSurface,
      shadowElevation = 12.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("themes_modal"),
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.themes_title),
            style = MaterialTheme.typography.titleLarge,
            color = ArrowNavy,
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = PuzzleSurfaceVariant,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.MonetizationOn,
                  contentDescription = null,
                  tint = CoinGold,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = "$coins",
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                  color = ArrowNavy,
                )
              }
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = onDismiss) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close",
                tint = TextSecondary,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          ArrowSkin.entries.forEach { skin ->
            val unlocked = skin in unlockedSkins
            val isEquipped = skin == selectedSkin
            val canAfford = coins >= skin.price

            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (isEquipped) skin.primaryColor.copy(alpha = 0.09f) else PuzzleSurfaceVariant,
              border = BorderStroke(
                width = if (isEquipped) 2.dp else 1.dp,
                color = if (isEquipped) skin.primaryColor else BorderSubtle,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onSkinClick(skin) }
                .testTag("skin_item_${skin.id}"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  // Mini Snake Arrow Preview
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PuzzleSurface,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.size(44.dp),
                  ) {
                    Canvas(modifier = Modifier.padding(8.dp)) {
                      val w = size.width
                      val h = size.height
                      val path = Path().apply {
                        moveTo(w * 0.15f, h * 0.8f)
                        lineTo(w * 0.15f, h * 0.35f)
                        quadraticTo(w * 0.15f, h * 0.2f, w * 0.32f, h * 0.2f)
                        lineTo(w * 0.72f, h * 0.2f)
                      }
                      drawPath(
                        path = path,
                        color = skin.primaryColor,
                        style = Stroke(width = w * 0.20f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                      )
                      val head = Path().apply {
                        moveTo(w * 0.92f, h * 0.2f)
                        lineTo(w * 0.64f, h * 0.03f)
                        lineTo(w * 0.64f, h * 0.37f)
                        close()
                      }
                      drawPath(head, color = skin.primaryColor)
                    }
                  }

                  Column {
                    Text(
                      text = skin.displayName,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                      color = ArrowNavy,
                      maxLines = 1,
                    )
                    Text(
                      text = if (unlocked) {
                        if (isEquipped) stringResource(R.string.equipped_label) else "Unlocked"
                      } else {
                        "${skin.price} Coins"
                      },
                      style = MaterialTheme.typography.labelMedium,
                      color = if (isEquipped) skin.primaryColor else TextSecondary,
                      maxLines = 1,
                    )
                  }
                }

                Spacer(modifier = Modifier.width(8.dp))

                when {
                  isEquipped -> {
                    Box(
                      modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(skin.primaryColor),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.equipped_label),
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }

                  unlocked -> {
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = PuzzleSurface,
                      border = BorderStroke(1.dp, BorderSubtle),
                    ) {
                      Text(
                        text = stringResource(R.string.equip_label),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ArrowNavy,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                      )
                    }
                  }

                  else -> {
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = if (canAfford) ArrowActiveBlue else PuzzleSurface,
                      border = if (canAfford) null else BorderStroke(1.dp, BorderSubtle),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        Icon(
                          imageVector = if (canAfford) Icons.Rounded.MonetizationOn else Icons.Rounded.Lock,
                          contentDescription = null,
                          tint = if (canAfford) Color.White else TextSecondary,
                          modifier = Modifier.size(14.dp),
                        )
                        Text(
                          text = "${skin.price}",
                          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                          color = if (canAfford) Color.White else TextSecondary,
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
    }
  }
}

@Composable
fun TrophiesModal(
  uiState: ArrowPuzzleUiState,
  onDismiss: () -> Unit,
) {
  val formattedScore = java.text.NumberFormat.getIntegerInstance(java.util.Locale.US)
    .format(uiState.tournamentScore)

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = PuzzleSurface,
      shadowElevation = 12.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("trophies_modal"),
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.trophies_title),
            style = MaterialTheme.typography.titleLarge,
            color = ArrowNavy,
          )
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Close",
              tint = TextSecondary,
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Tournament Banner
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFFFFF7ED),
          border = BorderStroke(1.dp, Color(0xFFFED7AA)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = "Tournament Score",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFC2410C),
              )
              Text(
                text = formattedScore,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = ArrowNavy,
              )
            }
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = StreakOrange,
            ) {
              Text(
                text = if (uiState.isDailyChallengeCompletedToday) "Daily Done" else "Active",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Real Gameplay Stats Grid
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          StatTile(
            icon = Icons.Rounded.EmojiEvents,
            tint = CoinGold,
            value = "${uiState.levelsCompletedCount}",
            label = "Cleared",
            modifier = Modifier.weight(1f),
          )
          StatTile(
            icon = Icons.Rounded.Favorite,
            tint = HeartActive,
            value = "${uiState.perfectClearsCount}",
            label = "3-Heart Wins",
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          StatTile(
            icon = Icons.Rounded.NorthEast,
            tint = ArrowActiveBlue,
            value = "${uiState.totalArrowsCleared}",
            label = "Arrows Freed",
            modifier = Modifier.weight(1f),
          )
          StatTile(
            icon = Icons.Rounded.LocalFireDepartment,
            tint = StreakOrange,
            value = "${uiState.bestStreak}d",
            label = "Best Streak",
            modifier = Modifier.weight(1f),
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
          text = "Milestones",
          style = MaterialTheme.typography.titleMedium,
          color = ArrowNavy,
        )

        Spacer(modifier = Modifier.height(10.dp))

        val milestones = listOf(
          Triple("First Untangle", "Complete 1 level", uiState.levelsCompletedCount >= 1),
          Triple("Sharp Thinker", "Complete 5 levels", uiState.levelsCompletedCount >= 5),
          Triple("Perfectionist", "Earn 3 three-heart clears", uiState.perfectClearsCount >= 3),
          Triple("Labyrinth Solver", "Unlock Level 15 (15×15 grid)", uiState.maxUnlockedLevel >= 15),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          milestones.forEach { (title, subtitle, earned) ->
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (earned) ArrowHintGreen.copy(alpha = 0.09f) else PuzzleSurfaceVariant,
              border = BorderStroke(
                1.dp,
                if (earned) ArrowHintGreen.copy(alpha = 0.4f) else BorderSubtle,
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
                  Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = ArrowNavy,
                  )
                  Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                  )
                }
                Icon(
                  imageVector = if (earned) Icons.Rounded.Check else Icons.Rounded.Lock,
                  contentDescription = if (earned) "Earned" else "Locked",
                  tint = if (earned) ArrowHintGreen else TextSecondary.copy(alpha = 0.5f),
                  modifier = Modifier.size(20.dp),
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
private fun StatTile(
  icon: ImageVector,
  tint: Color,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PuzzleSurfaceVariant,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      horizontalAlignment = Alignment.Start,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = ArrowNavy,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = TextSecondary,
      )
    }
  }
}

@Composable
fun SettingsModal(
  soundEnabled: Boolean,
  hapticsEnabled: Boolean,
  unlockedSkins: Set<ArrowSkin>,
  selectedSkin: ArrowSkin,
  coins: Int,
  onToggleSound: () -> Unit,
  onToggleHaptics: () -> Unit,
  onSkinClick: (ArrowSkin) -> Unit,
  onRestartLevel: (() -> Unit)?,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = PuzzleSurface,
      shadowElevation = 12.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("settings_modal"),
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.titleLarge,
            color = ArrowNavy,
          )
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Close",
              tint = TextSecondary,
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SettingToggleRow(
          title = stringResource(R.string.sound_effects_label),
          checked = soundEnabled,
          onToggle = onToggleSound,
          testTag = "settings_sound_switch",
        )

        Spacer(modifier = Modifier.height(10.dp))

        SettingToggleRow(
          title = stringResource(R.string.haptics_label),
          checked = hapticsEnabled,
          onToggle = onToggleHaptics,
          testTag = "settings_haptics_switch",
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.themes_title),
            style = MaterialTheme.typography.titleMedium,
            color = ArrowNavy,
          )
          Text(
            text = "$coins coins",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          ArrowSkin.entries.forEach { skin ->
            val unlocked = skin in unlockedSkins
            val selected = skin == selectedSkin
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (selected) skin.primaryColor.copy(alpha = 0.12f) else PuzzleSurfaceVariant,
              border = BorderStroke(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) skin.primaryColor else BorderSubtle,
              ),
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSkinClick(skin) }
                .testTag("settings_skin_${skin.id}"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Box(
                  modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(skin.primaryColor),
                  contentAlignment = Alignment.Center,
                ) {
                  if (selected) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = skin.displayName,
                      tint = Color.White,
                      modifier = Modifier.size(14.dp),
                    )
                  } else if (!unlocked) {
                    Icon(
                      imageVector = Icons.Rounded.Lock,
                      contentDescription = "${skin.displayName} locked",
                      tint = Color.White,
                      modifier = Modifier.size(12.dp),
                    )
                  }
                }
              }
            }
          }
        }

        if (onRestartLevel != null) {
          Spacer(modifier = Modifier.height(14.dp))

          Surface(
            shape = RoundedCornerShape(16.dp),
            color = PuzzleSurfaceVariant,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .clickable(onClick = onRestartLevel)
              .testTag("settings_restart_level"),
          ) {
            Text(
              text = stringResource(R.string.restart_desc),
              style = MaterialTheme.typography.titleMedium,
              color = ArrowNavy,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SettingToggleRow(
  title: String,
  checked: Boolean,
  onToggle: () -> Unit,
  testTag: String,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PuzzleSurfaceVariant,
    border = BorderStroke(1.dp, BorderSubtle),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = ArrowNavy,
      )
      Switch(
        checked = checked,
        onCheckedChange = { onToggle() },
        colors = SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = ArrowActiveBlue,
        ),
        modifier = Modifier.testTag(testTag),
      )
    }
  }
}
