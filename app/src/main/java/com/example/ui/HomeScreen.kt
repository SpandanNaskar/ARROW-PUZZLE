package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ArrowActiveBlue
import com.example.ui.theme.ArrowNavy
import com.example.ui.theme.DailyBlueEnd
import com.example.ui.theme.DailyBlueStart
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PuzzleBackground
import com.example.ui.theme.TournamentOrangeEnd
import com.example.ui.theme.TournamentOrangeStart
import com.example.viewmodel.ArrowPuzzleUiState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
  uiState: ArrowPuzzleUiState,
  onNewGameClick: () -> Unit,
  onDailyChallengeClick: () -> Unit,
  onTournamentClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val todayLabel = remember {
    SimpleDateFormat("MMMM d", Locale.getDefault()).format(Date())
  }
  val formattedScore = remember(uiState.tournamentScore) {
    NumberFormat.getNumberInstance(Locale.US).format(uiState.tournamentScore)
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(PuzzleBackground)
      .statusBarsPadding()
      .navigationBarsPadding()
      .padding(horizontal = 20.dp, vertical = 18.dp)
      .testTag("home_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 520.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top Row: Two Large Side-by-Side Cards (Daily Challenge + Tournament)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Left Card: DAILY CHALLENGE
        Box(
          modifier = Modifier
            .weight(1f)
            .height(172.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
              Brush.linearGradient(
                colors = listOf(DailyBlueStart, DailyBlueEnd),
              ),
            )
            .clickable(onClick = onDailyChallengeClick)
            .padding(16.dp)
            .testTag("daily_challenge_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = stringResource(R.string.daily_challenge_upper),
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp,
                  letterSpacing = 0.8.sp,
                ),
                color = Color.White.copy(alpha = 0.92f),
              )
              Spacer(modifier = Modifier.height(6.dp))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = todayLabel,
                  style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                  ),
                  color = Color.White,
                )
                if (uiState.isDailyChallengeCompletedToday) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = stringResource(R.string.completed_label),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }

            Surface(
              shape = RoundedCornerShape(999.dp),
              color = Color.White,
              shadowElevation = 2.dp,
            ) {
              Text(
                text = if (uiState.isDailyChallengeCompletedToday) {
                  stringResource(R.string.replay_pill_label)
                } else {
                  stringResource(R.string.play_pill_label)
                },
                style = MaterialTheme.typography.labelLarge.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                ),
                color = DailyBlueStart,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
              )
            }
          }
        }

        // Right Card: TOURNAMENT
        Box(
          modifier = Modifier
            .weight(1f)
            .height(172.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
              Brush.linearGradient(
                colors = listOf(TournamentOrangeStart, TournamentOrangeEnd),
              ),
            )
            .clickable(onClick = onTournamentClick)
            .padding(16.dp)
            .testTag("tournament_card"),
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(R.string.tournament_upper),
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 11.sp,
                  letterSpacing = 0.8.sp,
                ),
                color = Color.White.copy(alpha = 0.94f),
              )
              CrownIcon(
                color = Color.White,
                modifier = Modifier.size(20.dp),
              )
            }

            Column {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                MiniArrowMark(
                  color = Color.White,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = formattedScore,
                  style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                  ),
                  color = Color.White,
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = stringResource(R.string.completed_label),
                style = MaterialTheme.typography.bodyMedium.copy(
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 13.sp,
                ),
                color = Color.White.copy(alpha = 0.92f),
              )
            }
          }
        }
      }

      // Center Title: Large, clean bold "Arrow Puzzle"
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 24.dp),
      ) {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.headlineMedium.copy(
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            letterSpacing = (-0.5).sp,
          ),
          color = ArrowNavy,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("home_title"),
        )
      }

      // Bottom Primary CTA: Full-width rounded blue "New Game" + "Level <N>"
      Button(
        onClick = onNewGameClick,
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = ArrowActiveBlue,
          contentColor = Color.White,
        ),
        elevation = ButtonDefaults.buttonElevation(
          defaultElevation = 4.dp,
          pressedElevation = 1.dp,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .height(68.dp)
          .padding(bottom = 2.dp)
          .testTag("home_play_button"),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
          modifier = Modifier.fillMaxHeight(),
        ) {
          Text(
            text = stringResource(R.string.new_game_label),
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = OutfitFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp,
            ),
            color = Color.White,
          )
          Text(
            text = stringResource(R.string.level_label, uiState.levelNumber),
            style = MaterialTheme.typography.labelMedium.copy(
              fontWeight = FontWeight.Medium,
              fontSize = 13.sp,
            ),
            color = Color.White.copy(alpha = 0.90f),
          )
        }
      }
    }
  }
}

@Composable
private fun CrownIcon(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val crownPath = Path().apply {
      moveTo(w * 0.12f, h * 0.78f)
      lineTo(w * 0.08f, h * 0.28f)
      lineTo(w * 0.32f, h * 0.50f)
      lineTo(w * 0.50f, h * 0.16f)
      lineTo(w * 0.68f, h * 0.50f)
      lineTo(w * 0.92f, h * 0.28f)
      lineTo(w * 0.88f, h * 0.78f)
      close()
    }
    drawPath(path = crownPath, color = color)
    drawLine(
      color = color,
      start = Offset(w * 0.14f, h * 0.88f),
      end = Offset(w * 0.86f, h * 0.88f),
      strokeWidth = h * 0.10f,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
private fun MiniArrowMark(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
      moveTo(w * 0.16f, h * 0.76f)
      lineTo(w * 0.16f, h * 0.30f)
      lineTo(w * 0.72f, h * 0.30f)
    }
    drawCircle(
      color = color,
      radius = w * 0.11f,
      center = Offset(w * 0.16f, h * 0.76f),
    )
    drawPath(
      path = path,
      color = color,
      style = Stroke(width = w * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    val head = Path().apply {
      moveTo(w * 0.90f, h * 0.30f)
      lineTo(w * 0.62f, h * 0.12f)
      lineTo(w * 0.62f, h * 0.48f)
      close()
    }
    drawPath(path = head, color = color)
  }
}
