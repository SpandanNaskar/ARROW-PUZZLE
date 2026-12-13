package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ArrowSkin
import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.puzzleDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "arrow_puzzle_prefs",
)

data class PuzzlePreferences(
  val currentLevel: Int = 1,
  val maxUnlockedLevel: Int = 1,
  val soundEnabled: Boolean = true,
  val hapticsEnabled: Boolean = true,
  val coins: Int = 100,
  val hintInventory: Int = 2,
  val eraserInventory: Int = 3,
  val guideBoostInventory: Int = 1,
  val extraHeartInventory: Int = 0,
  val unlockedSkinIds: Set<String> = setOf(ArrowSkin.CLASSIC_NAVY.id),
  val selectedSkinId: String = ArrowSkin.CLASSIC_NAVY.id,
  val dailyStreak: Int = 1,
  val bestStreak: Int = 1,
  val lastStreakEpochDay: Long = -1L,
  val lastFreeSpinEpochDay: Long = -1L,
  val lastDailyChallengeEpochDay: Long = -1L,
  val tournamentScore: Int = 50_698,
  val levelsCompletedCount: Int = 0,
  val perfectClearsCount: Int = 0,
  val totalArrowsCleared: Int = 0,
) {
  val isFreeSpinAvailable: Boolean
    get() = lastFreeSpinEpochDay != currentLocalEpochDay()

  val isDailyChallengeCompletedToday: Boolean
    get() = lastDailyChallengeEpochDay == currentLocalEpochDay()

  companion object {
    fun currentLocalEpochDay(): Long {
      val cal = Calendar.getInstance()
      val offsetMs = cal.get(Calendar.ZONE_OFFSET) + cal.get(Calendar.DST_OFFSET)
      return (cal.timeInMillis + offsetMs) / 86_400_000L
    }
  }
}

class PuzzlePreferencesRepository(private val context: Context) {

  private object Keys {
    val CURRENT_LEVEL = intPreferencesKey("current_level")
    val MAX_UNLOCKED_LEVEL = intPreferencesKey("max_unlocked_level")
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val COINS = intPreferencesKey("coins")
    val HINT_INVENTORY = intPreferencesKey("hint_inventory")
    val ERASER_INVENTORY = intPreferencesKey("eraser_inventory")
    val GUIDE_BOOST_INVENTORY = intPreferencesKey("guide_boost_inventory")
    val EXTRA_HEART_INVENTORY = intPreferencesKey("extra_heart_inventory")
    val UNLOCKED_SKINS = stringSetPreferencesKey("unlocked_skins")
    val SELECTED_SKIN = stringPreferencesKey("selected_skin")
    val DAILY_STREAK = intPreferencesKey("daily_streak")
    val BEST_STREAK = intPreferencesKey("best_streak")
    val LAST_STREAK_DAY = longPreferencesKey("last_streak_day")
    val LAST_FREE_SPIN_DAY = longPreferencesKey("last_free_spin_day")
    val LAST_DAILY_CHALLENGE_DAY = longPreferencesKey("last_daily_challenge_day")
    val TOURNAMENT_SCORE = intPreferencesKey("tournament_score")
    val LEVELS_COMPLETED = intPreferencesKey("levels_completed")
    val PERFECT_CLEARS = intPreferencesKey("perfect_clears")
    val TOTAL_ARROWS_CLEARED = intPreferencesKey("total_arrows_cleared")
  }

  val preferencesFlow: Flow<PuzzlePreferences> = context.puzzleDataStore.data.map { prefs ->
    PuzzlePreferences(
      currentLevel = (prefs[Keys.CURRENT_LEVEL] ?: 1).coerceAtLeast(1),
      maxUnlockedLevel = (prefs[Keys.MAX_UNLOCKED_LEVEL] ?: 1).coerceAtLeast(1),
      soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
      hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
      coins = (prefs[Keys.COINS] ?: 100).coerceAtLeast(0),
      hintInventory = (prefs[Keys.HINT_INVENTORY] ?: 2).coerceAtLeast(0),
      eraserInventory = (prefs[Keys.ERASER_INVENTORY] ?: 3).coerceAtLeast(0),
      guideBoostInventory = (prefs[Keys.GUIDE_BOOST_INVENTORY] ?: 1).coerceAtLeast(0),
      extraHeartInventory = (prefs[Keys.EXTRA_HEART_INVENTORY] ?: 0).coerceAtLeast(0),
      unlockedSkinIds = (prefs[Keys.UNLOCKED_SKINS] ?: emptySet()) + ArrowSkin.CLASSIC_NAVY.id,
      selectedSkinId = prefs[Keys.SELECTED_SKIN] ?: ArrowSkin.CLASSIC_NAVY.id,
      dailyStreak = (prefs[Keys.DAILY_STREAK] ?: 1).coerceAtLeast(1),
      bestStreak = (prefs[Keys.BEST_STREAK] ?: 1).coerceAtLeast(1),
      lastStreakEpochDay = prefs[Keys.LAST_STREAK_DAY] ?: -1L,
      lastFreeSpinEpochDay = prefs[Keys.LAST_FREE_SPIN_DAY] ?: -1L,
      lastDailyChallengeEpochDay = prefs[Keys.LAST_DAILY_CHALLENGE_DAY] ?: -1L,
      tournamentScore = (prefs[Keys.TOURNAMENT_SCORE] ?: 50_698).coerceAtLeast(0),
      levelsCompletedCount = (prefs[Keys.LEVELS_COMPLETED] ?: 0).coerceAtLeast(0),
      perfectClearsCount = (prefs[Keys.PERFECT_CLEARS] ?: 0).coerceAtLeast(0),
      totalArrowsCleared = (prefs[Keys.TOTAL_ARROWS_CLEARED] ?: 0).coerceAtLeast(0),
    )
  }

  suspend fun checkAndUpdateDailyStreak(): PuzzlePreferences {
    val today = PuzzlePreferences.currentLocalEpochDay()
    context.puzzleDataStore.edit { prefs ->
      val lastDay = prefs[Keys.LAST_STREAK_DAY] ?: -1L
      val currentStreak = prefs[Keys.DAILY_STREAK] ?: 1
      val bestStreak = prefs[Keys.BEST_STREAK] ?: 1
      val newStreak = when {
        lastDay == -1L -> 1
        lastDay == today -> currentStreak
        lastDay == today - 1L -> currentStreak + 1
        else -> 1
      }
      prefs[Keys.DAILY_STREAK] = newStreak
      prefs[Keys.BEST_STREAK] = maxOf(bestStreak, newStreak)
      prefs[Keys.LAST_STREAK_DAY] = today
    }
    return preferencesFlow.first()
  }

  suspend fun saveLevelProgress(currentLevel: Int, maxUnlockedLevel: Int) {
    context.puzzleDataStore.edit { prefs ->
      prefs[Keys.CURRENT_LEVEL] = currentLevel.coerceAtLeast(1)
      prefs[Keys.MAX_UNLOCKED_LEVEL] = maxOf(prefs[Keys.MAX_UNLOCKED_LEVEL] ?: 1, maxUnlockedLevel)
    }
  }

  suspend fun recordLevelVictory(
    levelNumber: Int,
    coinsEarned: Int,
    isPerfectClear: Boolean,
    arrowsCleared: Int,
    isDailyChallenge: Boolean = false,
  ) {
    context.puzzleDataStore.edit { prefs ->
      val currentCoins = prefs[Keys.COINS] ?: 100
      prefs[Keys.COINS] = currentCoins + coinsEarned
      if (!isDailyChallenge) {
        prefs[Keys.MAX_UNLOCKED_LEVEL] = maxOf(prefs[Keys.MAX_UNLOCKED_LEVEL] ?: 1, levelNumber + 1)
      } else {
        prefs[Keys.LAST_DAILY_CHALLENGE_DAY] = PuzzlePreferences.currentLocalEpochDay()
        prefs[Keys.HINT_INVENTORY] = (prefs[Keys.HINT_INVENTORY] ?: 2) + 1
      }
      val scoreGain = arrowsCleared * 12 + if (isPerfectClear) 150 else 75
      prefs[Keys.TOURNAMENT_SCORE] = (prefs[Keys.TOURNAMENT_SCORE] ?: 50_698) + scoreGain
      prefs[Keys.LEVELS_COMPLETED] = (prefs[Keys.LEVELS_COMPLETED] ?: 0) + 1
      if (isPerfectClear) {
        prefs[Keys.PERFECT_CLEARS] = (prefs[Keys.PERFECT_CLEARS] ?: 0) + 1
      }
      prefs[Keys.TOTAL_ARROWS_CLEARED] = (prefs[Keys.TOTAL_ARROWS_CLEARED] ?: 0) + arrowsCleared
    }
  }

  suspend fun updateEconomyAndInventory(
    coinsDelta: Int = 0,
    hintsDelta: Int = 0,
    erasersDelta: Int = 0,
    guideBoostsDelta: Int = 0,
    extraHeartsDelta: Int = 0,
    markFreeSpinUsedToday: Boolean = false,
  ) {
    context.puzzleDataStore.edit { prefs ->
      prefs[Keys.COINS] = ((prefs[Keys.COINS] ?: 100) + coinsDelta).coerceAtLeast(0)
      prefs[Keys.HINT_INVENTORY] = ((prefs[Keys.HINT_INVENTORY] ?: 2) + hintsDelta).coerceAtLeast(0)
      prefs[Keys.ERASER_INVENTORY] = ((prefs[Keys.ERASER_INVENTORY] ?: 3) + erasersDelta).coerceAtLeast(0)
      prefs[Keys.GUIDE_BOOST_INVENTORY] = ((prefs[Keys.GUIDE_BOOST_INVENTORY] ?: 1) + guideBoostsDelta).coerceAtLeast(0)
      prefs[Keys.EXTRA_HEART_INVENTORY] = ((prefs[Keys.EXTRA_HEART_INVENTORY] ?: 0) + extraHeartsDelta).coerceAtLeast(0)
      if (markFreeSpinUsedToday) {
        prefs[Keys.LAST_FREE_SPIN_DAY] = PuzzlePreferences.currentLocalEpochDay()
      }
    }
  }

  suspend fun unlockAndSelectSkin(skin: ArrowSkin) {
    context.puzzleDataStore.edit { prefs ->
      val currentCoins = prefs[Keys.COINS] ?: 100
      val unlocked = (prefs[Keys.UNLOCKED_SKINS] ?: emptySet()) + ArrowSkin.CLASSIC_NAVY.id
      if (skin.id in unlocked) {
        prefs[Keys.SELECTED_SKIN] = skin.id
      } else if (currentCoins >= skin.price) {
        prefs[Keys.COINS] = currentCoins - skin.price
        prefs[Keys.UNLOCKED_SKINS] = unlocked + skin.id
        prefs[Keys.SELECTED_SKIN] = skin.id
      }
    }
  }

  suspend fun selectSkin(skin: ArrowSkin) {
    context.puzzleDataStore.edit { prefs ->
      prefs[Keys.SELECTED_SKIN] = skin.id
    }
  }

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.puzzleDataStore.edit { prefs ->
      prefs[Keys.SOUND_ENABLED] = enabled
    }
  }

  suspend fun setHapticsEnabled(enabled: Boolean) {
    context.puzzleDataStore.edit { prefs ->
      prefs[Keys.HAPTICS_ENABLED] = enabled
    }
  }
}
