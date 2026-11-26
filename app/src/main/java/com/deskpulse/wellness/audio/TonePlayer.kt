package com.deskpulse.wellness.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.deskpulse.wellness.model.TimerTone
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Generates clean, click-free PCM chimes using AudioTrack so each timer tone
 * sounds musical and soothing without relying on harsh system beeps.
 */
object TonePlayer {

    private const val SAMPLE_RATE = 44100
    private val lock = Any()
    private var activeTrack: AudioTrack? = null

    fun play(tone: TimerTone, shortCue: Boolean = false) {
        thread(isDaemon = true, name = "DeskPulseTone") {
            runCatching {
                val samples = synthesize(tone, shortCue)
                val bufferBytes = samples.size * 2

                synchronized(lock) {
                    activeTrack?.let { prev ->
                        runCatching {
                            if (prev.playState == AudioTrack.PLAYSTATE_PLAYING) prev.stop()
                            prev.release()
                        }
                    }
                    activeTrack = null
                }

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(bufferBytes)
                    .build()

                track.write(samples, 0, samples.size)
                synchronized(lock) { activeTrack = track }
                track.play()

                val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 120L
                Thread.sleep(durationMs)

                synchronized(lock) {
                    if (activeTrack === track) {
                        runCatching {
                            track.stop()
                            track.release()
                        }
                        activeTrack = null
                    }
                }
            }
        }
    }

    private fun synthesize(tone: TimerTone, shortCue: Boolean): ShortArray {
        return when (tone) {
            TimerTone.ZEN_BOWL -> {
                val dur = if (shortCue) 0.45 else 1.15
                renderMixedHarmonics(
                    durationSec = dur,
                    partials = listOf(432.0 to 0.65, 864.0 to 0.22, 1296.0 to 0.08),
                    decay = 3.2
                )
            }
            TimerTone.CRYSTAL_BELL -> {
                val dur = if (shortCue) 0.40 else 0.95
                renderMixedHarmonics(
                    durationSec = dur,
                    partials = listOf(880.0 to 0.55, 1320.0 to 0.25, 1760.0 to 0.12),
                    decay = 4.5
                )
            }
            TimerTone.ASCENDING_CHIME -> {
                if (shortCue) {
                    renderNoteSequence(listOf(659.25 to 0.22, 783.99 to 0.30), gapSec = 0.04, decay = 5.5)
                } else {
                    renderNoteSequence(listOf(523.25 to 0.20, 659.25 to 0.20, 783.99 to 0.45), gapSec = 0.05, decay = 4.2)
                }
            }
            TimerTone.SOFT_WOODBLOCK -> {
                if (shortCue) {
                    renderMixedHarmonics(0.18, listOf(680.0 to 0.70, 1360.0 to 0.18), decay = 14.0)
                } else {
                    renderNoteSequence(listOf(680.0 to 0.14, 760.0 to 0.20), gapSec = 0.08, decay = 12.0)
                }
            }
            TimerTone.DOUBLE_PULSE -> {
                if (shortCue) {
                    renderMixedHarmonics(0.24, listOf(587.33 to 0.65, 1174.66 to 0.15), decay = 7.5)
                } else {
                    renderNoteSequence(listOf(587.33 to 0.22, 783.99 to 0.38), gapSec = 0.10, decay = 5.5)
                }
            }
            TimerTone.CALM_HARP -> {
                if (shortCue) {
                    renderNoteSequence(listOf(523.25 to 0.16, 659.25 to 0.26), gapSec = 0.03, decay = 5.8)
                } else {
                    renderNoteSequence(
                        listOf(440.0 to 0.16, 523.25 to 0.16, 659.25 to 0.16, 880.0 to 0.45),
                        gapSec = 0.035,
                        decay = 4.5
                    )
                }
            }
        }
    }

    private fun renderMixedHarmonics(
        durationSec: Double,
        partials: List<Pair<Double, Double>>,
        decay: Double
    ): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(totalSamples)
        val attackSamples = min((SAMPLE_RATE * 0.015).toInt(), totalSamples / 4).coerceAtLeast(1)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val env = attack * exp(-decay * t)
            var sample = 0.0
            for ((freq, amp) in partials) {
                sample += amp * sin(2.0 * PI * freq * t)
            }
            val scaled = (sample * env * 0.45 * Short.MAX_VALUE).toInt()
            out[i] = scaled.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun renderNoteSequence(
        notes: List<Pair<Double, Double>>,
        gapSec: Double,
        decay: Double
    ): ShortArray {
        val gapSamples = (SAMPLE_RATE * gapSec).toInt()
        val chunks = notes.map { (freq, dur) ->
            renderMixedHarmonics(dur, listOf(freq to 0.68, freq * 2.0 to 0.18), decay)
        }
        val totalLength = chunks.sumOf { it.size } + gapSamples * (chunks.size - 1).coerceAtLeast(0)
        val out = ShortArray(totalLength)
        var cursor = 0
        chunks.forEachIndexed { index, chunk ->
            chunk.copyInto(out, destinationOffset = cursor)
            cursor += chunk.size
            if (index < chunks.lastIndex) cursor += gapSamples
        }
        return out
    }
}

