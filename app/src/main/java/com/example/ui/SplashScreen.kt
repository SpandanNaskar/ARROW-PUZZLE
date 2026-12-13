package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ArrowEntity
import com.example.model.Direction
import com.example.model.GridCell
import com.example.ui.theme.ArrowNavy
import com.example.ui.theme.GridDotColor
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PuzzleBackground
import com.example.ui.theme.TextSecondary
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
  onSplashFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val arrowProgress = remember { List(4) { Animatable(0f) } }
  val titleAlpha = remember { Animatable(0f) }
  val titleScale = remember { Animatable(0.86f) }

  // 4 interlocking arrows forming a swirling 4x4 logo knot
  val logoArrows = remember {
    listOf(
      ArrowEntity(
        id = 1,
        cells = listOf(GridCell(0, 2), GridCell(0, 1), GridCell(0, 0), GridCell(1, 0), GridCell(2, 0)),
        direction = Direction.RIGHT,
      ),
      ArrowEntity(
        id = 2,
        cells = listOf(GridCell(1, 0), GridCell(2, 0), GridCell(3, 0), GridCell(3, 1), GridCell(3, 2)),
        direction = Direction.DOWN,
      ),
      ArrowEntity(
        id = 3,
        cells = listOf(GridCell(3, 1), GridCell(3, 2), GridCell(3, 3), GridCell(2, 3), GridCell(1, 3)),
        direction = Direction.LEFT,
      ),
      ArrowEntity(
        id = 4,
        cells = listOf(GridCell(2, 3), GridCell(1, 3), GridCell(0, 3), GridCell(0, 2), GridCell(0, 1)),
        direction = Direction.UP,
      ),
    )
  }

  // Wait: let's adjust the 4 logo arrows so they interlock cleanly without overlapping cells on a 4x4 grid!
  val cleanLogoArrows = remember {
    listOf(
      ArrowEntity(
        id = 1,
        cells = listOf(GridCell(0, 1), GridCell(0, 0), GridCell(1, 0), GridCell(2, 0)),
        direction = Direction.RIGHT,
      ),
      ArrowEntity(
        id = 2,
        cells = listOf(GridCell(2, 1), GridCell(3, 0), GridCell(3, 1), GridCell(3, 2)).let {
          listOf(GridCell(3, 0), GridCell(3, 1), GridCell(3, 2))
        },
        direction = Direction.DOWN,
      ),
      ArrowEntity(
        id = 3,
        cells = listOf(GridCell(3, 3), GridCell(2, 3), GridCell(1, 3)),
        direction = Direction.LEFT,
      ),
      ArrowEntity(
        id = 4,
        cells = listOf(GridCell(0, 3), GridCell(0, 2), GridCell(1, 2), GridCell(1, 1)),
        direction = Direction.UP,
      ),
    )
  }

  LaunchedEffect(Unit) {
    val slitherEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    arrowProgress.forEachIndexed { idx, anim ->
      launch {
        delay(idx * 90L)
        anim.animateTo(
          targetValue = 1f,
          animationSpec = tween(durationMillis = 520, easing = slitherEasing),
        )
      }
    }
    delay(550L)
    launch {
      titleAlpha.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
    }
    launch {
      titleScale.animateTo(1f, tween(durationMillis = 400, easing = FastOutSlowInEasing))
    }
    delay(650L)
    onSplashFinished()
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(PuzzleBackground)
      .testTag("splash_screen"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Canvas(modifier = Modifier.size(160.dp)) {
        val gridCount = 4
        val cellSize = size.width / gridCount
        val dotRadius = cellSize * 0.055f

        for (c in 0 until gridCount) {
          for (r in 0 until gridCount) {
            drawCircle(
              color = GridDotColor,
              radius = dotRadius,
              center = Offset((c + 0.5f) * cellSize, (r + 0.5f) * cellSize),
            )
          }
        }

        cleanLogoArrows.forEachIndexed { idx, arrow ->
          val progress = arrowProgress[idx].value
          if (progress > 0.01f) {
            drawSplashArrow(
              arrow = arrow,
              slitherInProgress = progress,
              cellSize = cellSize,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium.copy(
          fontFamily = OutfitFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 32.sp,
          letterSpacing = (-0.3).sp,
        ),
        color = ArrowNavy,
        modifier = Modifier
          .scale(titleScale.value)
          .alpha(titleAlpha.value),
      )
    }
  }
}

private fun DrawScope.drawSplashArrow(
  arrow: ArrowEntity,
  slitherInProgress: Float,
  cellSize: Float,
) {
  val startOffset = -2.2f * (1f - slitherInProgress)
  val points = arrow.cells.map {
    Offset((it.col + 0.5f) * cellSize, (it.row + 0.5f) * cellSize)
  }
  if (points.size < 2) return

  val totalSegments = (points.size - 1).toFloat()
  val endParam = (totalSegments * slitherInProgress).coerceIn(0.05f, totalSegments)
  val activePts = mutableListOf(points.first())
  val fullCount = endParam.toInt().coerceIn(0, points.size - 2)
  for (i in 1..fullCount) {
    activePts.add(points[i])
  }
  val frac = endParam - fullCount
  val a = points[fullCount]
  val b = points[fullCount + 1]
  val tipCenter = Offset(a.x + (b.x - a.x) * frac, a.y + (b.y - a.y) * frac)
  if (hypot(tipCenter.x - activePts.last().x, tipCenter.y - activePts.last().y) > 0.5f) {
    activePts.add(tipCenter)
  }
  if (activePts.size < 2) return

  val strokeWidth = cellSize * 0.17f
  val cornerRadius = cellSize * 0.34f
  val path = Path().apply {
    moveTo(activePts.first().x, activePts.first().y)
    for (i in 1 until activePts.size - 1) {
      val prev = activePts[i - 1]
      val curr = activePts[i]
      val next = activePts[i + 1]
      val d1 = hypot(curr.x - prev.x, curr.y - prev.y)
      val d2 = hypot(next.x - curr.x, next.y - curr.y)
      if (d1 > 1e-2f && d2 > 1e-2f) {
        val trim = min(cornerRadius, min(d1, d2) * 0.48f)
        val entry = Offset(
          curr.x - ((curr.x - prev.x) / d1) * trim,
          curr.y - ((curr.y - prev.y) / d1) * trim,
        )
        val exit = Offset(
          curr.x + ((next.x - curr.x) / d2) * trim,
          curr.y + ((next.y - curr.y) / d2) * trim,
        )
        lineTo(entry.x, entry.y)
        quadraticTo(curr.x, curr.y, exit.x, exit.y)
      } else {
        lineTo(curr.x, curr.y)
      }
    }
    lineTo(activePts.last().x, activePts.last().y)
  }

  val alpha = min(1f, slitherInProgress * 1.4f + max(0f, startOffset))
  val color = ArrowNavy.copy(alpha = alpha)

  drawCircle(
    color = color,
    radius = strokeWidth * 0.90f,
    center = activePts.first(),
  )

  drawPath(
    path = path,
    color = color,
    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
  )

  val lastSegDx = activePts.last().x - activePts[activePts.size - 2].x
  val lastSegDy = activePts.last().y - activePts[activePts.size - 2].y
  val lastSegLen = hypot(lastSegDx, lastSegDy)
  val (ux, uy) = if (slitherInProgress >= 0.96f || lastSegLen < 1e-2f) {
    arrow.direction.dx.toFloat() to arrow.direction.dy.toFloat()
  } else {
    (lastSegDx / lastSegLen) to (lastSegDy / lastSegLen)
  }

  val headLength = cellSize * 0.42f
  val headHalfWidth = cellSize * 0.25f
  val headBaseCenter = activePts.last()
  val tip = Offset(headBaseCenter.x + ux * cellSize * 0.26f, headBaseCenter.y + uy * cellSize * 0.26f)
  val baseCenter = Offset(tip.x - ux * headLength, tip.y - uy * headLength)
  val px = -uy
  val py = ux

  val headPath = Path().apply {
    moveTo(tip.x, tip.y)
    lineTo(baseCenter.x + px * headHalfWidth, baseCenter.y + py * headHalfWidth)
    lineTo(baseCenter.x - px * headHalfWidth, baseCenter.y - py * headHalfWidth)
    close()
  }
  drawPath(path = headPath, color = color)
}
