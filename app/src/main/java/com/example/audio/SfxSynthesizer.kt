package com.example.audio

import android.content.Context
import com.example.model.SfxType
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

object SfxSynthesizer {
    const val SAMPLE_RATE = 44100

    fun ensureWavFiles(context: Context): Map<SfxType, File> {
        val dir = File(context.cacheDir, "sfx_bank_v3").apply { mkdirs() }
        val result = mutableMapOf<SfxType, File>()
        SfxType.entries.forEach { sfx ->
            val file = File(dir, "${sfx.id.lowercase()}.wav")
            if (!file.exists() || file.length() < 100L) {
                val pcm = synthesizePcm(sfx)
                writeWavFile(file, pcm, SAMPLE_RATE)
            }
            result[sfx] = file
        }
        return result
    }

    fun synthesizePcm(type: SfxType): ShortArray {
        val sampleCount = ((type.durationMs / 1000.0) * SAMPLE_RATE).toInt().coerceAtLeast(1024)
        val out = ShortArray(sampleCount)
        val rng = Random(type.ordinal * 7919 + 42)
        var phase = 0.0
        var phase2 = 0.0
        var phase3 = 0.0
        var lpState = 0.0

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / SAMPLE_RATE
            val progress = i.toDouble() / sampleCount
            val sample: Double = when (type) {
                SfxType.VINE_BOOM -> {
                    // Punchy sub-bass drop + warm saturation thud
                    val freq = 92.0 * exp(-t * 6.5) + 34.0
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val sub = sin(phase)
                    val punch = sin(2.0 * PI * 145.0 * t) * exp(-t * 32.0)
                    val click = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 95.0) * 0.4
                    val env = if (t < 0.008) t / 0.008 else exp(-(t - 0.008) * 3.1)
                    tanh((sub * 1.45 + punch * 0.75 + click) * env * 1.35) * 0.94
                }

                SfxType.BRUH_DROP -> {
                    // Deep deadpan vocal-formant descending pitch groan
                    val pitch = 132.0 * exp(-t * 1.55) + 64.0
                    phase += 2.0 * PI * pitch / SAMPLE_RATE
                    val formant1 = sin(phase * 3.0) * 0.45 + sin(phase * 4.0) * 0.35
                    val formant2 = sin(phase * 7.0) * 0.18
                    val body = sin(phase) * 0.72 + formant1 + formant2
                    val env = if (t < 0.025) t / 0.025 else exp(-(t - 0.025) * 2.9)
                    tanh(body * 1.35) * env * 0.92
                }

                SfxType.DESI_DHOL_HIT -> {
                    // Energetic Indian dholak/dhol double-hit + dramatic serial jhankar sting!
                    var v = 0.0
                    // Beat 1: Dha (0.0s)
                    if (t < 0.24) {
                        val dt = t
                        val bass = sin(2.0 * PI * (125.0 * exp(-dt * 7.0) + 58.0) * dt) * exp(-dt * 11.0)
                        val slap = sin(2.0 * PI * 420.0 * dt) * exp(-dt * 28.0) * 0.55
                        v += bass * 1.1 + slap
                    }
                    // Beat 2: Dhin (0.24s)
                    if (t in 0.24..0.52) {
                        val dt = t - 0.24
                        val bass = sin(2.0 * PI * (135.0 * exp(-dt * 6.0) + 62.0) * dt) * exp(-dt * 10.0)
                        val rim = sin(2.0 * PI * 520.0 * dt) * exp(-dt * 24.0) * 0.6
                        v += bass * 1.05 + rim
                    }
                    // Beat 3: Dramatic Dhoom Tana chord + jhankar shimmer (0.50s..1.35s)
                    if (t >= 0.50) {
                        val dt = t - 0.50
                        val impact = sin(2.0 * PI * (105.0 * exp(-dt * 5.0) + 52.0) * dt) * exp(-dt * 4.2)
                        val sitar = (sin(2.0 * PI * 293.66 * dt) + 0.5 * sin(2.0 * PI * 440.0 * dt) +
                            0.4 * sin(2.0 * PI * 587.33 * dt) + 0.3 * sin(2.0 * PI * 880.0 * dt)) * exp(-dt * 3.0)
                        val jhankar = (rng.nextDouble() * 2.0 - 1.0) * exp(-dt * 7.5) * 0.35
                        v += impact * 1.15 + sitar * 0.45 + jhankar
                    }
                    tanh(v * 1.3) * 0.92
                }

                SfxType.SIGMA_PHONK -> {
                    // Viral 808 Phonk cowbell melody (F#5 -> F#5 -> A5 -> G#5) + hard 808 sub
                    val step = when {
                        t < 0.22 -> 0
                        t < 0.44 -> 1
                        t < 0.72 -> 2
                        else -> 3
                    }
                    val stepStart = when (step) {
                        0 -> 0.0
                        1 -> 0.22
                        2 -> 0.44
                        else -> 0.72
                    }
                    val dt = t - stepStart
                    val cowFreq = when (step) {
                        0 -> 587.33
                        1 -> 587.33
                        2 -> 739.99
                        else -> 659.25
                    }
                    // Classic TR-808 metallic cowbell uses two square-ish partials at 1 : 1.48 ratio
                    val c1 = tanh(sin(2.0 * PI * cowFreq * dt) * 2.5)
                    val c2 = tanh(sin(2.0 * PI * (cowFreq * 1.48) * dt) * 2.5)
                    val cowbell = (c1 + c2) * 0.36 * exp(-dt * 9.0)
                    val sub808 = sin(2.0 * PI * (62.0 * exp(-dt * 4.0) + 38.0) * dt) * exp(-dt * 3.8) * 0.9
                    tanh((cowbell + sub808) * 1.4) * 0.9
                }

                SfxType.RIZZ_CHORD -> {
                    // Smooth jazzy maj9 electric piano shimmer (Fmaj9 arpeggio bloom)
                    val notes = doubleArrayOf(349.23, 440.0, 523.25, 659.25, 783.99)
                    var chord = 0.0
                    for (nIdx in notes.indices) {
                        val onset = nIdx * 0.048
                        if (t >= onset) {
                            val dt = t - onset
                            val f = notes[nIdx]
                            val tine = sin(2.0 * PI * f * dt) * 0.7 +
                                sin(2.0 * PI * f * 2.0 * dt) * 0.22 * exp(-dt * 5.0) +
                                sin(2.0 * PI * f * 3.0 * dt) * 0.1 * exp(-dt * 9.0)
                            val env = (if (dt < 0.015) dt / 0.015 else exp(-dt * 2.4))
                            chord += tine * env * 0.28
                        }
                    }
                    val tremolo = 0.88 + 0.12 * sin(2.0 * PI * 5.5 * t)
                    tanh(chord * tremolo * 1.35) * 0.88
                }

                SfxType.WINDOWS_ERROR -> {
                    // Iconic retro dual-note chord system error bong
                    val env = if (t < 0.01) t / 0.01 else exp(-t * 4.6)
                    val f1 = 293.66 // D4
                    val f2 = 220.0  // A3
                    val f3 = 311.13 // Eb4 dissonant crunch
                    val chord = sin(2.0 * PI * f1 * t) * 0.55 +
                        sin(2.0 * PI * f2 * t) * 0.45 +
                        sin(2.0 * PI * f3 * t) * 0.35 +
                        sin(2.0 * PI * f1 * 2.0 * t) * 0.25 * exp(-t * 10.0)
                    tanh(chord * 1.4) * env * 0.88
                }

                SfxType.CENSOR_BLEEP -> {
                    // Classic TV broadcast 1000Hz comedy censor bleep
                    val env = noteEnvelope(t, type.durationMs / 1000.0)
                    sin(2.0 * PI * 1000.0 * t) * env * 0.75
                }

                SfxType.CHA_CHING -> {
                    // Metallic cash-register mechanical ka-clack + bright bell ring
                    var v = 0.0
                    if (t < 0.16) {
                        val clack = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 36.0) * 0.65
                        val spring = sin(2.0 * PI * 860.0 * t) * exp(-t * 25.0) * 0.4
                        v += clack + spring
                    }
                    if (t >= 0.14) {
                        val dt = t - 0.14
                        val bell = (sin(2.0 * PI * 2093.0 * dt) * 0.55 +
                            sin(2.0 * PI * 3136.0 * dt) * 0.35 +
                            sin(2.0 * PI * 4186.0 * dt) * 0.25 +
                            sin(2.0 * PI * 5420.0 * dt) * 0.15) * exp(-dt * 4.2)
                        v += bell
                    }
                    tanh(v * 1.3) * 0.88
                }

                SfxType.OH_NO_GASP -> {
                    // Dramatic rising tension synth swell -> sudden cut-off hit
                    val rise = (progress / 0.82).coerceIn(0.0, 1.0)
                    val freq = 260.0 + 520.0 * rise.pow(1.6)
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val env = if (progress < 0.84) {
                        0.25 + 0.75 * rise
                    } else {
                        exp(-(progress - 0.84) * 28.0)
                    }
                    val breath = (rng.nextDouble() * 2.0 - 1.0) * 0.22 * rise
                    val voice = sin(phase) * 0.7 + sin(phase * 2.0) * 0.3 + breath
                    tanh(voice * 1.4) * env * 0.88
                }

                SfxType.RIMSHOT -> {
                    // Classic Ba (0.0s) - Dum (0.19s) - Tss (0.39s)
                    var v = 0.0
                    if (t < 0.16) {
                        val dt = t
                        val tone = sin(2.0 * PI * (195.0 - dt * 280.0) * dt) * exp(-dt * 28.0)
                        val snare = (rng.nextDouble() * 2.0 - 1.0) * exp(-dt * 34.0) * 0.65
                        v += (tone * 0.8 + snare)
                    }
                    if (t in 0.18..0.38) {
                        val dt = t - 0.18
                        val tom = sin(2.0 * PI * (145.0 - dt * 160.0) * dt) * exp(-dt * 19.0)
                        val snap = (rng.nextDouble() * 2.0 - 1.0) * exp(-dt * 45.0) * 0.35
                        v += (tom * 0.95 + snap)
                    }
                    if (t >= 0.38) {
                        val dt = t - 0.38
                        val white = rng.nextDouble() * 2.0 - 1.0
                        val metallic = sin(2.0 * PI * 3140.0 * dt) * 0.25 +
                            sin(2.0 * PI * 4780.0 * dt) * 0.2 +
                            sin(2.0 * PI * 6890.0 * dt) * 0.18
                        val sizzle = (white * 0.72 + metallic) * exp(-dt * 4.4)
                        v += sizzle * 0.85
                    }
                    tanh(v * 1.15) * 0.9
                }

                SfxType.BOING -> {
                    // Elastic cartoon jaw-harp spring vibrato
                    val vibrato = sin(2.0 * PI * 14.5 * t) * 75.0 * (1.0 - progress * 0.35)
                    val baseFreq = 165.0 + 185.0 * (1.0 - exp(-t * 9.0)) + vibrato
                    phase += 2.0 * PI * baseFreq / SAMPLE_RATE
                    val env = if (t < 0.01) t / 0.01 else exp(-t * 2.7)
                    val raw = sin(phase) * 0.75 + sin(phase * 2.0) * 0.35 + sin(phase * 3.0) * 0.15
                    tanh(raw * 1.3) * env * 0.88
                }

                SfxType.SAD_TROMBONE -> {
                    // 4 descending brass notes: D4(293.7) -> C#4(277.2) -> C4(261.6) -> B3(246.9 -> 208)
                    val noteFreq: Double
                    val noteEnv: Double
                    when {
                        t < 0.38 -> {
                            noteFreq = 293.66
                            noteEnv = noteEnvelope(t, 0.36)
                        }
                        t < 0.76 -> {
                            val dt = t - 0.38
                            noteFreq = 277.18
                            noteEnv = noteEnvelope(dt, 0.36)
                        }
                        t < 1.14 -> {
                            val dt = t - 0.76
                            noteFreq = 261.63
                            noteEnv = noteEnvelope(dt, 0.36)
                        }
                        else -> {
                            val dt = t - 1.14
                            val slide = (dt / 0.76).coerceIn(0.0, 1.0)
                            val wobble = sin(2.0 * PI * 5.8 * dt) * 5.5
                            noteFreq = 246.94 - 38.0 * slide.pow(1.4) + wobble
                            noteEnv = noteEnvelope(dt, 0.74)
                        }
                    }
                    phase += 2.0 * PI * noteFreq / SAMPLE_RATE
                    // Brassy sawtooth approximation with warm harmonics
                    val brass = (sin(phase) + 0.62 * sin(2 * phase) + 0.38 * sin(3 * phase) +
                        0.22 * sin(4 * phase) + 0.12 * sin(5 * phase)) * 0.46
                    tanh(brass * 1.45) * noteEnv * 0.88
                }

                SfxType.RECORD_SCRATCH -> {
                    // Fast vinyl whip up then sharp halt down + needle crackle
                    val freq = if (progress < 0.42) {
                        220.0 + 1650.0 * (progress / 0.42).pow(1.6)
                    } else if (progress < 0.72) {
                        1870.0 - 1550.0 * ((progress - 0.42) / 0.30)
                    } else {
                        320.0 + 980.0 * ((progress - 0.72) / 0.28)
                    }
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val noise = (rng.nextDouble() * 2.0 - 1.0) * 0.35
                    val tone = sin(phase) * 0.65 + sin(phase * 2.5) * 0.3
                    val env = sin(PI * progress).pow(0.45)
                    tanh((tone + noise) * 1.5) * env * 0.85
                }

                SfxType.DRAMATIC_STING -> {
                    // DUN (0.0) - DUN (0.34) - DUUUUN (0.68) orchestral low power chord
                    val chordRoot: Double
                    val env: Double
                    when {
                        t < 0.32 -> {
                            chordRoot = 155.56 // Eb3
                            env = noteEnvelope(t, 0.30)
                        }
                        t < 0.66 -> {
                            chordRoot = 146.83 // D3
                            env = noteEnvelope(t - 0.32, 0.32)
                        }
                        else -> {
                            chordRoot = 130.81 // C3
                            env = noteEnvelope(t - 0.66, 0.88)
                        }
                    }
                    phase += 2.0 * PI * chordRoot / SAMPLE_RATE
                    phase2 += 2.0 * PI * (chordRoot * 1.1892) / SAMPLE_RATE // Minor third
                    phase3 += 2.0 * PI * (chordRoot * 0.5) / SAMPLE_RATE // Sub octave
                    val s1 = sin(phase) + 0.5 * sin(2 * phase) + 0.3 * sin(3 * phase)
                    val s2 = sin(phase2) + 0.4 * sin(2 * phase2)
                    val s3 = sin(phase3) * 1.1
                    tanh((s1 * 0.45 + s2 * 0.32 + s3 * 0.55) * 1.35) * env * 0.9
                }

                SfxType.AIRHORN -> {
                    // Classic 3-burst hype horn (bwa-bwa-bwaaaa!)
                    val env = when {
                        t < 0.16 -> noteEnvelope(t, 0.15)
                        t in 0.20..0.36 -> noteEnvelope(t - 0.20, 0.15)
                        t >= 0.42 -> noteEnvelope(t - 0.42, 0.90)
                        else -> 0.0
                    }
                    val f1 = 440.0
                    val f2 = 447.5
                    val f3 = 554.37 // C#5 major third punch
                    phase += 2.0 * PI * f1 / SAMPLE_RATE
                    phase2 += 2.0 * PI * f2 / SAMPLE_RATE
                    phase3 += 2.0 * PI * f3 / SAMPLE_RATE
                    val horn = sawWave(phase) * 0.42 + sawWave(phase2) * 0.42 + sawWave(phase3) * 0.28
                    tanh(horn * 1.6) * env * 0.82
                }

                SfxType.SLIDE_WHISTLE_UP -> {
                    val freq = 380.0 * (4.4).pow(progress)
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val env = sin(PI * progress).pow(0.35)
                    (sin(phase) * 0.85 + sin(phase * 2.0) * 0.15) * env * 0.85
                }

                SfxType.SLIDE_WHISTLE_DOWN -> {
                    val freq = 1620.0 * (0.21).pow(progress)
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val env = sin(PI * progress).pow(0.35)
                    (sin(phase) * 0.85 + sin(phase * 2.0) * 0.15) * env * 0.85
                }

                SfxType.POP_BUBBLE -> {
                    val freq = 190.0 + 780.0 * progress.pow(0.75)
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    val env = if (progress < 0.12) progress / 0.12 else exp(-(progress - 0.12) * 6.5)
                    sin(phase) * env * 0.95
                }

                SfxType.CRICKETS -> {
                    // Authentic rhythmic high-frequency cricket chirps
                    val chirpCycle = (t % 0.52)
                    val pulse = if (chirpCycle < 0.26) {
                        val subPulse = sin(2.0 * PI * 32.0 * chirpCycle)
                        if (subPulse > 0.0) subPulse else 0.0
                    } else 0.0
                    val carrier = sin(2.0 * PI * 4280.0 * t) * 0.65 + sin(2.0 * PI * 4340.0 * t) * 0.35
                    val overallEnv = sin(PI * progress).pow(0.25)
                    carrier * pulse * overallEnv * 0.68
                }

                SfxType.WHOOSH -> {
                    // Filtered noise sweep with bell envelope + subtle sub drop
                    val white = rng.nextDouble() * 2.0 - 1.0
                    val cutoff = 0.03 + 0.38 * sin(PI * progress).pow(2.0)
                    lpState += cutoff * (white - lpState)
                    val sub = sin(2.0 * PI * (120.0 - 70.0 * progress) * t) * 0.35
                    val env = sin(PI * progress).pow(1.2)
                    tanh((lpState * 2.8 + sub) * env) * 0.9
                }
            }

            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun noteEnvelope(t: Double, duration: Double): Double {
        if (t < 0.0 || t > duration) return 0.0
        val attack = 0.022
        val release = 0.08
        return when {
            t < attack -> t / attack
            t > duration - release -> ((duration - t) / release).coerceIn(0.0, 1.0)
            else -> 1.0 - 0.15 * ((t - attack) / duration)
        }
    }

    private fun sawWave(phase: Double): Double {
        val norm = ((phase / (2.0 * PI)) % 1.0 + 1.0) % 1.0
        return 2.0 * norm - 1.0
    }

    fun writeWavFile(file: File, pcm: ShortArray, sampleRate: Int = SAMPLE_RATE) {
        FileOutputStream(file).use { fos ->
            fos.write(encodeWavBytes(pcm, sampleRate))
        }
    }

    fun encodeWavBytes(pcm: ShortArray, sampleRate: Int = SAMPLE_RATE): ByteArray {
        val dataSize = pcm.size * 2
        val totalDataLen = dataSize + 36
        val byteRate = sampleRate * 2
        val baos = ByteArrayOutputStream(dataSize + 44)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalDataLen)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM chunk size
            putShort(1) // PCM format
            putShort(1) // Mono
            putInt(sampleRate)
            putInt(byteRate)
            putShort(2) // Block align
            putShort(16) // Bits per sample
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }
        baos.write(header.array())
        val body = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (sample in pcm) {
            body.putShort(sample)
        }
        baos.write(body.array())
        return baos.toByteArray()
    }
}
