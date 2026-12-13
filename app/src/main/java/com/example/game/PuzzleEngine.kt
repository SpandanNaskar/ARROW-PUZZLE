package com.example.game

import androidx.compose.ui.geometry.Offset
import com.example.model.ArrowEntity
import com.example.model.GridCell
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

sealed interface RaycastResult {
  data object Clear : RaycastResult
  data class Blocked(val blockingArrowId: Int, val freeCellsAhead: Int) : RaycastResult
}

object PuzzleEngine {

  /**
   * Raycasts forward from [arrow]'s head in [arrow.direction] against all [activeArrows].
   */
  fun raycastArrow(
    arrow: ArrowEntity,
    activeArrows: List<ArrowEntity>,
    gridSize: Int,
  ): RaycastResult {
    val occupancy = HashMap<GridCell, Int>(activeArrows.size * 6)
    for (other in activeArrows) {
      for (cell in other.cells) {
        occupancy[cell] = other.id
      }
    }

    var step = 1
    var curr = arrow.head + arrow.direction
    while (curr.col in 0 until gridSize && curr.row in 0 until gridSize) {
      val blockerId = occupancy[curr]
      if (blockerId != null) {
        return RaycastResult.Blocked(
          blockingArrowId = blockerId,
          freeCellsAhead = step - 1,
        )
      }
      step++
      curr += arrow.direction
    }
    return RaycastResult.Clear
  }

  private fun buildOccupancyGrid(arrows: List<ArrowEntity>, gridSize: Int): IntArray {
    val grid = IntArray(gridSize * gridSize) { -1 }
    for (arrow in arrows) {
      for (cell in arrow.cells) {
        if (cell.col in 0 until gridSize && cell.row in 0 until gridSize) {
          grid[cell.row * gridSize + cell.col] = arrow.id
        }
      }
    }
    return grid
  }

  private fun isRayClearInGrid(arrow: ArrowEntity, grid: IntArray, gridSize: Int): Boolean {
    var c = arrow.head.col + arrow.direction.dx
    var r = arrow.head.row + arrow.direction.dy
    while (c in 0 until gridSize && r in 0 until gridSize) {
      if (grid[r * gridSize + c] != -1) return false
      c += arrow.direction.dx
      r += arrow.direction.dy
    }
    return true
  }

  /**
   * Verifies that [arrows] can be completely cleared without deadlocks.
   */
  fun isSolvable(arrows: List<ArrowEntity>, gridSize: Int): Boolean {
    if (arrows.isEmpty() || gridSize <= 0) return false
    val grid = IntArray(gridSize * gridSize) { -1 }
    for (arrow in arrows) {
      if (arrow.cells.size < 2) return false
      for (cell in arrow.cells) {
        if (cell.col !in 0 until gridSize || cell.row !in 0 until gridSize) return false
        val idx = cell.row * gridSize + cell.col
        if (grid[idx] != -1) return false
        grid[idx] = arrow.id
      }
    }

    val remaining = arrows.toMutableList()
    while (remaining.isNotEmpty()) {
      val clearIdx = remaining.indexOfFirst { isRayClearInGrid(it, grid, gridSize) }
      if (clearIdx < 0) return false
      val cleared = remaining.removeAt(clearIdx)
      for (cell in cleared.cells) {
        grid[cell.row * gridSize + cell.col] = -1
      }
    }
    return true
  }

  /**
   * Computes how many parallel peeling waves are needed to clear [arrows].
   * Returns 0 if unsolvable. Higher wave counts indicate deeper dependency chains.
   */
  fun computeDependencyWaves(arrows: List<ArrowEntity>, gridSize: Int): Int {
    if (arrows.isEmpty() || gridSize <= 0) return 0
    val grid = IntArray(gridSize * gridSize) { -1 }
    for (arrow in arrows) {
      if (arrow.cells.size < 2) return 0
      for (cell in arrow.cells) {
        if (cell.col !in 0 until gridSize || cell.row !in 0 until gridSize) return 0
        val idx = cell.row * gridSize + cell.col
        if (grid[idx] != -1) return 0
        grid[idx] = arrow.id
      }
    }

    val remaining = arrows.toMutableList()
    var waves = 0
    while (remaining.isNotEmpty()) {
      val clearWave = remaining.filter { isRayClearInGrid(it, grid, gridSize) }
      if (clearWave.isEmpty()) return 0
      for (cleared in clearWave) {
        for (cell in cleared.cells) {
          grid[cell.row * gridSize + cell.col] = -1
        }
      }
      remaining.removeAll(clearWave.toSet())
      waves++
    }
    return waves
  }

  /**
   * Picks the best solvable arrow for a Hint: prefers the unblocked arrow that unblocks
   * the most other remaining arrows.
   */
  fun findBestHintArrowId(activeArrows: List<ArrowEntity>, gridSize: Int): Int? {
    if (activeArrows.isEmpty() || gridSize <= 0) return null
    val grid = buildOccupancyGrid(activeArrows, gridSize)
    val clearArrows = activeArrows.filter { isRayClearInGrid(it, grid, gridSize) }
    if (clearArrows.isEmpty()) return null

    var bestId = clearArrows.first().id
    var bestUnlocked = -1
    for (candidate in clearArrows) {
      for (cell in candidate.cells) {
        grid[cell.row * gridSize + cell.col] = -1
      }
      var unlockedCount = 0
      for (other in activeArrows) {
        if (other.id != candidate.id && isRayClearInGrid(other, grid, gridSize)) {
          unlockedCount++
        }
      }
      for (cell in candidate.cells) {
        grid[cell.row * gridSize + cell.col] = candidate.id
      }
      if (unlockedCount > bestUnlocked) {
        bestUnlocked = unlockedCount
        bestId = candidate.id
      }
    }
    return bestId
  }

  /**
   * Finds the tapped arrow using a full-cell hitbox first (any tap inside a cell occupied by an
   * arrow selects that arrow immediately), with a generous nearest-cell / nearest-segment fallback
   * for taps in cleared spaces or slightly outside cell borders.
   */
  fun findTappedArrow(
    tapOffset: Offset,
    activeArrows: List<ArrowEntity>,
    cellSizePx: Float,
    maxDistancePx: Float,
  ): ArrowEntity? {
    if (activeArrows.isEmpty() || cellSizePx <= 0f) return null

    var bestArrow: ArrowEntity? = null
    var bestPrimaryDist = maxDistancePx
    var bestSegmentTieBreaker = Float.MAX_VALUE

    for (arrow in activeArrows) {
      val cells = arrow.cells
      var minCellBoxDist = Float.MAX_VALUE
      for (cell in cells) {
        val left = cell.col * cellSizePx
        val right = left + cellSizePx
        val top = cell.row * cellSizePx
        val bottom = top + cellSizePx
        val dx = max(0f, max(left - tapOffset.x, tapOffset.x - right))
        val dy = max(0f, max(top - tapOffset.y, tapOffset.y - bottom))
        val boxDist = hypot(dx, dy)
        if (boxDist < minCellBoxDist) {
          minCellBoxDist = boxDist
          if (boxDist == 0f) break
        }
      }

      var minSegDist = Float.MAX_VALUE
      for (i in 0 until cells.size - 1) {
        val a = cellCenterPx(cells[i], cellSizePx)
        val b = cellCenterPx(cells[i + 1], cellSizePx)
        val dist = pointToSegmentDistance(tapOffset, a, b)
        if (dist < minSegDist) {
          minSegDist = dist
        }
      }
      val headCenter = cellCenterPx(arrow.head, cellSizePx)
      val headTip = Offset(
        headCenter.x + arrow.direction.dx * cellSizePx * 0.36f,
        headCenter.y + arrow.direction.dy * cellSizePx * 0.36f,
      )
      val headDist = pointToSegmentDistance(tapOffset, headCenter, headTip)
      if (headDist < minSegDist) {
        minSegDist = headDist
      }

      // If tap landed directly inside an occupied cell of this arrow, match immediately.
      if (minCellBoxDist == 0f) {
        return arrow
      }

      val primaryDist = min(minCellBoxDist, minSegDist)
      if (primaryDist <= bestPrimaryDist) {
        if (primaryDist < bestPrimaryDist - 0.5f || minSegDist < bestSegmentTieBreaker) {
          bestPrimaryDist = primaryDist
          bestSegmentTieBreaker = minSegDist
          bestArrow = arrow
        }
      }
    }
    return bestArrow
  }

  fun cellCenterPx(cell: GridCell, cellSizePx: Float): Offset =
    Offset((cell.col + 0.5f) * cellSizePx, (cell.row + 0.5f) * cellSizePx)

  /**
   * Computes the slithered polyline points (in grid-cell units, where cell (c,r) center is (c+0.5, r+0.5))
   * after advancing [advanceCells] forward along the arrow's own path and exit ray.
   */
  fun computeSlitheredPoints(
    arrow: ArrowEntity,
    advanceCells: Float,
    cellSizePx: Float,
  ): List<Offset> {
    val n = arrow.cells.size
    if (n < 2) return emptyList()

    val basePoints = arrow.cells.map { cellCenterPx(it, cellSizePx) }
    val headCenter = basePoints.last()
    val dx = arrow.direction.dx * cellSizePx
    val dy = arrow.direction.dy * cellSizePx

    val tailProgress = max(0f, advanceCells)
    val headProgress = (n - 1).toFloat() + max(0f, advanceCells)

    fun pointAtProgress(p: Float): Offset {
      return if (p <= n - 1) {
        val idx = p.toInt().coerceIn(0, n - 2)
        val frac = (p - idx).coerceIn(0f, 1f)
        val a = basePoints[idx]
        val b = basePoints[idx + 1]
        Offset(a.x + (b.x - a.x) * frac, a.y + (b.y - a.y) * frac)
      } else {
        val extra = p - (n - 1)
        Offset(headCenter.x + dx * extra, headCenter.y + dy * extra)
      }
    }

    val result = ArrayList<Offset>(n + 2)
    result.add(pointAtProgress(tailProgress))

    // Include intermediate original vertices strictly between tailProgress and headProgress
    for (k in 1 until n) {
      val kf = k.toFloat()
      if (kf > tailProgress + 1e-4f && kf < headProgress - 1e-4f) {
        result.add(basePoints[k])
      }
    }

    result.add(pointAtProgress(headProgress))
    return result
  }

  private fun pointToSegmentDistance(p: Offset, a: Offset, b: Offset): Float {
    val abX = b.x - a.x
    val abY = b.y - a.y
    val lenSq = abX * abX + abY * abY
    if (lenSq < 1e-5f) return hypot(p.x - a.x, p.y - a.y)
    val t = min(1f, max(0f, ((p.x - a.x) * abX + (p.y - a.y) * abY) / lenSq))
    val projX = a.x + t * abX
    val projY = a.y + t * abY
    return hypot(p.x - projX, p.y - projY)
  }
}
