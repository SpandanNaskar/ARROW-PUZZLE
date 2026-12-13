package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsManager
import com.example.data.PuzzlePreferences
import com.example.data.PuzzlePreferencesRepository
import com.example.game.LevelGenerator
import com.example.game.PuzzleEngine
import com.example.game.RaycastResult
import com.example.model.ArrowEntity
import com.example.model.ArrowSkin
import com.example.model.SpinRewardType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppDestination {
  SPLASH,
  HOME,
  GAME,
}

enum class GameStatus {
  PLAYING,
  WON,
  LOST,
}

sealed interface ArrowAnimationEvent {
  data class ExitArrow(
    val sessionId: Long,
    val arrowId: Int,
    val exitDistanceCells: Float,
  ) : ArrowAnimationEvent

  data class EraseArrow(
    val sessionId: Long,
    val arrowId: Int,
  ) : ArrowAnimationEvent

  data class BounceArrow(
    val sessionId: Long,
    val arrowId: Int,
    val lungeCells: Float,
  ) : ArrowAnimationEvent

  data class WiggleBlocker(
    val sessionId: Long,
    val arrowId: Int,
  ) : ArrowAnimationEvent

  data class RestoreArrow(
    val sessionId: Long,
    val arrowId: Int,
  ) : ArrowAnimationEvent
}

data class ArrowPuzzleUiState(
  val destination: AppDestination = AppDestination.SPLASH,
  val sessionId: Long = 0L,
  val isDailyChallenge: Boolean = false,
  val isDailyChallengeCompletedToday: Boolean = false,
  val levelNumber: Int = 1,
  val maxUnlockedLevel: Int = 1,
  val gridSize: Int = 7,
  val animalName: String = "Cat",
  val difficultyLabel: String = "Easy",
  val arrows: List<ArrowEntity> = emptyList(),
  val exitingArrowIds: Set<Int> = emptySet(),
  val clearedArrowIds: Set<Int> = emptySet(),
  val clearedHistory: List<Int> = emptyList(),
  val blockedArrowIds: Set<Int> = emptySet(),
  val highlightedBlockerArrowId: Int? = null,
  val hintArrowId: Int? = null,
  val isEraserMode: Boolean = false,
  val hearts: Int = MAX_HEARTS,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val guideLinesEnabled: Boolean = false,
  val guideUnlockedForSession: Boolean = false,
  val gameStatus: GameStatus = GameStatus.PLAYING,
  val isLoading: Boolean = false,
  // Economy, Inventory & Customization
  val coins: Int = 100,
  val hintInventory: Int = 2,
  val eraserInventory: Int = 3,
  val guideBoostInventory: Int = 1,
  val extraHeartInventory: Int = 0,
  val unlockedSkins: Set<ArrowSkin> = setOf(ArrowSkin.CLASSIC_NAVY),
  val selectedSkin: ArrowSkin = ArrowSkin.CLASSIC_NAVY,
  // Streak, Tournament & Milestones
  val dailyStreak: Int = 1,
  val bestStreak: Int = 1,
  val isFreeSpinAvailable: Boolean = true,
  val tournamentScore: Int = 50_698,
  val levelsCompletedCount: Int = 0,
  val perfectClearsCount: Int = 0,
  val totalArrowsCleared: Int = 0,
  val lastLevelCoinsEarned: Int = 0,
  val lastLevelBonusCoins: Int = 0,
  val statusMessage: String? = null,
) {
  val totalArrows: Int
    get() = arrows.size

  val remainingArrowsCount: Int
    get() = arrows.count { it.id !in clearedArrowIds && it.id !in exitingArrowIds }

  val canUndo: Boolean
    get() = clearedHistory.isNotEmpty() && gameStatus == GameStatus.PLAYING && !isLoading

  companion object {
    const val MAX_HEARTS = 3
    const val LEVEL_CLEAR_COINS = 25
    const val PERFECT_CLEAR_BONUS_COINS = 15
    const val HINT_COST_COINS = 25
    const val GUIDE_COST_COINS = 20
    const val REVIVE_COST_COINS = 40
    const val PAID_SPIN_COST_COINS = 50
  }
}

class ArrowPuzzleViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepository = PuzzlePreferencesRepository(application.applicationContext)
  private val soundManager = SoundEffectsManager()

  private val _uiState = MutableStateFlow(ArrowPuzzleUiState())
  val uiState: StateFlow<ArrowPuzzleUiState> = _uiState.asStateFlow()

  private val _animationEvents = MutableSharedFlow<ArrowAnimationEvent>(extraBufferCapacity = 64)
  val animationEvents: SharedFlow<ArrowAnimationEvent> = _animationEvents.asSharedFlow()

  private var sessionCounter = 0L

  init {
    viewModelScope.launch {
      val prefs = prefsRepository.checkAndUpdateDailyStreak()
      applyPreferences(prefs)
      prefsRepository.preferencesFlow.collect { updated ->
        applyPreferences(updated)
      }
    }
  }

  private fun applyPreferences(prefs: PuzzlePreferences) {
    _uiState.update { state ->
      state.copy(
        levelNumber = if (state.destination == AppDestination.SPLASH) prefs.currentLevel else state.levelNumber,
        maxUnlockedLevel = prefs.maxUnlockedLevel,
        soundEnabled = prefs.soundEnabled,
        hapticsEnabled = prefs.hapticsEnabled,
        coins = prefs.coins,
        hintInventory = prefs.hintInventory,
        eraserInventory = prefs.eraserInventory,
        guideBoostInventory = prefs.guideBoostInventory,
        extraHeartInventory = prefs.extraHeartInventory,
        unlockedSkins = prefs.unlockedSkinIds.map { ArrowSkin.fromId(it) }.toSet() + ArrowSkin.CLASSIC_NAVY,
        selectedSkin = ArrowSkin.fromId(prefs.selectedSkinId),
        dailyStreak = prefs.dailyStreak,
        bestStreak = prefs.bestStreak,
        isFreeSpinAvailable = prefs.isFreeSpinAvailable,
        isDailyChallengeCompletedToday = prefs.isDailyChallengeCompletedToday,
        tournamentScore = prefs.tournamentScore,
        levelsCompletedCount = prefs.levelsCompletedCount,
        perfectClearsCount = prefs.perfectClearsCount,
        totalArrowsCleared = prefs.totalArrowsCleared,
      )
    }
  }

  fun onSplashFinished() {
    _uiState.update {
      if (it.destination == AppDestination.SPLASH) {
        it.copy(destination = AppDestination.HOME)
      } else {
        it
      }
    }
  }

  fun startPlayingFromHome(levelNumber: Int = _uiState.value.levelNumber) {
    _uiState.update { it.copy(destination = AppDestination.GAME, isDailyChallenge = false) }
    loadLevel(levelNumber)
  }

  fun startDailyChallenge() {
    val epochDay = PuzzlePreferences.currentLocalEpochDay()
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          destination = AppDestination.GAME,
          isDailyChallenge = true,
          isLoading = true,
          isEraserMode = false,
          statusMessage = null,
        )
      }
      val generated = withContext(Dispatchers.Default) {
        LevelGenerator.generateDailyChallenge(epochDay)
      }
      sessionCounter++
      _uiState.update {
        it.copy(
          sessionId = sessionCounter,
          isDailyChallenge = true,
          gridSize = generated.gridSize,
          animalName = generated.animalName,
          difficultyLabel = generated.difficultyLabel,
          arrows = generated.arrows,
          exitingArrowIds = emptySet(),
          clearedArrowIds = emptySet(),
          clearedHistory = emptyList(),
          blockedArrowIds = emptySet(),
          highlightedBlockerArrowId = null,
          hintArrowId = null,
          isEraserMode = false,
          hearts = ArrowPuzzleUiState.MAX_HEARTS,
          guideLinesEnabled = false,
          guideUnlockedForSession = false,
          gameStatus = GameStatus.PLAYING,
          isLoading = false,
          lastLevelCoinsEarned = 0,
          lastLevelBonusCoins = 0,
        )
      }
    }
  }

  fun returnHome() {
    _uiState.update {
      it.copy(
        destination = AppDestination.HOME,
        isEraserMode = false,
        statusMessage = null,
      )
    }
  }

  fun clearStatusMessage() {
    _uiState.update { it.copy(statusMessage = null) }
  }

  fun loadLevel(levelNumber: Int) {
    val targetLevel = levelNumber.coerceAtLeast(1)
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isLoading = true,
          isDailyChallenge = false,
          isEraserMode = false,
          statusMessage = null,
        )
      }
      val generated = withContext(Dispatchers.Default) {
        LevelGenerator.generateLevel(targetLevel)
      }
      sessionCounter++
      val maxUnlocked = maxOf(_uiState.value.maxUnlockedLevel, targetLevel)
      _uiState.update {
        it.copy(
          sessionId = sessionCounter,
          isDailyChallenge = false,
          levelNumber = generated.levelNumber,
          maxUnlockedLevel = maxUnlocked,
          gridSize = generated.gridSize,
          animalName = generated.animalName,
          difficultyLabel = generated.difficultyLabel,
          arrows = generated.arrows,
          exitingArrowIds = emptySet(),
          clearedArrowIds = emptySet(),
          clearedHistory = emptyList(),
          blockedArrowIds = emptySet(),
          highlightedBlockerArrowId = null,
          hintArrowId = null,
          isEraserMode = false,
          hearts = ArrowPuzzleUiState.MAX_HEARTS,
          guideLinesEnabled = false,
          guideUnlockedForSession = false,
          gameStatus = GameStatus.PLAYING,
          isLoading = false,
          lastLevelCoinsEarned = 0,
          lastLevelBonusCoins = 0,
        )
      }
      prefsRepository.saveLevelProgress(targetLevel, maxUnlocked)
    }
  }

  fun restartLevel() {
    if (_uiState.value.isDailyChallenge) {
      startDailyChallenge()
    } else {
      loadLevel(_uiState.value.levelNumber)
    }
  }

  fun nextLevel() {
    if (_uiState.value.isDailyChallenge) {
      startPlayingFromHome(_uiState.value.levelNumber)
    } else {
      loadLevel(_uiState.value.levelNumber + 1)
    }
  }

  fun selectLevel(levelNumber: Int) {
    _uiState.update { it.copy(destination = AppDestination.GAME, isDailyChallenge = false) }
    loadLevel(levelNumber)
  }

  fun toggleSound() {
    val newValue = !_uiState.value.soundEnabled
    _uiState.update { it.copy(soundEnabled = newValue) }
    viewModelScope.launch { prefsRepository.setSoundEnabled(newValue) }
  }

  fun toggleHaptics() {
    val newValue = !_uiState.value.hapticsEnabled
    _uiState.update { it.copy(hapticsEnabled = newValue) }
    viewModelScope.launch { prefsRepository.setHapticsEnabled(newValue) }
  }

  fun toggleEraserMode() {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING || state.isLoading) return
    if (state.soundEnabled) soundManager.playTapClick()
    _uiState.update { it.copy(isEraserMode = !it.isEraserMode) }
  }

  fun toggleGuideLines() {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING || state.isLoading) return

    if (state.guideUnlockedForSession) {
      _uiState.update { it.copy(guideLinesEnabled = !it.guideLinesEnabled) }
      return
    }

    if (state.guideBoostInventory > 0) {
      _uiState.update {
        it.copy(
          guideBoostInventory = it.guideBoostInventory - 1,
          guideUnlockedForSession = true,
          guideLinesEnabled = true,
        )
      }
      viewModelScope.launch {
        prefsRepository.updateEconomyAndInventory(guideBoostsDelta = -1)
      }
    } else if (state.coins >= ArrowPuzzleUiState.GUIDE_COST_COINS) {
      _uiState.update {
        it.copy(
          coins = it.coins - ArrowPuzzleUiState.GUIDE_COST_COINS,
          guideUnlockedForSession = true,
          guideLinesEnabled = true,
        )
      }
      viewModelScope.launch {
        prefsRepository.updateEconomyAndInventory(coinsDelta = -ArrowPuzzleUiState.GUIDE_COST_COINS)
      }
    } else {
      _uiState.update {
        it.copy(statusMessage = "Need ${ArrowPuzzleUiState.GUIDE_COST_COINS} coins for Guide Lines!")
      }
    }
  }

  fun showHint() {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING || state.isLoading) return
    if (state.hintArrowId != null) return

    val activeArrows = state.arrows.filter {
      it.id !in state.clearedArrowIds && it.id !in state.exitingArrowIds
    }
    val bestId = PuzzleEngine.findBestHintArrowId(activeArrows, state.gridSize) ?: return

    if (state.hintInventory > 0) {
      if (state.soundEnabled) soundManager.playTapClick()
      _uiState.update {
        it.copy(
          hintInventory = it.hintInventory - 1,
          hintArrowId = bestId,
          isEraserMode = false,
        )
      }
      viewModelScope.launch {
        prefsRepository.updateEconomyAndInventory(hintsDelta = -1)
      }
    } else if (state.coins >= ArrowPuzzleUiState.HINT_COST_COINS) {
      if (state.soundEnabled) soundManager.playTapClick()
      _uiState.update {
        it.copy(
          coins = it.coins - ArrowPuzzleUiState.HINT_COST_COINS,
          hintArrowId = bestId,
          isEraserMode = false,
        )
      }
      viewModelScope.launch {
        prefsRepository.updateEconomyAndInventory(coinsDelta = -ArrowPuzzleUiState.HINT_COST_COINS)
      }
    } else {
      _uiState.update {
        it.copy(statusMessage = "Need ${ArrowPuzzleUiState.HINT_COST_COINS} coins for a Hint!")
      }
    }
  }

  fun reviveWithExtraHeartOrCoins() {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.LOST) return

    if (state.extraHeartInventory > 0) {
      _uiState.update {
        it.copy(
          extraHeartInventory = it.extraHeartInventory - 1,
          hearts = 1,
          gameStatus = GameStatus.PLAYING,
        )
      }
      viewModelScope.launch {
        prefsRepository.updateEconomyAndInventory(extraHeartsDelta = -1)
      }
    } else if (state.coins >= ArrowPuzzleUiState.REVIVE_COST_COINS) {
      _uiState.update {
        it.copy(
          coins = it.coins - ArrowPuzzleUiState.REVIVE_COST_COINS,
          hearts = 1,
          gameStatus = GameStatus.PLAYING,
        )
      }
      viewModelScope.launch {
        prefsRepository.updateEconomyAndInventory(coinsDelta = -ArrowPuzzleUiState.REVIVE_COST_COINS)
      }
    }
  }

  fun onArrowTapped(arrow: ArrowEntity) {
    val state = _uiState.value
    if (state.gameStatus != GameStatus.PLAYING || state.isLoading) return
    if (arrow.id in state.clearedArrowIds || arrow.id in state.exitingArrowIds) return

    if (state.isEraserMode) {
      if (state.soundEnabled) {
        soundManager.playPop()
      }
      val nextHint = if (state.hintArrowId == arrow.id) null else state.hintArrowId
      _uiState.update {
        it.copy(
          isEraserMode = false,
          exitingArrowIds = it.exitingArrowIds + arrow.id,
          clearedHistory = it.clearedHistory + arrow.id,
          highlightedBlockerArrowId = null,
          hintArrowId = nextHint,
        )
      }
      _animationEvents.tryEmit(
        ArrowAnimationEvent.EraseArrow(
          sessionId = state.sessionId,
          arrowId = arrow.id,
        ),
      )
      return
    }

    if (arrow.id in state.blockedArrowIds) return

    val activeArrows = state.arrows.filter {
      it.id !in state.clearedArrowIds && it.id !in state.exitingArrowIds
    }

    when (val result = PuzzleEngine.raycastArrow(arrow, activeArrows, state.gridSize)) {
      is RaycastResult.Clear -> {
        if (state.soundEnabled) {
          soundManager.playPop()
        }
        val nextHint = if (state.hintArrowId == arrow.id) null else state.hintArrowId
        _uiState.update {
          it.copy(
            exitingArrowIds = it.exitingArrowIds + arrow.id,
            clearedHistory = it.clearedHistory + arrow.id,
            highlightedBlockerArrowId = null,
            hintArrowId = nextHint,
          )
        }
        val exitDistance = state.gridSize.toFloat() + arrow.cells.size.toFloat() + 2.5f
        _animationEvents.tryEmit(
          ArrowAnimationEvent.ExitArrow(
            sessionId = state.sessionId,
            arrowId = arrow.id,
            exitDistanceCells = exitDistance,
          ),
        )
      }

      is RaycastResult.Blocked -> {
        if (state.soundEnabled) {
          soundManager.playBump()
        }
        val updatedHearts = (state.hearts - 1).coerceAtLeast(0)
        _uiState.update {
          it.copy(
            blockedArrowIds = it.blockedArrowIds + arrow.id,
            highlightedBlockerArrowId = result.blockingArrowId,
            hearts = updatedHearts,
          )
        }
        val lungeCells = result.freeCellsAhead.toFloat() + 0.30f
        _animationEvents.tryEmit(
          ArrowAnimationEvent.BounceArrow(
            sessionId = state.sessionId,
            arrowId = arrow.id,
            lungeCells = lungeCells,
          ),
        )
        if (result.blockingArrowId != arrow.id) {
          _animationEvents.tryEmit(
            ArrowAnimationEvent.WiggleBlocker(
              sessionId = state.sessionId,
              arrowId = result.blockingArrowId,
            ),
          )
        }
      }
    }
  }

  fun undoLastMove() {
    val state = _uiState.value
    if (!state.canUndo) return
    val lastArrowId = state.clearedHistory.lastOrNull() ?: return

    if (state.soundEnabled) {
      soundManager.playTapClick()
    }

    _uiState.update {
      it.copy(
        clearedHistory = it.clearedHistory.dropLast(1),
        clearedArrowIds = it.clearedArrowIds - lastArrowId,
        exitingArrowIds = it.exitingArrowIds - lastArrowId,
        highlightedBlockerArrowId = null,
      )
    }
    _animationEvents.tryEmit(
      ArrowAnimationEvent.RestoreArrow(
        sessionId = state.sessionId,
        arrowId = lastArrowId,
      ),
    )
  }

  fun onArrowExitAnimationFinished(sessionId: Long, arrowId: Int) {
    var wonNow = false
    var baseReward = 0
    var bonusReward = 0

    val updatedState = _uiState.updateAndGet { state ->
      if (state.sessionId != sessionId) {
        wonNow = false
        baseReward = 0
        bonusReward = 0
        return@updateAndGet state
      }
      val updatedCleared = state.clearedArrowIds + arrowId
      val allCleared = updatedCleared.size >= state.arrows.size
      wonNow = allCleared && state.gameStatus == GameStatus.PLAYING
      val newStatus = if (wonNow) GameStatus.WON else state.gameStatus

      val nextUnlocked = if (wonNow && !state.isDailyChallenge) {
        maxOf(state.maxUnlockedLevel, state.levelNumber + 1)
      } else {
        state.maxUnlockedLevel
      }

      baseReward = if (wonNow) ArrowPuzzleUiState.LEVEL_CLEAR_COINS else 0
      bonusReward = if (wonNow && state.hearts == ArrowPuzzleUiState.MAX_HEARTS) {
        ArrowPuzzleUiState.PERFECT_CLEAR_BONUS_COINS
      } else {
        0
      }
      val totalEarned = baseReward + bonusReward

      state.copy(
        clearedArrowIds = updatedCleared,
        exitingArrowIds = state.exitingArrowIds - arrowId,
        maxUnlockedLevel = nextUnlocked,
        gameStatus = newStatus,
        coins = state.coins + totalEarned,
        lastLevelCoinsEarned = baseReward,
        lastLevelBonusCoins = bonusReward,
      )
    }

    if (wonNow) {
      val totalEarned = baseReward + bonusReward
      if (updatedState.soundEnabled) {
        soundManager.playVictory()
      }
      viewModelScope.launch {
        prefsRepository.recordLevelVictory(
          levelNumber = updatedState.levelNumber,
          coinsEarned = totalEarned,
          isPerfectClear = bonusReward > 0,
          arrowsCleared = updatedState.arrows.size,
          isDailyChallenge = updatedState.isDailyChallenge,
        )
      }
    }
  }

  fun onArrowBounceAnimationFinished(sessionId: Long, arrowId: Int) {
    val state = _uiState.value
    if (state.sessionId != sessionId) return

    val isLost = state.hearts <= 0 && state.gameStatus == GameStatus.PLAYING
    _uiState.update {
      it.copy(
        blockedArrowIds = it.blockedArrowIds - arrowId,
        highlightedBlockerArrowId = null,
        gameStatus = if (isLost) GameStatus.LOST else it.gameStatus,
      )
    }
    if (isLost && state.soundEnabled) {
      soundManager.playGameOver()
    }
  }

  fun tryBeginWheelSpin(): Boolean {
    val state = _uiState.value
    if (state.isFreeSpinAvailable) {
      _uiState.update { it.copy(isFreeSpinAvailable = false) }
      viewModelScope.launch {
        prefsRepository.updateEconomyAndInventory(markFreeSpinUsedToday = true)
      }
      return true
    }
    if (state.coins >= ArrowPuzzleUiState.PAID_SPIN_COST_COINS) {
      _uiState.update {
        it.copy(coins = it.coins - ArrowPuzzleUiState.PAID_SPIN_COST_COINS)
      }
      viewModelScope.launch {
        prefsRepository.updateEconomyAndInventory(coinsDelta = -ArrowPuzzleUiState.PAID_SPIN_COST_COINS)
      }
      return true
    }
    _uiState.update {
      it.copy(statusMessage = "Need ${ArrowPuzzleUiState.PAID_SPIN_COST_COINS} coins to spin again!")
    }
    return false
  }

  fun onWheelPegTick() {
    if (_uiState.value.soundEnabled) {
      soundManager.playTick()
    }
  }

  fun grantSpinReward(reward: SpinRewardType) {
    val state = _uiState.value
    if (state.soundEnabled) {
      if (reward == SpinRewardType.JACKPOT_250) soundManager.playVictory() else soundManager.playCoin()
    }
    viewModelScope.launch {
      when (reward) {
        SpinRewardType.COINS_50 -> prefsRepository.updateEconomyAndInventory(coinsDelta = 50)
        SpinRewardType.COINS_100 -> prefsRepository.updateEconomyAndInventory(coinsDelta = 100)
        SpinRewardType.HINTS_2 -> prefsRepository.updateEconomyAndInventory(hintsDelta = 2)
        SpinRewardType.EXTRA_HEART -> prefsRepository.updateEconomyAndInventory(extraHeartsDelta = 1)
        SpinRewardType.JACKPOT_250 -> prefsRepository.updateEconomyAndInventory(coinsDelta = 250)
        SpinRewardType.GUIDE_BOOST_1 -> prefsRepository.updateEconomyAndInventory(guideBoostsDelta = 1)
      }
    }
  }

  fun onSkinClicked(skin: ArrowSkin) {
    val state = _uiState.value
    if (skin in state.unlockedSkins) {
      _uiState.update { it.copy(selectedSkin = skin) }
      viewModelScope.launch { prefsRepository.selectSkin(skin) }
    } else if (state.coins >= skin.price) {
      if (state.soundEnabled) soundManager.playCoin()
      _uiState.update {
        it.copy(
          coins = it.coins - skin.price,
          unlockedSkins = it.unlockedSkins + skin,
          selectedSkin = skin,
        )
      }
      viewModelScope.launch { prefsRepository.unlockAndSelectSkin(skin) }
    } else {
      _uiState.update {
        it.copy(statusMessage = "Need ${skin.price} coins to unlock ${skin.displayName}!")
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    soundManager.release()
  }
}
