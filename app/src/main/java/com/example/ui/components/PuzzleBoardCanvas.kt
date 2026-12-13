package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.R
import com.example.game.PuzzleEngine
import com.example.model.ArrowEntity
import com.example.ui.theme.ArrowActiveBlue
import com.example.ui.theme.ArrowBlockedRed
import com.example.ui.theme.ArrowHintGreen
import com.example.ui.theme.ArrowNavy
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoinGold
import com.example.ui.theme.GridDotColor
import com.example.ui.theme.PuzzleCanvasBackground
import com.example.ui.theme.PuzzleSurface
import com.example.viewmodel.ArrowAnimationEvent
import com.example.viewmodel.ArrowPuzzleUiState
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

@Composable
fun PuzzleBoardCanvas(
  uiState: ArrowPuzzleUiState,
  animationEvents: SharedFlow<ArrowAnimationEvent>,
  onArrowTapped: (ArrowEntity) -> Unit,
  onExitAnimationFinished: (Long, Int) -> Unit,
  onBounceAnimationFinished: (Long, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val hapticFeedback = LocalHapticFeedback.current
  val density = LocalDensity.current
  val boardDesc = stringResource(R.string.puzzle_board_desc)

  val animatables = remember(uiState.sessionId) {
    mutableStateMapOf<Int, Animatable<Float, AnimationVector1D>>()
  }
  val eraseAnimatables = remember(uiState.sessionId) {
    mutableStateMapOf<Int, Animatable<Float, AnimationVector1D>>()
  }
  val wiggleAnimatables = remember(uiState.sessionId) {
    mutableStateMapOf<Int, Animatable<Float, AnimationVector1D>>()
  }
  val activeJobs = remember(uiState.sessionId) {
    mutableMapOf<Int, Job>()
  }
  var previewArrowId by remember(uiState.sessionId) { mutableStateOf<Int?>(null) }

  var zoomScale by remember(uiState.sessionId) { mutableFloatStateOf(1f) }
  var panOffset by remember(uiState.sessionId) { mutableStateOf(Offset.Zero) }

  LaunchedEffect(uiState.sessionId) {
    animationEvents.collect { event ->
      when (event) {
        is ArrowAnimationEvent.ExitArrow -> {
          if (event.sessionId == uiState.sessionId) {
            if (uiState.hapticsEnabled) {
              hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            activeJobs[event.arrowId]?.cancel()
            activeJobs[event.arrowId] = launch {
              val anim = animatables.getOrPut(event.arrowId) { Animatable(0f) }
              val durationMs = (240 + event.exitDistanceCells * 12f).toInt().coerceIn(250, 440)
              anim.animateTo(
                targetValue = event.exitDistanceCells,
                animationSpec = tween(
                  durationMillis = durationMs,
                  easing = CubicBezierEasing(0.28f, 0.0f, 0.22f, 1.0f),
                ),
              )
              onExitAnimationFinished(event.sessionId, event.arrowId)
            }
          }
        }

        is ArrowAnimationEvent.EraseArrow -> {
          if (event.sessionId == uiState.sessionId) {
            if (uiState.hapticsEnabled) {
              hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            activeJobs[event.arrowId]?.cancel()
            activeJobs[event.arrowId] = launch {
              val eraseAnim = eraseAnimatables.getOrPut(event.arrowId) { Animatable(0f) }
              eraseAnim.snapTo(0f)
              eraseAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing),
              )
              onExitAnimationFinished(event.sessionId, event.arrowId)
            }
          }
        }

        is ArrowAnimationEvent.BounceArrow -> {
          if (event.sessionId == uiState.sessionId) {
            if (uiState.hapticsEnabled) {
              hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            activeJobs[event.arrowId]?.cancel()
            activeJobs[event.arrowId] = launch {
              val anim = animatables.getOrPut(event.arrowId) { Animatable(0f) }
              val forwardMs = (90 + event.lungeCells * 32f).toInt().coerceIn(90, 210)
              anim.animateTo(
                targetValue = event.lungeCells,
                animationSpec = tween(
                  durationMillis = forwardMs,
                  easing = FastOutLinearInEasing,
                ),
              )
              anim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                  dampingRatio = Spring.DampingRatioMediumBouncy,
                  stiffness = Spring.StiffnessMedium,
                ),
              )
              onBounceAnimationFinished(event.sessionId, event.arrowId)
            }
          }
        }

        is ArrowAnimationEvent.WiggleBlocker -> {
          if (event.sessionId == uiState.sessionId) {
            launch {
              val wiggle = wiggleAnimatables.getOrPut(event.arrowId) { Animatable(0f) }
              wiggle.snapTo(0f)
              val deltas = listOf(0.10f, -0.09f, 0.07f, -0.05f, 0.02f, 0f)
              for (target in deltas) {
                wiggle.animateTo(target, tween(durationMillis = 50, easing = FastOutSlowInEasing))
              }
            }
          }
        }

        is ArrowAnimationEvent.RestoreArrow -> {
          if (event.sessionId == uiState.sessionId) {
            activeJobs[event.arrowId]?.cancel()
            activeJobs.remove(event.arrowId)
            launch {
              eraseAnimatables.remove(event.arrowId)
              val anim = animatables.getOrPut(event.arrowId) { Animatable(0f) }
              anim.snapTo(min(anim.value, 1.2f))
              anim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                  dampingRatio = Spring.DampingRatioLowBouncy,
                  stiffness = Spring.StiffnessMediumLow,
                ),
              )
            }
          }
        }
      }
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "boardEffects")
  val hintPulse by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "hintPulse",
  )

  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    val boardSize = min(maxWidth, maxHeight)
    val minTouchRadiusPx = with(density) { 28.dp.toPx() }
    val latestUiState by rememberUpdatedState(uiState)
    val latestOnArrowTapped by rememberUpdatedState(onArrowTapped)
    val isZoomedOrPanned = abs(zoomScale - 1f) > 0.04f || panOffset.getDistance() > 14f

    Canvas(
      modifier = Modifier
        .size(boardSize)
        .clipToBounds()
        .semantics { contentDescription = boardDesc }
        .testTag("puzzle_board_canvas")
        .pointerInput(uiState.sessionId) {
          awaitPointerEventScope {
            while (true) {
              val event = awaitPointerEvent()
              val currentState = latestUiState
              val gridCount = currentState.gridSize
              if (gridCount <= 0) continue

              val boardPx = size.width.toFloat()
              val center = Offset(boardPx / 2f, boardPx / 2f)
              val cellSizePx = boardPx / gridCount

              when (event.type) {
                PointerEventType.Scroll -> {
                  val change = event.changes.firstOrNull() ?: continue
                  val scrollY = change.scrollDelta.y
                  if (scrollY != 0f) {
                    val zoomFactor = if (scrollY < 0f) 1.14f else 0.88f
                    val oldScale = zoomScale
                    val newScale = (oldScale * zoomFactor).coerceIn(0.85f, 3.8f)
                    val effectiveZoom = newScale / oldScale
                    val rawPan = (change.position - center) * (1f - effectiveZoom) + panOffset * effectiveZoom
                    zoomScale = newScale
                    panOffset = clampPan(rawPan, newScale, boardPx)
                    change.consume()
                  }
                }

                PointerEventType.Move -> {
                  val pos = event.changes.firstOrNull()?.position
                  previewArrowId = if (pos != null) {
                    val boardPos = (pos - center - panOffset) / zoomScale + center
                    val hitRadius = max(cellSizePx * 0.90f, minTouchRadiusPx / zoomScale)
                    val active = currentState.arrows.filter {
                      it.id !in currentState.clearedArrowIds && it.id !in currentState.exitingArrowIds
                    }
                    PuzzleEngine.findTappedArrow(boardPos, active, cellSizePx, hitRadius)?.id
                  } else {
                    null
                  }
                }

                PointerEventType.Exit -> {
                  previewArrowId = null
                }
              }
            }
          }
        }
        .pointerInput(uiState.sessionId) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var wasMultiTouch = false
            var pastTouchSlop = false
            var accumulatedPan = Offset.Zero
            var lastPointerPos = down.position

            while (true) {
              val event = awaitPointerEvent()
              val pressed = event.changes.filter { it.pressed }
              lastPointerPos = event.changes.firstOrNull()?.position ?: lastPointerPos

              if (pressed.isEmpty()) {
                break
              }

              val boardPx = size.width.toFloat()
              val center = Offset(boardPx / 2f, boardPx / 2f)

              if (pressed.size >= 2) {
                wasMultiTouch = true
                previewArrowId = null
                val zoomFactor = event.calculateZoom()
                val panDelta = event.calculatePan()
                val centroid = event.calculateCentroid(useCurrent = false)
                val oldScale = zoomScale
                val newScale = (oldScale * zoomFactor).coerceIn(0.85f, 3.8f)
                val effectiveZoom = newScale / oldScale
                val rawPan = (centroid - center) * (1f - effectiveZoom) +
                  panOffset * effectiveZoom +
                  panDelta
                zoomScale = newScale
                panOffset = clampPan(rawPan, newScale, boardPx)
                event.changes.forEach { it.consume() }
              } else {
                val change = pressed.first()
                val delta = change.positionChange()
                accumulatedPan += delta
                if (!wasMultiTouch && !pastTouchSlop && accumulatedPan.getDistance() > viewConfiguration.touchSlop) {
                  pastTouchSlop = true
                  previewArrowId = null
                }
                if (!wasMultiTouch && pastTouchSlop) {
                  panOffset = clampPan(panOffset + delta, zoomScale, boardPx)
                  change.consume()
                }
              }
            }

            previewArrowId = null

            if (!wasMultiTouch && !pastTouchSlop) {
              val currentState = latestUiState
              val gridCount = currentState.gridSize
              if (gridCount > 0) {
                val boardPx = size.width.toFloat()
                val center = Offset(boardPx / 2f, boardPx / 2f)
                val boardTap = (lastPointerPos - center - panOffset) / zoomScale + center
                val cellSizePx = boardPx / gridCount
                val hitRadius = max(cellSizePx * 0.90f, minTouchRadiusPx / zoomScale)
                val active = currentState.arrows.filter {
                  it.id !in currentState.clearedArrowIds && it.id !in currentState.exitingArrowIds
                }
                val candidate = PuzzleEngine.findTappedArrow(
                  tapOffset = boardTap,
                  activeArrows = active,
                  cellSizePx = cellSizePx,
                  maxDistancePx = hitRadius,
                )
                if (candidate != null) {
                  latestOnArrowTapped(candidate)
                }
              }
            }
          }
        },
    ) {
      val gridCount = uiState.gridSize
      if (gridCount <= 0) return@Canvas

      drawRect(color = PuzzleCanvasBackground)

      val boardPx = size.width
      val center = Offset(boardPx / 2f, boardPx / 2f)
      val cellSize = boardPx / gridCount
      val strokeWidth = (cellSize * 0.175f).coerceIn(3.5f, 11.5f)
      val cornerRadius = cellSize * 0.34f

      withTransform({
        translate(left = center.x + panOffset.x, top = center.y + panOffset.y)
        scale(scaleX = zoomScale, scaleY = zoomScale, pivot = Offset.Zero)
        translate(left = -center.x, top = -center.y)
      }) {
        // 1. Subtle Grid Dot Matrix
        val dotRadius = (cellSize * 0.055f).coerceIn(1.4f, 3.4f)
        for (col in 0 until gridCount) {
          for (row in 0 until gridCount) {
            drawCircle(
              color = GridDotColor,
              radius = dotRadius,
              center = Offset((col + 0.5f) * cellSize, (row + 0.5f) * cellSize),
            )
          }
        }

        val visibleArrows = uiState.arrows.filter { it.id !in uiState.clearedArrowIds }
        val staticArrows = visibleArrows.filter { it.id !in uiState.exitingArrowIds }
        val exitingArrows = visibleArrows.filter { it.id in uiState.exitingArrowIds }
        val defaultArrowColor = uiState.selectedSkin.primaryColor

        // 2. Crisp Dot-Tail Labyrinth Arrows
        for (arrow in staticArrows) {
          val advance = animatables[arrow.id]?.value ?: 0f
          val wiggle = wiggleAnimatables[arrow.id]?.value ?: 0f
          val isBlocked = arrow.id in uiState.blockedArrowIds
          val isBlockerHighlight = arrow.id == uiState.highlightedBlockerArrowId
          val isHint = arrow.id == uiState.hintArrowId
          val isPreview = arrow.id == previewArrowId

          val color = when {
            isBlocked -> ArrowBlockedRed
            isBlockerHighlight -> CoinGold
            isHint -> ArrowHintGreen
            isPreview -> lerp(defaultArrowColor, ArrowActiveBlue, 0.45f)
            else -> defaultArrowColor
          }

          val wiggleOffset = if (abs(wiggle) > 1e-4f) {
            Offset(wiggle * cellSize, 0f)
          } else {
            Offset.Zero
          }

          if ((isHint && !isBlocked) || isBlockerHighlight) {
            val haloColor = if (isBlockerHighlight) CoinGold else ArrowHintGreen
            val haloAlpha = if (isBlockerHighlight) 0.28f else (0.18f + 0.16f * hintPulse)
            translate(left = wiggleOffset.x, top = wiggleOffset.y) {
              drawCrispDotTailArrow(
                arrow = arrow,
                advanceCells = advance,
                cellSize = cellSize,
                strokeWidth = strokeWidth * 2.0f,
                cornerRadius = cornerRadius,
                color = haloColor.copy(alpha = haloAlpha),
              )
            }
          }

          translate(left = wiggleOffset.x, top = wiggleOffset.y) {
            drawCrispDotTailArrow(
              arrow = arrow,
              advanceCells = advance,
              cellSize = cellSize,
              strokeWidth = strokeWidth,
              cornerRadius = cornerRadius,
              color = color,
            )
          }
        }

        // 3. Sliding / Erasing Arrows
        for (arrow in exitingArrows) {
          val eraseProgress = eraseAnimatables[arrow.id]?.value
          if (eraseProgress != null) {
            val alpha = (1f - eraseProgress).coerceIn(0f, 1f)
            val widthScale = (1f - eraseProgress * 0.45f).coerceIn(0.4f, 1f)
            drawCrispDotTailArrow(
              arrow = arrow,
              advanceCells = 0f,
              cellSize = cellSize,
              strokeWidth = strokeWidth * widthScale,
              cornerRadius = cornerRadius,
              color = ArrowActiveBlue.copy(alpha = alpha),
            )
          } else {
            val advance = animatables[arrow.id]?.value ?: 0f
            drawCrispDotTailArrow(
              arrow = arrow,
              advanceCells = advance,
              cellSize = cellSize,
              strokeWidth = strokeWidth,
              cornerRadius = cornerRadius,
              color = ArrowActiveBlue,
            )
          }
        }
      }
    }

    AnimatedVisibility(
      visible = isZoomedOrPanned,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = PuzzleSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, BorderSubtle),
        shadowElevation = 2.dp,
        modifier = Modifier
          .clip(RoundedCornerShape(999.dp))
          .clickable {
            zoomScale = 1f
            panOffset = Offset.Zero
          }
          .testTag("reset_zoom_button"),
      ) {
        Text(
          text = stringResource(R.string.reset_zoom_label),
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
          color = ArrowNavy,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
    }
  }
}

private fun clampPan(rawPan: Offset, scale: Float, boardPx: Float): Offset {
  if (boardPx <= 0f) return Offset.Zero
  val maxPan = if (scale <= 1f) {
    boardPx * 0.06f
  } else {
    boardPx * (scale - 1f) * 0.5f + boardPx * 0.14f
  }
  return Offset(
    x = rawPan.x.coerceIn(-maxPan, maxPan),
    y = rawPan.y.coerceIn(-maxPan, maxPan),
  )
}

private fun DrawScope.drawCrispDotTailArrow(
  arrow: ArrowEntity,
  advanceCells: Float,
  cellSize: Float,
  strokeWidth: Float,
  cornerRadius: Float,
  color: Color,
) {
  val points = PuzzleEngine.computeSlitheredPoints(arrow, advanceCells, cellSize)
  if (points.size < 2) return

  val ux = arrow.direction.dx.toFloat()
  val uy = arrow.direction.dy.toFloat()
  val tailCenter = points.first()
  val headCenter = points.last()
  val prevPoint = points[points.size - 2]

  val segDx = headCenter.x - prevPoint.x
  val segDy = headCenter.y - prevPoint.y
  val segLen = hypot(segDx, segDy)
  val dot = if (segLen > 1e-4f) (segDx * ux + segDy * uy) / segLen else 1f
  val isStraightNeck = dot > 0.85f

  val headLength = max(cellSize * 0.38f, strokeWidth * 2.35f)
  val headHalfWidth = max(cellSize * 0.22f, strokeWidth * 1.42f)
  val tipOffset = if (isStraightNeck) cellSize * 0.30f else cellSize * 0.36f
  val tip = Offset(headCenter.x + ux * tipOffset, headCenter.y + uy * tipOffset)
  val baseCenter = Offset(tip.x - ux * headLength * 0.85f, tip.y - uy * headLength * 0.85f)
  val px = -uy
  val py = ux
  val leftWing = Offset(
    tip.x - ux * headLength + px * headHalfWidth,
    tip.y - uy * headLength + py * headHalfWidth,
  )
  val rightWing = Offset(
    tip.x - ux * headLength - px * headHalfWidth,
    tip.y - uy * headLength - py * headHalfWidth,
  )

  val shaftPoints = if (isStraightNeck) {
    points.dropLast(1) + baseCenter
  } else {
    points + baseCenter
  }
  val shaftPath = buildRoundedOrthogonalPath(shaftPoints, cornerRadius)

  // 1. Crisp Thin Orthogonal Path
  drawPath(
    path = shaftPath,
    color = color,
    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
  )

  // 2. Small Circular Start Dot at Tail
  drawCircle(
    color = color,
    radius = strokeWidth * 0.92f,
    center = tailCenter,
  )

  // 3. Sharp Triangular Arrowhead
  val headPath = Path().apply {
    moveTo(tip.x, tip.y)
    lineTo(leftWing.x, leftWing.y)
    lineTo(baseCenter.x, baseCenter.y)
    lineTo(rightWing.x, rightWing.y)
    close()
  }
  drawPath(path = headPath, color = color)
}

private fun buildRoundedOrthogonalPath(
  points: List<Offset>,
  maxCornerRadius: Float,
): Path {
  val path = Path()
  if (points.isEmpty()) return path
  path.moveTo(points.first().x, points.first().y)

  if (points.size == 2) {
    path.lineTo(points[1].x, points[1].y)
    return path
  }

  for (i in 1 until points.size - 1) {
    val prev = points[i - 1]
    val curr = points[i]
    val next = points[i + 1]

    val d1 = hypot(curr.x - prev.x, curr.y - prev.y)
    val d2 = hypot(next.x - curr.x, next.y - curr.y)

    if (d1 < 1e-3f || d2 < 1e-3f) {
      path.lineTo(curr.x, curr.y)
      continue
    }

    val cross = (curr.x - prev.x) * (next.y - curr.y) - (curr.y - prev.y) * (next.x - curr.x)
    if (abs(cross) < 1e-2f) {
      path.lineTo(curr.x, curr.y)
      continue
    }

    val trim = min(maxCornerRadius, min(d1, d2) * 0.48f)
    val entry = Offset(
      curr.x - ((curr.x - prev.x) / d1) * trim,
      curr.y - ((curr.y - prev.y) / d1) * trim,
    )
    val exit = Offset(
      curr.x + ((next.x - curr.x) / d2) * trim,
      curr.y + ((next.y - curr.y) / d2) * trim,
    )

    path.lineTo(entry.x, entry.y)
    path.quadraticTo(curr.x, curr.y, exit.x, exit.y)
  }

  path.lineTo(points.last().x, points.last().y)
  return path
}
