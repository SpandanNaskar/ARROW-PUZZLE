package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class SoundEffectsManager {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val sampleRate = 44100
  private val tapClickBuffer: ShortArray by lazy { synthesizeTapClick() }
  private val exitWhooshBuffer: ShortArray by lazy { synthesizeExitWhoosh() }
  private val bumpBuffer: ShortArray by lazy { synthesizeBump() }
  private val victoryBuffer: ShortArray by lazy { synthesizeVictory() }
  private val gameOverBuffer: ShortArray by lazy { synthesizeGameOver() }
  private val tickBuffer: ShortArray by lazy { synthesizeTick() }
  private val coinBuffer: ShortArray by lazy { synthesizeCoin() }

  fun playTapClick() = playBuffer(tapClickBuffer)

  fun playPop() = playBuffer(exitWhooshBuffer)

  fun playBump() = playBuffer(bumpBuffer)

  fun playVictory() = playBuffer(victoryBuffer)

  fun playGameOver() = playBuffer(gameOverBuffer)

  fun playTick() = playBuffer(tickBuffer)

  fun playCoin() = playBuffer(coinBuffer)

  private fun playBuffer(pcm: ShortArray) {
    scope.launch {
      runCatching {
        val minBuf = AudioTrack.getMinBufferSize(
          sampleRate,
          AudioFormat.CHANNEL_OUT_MONO,
          AudioFormat.ENCODING_PCM_16BIT,
        )
        val byteSize = maxOf(pcm.size * 2, minBuf)
        val track = AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build(),
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build(),
          )
          .setBufferSizeInBytes(byteSize)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        val durationMs = (pcm.size * 1000L) / sampleRate + 40L
        kotlinx.coroutines.delay(durationMs)
        runCatching {
          track.stop()
          track.release()
        }
      }
    }
  }

  /** Soft, crisp tactile micro-click for taps and undo. */
  private fun synthesizeTapClick(): ShortArray {
    val durationSec = 0.016
    val count = (sampleRate * durationSec).toInt()
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val freq = 950.0 - 420.0 * t
      val env = (1.0 - t) * exp(-5.5 * t)
      phase += 2.0 * PI * freq / sampleRate
      out[i] = (sin(phase) * env * Short.MAX_VALUE * 0.28).toInt().toShort()
    }
    return out
  }

  /** Crisp tactile pop blended with a smooth sliding air whoosh on arrow exit. */
  private fun synthesizeExitWhoosh(): ShortArray {
    val durationSec = 0.145
    val count = (sampleRate * durationSec).toInt()
    val out = ShortArray(count)
    val rng = Random(42)
    var phase = 0.0
    var lpNoise = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      // Initial crisp click-pop (first ~30ms) + smooth rising whoosh tail
      val popEnv = exp(-18.0 * t)
      val freq = 360.0 + 440.0 * t
      phase += 2.0 * PI * freq / sampleRate
      val popTone = sin(phase) * popEnv * 0.42

      // Soft smoothed air whoosh
      val rawNoise = rng.nextDouble() * 2.0 - 1.0
      lpNoise = lpNoise * 0.86 + rawNoise * 0.14
      val whooshEnv = sin(PI * t) * (1.0 - t * 0.4)
      val whoosh = lpNoise * whooshEnv * 0.28

      val sample = ((popTone + whoosh) * Short.MAX_VALUE * 0.72).toInt()
        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
      out[i] = sample.toShort()
    }
    return out
  }

  /** Gentle low tap/bump when blocked by another arrow. */
  private fun synthesizeBump(): ShortArray {
    val durationSec = 0.075
    val count = (sampleRate * durationSec).toInt()
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val freq = 155.0 - 75.0 * t
      val env = (1.0 - t) * exp(-3.5 * t)
      phase += 2.0 * PI * freq / sampleRate
      val wave = sin(phase) + 0.25 * sin(phase * 2.0)
      out[i] = (wave * env * Short.MAX_VALUE * 0.36).toInt().toShort()
    }
    return out
  }

  private fun synthesizeTick(): ShortArray {
    val durationSec = 0.018
    val count = (sampleRate * durationSec).toInt()
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val freq = 1400.0 - 650.0 * t
      val env = (1.0 - t) * exp(-6.0 * t)
      phase += 2.0 * PI * freq / sampleRate
      out[i] = (sin(phase) * env * Short.MAX_VALUE * 0.32).toInt().toShort()
    }
    return out
  }

  private fun synthesizeCoin(): ShortArray {
    val notes = doubleArrayOf(987.77, 1318.51)
    val noteSamples = (sampleRate * 0.06).toInt()
    val total = noteSamples + (sampleRate * 0.12).toInt()
    val out = ShortArray(total)
    for (n in notes.indices) {
      val start = n * noteSamples
      val len = total - start
      var phase = 0.0
      for (i in 0 until len) {
        val t = i.toDouble() / len
        val env = sin(PI * minOf(t * 6.0, 1.0)) * exp(-4.2 * t)
        phase += 2.0 * PI * notes[n] / sampleRate
        val sample = (sin(phase) * env * Short.MAX_VALUE * 0.24).toInt()
        out[start + i] = (out[start + i] + sample).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
      }
    }
    return out
  }

  /** Clean, light chime on level complete. */
  private fun synthesizeVictory(): ShortArray {
    val notes = doubleArrayOf(587.33, 739.99, 880.00, 1174.66) // D5 F#5 A5 D6 light chime
    val noteSamples = (sampleRate * 0.075).toInt()
    val total = noteSamples * notes.size + (sampleRate * 0.14).toInt()
    val out = ShortArray(total)
    for (n in notes.indices) {
      val start = n * noteSamples
      val len = if (n == notes.lastIndex) total - start else (noteSamples * 1.45).toInt()
      var phase = 0.0
      for (i in 0 until len) {
        if (start + i >= total) break
        val t = i.toDouble() / len
        val env = sin(PI * minOf(t * 5.0, 1.0)) * exp(-4.0 * t)
        phase += 2.0 * PI * notes[n] / sampleRate
        val sample = (sin(phase) * env * Short.MAX_VALUE * 0.24).toInt()
        out[start + i] = (out[start + i] + sample).coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
      }
    }
    return out
  }

  private fun synthesizeGameOver(): ShortArray {
    val notes = doubleArrayOf(329.63, 246.94)
    val noteSamples = (sampleRate * 0.13).toInt()
    val total = noteSamples * notes.size
    val out = ShortArray(total)
    for (n in notes.indices) {
      val start = n * noteSamples
      var phase = 0.0
      for (i in 0 until noteSamples) {
        val t = i.toDouble() / noteSamples
        val env = sin(PI * minOf(t * 4.0, 1.0)) * exp(-2.8 * t)
        phase += 2.0 * PI * notes[n] / sampleRate
        out[start + i] = (sin(phase) * env * Short.MAX_VALUE * 0.28).toInt().toShort()
      }
    }
    return out
  }

  fun release() {
    scope.cancel()
  }
}
