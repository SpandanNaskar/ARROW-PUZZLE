package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.SpinRewardType
import com.example.ui.theme.ArrowActiveBlue
import com.example.ui.theme.ArrowNavy
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoinGold
import com.example.ui.theme.PuzzleSurface
import com.example.ui.theme.PuzzleSurfaceVariant
import com.example.ui.theme.SpinAmber
import com.example.ui.theme.SpinBlue
import com.example.ui.theme.SpinCoral
import com.example.ui.theme.SpinEmerald
import com.example.ui.theme.SpinPurple
import com.example.ui.theme.SpinTeal
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.ArrowPuzzleUiState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch

private data class WheelSegment(
  val reward: SpinRewardType,
  val color: Color,
)

private val WHEEL_SEGMENTS = listOf(
  WheelSegment(SpinRewardType.COINS_50, SpinBlue),
  WheelSegment(SpinRewardType.COINS_100, SpinEmerald),
  WheelSegment(SpinRewardType.HINTS_2, SpinAmber),
  WheelSegment(SpinRewardType.EXTRA_HEART, SpinCoral),
  WheelSegment(SpinRewardType.JACKPOT_250, SpinPurple),
  WheelSegment(SpinRewardType.GUIDE_BOOST_1, SpinTeal),
)

@Composable
fun DailySpinModal(
  coins: Int,
  isFreeSpinAvailable: Boolean,
  hapticsEnabled: Boolean,
  onTryBeginSpin: () -> Boolean,
  onPegTick: () -> Unit,
  onRewardWon: (SpinRewardType) -> Unit,
  onDismiss: () -> Unit,
) {
  val scope = rememberCoroutineScope()
  val hapticFeedback = LocalHapticFeedback.current
  val wheelRotation = remember { Animatable(0f) }

  var isSpinning by remember { mutableStateOf(false) }
  var wonReward by remember { mutableStateOf<SpinRewardType?>(null) }
  var lastPegIndex by remember { mutableIntStateOf(0) }

  // Emit peg ticks every 60 degrees while spinning
  LaunchedEffect(wheelRotation) {
    snapshotFlow { wheelRotation.value }.collect { deg ->
      if (isSpinning) {
        val pegBucket = floor(deg / 60f).toInt()
        if (pegBucket != lastPegIndex) {
          lastPegIndex = pegBucket
          onPegTick()
          if (hapticsEnabled) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
          }
        }
      }
    }
  }

  val textPaint = remember {
    Paint().apply {
      color = android.graphics.Color.WHITE
      textAlign = Paint.Align.CENTER
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      isAntiAlias = true
    }
  }

  Dialog(
    onDismissRequest = { if (!isSpinning) onDismiss() },
    properties = DialogProperties(dismissOnBackPress = !isSpinning, dismissOnClickOutside = !isSpinning),
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = PuzzleSurface,
      shadowElevation = 14.dp,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("daily_spin_modal"),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = PuzzleSurfaceVariant,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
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

          Text(
            text = stringResource(R.string.spin_wheel_title),
            style = MaterialTheme.typography.titleLarge,
            color = ArrowNavy,
          )

          IconButton(
            onClick = { if (!isSpinning) onDismiss() },
            enabled = !isSpinning,
            modifier = Modifier.testTag("close_spin_modal"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Close",
              tint = if (isSpinning) TextSecondary.copy(alpha = 0.4f) else TextSecondary,
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Wheel + Pointer
        Box(
          modifier = Modifier.size(264.dp),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.size(256.dp)) {
            val radius = size.minDimension / 2f - 10.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            val topLeft = Offset(center.x - radius, center.y - radius)
            val arcSize = Size(radius * 2f, radius * 2f)
            val sweep = 60f
            val rot = wheelRotation.value

            // Outer navy rim
            drawCircle(
              color = ArrowNavy,
              radius = radius + 8.dp.toPx(),
              center = center,
            )

            // 6 Segments
            WHEEL_SEGMENTS.forEachIndexed { index, segment ->
              val startAngle = rot + index * sweep
              drawArc(
                color = segment.color,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = topLeft,
                size = arcSize,
              )
              // Divider line
              val rad = Math.toRadians(startAngle.toDouble())
              val edge = Offset(
                center.x + (radius * cos(rad)).toFloat(),
                center.y + (radius * sin(rad)).toFloat(),
              )
              drawLine(
                color = Color.White.copy(alpha = 0.85f),
                start = center,
                end = edge,
                strokeWidth = 2.5.dp.toPx(),
              )

              // Segment Text
              val midAngle = startAngle + sweep / 2f
              rotate(degrees = midAngle, pivot = center) {
                textPaint.textSize = (radius * 0.14f)
                drawContext.canvas.nativeCanvas.drawText(
                  segment.reward.shortLabel,
                  center.x + radius * 0.58f,
                  center.y + textPaint.textSize * 0.35f,
                  textPaint,
                )
              }
            }

            // Pegs at each 60-degree divider on the rim
            for (i in 0 until 6) {
              val pegAngle = Math.toRadians((rot + i * sweep).toDouble())
              val pegDist = radius + 2.dp.toPx()
              val pegPos = Offset(
                center.x + (pegDist * cos(pegAngle)).toFloat(),
                center.y + (pegDist * sin(pegAngle)).toFloat(),
              )
              drawCircle(
                color = CoinGold,
                radius = 4.dp.toPx(),
                center = pegPos,
              )
            }

            // Center cap
            drawCircle(
              color = ArrowNavy,
              radius = 22.dp.toPx(),
              center = center,
            )
            drawCircle(
              color = Color.White,
              radius = 16.dp.toPx(),
              center = center,
            )
            drawCircle(
              color = ArrowActiveBlue,
              radius = 8.dp.toPx(),
              center = center,
            )

            // Top Stationary Pointer (pointing down at 12 o'clock)
            val pointerWidth = 22.dp.toPx()
            val pointerHeight = 26.dp.toPx()
            val pointerTopY = center.y - radius - 14.dp.toPx()
            val pointerPath = Path().apply {
              moveTo(center.x, pointerTopY + pointerHeight)
              lineTo(center.x - pointerWidth / 2f, pointerTopY)
              lineTo(center.x + pointerWidth / 2f, pointerTopY)
              close()
            }
            drawPath(path = pointerPath, color = CoinGold)
            drawPath(
              path = pointerPath,
              color = ArrowNavy,
              style = Stroke(width = 2.dp.toPx()),
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Celebratory Reward Banner
        AnimatedVisibility(
          visible = wonReward != null,
          enter = fadeIn() + scaleIn(initialScale = 0.85f),
        ) {
          wonReward?.let { reward ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = ArrowActiveBlue.copy(alpha = 0.1f),
              border = BorderStroke(1.dp, ArrowActiveBlue.copy(alpha = 0.35f)),
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("spin_reward_banner"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = CoinGold,
                  modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "${stringResource(R.string.spin_reward_title)} ${reward.label}",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = ArrowNavy,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        }

        // Spin CTA Button
        val canSpin = !isSpinning && (isFreeSpinAvailable || coins >= ArrowPuzzleUiState.PAID_SPIN_COST_COINS)
        val ctaText = if (isFreeSpinAvailable) {
          stringResource(R.string.spin_free_cta)
        } else {
          stringResource(R.string.spin_paid_cta, ArrowPuzzleUiState.PAID_SPIN_COST_COINS)
        }

        Button(
          onClick = {
            if (isSpinning) return@Button
            if (!onTryBeginSpin()) return@Button
            wonReward = null
            isSpinning = true
            val winningIndex = Random.nextInt(WHEEL_SEGMENTS.size)
            val targetMod = (240f - winningIndex * 60f + 360f) % 360f
            val jitter = Random.nextFloat() * 34f - 17f
            val currentMod = ((wheelRotation.value % 360f) + 360f) % 360f
            val deltaToTarget = (targetMod - currentMod + 360f) % 360f
            val extraTurns = 360f * Random.nextInt(5, 8)
            val targetRotation = wheelRotation.value + extraTurns + deltaToTarget + jitter

            lastPegIndex = floor(wheelRotation.value / 60f).toInt()
            scope.launch {
              wheelRotation.animateTo(
                targetValue = targetRotation,
                animationSpec = tween(
                  durationMillis = 3600,
                  easing = CubicBezierEasing(0.12f, 0.86f, 0.22f, 1.0f),
                ),
              )
              isSpinning = false
              val reward = WHEEL_SEGMENTS[winningIndex].reward
              wonReward = reward
              onRewardWon(reward)
            }
          },
          enabled = canSpin,
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isFreeSpinAvailable) SpinEmerald else ArrowActiveBlue,
            contentColor = Color.White,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag("spin_wheel_button"),
        ) {
          Text(
            text = if (isSpinning) "SPINNING..." else ctaText,
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
            ),
          )
        }
      }
    }
  }
}
