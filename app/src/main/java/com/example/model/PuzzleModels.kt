package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ArrowNavy
import com.example.ui.theme.SkinCrimson
import com.example.ui.theme.SkinEmerald
import com.example.ui.theme.SkinGold
import com.example.ui.theme.SkinRoyalPurple

enum class Direction(val dx: Int, val dy: Int) {
  UP(0, -1),
  DOWN(0, 1),
  LEFT(-1, 0),
  RIGHT(1, 0);

  fun opposite(): Direction = when (this) {
    UP -> DOWN
    DOWN -> UP
    LEFT -> RIGHT
    RIGHT -> LEFT
  }
}

data class GridCell(val col: Int, val row: Int) {
  operator fun plus(dir: Direction): GridCell = GridCell(col + dir.dx, row + dir.dy)
}

/**
 * Represents a snake-like orthogonal arrow on the puzzle grid.
 *
 * [cells] are ordered from tail (index 0) to head (last index).
 * [direction] is the exit direction the arrowhead points in.
 */
data class ArrowEntity(
  val id: Int,
  val cells: List<GridCell>,
  val direction: Direction,
) {
  val head: GridCell
    get() = cells.last()

  val tail: GridCell
    get() = cells.first()
}

data class PuzzleLevel(
  val levelNumber: Int,
  val gridSize: Int,
  val animalName: String,
  val difficultyLabel: String = "Normal",
  val arrows: List<ArrowEntity>,
)

enum class ArrowSkin(
  val id: String,
  val displayName: String,
  val primaryColor: Color,
  val price: Int,
) {
  CLASSIC_NAVY("navy", "Classic Navy", ArrowNavy, 0),
  EMERALD_GREEN("emerald", "Emerald Green", SkinEmerald, 150),
  ROYAL_PURPLE("purple", "Royal Purple", SkinRoyalPurple, 250),
  CRIMSON("crimson", "Crimson", SkinCrimson, 350),
  GOLD("gold", "Imperial Gold", SkinGold, 500);

  companion object {
    fun fromId(id: String): ArrowSkin = entries.firstOrNull { it.id == id } ?: CLASSIC_NAVY
  }
}

enum class SpinRewardType(
  val label: String,
  val shortLabel: String,
) {
  COINS_50("+50 Coins", "+50"),
  COINS_100("+100 Coins", "+100"),
  HINTS_2("+2 Hints", "+2 Hints"),
  EXTRA_HEART("+1 Extra Heart", "+1 Heart"),
  JACKPOT_250("+250 Jackpot Coins", "+250"),
  GUIDE_BOOST_1("+1 Guide Boost", "+1 Guide"),
}
