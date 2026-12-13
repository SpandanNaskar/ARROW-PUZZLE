package com.example

import androidx.compose.ui.geometry.Offset
import com.example.game.LevelGenerator
import com.example.game.PuzzleEngine
import com.example.game.RaycastResult
import com.example.model.ArrowEntity
import com.example.model.Direction
import com.example.model.GridCell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelGeneratorTest {

  @Test
  fun `levels 1 to 70 generate dense solvable labyrinths with zero deadlocks`() {
    for (levelNum in 1..70) {
      val level = LevelGenerator.generateLevel(levelNum)
      val gridSize = level.gridSize
      val totalCells = gridSize * gridSize

      assertTrue(
        "Level $levelNum should have arrows",
        level.arrows.isNotEmpty(),
      )
      assertTrue(
        "Level $levelNum (${gridSize}x${gridSize}) must be solvable",
        PuzzleEngine.isSolvable(level.arrows, gridSize),
      )

      var coveredCells = 0
      var touchesTop = false
      var touchesBottom = false
      var touchesLeft = false
      var touchesRight = false

      for (arrow in level.arrows) {
        assertTrue(arrow.cells.size >= 2)
        for (cell in arrow.cells) {
          assertTrue(cell.col in 0 until gridSize && cell.row in 0 until gridSize)
          if (cell.row == 0) touchesTop = true
          if (cell.row == gridSize - 1) touchesBottom = true
          if (cell.col == 0) touchesLeft = true
          if (cell.col == gridSize - 1) touchesRight = true
          coveredCells++
        }
        for (i in 0 until arrow.cells.size - 1) {
          val a = arrow.cells[i]
          val b = arrow.cells[i + 1]
          val manhattan = kotlin.math.abs(a.col - b.col) + kotlin.math.abs(a.row - b.row)
          assertEquals("Cells must be orthogonally adjacent in level $levelNum", 1, manhattan)
        }
      }

      assertTrue("Level $levelNum must touch top edge", touchesTop)
      assertTrue("Level $levelNum must touch bottom edge", touchesBottom)
      assertTrue("Level $levelNum must touch left edge", touchesLeft)
      assertTrue("Level $levelNum must touch right edge", touchesRight)

      val coverage = coveredCells.toFloat() / totalCells.toFloat()
      assertTrue(
        "Level $levelNum (${gridSize}x${gridSize}) coverage was $coverage, expected >= 0.90f",
        coverage >= 0.90f,
      )

      val hintId = PuzzleEngine.findBestHintArrowId(level.arrows, gridSize)
      assertNotNull("Level $levelNum must have at least one unblocked arrow at start", hintId)
    }
  }

  @Test
  fun `daily challenge generates deterministic solvable 16x16 board`() {
    val dailyA = LevelGenerator.generateDailyChallenge(20_428L)
    val dailyB = LevelGenerator.generateDailyChallenge(20_428L)
    assertEquals(16, dailyA.gridSize)
    assertEquals(dailyA.arrows, dailyB.arrows)
    assertTrue(PuzzleEngine.isSolvable(dailyA.arrows, dailyA.gridSize))
  }

  @Test
  fun `grid size and difficulty labels scale progressively`() {
    assertEquals(7, LevelGenerator.gridSizeForLevel(1))
    assertEquals(7, LevelGenerator.gridSizeForLevel(2))
    assertEquals(9, LevelGenerator.gridSizeForLevel(3))
    assertEquals(9, LevelGenerator.gridSizeForLevel(5))
    assertEquals(12, LevelGenerator.gridSizeForLevel(6))
    assertEquals(12, LevelGenerator.gridSizeForLevel(10))
    assertEquals(15, LevelGenerator.gridSizeForLevel(11))
    assertEquals(15, LevelGenerator.gridSizeForLevel(18))
    assertEquals(18, LevelGenerator.gridSizeForLevel(19))
    assertEquals(18, LevelGenerator.gridSizeForLevel(30))
    assertEquals(20, LevelGenerator.gridSizeForLevel(31))
    assertEquals(20, LevelGenerator.gridSizeForLevel(55))
    assertEquals(22, LevelGenerator.gridSizeForLevel(56))
    assertEquals(22, LevelGenerator.gridSizeForLevel(1766))

    assertEquals("Easy", LevelGenerator.difficultyLabelForLevel(1))
    assertEquals("Normal", LevelGenerator.difficultyLabelForLevel(10))
    assertEquals("Hard", LevelGenerator.difficultyLabelForLevel(35))
    assertEquals("Expert", LevelGenerator.difficultyLabelForLevel(80))
  }

  @Test
  fun `higher levels achieve multi-wave dependency depth`() {
    val lvl10 = LevelGenerator.generateLevel(10)
    val waves10 = PuzzleEngine.computeDependencyWaves(lvl10.arrows, lvl10.gridSize)
    assertTrue("Level 10 should require >= 3 peeling waves, got $waves10", waves10 >= 3)

    val lvl30 = LevelGenerator.generateLevel(30)
    val waves30 = PuzzleEngine.computeDependencyWaves(lvl30.arrows, lvl30.gridSize)
    assertTrue("Level 30 should require >= 4 peeling waves, got $waves30", waves30 >= 4)
  }

  @Test
  fun `raycast detects free cells ahead before blocking arrow`() {
    val blocker = ArrowEntity(
      id = 1,
      cells = listOf(GridCell(4, 1), GridCell(4, 2)),
      direction = Direction.DOWN,
    )
    val runner = ArrowEntity(
      id = 2,
      cells = listOf(GridCell(0, 1), GridCell(1, 1)),
      direction = Direction.RIGHT,
    )
    val result = PuzzleEngine.raycastArrow(runner, listOf(blocker, runner), gridSize = 7)
    assertEquals(RaycastResult.Blocked(blockingArrowId = 1, freeCellsAhead = 2), result)
  }

  @Test
  fun `slithered polyline advances smoothly around 90-degree corners`() {
    val arrow = ArrowEntity(
      id = 1,
      cells = listOf(GridCell(0, 1), GridCell(0, 0), GridCell(1, 0)),
      direction = Direction.RIGHT,
    )
    val cellSize = 100f
    val initial = PuzzleEngine.computeSlitheredPoints(arrow, 0f, cellSize)
    assertEquals(listOf(Offset(50f, 150f), Offset(50f, 50f), Offset(150f, 50f)), initial)

    val half = PuzzleEngine.computeSlitheredPoints(arrow, 0.5f, cellSize)
    assertEquals(listOf(Offset(50f, 100f), Offset(50f, 50f), Offset(150f, 50f), Offset(200f, 50f)), half)

    val one = PuzzleEngine.computeSlitheredPoints(arrow, 1.0f, cellSize)
    assertEquals(listOf(Offset(50f, 50f), Offset(150f, 50f), Offset(250f, 50f)), one)
  }

  @Test
  fun `full-cell hitbox matches cell corners and selects nearest arrow between gaps`() {
    val arrowA = ArrowEntity(
      id = 1,
      cells = listOf(GridCell(0, 0), GridCell(1, 0)),
      direction = Direction.RIGHT,
    )
    val arrowB = ArrowEntity(
      id = 2,
      cells = listOf(GridCell(3, 0), GridCell(3, 1)),
      direction = Direction.DOWN,
    )
    val cellSize = 100f
    val maxDist = 95f

    val cornerHit = PuzzleEngine.findTappedArrow(
      tapOffset = Offset(6f, 6f),
      activeArrows = listOf(arrowA, arrowB),
      cellSizePx = cellSize,
      maxDistancePx = maxDist,
    )
    assertEquals(1, cornerHit?.id)

    val betweenHit = PuzzleEngine.findTappedArrow(
      tapOffset = Offset(265f, 50f),
      activeArrows = listOf(arrowA, arrowB),
      cellSizePx = cellSize,
      maxDistancePx = maxDist,
    )
    assertEquals(2, betweenHit?.id)
  }
}
