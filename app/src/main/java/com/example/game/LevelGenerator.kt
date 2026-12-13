package com.example.game

import com.example.model.ArrowEntity
import com.example.model.Direction
import com.example.model.GridCell
import com.example.model.PuzzleLevel
import kotlin.math.abs
import kotlin.random.Random

object LevelGenerator {

  fun gridSizeForLevel(levelNumber: Int): Int = when {
    levelNumber <= 2 -> 7
    levelNumber <= 5 -> 9
    levelNumber <= 10 -> 12
    levelNumber <= 18 -> 15
    levelNumber <= 30 -> 18
    levelNumber <= 55 -> 20
    else -> 22
  }

  fun difficultyLabelForLevel(levelNumber: Int): String = when {
    levelNumber <= 5 -> "Easy"
    levelNumber <= 24 -> "Normal"
    levelNumber <= 55 -> "Hard"
    else -> "Expert"
  }

  private data class DifficultySpec(
    val gridSize: Int,
    val primaryMinLen: Int,
    val primaryMaxLen: Int,
    val bendWeight: Int,
    val uTurnWeight: Int,
    val interlockWeight: Int,
    val targetWaves: Int,
    val difficultyLabel: String,
  )

  private fun specForLevel(levelNumber: Int): DifficultySpec {
    val gridSize = gridSizeForLevel(levelNumber)
    val label = difficultyLabelForLevel(levelNumber)
    return when {
      levelNumber <= 2 -> DifficultySpec(
        gridSize = gridSize,
        primaryMinLen = 3,
        primaryMaxLen = 5,
        bendWeight = 28,
        uTurnWeight = 16,
        interlockWeight = 48,
        targetWaves = 3,
        difficultyLabel = label,
      )
      levelNumber <= 5 -> DifficultySpec(
        gridSize = gridSize,
        primaryMinLen = 3,
        primaryMaxLen = 6,
        bendWeight = 34,
        uTurnWeight = 22,
        interlockWeight = 62,
        targetWaves = 4,
        difficultyLabel = label,
      )
      levelNumber <= 10 -> DifficultySpec(
        gridSize = gridSize,
        primaryMinLen = 3,
        primaryMaxLen = 7,
        bendWeight = 38,
        uTurnWeight = 28,
        interlockWeight = 74,
        targetWaves = 5,
        difficultyLabel = label,
      )
      levelNumber <= 18 -> DifficultySpec(
        gridSize = gridSize,
        primaryMinLen = 3,
        primaryMaxLen = 8,
        bendWeight = 42,
        uTurnWeight = 32,
        interlockWeight = 84,
        targetWaves = 6,
        difficultyLabel = label,
      )
      else -> {
        val tierBoost = ((levelNumber - 19) / 12).coerceIn(0, 6)
        DifficultySpec(
          gridSize = gridSize,
          primaryMinLen = 3,
          primaryMaxLen = 8 + (tierBoost / 3),
          bendWeight = 46 + tierBoost * 2,
          uTurnWeight = 36 + tierBoost * 2,
          interlockWeight = 92 + tierBoost * 4,
          targetWaves = 7 + (tierBoost / 2),
          difficultyLabel = label,
        )
      }
    }
  }

  fun generateLevel(levelNumber: Int): PuzzleLevel {
    val safeLevel = levelNumber.coerceAtLeast(1)
    val spec = specForLevel(safeLevel)
    val baseSeed = safeLevel.toLong() * 7919L + 104729L
    return generateLabyrinthFromSpec(
      levelNumber = safeLevel,
      animalName = AnimalTemplates.animalNameForLevel(safeLevel),
      spec = spec,
      baseSeed = baseSeed,
    )
  }

  fun generateDailyChallenge(epochDay: Long): PuzzleLevel {
    val spec = DifficultySpec(
      gridSize = 16,
      primaryMinLen = 3,
      primaryMaxLen = 8,
      bendWeight = 42,
      uTurnWeight = 32,
      interlockWeight = 86,
      targetWaves = 6,
      difficultyLabel = "Normal",
    )
    val baseSeed = epochDay * 2654435761L + 918273L
    return generateLabyrinthFromSpec(
      levelNumber = 0,
      animalName = "Daily",
      spec = spec,
      baseSeed = baseSeed,
    )
  }

  private fun generateLabyrinthFromSpec(
    levelNumber: Int,
    animalName: String,
    spec: DifficultySpec,
    baseSeed: Long,
  ): PuzzleLevel {
    val gridSize = spec.gridSize
    val totalGridCells = gridSize * gridSize
    val attemptBudget = if (gridSize >= 15) 12 else 18

    var bestLevel: PuzzleLevel? = null
    var bestScore = Int.MIN_VALUE

    for (attempt in 0 until attemptBudget) {
      val seed = baseSeed + attempt.toLong() * 3571L
      val candidate = generateDenseLabyrinthCandidate(
        levelNumber = levelNumber,
        animalName = animalName,
        spec = spec,
        random = Random(seed),
      )
      val waves = PuzzleEngine.computeDependencyWaves(candidate.arrows, gridSize)
      if (waves > 0) {
        val coveredCells = candidate.arrows.sumOf { it.cells.size }
        val coverage = coveredCells.toFloat() / totalGridCells.toFloat()
        val emptyCells = totalGridCells - coveredCells
        val edgeCount = countTouchedEdges(candidate.arrows, gridSize)
        val totalBends = candidate.arrows.sumOf { countBends(it) }

        val score = (coveredCells * 240) -
          (emptyCells * 1200) +
          (edgeCount * 240) +
          (minOf(waves, spec.targetWaves) * 120) +
          (totalBends * 10)

        if (score > bestScore) {
          bestScore = score
          bestLevel = candidate
        }
        if (coverage >= 0.96f && edgeCount == 4 && waves >= spec.targetWaves) {
          return candidate
        }
        if (attempt >= 5 && coverage >= 0.94f && edgeCount == 4 && waves >= (spec.targetWaves - 1).coerceAtLeast(3)) {
          return candidate
        }
      }
    }

    return bestLevel ?: generateFallbackLabyrinthLevel(levelNumber, animalName, spec)
  }

  private fun countTouchedEdges(arrows: List<ArrowEntity>, gridSize: Int): Int {
    var top = false
    var bottom = false
    var left = false
    var right = false
    for (arrow in arrows) {
      for (cell in arrow.cells) {
        if (cell.row == 0) top = true
        if (cell.row == gridSize - 1) bottom = true
        if (cell.col == 0) left = true
        if (cell.col == gridSize - 1) right = true
      }
    }
    return listOf(top, bottom, left, right).count { it }
  }

  private fun countBends(arrow: ArrowEntity): Int {
    if (arrow.cells.size < 3) return 0
    var bends = 0
    for (i in 1 until arrow.cells.size - 1) {
      val dx1 = arrow.cells[i].col - arrow.cells[i - 1].col
      val dy1 = arrow.cells[i].row - arrow.cells[i - 1].row
      val dx2 = arrow.cells[i + 1].col - arrow.cells[i].col
      val dy2 = arrow.cells[i + 1].row - arrow.cells[i].row
      if (dx1 != dx2 || dy1 != dy2) bends++
    }
    return bends
  }

  private fun isOrthogonallyAdjacent(a: GridCell, b: GridCell): Boolean =
    abs(a.col - b.col) + abs(a.row - b.row) == 1

  private fun generateDenseLabyrinthCandidate(
    levelNumber: Int,
    animalName: String,
    spec: DifficultySpec,
    random: Random,
  ): PuzzleLevel {
    val gridSize = spec.gridSize
    val totalGridCells = gridSize * gridSize
    val occupied = Array(gridSize) { IntArray(gridSize) { -1 } }
    val unblockedRayCount = Array(gridSize) { IntArray(gridSize) }
    val blockedRayCount = Array(gridSize) { IntArray(gridSize) }

    val reverseExitArrows = mutableListOf<ArrowEntity>()
    val arrowExitRays = mutableMapOf<Int, Set<GridCell>>()
    val blockedArrowIds = mutableSetOf<Int>()

    var nextId = 1
    var occupiedCount = 0

    fun inBounds(c: GridCell): Boolean =
      c.col in 0 until gridSize && c.row in 0 until gridSize

    fun isAvailable(c: GridCell): Boolean =
      inBounds(c) && occupied[c.col][c.row] == -1

    fun computeClearRay(head: GridCell, dir: Direction): List<GridCell>? {
      val ray = mutableListOf<GridCell>()
      var curr = head + dir
      while (inBounds(curr)) {
        if (occupied[curr.col][curr.row] != -1) return null
        ray.add(curr)
        curr += dir
      }
      return ray
    }

    fun wouldTrapSingleHole(candidateNext: GridCell, bodySet: Set<GridCell>): Boolean {
      for (d in Direction.entries) {
        val neighbor = candidateNext + d
        if (!isAvailable(neighbor) || neighbor in bodySet) continue
        var freeNeighborCount = 0
        for (d2 in Direction.entries) {
          val nn = neighbor + d2
          if (nn != candidateNext && isAvailable(nn) && nn !in bodySet) {
            freeNeighborCount++
          }
        }
        if (freeNeighborCount == 0) return true
      }
      return false
    }

    fun registerPlacedArrow(arrow: ArrowEntity, raySet: Set<GridCell>) {
      for (cell in arrow.cells) {
        occupied[cell.col][cell.row] = arrow.id
        for ((existingId, existingRay) in arrowExitRays) {
          if (cell in existingRay && blockedArrowIds.add(existingId)) {
            for (rc in existingRay) {
              unblockedRayCount[rc.col][rc.row] = (unblockedRayCount[rc.col][rc.row] - 1).coerceAtLeast(0)
              blockedRayCount[rc.col][rc.row]++
            }
          }
        }
      }
      occupiedCount += arrow.cells.size
      reverseExitArrows.add(arrow)
      arrowExitRays[arrow.id] = raySet
      for (rc in raySet) {
        unblockedRayCount[rc.col][rc.row]++
      }
    }

    fun placeOneArrow(minLen: Int, maxLen: Int, exhaustive: Boolean): Boolean {
      data class HeadCandidate(
        val head: GridCell,
        val dir: Direction,
        val ray: List<GridCell>,
        val score: Int,
      )

      val candidates = mutableListOf<HeadCandidate>()
      val progressRatio = occupiedCount.toFloat() / totalGridCells.toFloat()

      for (col in 0 until gridSize) {
        for (row in 0 until gridSize) {
          if (occupied[col][row] != -1) continue
          val head = GridCell(col, row)
          for (dir in Direction.entries) {
            val ray = computeClearRay(head, dir) ?: continue
            val raySet = ray.toHashSet()
            val hasNeighbor = Direction.entries.any { step ->
              val n = head + step
              isAvailable(n) && n !in raySet
            }
            if (!hasNeighbor) continue

            var score = random.nextInt(16)
            score += unblockedRayCount[col][row] * spec.interlockWeight
            score += blockedRayCount[col][row] * (spec.interlockWeight / 3)

            // Inside-out peeling: interior arrows exit later, outer border arrows exit earlier
            val centerDist = abs(col - gridSize / 2) + abs(row - gridSize / 2)
            if (progressRatio < 0.42f) {
              score += (gridSize - centerDist) * 4
              score += ray.size * 3
            } else {
              score += centerDist * 4
              score += (gridSize - ray.size) * 3
              if (col == 0 || col == gridSize - 1 || row == 0 || row == gridSize - 1) {
                score += 14
              }
            }

            var tightness = 0
            for (d in Direction.entries) {
              if (!isAvailable(head + d)) tightness++
            }
            score += tightness * 8

            candidates.add(HeadCandidate(head, dir, ray, score))
          }
        }
      }

      if (candidates.isEmpty()) return false
      candidates.sortByDescending { it.score }

      val tryLimit = if (exhaustive) candidates.size else minOf(candidates.size, 18)
      for (idx in 0 until tryLimit) {
        val chosen = candidates[idx]
        val raySet = chosen.ray.toHashSet()
        val bodyReversed = mutableListOf(chosen.head)
        val bodySet = hashSetOf(chosen.head)
        val desiredLen = if (minLen >= maxLen) minLen else random.nextInt(minLen, maxLen + 1)

        while (bodyReversed.size < desiredLen) {
          val curr = bodyReversed.last()
          val prevDir = if (bodyReversed.size >= 2) {
            val prev = bodyReversed[bodyReversed.size - 2]
            Direction.entries.firstOrNull { prev + it == curr }
          } else {
            null
          }
          val prevPrevDir = if (bodyReversed.size >= 3) {
            val prev2 = bodyReversed[bodyReversed.size - 3]
            val prev1 = bodyReversed[bodyReversed.size - 2]
            Direction.entries.firstOrNull { prev2 + it == prev1 }
          } else {
            null
          }

          val neighbors = Direction.entries.mapNotNull { step ->
            val next = curr + step
            if (!isAvailable(next) || next in bodySet || next in raySet) {
              null
            } else {
              var nScore = random.nextInt(12)

              if (bodyReversed.size == 1 && next == chosen.head + chosen.dir.opposite()) {
                nScore += 22
              }

              // Encourage crisp right-angled turns and labyrinth hooks
              if (prevDir != null) {
                if (step != prevDir && step != prevDir.opposite()) {
                  nScore += spec.bendWeight
                  if (prevPrevDir != null && step == prevPrevDir.opposite()) {
                    nScore += spec.uTurnWeight
                  }
                } else if (step == prevDir) {
                  nScore += 10
                }
              }

              nScore += unblockedRayCount[next.col][next.row] * spec.interlockWeight
              nScore += blockedRayCount[next.col][next.row] * (spec.interlockWeight / 3)

              var adjOccupiedOrBorder = 0
              for (d in Direction.entries) {
                val adj = next + d
                if (!isAvailable(adj) || adj in bodySet) {
                  adjOccupiedOrBorder++
                }
              }
              nScore += adjOccupiedOrBorder * 13

              if (wouldTrapSingleHole(next, bodySet)) {
                nScore -= 280
              }

              next to nScore
            }
          }

          if (neighbors.isEmpty()) break
          val bestNext = neighbors.maxBy { it.second }.first
          bodyReversed.add(bestNext)
          bodySet.add(bestNext)
        }

        if (bodyReversed.size >= minLen) {
          val id = nextId++
          val orderedCells = bodyReversed.reversed()
          val arrow = ArrowEntity(id = id, cells = orderedCells, direction = chosen.dir)
          registerPlacedArrow(arrow, raySet)
          return true
        }
      }
      return false
    }

    fun absorbRemainingGaps(maxArrowCap: Int) {
      var absorbedSomething = true
      while (occupiedCount < totalGridCells && absorbedSomething) {
        absorbedSomething = false

        for (col in 0 until gridSize) {
          for (row in 0 until gridSize) {
            if (occupied[col][row] != -1) continue
            val gap = GridCell(col, row)

            var bestIdx = -1
            var bestAsTail = true
            var bestLen = Int.MAX_VALUE

            for (i in reverseExitArrows.indices) {
              val arrow = reverseExitArrows[i]
              if (arrow.cells.size >= maxArrowCap) continue
              val selfRay = arrowExitRays[arrow.id] ?: emptySet()

              val canTail = isOrthogonallyAdjacent(gap, arrow.cells.first()) && gap !in selfRay
              val canHead = (arrow.head + arrow.direction == gap)
              if (!canTail && !canHead) continue

              var blocksEarlierExit = false
              for (j in (i + 1) until reverseExitArrows.size) {
                val earlierRay = arrowExitRays[reverseExitArrows[j].id]
                if (earlierRay != null && gap in earlierRay) {
                  blocksEarlierExit = true
                  break
                }
              }
              if (blocksEarlierExit) continue

              if (arrow.cells.size < bestLen) {
                bestLen = arrow.cells.size
                bestIdx = i
                bestAsTail = canTail
              }
            }

            if (bestIdx != -1) {
              val target = reverseExitArrows[bestIdx]
              val updatedCells = if (bestAsTail) {
                listOf(gap) + target.cells
              } else {
                target.cells + gap
              }
              reverseExitArrows[bestIdx] = target.copy(cells = updatedCells)
              if (!bestAsTail) {
                val oldRay = arrowExitRays[target.id] ?: emptySet()
                arrowExitRays[target.id] = oldRay - gap
              }
              occupied[gap.col][gap.row] = target.id
              occupiedCount++
              absorbedSomething = true
            }
          }
        }
      }
    }

    // Pass 1: dense labyrinth snakes
    while (occupiedCount < totalGridCells) {
      if (!placeOneArrow(minLen = spec.primaryMinLen, maxLen = spec.primaryMaxLen, exhaustive = false)) {
        break
      }
    }

    // Pass 2: fill remaining 2-4 cell pockets
    while (occupiedCount < totalGridCells) {
      if (!placeOneArrow(minLen = 2, maxLen = 5, exhaustive = true)) {
        break
      }
    }

    // Pass 3: absorb any remaining 1-cell gaps safely
    absorbRemainingGaps(maxArrowCap = spec.primaryMaxLen + 2)

    val finalArrows = reverseExitArrows.reversed().mapIndexed { index, arrow ->
      arrow.copy(id = index + 1)
    }

    return PuzzleLevel(
      levelNumber = levelNumber,
      gridSize = gridSize,
      animalName = animalName,
      difficultyLabel = spec.difficultyLabel,
      arrows = finalArrows,
    )
  }

  private fun generateFallbackLabyrinthLevel(
    levelNumber: Int,
    animalName: String,
    spec: DifficultySpec,
  ): PuzzleLevel {
    val gridSize = spec.gridSize
    val arrows = mutableListOf<ArrowEntity>()
    var id = 1
    for (row in 0 until gridSize) {
      var col = 0
      while (col < gridSize) {
        val remaining = gridSize - col
        val chunkLen = if (remaining <= 5) remaining else 4
        val cells = (col until (col + chunkLen)).map { c -> GridCell(c, row) }
        arrows.add(ArrowEntity(id = id++, cells = cells, direction = Direction.RIGHT))
        col += chunkLen
      }
    }
    return PuzzleLevel(
      levelNumber = levelNumber,
      gridSize = gridSize,
      animalName = animalName,
      difficultyLabel = spec.difficultyLabel,
      arrows = arrows,
    )
  }
}
