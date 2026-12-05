package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.Log
import com.example.model.SfxType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "SfxSoundEngine"

class SfxSoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(8)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val soundIds = ConcurrentHashMap<SfxType, Int>()
    private val loadedIds = ConcurrentHashMap.newKeySet<Int>()
    @Volatile
    private var initialized = false

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            }
        }
    }

    suspend fun prepare() {
        if (initialized) return
        withContext(Dispatchers.IO) {
            if (initialized) return@withContext
            try {
                val files = SfxSynthesizer.ensureWavFiles(appContext)
                files.forEach { (type, file) ->
                    val id = soundPool.load(file.absolutePath, 1)
                    soundIds[type] = id
                }
                initialized = true
            } catch (e: Exception) {
                Log.e(TAG, "Failed to prepare SoundPool SFX bank", e)
            }
        }
    }

    fun play(type: SfxType, volume: Float = 1.0f) {
        val soundId = soundIds[type] ?: return
        val clamped = volume.coerceIn(0.0f, 1.0f)
        try {
            soundPool.play(soundId, clamped, clamped, 1, 0, 1.0f)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play SFX ${type.id}", e)
        }
    }

    fun release() {
        soundPool.release()
        soundIds.clear()
        loadedIds.clear()
    }
}
