package com.example.game

import kotlin.math.abs
import kotlin.random.Random

/**
 * Defines a grid silhouette mask for an animal face.
 *
 * [active] marks cells belonging to the animal shape.
 * [featureTag] holds a character ('E' ear/antler, 'O' eye/brow, 'N' nose/snout/trunk,
 * 'C' cheek/jaw, 'M' mane, '#' core face) used to encourage arrows to follow facial contours.
 */
data class AnimalMask(
  val name: String,
  val gridSize: Int,
  val active: Array<BooleanArray>,
  val featureTag: Array<CharArray>,
) {
  val totalCells: Int by lazy {
    var count = 0
    for (c in 0 until gridSize) {
      for (r in 0 until gridSize) {
        if (active[c][r]) count++
      }
    }
    count
  }
}

object AnimalTemplates {

  private data class RawTemplate(
    val name: String,
    val rows: List<String>,
  )

  // 7x7 Animal Face Masks (Levels 1-4)
  private val templates7x7 = listOf(
    RawTemplate(
      name = "Cat",
      rows = listOf(
        "E.....E",
        "EE...EE",
        "EO###OE",
        "###N###",
        "C#NNN#C",
        ".C###C.",
        "..CCC..",
      ),
    ),
    RawTemplate(
      name = "Bear",
      rows = listOf(
        "EE...EE",
        "EE###EE",
        "#O###O#",
        "C#NNN#C",
        "C#NNN#C",
        ".C###C.",
        "..CCC..",
      ),
    ),
    RawTemplate(
      name = "Fox",
      rows = listOf(
        "E.....E",
        "EE...EE",
        "E#O#O#E",
        "C#####C",
        ".C#N#C.",
        "..CNC..",
        "..NNN..",
      ),
    ),
    RawTemplate(
      name = "Owl",
      rows = listOf(
        "E.....E",
        "EE###EE",
        "#OO#OO#",
        "#OONOO#",
        "###N###",
        ".C###C.",
        "..CCC..",
      ),
    ),
  )

  // 8x8 Animal Face Masks (Levels 5-9)
  private val templates8x8 = listOf(
    RawTemplate(
      name = "Rabbit",
      rows = listOf(
        ".E....E.",
        ".EE..EE.",
        ".EE..EE.",
        ".#O##O#.",
        "C##NN##C",
        "C##NN##C",
        ".C####C.",
        "..CCCC..",
      ),
    ),
    RawTemplate(
      name = "Dog",
      rows = listOf(
        ".EE..EE.",
        "EE####EE",
        "E#O##O#E",
        "E##NN##E",
        "EC#NN#CE",
        ".C####C.",
        "..C##C..",
        "...CC...",
      ),
    ),
    RawTemplate(
      name = "Panda",
      rows = listOf(
        "EE....EE",
        "EE####EE",
        "#OO##OO#",
        "#OO##OO#",
        "C##NN##C",
        "C##NN##C",
        ".C####C.",
        "..CCCC..",
      ),
    ),
    RawTemplate(
      name = "Wolf",
      rows = listOf(
        "E......E",
        "EE....EE",
        "E#O##O#E",
        "C######C",
        "CC#NN#CC",
        ".C#NN#C.",
        "..C##C..",
        "...NN...",
      ),
    ),
    RawTemplate(
      name = "Frog",
      rows = listOf(
        ".OO..OO.",
        ".OO##OO.",
        "########",
        "C######C",
        "C#NNNN#C",
        "C######C",
        ".CC##CC.",
        "...CC...",
      ),
    ),
  )

  // 9x9 Animal Face Masks (Levels 10-15)
  private val templates9x9 = listOf(
    RawTemplate(
      name = "Lion",
      rows = listOf(
        ".MMMMMMM.",
        "MEE###EEM",
        "M#O###O#M",
        "M###N###M",
        "MC#NNN#CM",
        "MC##N##CM",
        ".MC###CM.",
        "..MCCCM..",
        "...MMM...",
      ),
    ),
    RawTemplate(
      name = "Elephant",
      rows = listOf(
        "EE#####EE",
        "EE#O#O#EE",
        "EE#####EE",
        "EE##N##EE",
        ".E##N##E.",
        "...#N#...",
        "....N#...",
        "....NN...",
        ".....NN..",
      ),
    ),
    RawTemplate(
      name = "Deer",
      rows = listOf(
        "E.E...E.E",
        "EEE...EEE",
        ".E.###.E.",
        "..#O#O#..",
        ".#######.",
        "..##N##..",
        "...#N#...",
        "...#N#...",
        "...NNN...",
      ),
    ),
    RawTemplate(
      name = "Koala",
      rows = listOf(
        "EE.....EE",
        "EEE###EEE",
        "EE#O#O#EE",
        "E###N###E",
        ".##NNN##.",
        ".C#NNN#C.",
        "..C###C..",
        "...CCC...",
        ".........",
      ),
    ),
    RawTemplate(
      name = "Penguin",
      rows = listOf(
        "..#####..",
        ".#######.",
        "##O###O##",
        "####N####",
        "###NNN###",
        "####N####",
        ".#######.",
        "..C###C..",
        "...CCC...",
      ),
    ),
    RawTemplate(
      name = "Tiger",
      rows = listOf(
        "EE.....EE",
        "EE#####EE",
        "EO#####OE",
        "C###N###C",
        "CC#NNN#CC",
        "C##NNN##C",
        ".C#####C.",
        "..C###C..",
        "...CCC...",
      ),
    ),
  )

  // 10x10 Rich Master Masks (Levels 16+)
  private val templates10x10 = listOf(
    RawTemplate(
      name = "Cat",
      rows = listOf(
        "E........E",
        "EE......EE",
        "EE######EE",
        "#EO####OE#",
        "###NNNN###",
        "CC#NNNN#CC",
        "C########C",
        ".C######C.",
        "..C####C..",
        "...CCCC...",
      ),
    ),
    RawTemplate(
      name = "Lion",
      rows = listOf(
        ".MMMMMMMM.",
        "MEE####EEM",
        "M#O####O#M",
        "M########M",
        "M###NN###M",
        "MC#NNNN#CM",
        "MC######CM",
        ".MC####CM.",
        "..MCCCCM..",
        "...MMMM...",
      ),
    ),
    RawTemplate(
      name = "Elephant",
      rows = listOf(
        "EE######EE",
        "EEE#OO#EEE",
        "EEE####EEE",
        "EE##NN##EE",
        "EE##NN##EE",
        ".E..NN..E.",
        "....NN#...",
        "....NN#...",
        ".....NN...",
        ".....NNN..",
      ),
    ),
    RawTemplate(
      name = "Wolf",
      rows = listOf(
        "E........E",
        "EE......EE",
        "EE#O##O#EE",
        "E########E",
        "CC##NN##CC",
        "CC##NN##CC",
        ".C######C.",
        "..C#NN#C..",
        "...#NN#...",
        "....NN....",
      ),
    ),
    RawTemplate(
      name = "Owl",
      rows = listOf(
        "E........E",
        "EE######EE",
        "#EOO##OOE#",
        "#EOO##OOE#",
        "####NN####",
        "C###NN###C",
        "C########C",
        ".C######C.",
        "..C####C..",
        "...CCCC...",
      ),
    ),
    RawTemplate(
      name = "Panda",
      rows = listOf(
        "EE......EE",
        "EEE####EEE",
        "EE######EE",
        "#OO####OO#",
        "#OO####OO#",
        "C###NN###C",
        "C##NNNN##C",
        ".C######C.",
        "..C####C..",
        "...CCCC...",
      ),
    ),
    RawTemplate(
      name = "Rabbit",
      rows = listOf(
        ".EE....EE.",
        ".EE....EE.",
        ".EE....EE.",
        ".#O####O#.",
        "C###NN###C",
        "C##NNNN##C",
        "C########C",
        ".C######C.",
        "..C####C..",
        "...CCCC...",
      ),
    ),
    RawTemplate(
      name = "Fox",
      rows = listOf(
        "E........E",
        "EE......EE",
        "EE#O##O#EE",
        "C########C",
        "CC######CC",
        ".CC#NN#CC.",
        "..C#NN#C..",
        "...C##C...",
        "....NN....",
        "....NN....",
      ),
    ),
  )

  fun gridSizeForLevel(levelNumber: Int): Int = when {
    levelNumber <= 4 -> 7
    levelNumber <= 9 -> 8
    levelNumber <= 15 -> 9
    levelNumber <= 23 -> 10
    levelNumber <= 34 -> 11
    else -> 12
  }

  fun animalNameForLevel(levelNumber: Int): String = maskForLevel(levelNumber).name

  fun maskForLevel(levelNumber: Int): AnimalMask {
    val gridSize = gridSizeForLevel(levelNumber)
    return when (gridSize) {
      7 -> parseRawTemplate(templates7x7[(levelNumber - 1) % templates7x7.size], 7)
      8 -> parseRawTemplate(templates8x8[(levelNumber - 5) % templates8x8.size], 8)
      9 -> parseRawTemplate(templates9x9[(levelNumber - 10) % templates9x9.size], 9)
      10 -> {
        val idx = (levelNumber - 16) % templates10x10.size
        parseRawTemplate(templates10x10[idx], 10)
      }
      else -> {
        // Infinite procedural animal mask synthesis/upscaling for 11x11, 12x12, and level -> ∞
        val pool = templates10x10 + templates9x9
        val base = pool[(levelNumber - 16) % pool.size]
        val variantSeed = levelNumber.toLong() * 2654435761L
        val mirrorFlip = (levelNumber / pool.size) % 2 == 1
        upscaleAndVary(base, gridSize, Random(variantSeed), mirrorFlip)
      }
    }
  }

  private fun parseRawTemplate(raw: RawTemplate, gridSize: Int): AnimalMask {
    val active = Array(gridSize) { BooleanArray(gridSize) }
    val tag = Array(gridSize) { CharArray(gridSize) { '.' } }
    for (r in 0 until minOf(gridSize, raw.rows.size)) {
      val rowStr = raw.rows[r]
      for (c in 0 until minOf(gridSize, rowStr.length)) {
        val ch = rowStr[c]
        if (ch != '.') {
          active[c][r] = true
          tag[c][r] = ch
        }
      }
    }
    sanitizeIsolatedCells(active, tag, gridSize)
    return AnimalMask(
      name = raw.name,
      gridSize = gridSize,
      active = active,
      featureTag = tag,
    )
  }

  /**
   * Scales a curated animal template to [targetSize] (e.g., 11x11 or 12x12+) and applies
   * subtle symmetric ear/cheek/mane variations so infinite levels remain fresh yet recognizable.
   */
  private fun upscaleAndVary(
    raw: RawTemplate,
    targetSize: Int,
    random: Random,
    mirrorFlip: Boolean,
  ): AnimalMask {
    val srcH = raw.rows.size
    val srcW = raw.rows.first().length
    val active = Array(targetSize) { BooleanArray(targetSize) }
    val tag = Array(targetSize) { CharArray(targetSize) { '.' } }

    for (r in 0 until targetSize) {
      val sr = ((r.toFloat() / (targetSize - 1).coerceAtLeast(1)) * (srcH - 1)).toInt().coerceIn(0, srcH - 1)
      for (c in 0 until targetSize) {
        val mappedC = if (mirrorFlip) (targetSize - 1 - c) else c
        val sc = ((mappedC.toFloat() / (targetSize - 1).coerceAtLeast(1)) * (srcW - 1)).toInt().coerceIn(0, srcW - 1)
        val ch = raw.rows[sr][sc]
        if (ch != '.') {
          active[c][r] = true
          tag[c][r] = ch
        }
      }
    }

    // Optional symmetric whisker/cheek variation for higher infinite cycles
    if (random.nextBoolean() && targetSize >= 11) {
      val midY = targetSize / 2
      if (!active[0][midY] && active[1][midY]) {
        active[0][midY] = true
        tag[0][midY] = 'C'
        active[targetSize - 1][midY] = true
        tag[targetSize - 1][midY] = 'C'
      }
    }

    sanitizeIsolatedCells(active, tag, targetSize)
    return AnimalMask(
      name = raw.name,
      gridSize = targetSize,
      active = active,
      featureTag = tag,
    )
  }

  /**
   * Ensures no 1x1 disconnected island exists in the mask (every active cell has >= 1 active neighbor).
   */
  private fun sanitizeIsolatedCells(
    active: Array<BooleanArray>,
    tag: Array<CharArray>,
    gridSize: Int,
  ) {
    for (c in 0 until gridSize) {
      for (r in 0 until gridSize) {
        if (!active[c][r]) continue
        val hasNeighbor = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1).any { (dc, dr) ->
          val nc = c + dc
          val nr = r + dr
          nc in 0 until gridSize && nr in 0 until gridSize && active[nc][nr]
        }
        if (!hasNeighbor) {
          // Connect toward center
          val stepC = if (c < gridSize / 2) c + 1 else if (c > gridSize / 2) c - 1 else c
          val stepR = if (r < gridSize / 2) r + 1 else if (r > gridSize / 2) r - 1 else r
          if (abs(c - gridSize / 2) >= abs(r - gridSize / 2) && stepC in 0 until gridSize) {
            active[stepC][r] = true
            if (tag[stepC][r] == '.') tag[stepC][r] = '#'
          } else if (stepR in 0 until gridSize) {
            active[c][stepR] = true
            if (tag[c][stepR] == '.') tag[c][stepR] = '#'
          }
        }
      }
    }
  }
}
