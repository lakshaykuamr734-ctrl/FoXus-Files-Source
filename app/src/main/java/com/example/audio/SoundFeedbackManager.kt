package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

data class SanctuaryMixState(
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val isBuffering: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val isMediaVolumeZero: Boolean = false,
    val lastError: String? = null,
    val activePresetName: String = "Exam Lock-In",
    val activeTrackId: String = "none",
    val masterVolume: Float = 0.85f,
    val rainLevel: Float = 0.45f,
    val brownNoiseLevel: Float = 0.55f,
    val whiteNoiseLevel: Float = 0.25f,
    val pinkNoiseLevel: Float = 0f,
    val windLevel: Float = 0.35f,
    val gamma40HzLevel: Float = 0.40f,
    val lofiPadLevel: Float = 0f,
    val birdsongLevel: Float = 0f
)

/**
 * SoundFeedbackManager provides local, asset-free acoustic feedback:
 * 1. Harmonious completion chime upon focus session success.
 * 2. Gentle warning chime when physical placement baseline is violated.
 * 3. Soft synthesized forest breeze / brown-noise ambient sound during focus.
 */
class SoundFeedbackManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private var toneGenerator: ToneGenerator? = null
    private var ambientJob: Job? = null
    private var elapsedTickerJob: Job? = null
    @Volatile
    private var audioTrack: AudioTrack? = null
    @Volatile
    private var isFocusAmbientActive: Boolean = false
    @Volatile
    private var isSanctuaryRequested: Boolean = false
    @Volatile
    private var pausedByAudioFocusLoss: Boolean = false
    @Volatile
    private var smoothTrackCrossfadeGain: Float = 1f
    private var focusRequest: AudioFocusRequest? = null

    private val audioManager: AudioManager? by lazy {
        runCatching { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }.getOrNull()
    }

    private val audioFocusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                pausedByAudioFocusLoss = false
                pauseMixerPreserveElapsed()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                if (_sanctuaryMix.value.isPlaying) {
                    pausedByAudioFocusLoss = true
                    pauseMixerPreserveElapsed()
                }
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                if (pausedByAudioFocusLoss && _sanctuaryMix.value.isPaused) {
                    pausedByAudioFocusLoss = false
                    resumeMixer()
                }
            }
        }
    }

    init {
        // Initialize ToneGenerator asynchronously on IO so cold startup doesn't block on AudioFlinger IPC
        scope.launch(Dispatchers.IO) {
            try {
                toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            } catch (_: Exception) {
                // ToneGenerator fallback if audio output unavailable
            }
        }
    }

    fun playWarningChime(enabled: Boolean) {
        if (!enabled) return
        scope.launch(Dispatchers.Default) {
            try {
                val sampleRate = 22050
                val durationSec = 0.6f
                val numSamples = (sampleRate * durationSec).toInt()
                val buffer = ShortArray(numSamples)
                // Gentle two-note descending phrase (C5 -> A4) — calm, not alarming
                val freqs = floatArrayOf(523.25f, 440.0f)
                val segmentLen = numSamples / freqs.size
                for (i in 0 until numSamples) {
                    val seg = i / segmentLen
                    val t = (i % segmentLen).toFloat() / sampleRate
                    val envelope = if (t < 0.1f) t / 0.1f else Math.exp((-1.5 * (t - 0.1f))).toFloat()
                    val freqIdx = Math.min(seg, freqs.lastIndex)
                    var sampleVal = sin(2.0 * Math.PI * freqs[freqIdx] * t).toFloat() * envelope
                    // Add a soft second harmonic for warmth
                    sampleVal += 0.3f * sin(4.0 * Math.PI * freqs[freqIdx] * t).toFloat() * envelope
                    val finalSample = (sampleVal * 16000f).toInt().coerceIn(-32768, 32767)
                    buffer[i] = finalSample.toShort()
                }
                playSynthesizedBuffer(buffer, sampleRate)
            } catch (_: Exception) {
                try {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 150)
                } catch (_: Exception) {}
            }
        }
    }

    private suspend fun playSynthesizedBuffer(buffer: ShortArray, sampleRate: Int) {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val audioFormat = AudioFormat.Builder()
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .build()
        val track = AudioTrack(
            audioAttributes,
            audioFormat,
            buffer.size * 2,
            AudioTrack.MODE_STATIC,
            AudioManager.AUDIO_SESSION_ID_GENERATE
        )
        track.write(buffer, 0, buffer.size)
        track.play()
        kotlinx.coroutines.delay(((buffer.size.toFloat() / sampleRate) * 1000 + 200).toLong())
        track.stop()
        track.release()
    }

    /**
     * Synthesizes a delicate, calm alpha-wave-inspired completion chime
     * (soft E major triad with gentle attack and long decay) for focused study sessions.
     */
    fun playCompletionChime(enabled: Boolean) {
        if (!enabled) return
        scope.launch(Dispatchers.Default) {
            try {
                val sampleRate = 22050
                val durationSec = 1.8f
                val numSamples = (sampleRate * durationSec).toInt()
                val buffer = ShortArray(numSamples)
                // Soft alpha-wave friendly chord: C5, E5, G5 (gentle major triad)
                val freqs = floatArrayOf(523.25f, 659.25f, 783.99f)
                val amplitudes = floatArrayOf(0.20f, 0.16f, 0.12f)

                for (i in 0 until numSamples) {
                    val t = i.toFloat() / sampleRate
                    // Slow attack (0.2s) + gentle exponential decay
                    val envelope = when {
                        t < 0.2f -> t / 0.2f
                        else -> Math.exp((-1.2 * (t - 0.2f))).toFloat()
                    }
                    var sampleVal = 0f
                    for (f in freqs.indices) {
                        sampleVal += sin(2.0 * Math.PI * freqs[f] * t).toFloat() * amplitudes[f]
                    }
                    // Very subtle chorus effect via slight detune
                    sampleVal += 0.08f * sin(2.0 * Math.PI * (freqs[0] * 1.005f) * t).toFloat()
                    val finalSample = (sampleVal * envelope * 24000f).toInt().coerceIn(-32768, 32767)
                    buffer[i] = finalSample.toShort()
                }

                playSynthesizedBuffer(buffer, sampleRate)
            } catch (_: Exception) {
                // Fallback to ToneGenerator if audio track cannot be allocated
                try {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 350)
                } catch (_: Exception) {}
            }
        }
    }

    private val _sanctuaryMix = MutableStateFlow(SanctuaryMixState())
    val sanctuaryMix: StateFlow<SanctuaryMixState> = _sanctuaryMix.asStateFlow()

    private val _selectedFocusTrackId = MutableStateFlow("none")
    val selectedFocusTrackId: StateFlow<String> = _selectedFocusTrackId.asStateFlow()
    private var selectedFocusTrack: com.example.domain.focus.FocusMusicTrack =
        com.example.domain.focus.FocusThemeCatalog.findTrack("none")

    fun updateSanctuaryMix(transform: (SanctuaryMixState) -> SanctuaryMixState) {
        val prev = _sanctuaryMix.value
        val next = transform(prev).copy(
            isMediaVolumeZero = isSystemMediaMuted()
        )
        when {
            next.isPlaying && !prev.isPlaying -> {
                isSanctuaryRequested = true
                pausedByAudioFocusLoss = false
                _sanctuaryMix.value = next.copy(isPaused = false, lastError = null)
                ensureStereoMixerRunning()
            }
            !next.isPlaying && prev.isPlaying -> {
                isSanctuaryRequested = false
                pausedByAudioFocusLoss = false
                _sanctuaryMix.value = next.copy(isPaused = true, isBuffering = false)
                pauseAudioHardwareKeepElapsed()
            }
            else -> {
                _sanctuaryMix.value = next
                if (next.isPlaying) {
                    ensureStereoMixerRunning()
                }
            }
        }
    }

    fun resumeSanctuary() {
        isSanctuaryRequested = true
        pausedByAudioFocusLoss = false
        _sanctuaryMix.value = _sanctuaryMix.value.copy(
            isPlaying = true,
            isPaused = false,
            lastError = null,
            isMediaVolumeZero = isSystemMediaMuted()
        )
        ensureStereoMixerRunning()
    }

    fun pauseSanctuary() {
        isSanctuaryRequested = false
        pausedByAudioFocusLoss = false
        pauseMixerPreserveElapsed()
    }

    fun stopSanctuaryCompletely() {
        isSanctuaryRequested = false
        pausedByAudioFocusLoss = false
        _sanctuaryMix.value = _sanctuaryMix.value.copy(
            isPlaying = false,
            isPaused = false,
            isBuffering = false,
            elapsedSeconds = 0L,
            lastError = null
        )
        stopAudioHardware()
    }

    fun clearSanctuaryError() {
        _sanctuaryMix.value = _sanctuaryMix.value.copy(lastError = null)
    }

    fun isSystemMediaMuted(): Boolean {
        val am = audioManager ?: return false
        return runCatching { am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0 }.getOrDefault(false)
    }

    fun applySanctuaryPreset(
        name: String,
        rain: Float,
        brown: Float,
        wind: Float,
        gamma: Float,
        whiteNoise: Float = 0f,
        pinkNoise: Float = 0f,
        lofiPad: Float = 0f,
        birdsong: Float = 0f,
        trackId: String = name.lowercase().replace(" ", "_"),
        autoPlay: Boolean = true
    ) {
        updateSanctuaryMix {
            it.copy(
                isPlaying = autoPlay,
                isPaused = !autoPlay,
                activePresetName = name,
                activeTrackId = trackId,
                rainLevel = rain,
                brownNoiseLevel = brown,
                whiteNoiseLevel = whiteNoise,
                pinkNoiseLevel = pinkNoise,
                windLevel = wind,
                gamma40HzLevel = gamma,
                lofiPadLevel = lofiPad,
                birdsongLevel = birdsong
            )
        }
    }

    fun selectFocusMusicTrack(track: com.example.domain.focus.FocusMusicTrack) {
        selectedFocusTrack = track
        _selectedFocusTrackId.value = track.id
        if (track.id == "none") {
            stopFocusAudioCompletely()
            return
        }
        // Smoothly switch focus track without clicks/noise pops
        isSanctuaryRequested = false
        isFocusAmbientActive = true
        pausedByAudioFocusLoss = false
        smoothTrackCrossfadeGain = 0.0f
        _sanctuaryMix.value = _sanctuaryMix.value.copy(
            isPlaying = true,
            isPaused = false,
            lastError = null,
            activePresetName = track.title,
            activeTrackId = track.id,
            rainLevel = 0f,
            brownNoiseLevel = 0f,
            whiteNoiseLevel = 0f,
            pinkNoiseLevel = 0f,
            windLevel = 0f,
            gamma40HzLevel = track.gamma40HzLevel,
            lofiPadLevel = track.lofiPadLevel,
            birdsongLevel = track.birdsongLevel,
            isMediaVolumeZero = isSystemMediaMuted()
        )
        ensureStereoMixerRunning()
    }

    fun startOrResumeFocusTrackIfSelected() {
        val track = selectedFocusTrack
        if (track.id == "none") {
            // Respect "No music" strictly — stop any leftover audio instead of falling back to Sanctuary noise
            stopFocusAudioCompletely()
            return
        }
        selectFocusMusicTrack(track)
    }

    fun stopFocusAudioCompletely() {
        isFocusAmbientActive = false
        isSanctuaryRequested = false
        pausedByAudioFocusLoss = false
        _sanctuaryMix.value = _sanctuaryMix.value.copy(
            isPlaying = false,
            isPaused = false,
            isBuffering = false,
            lastError = null
        )
        stopAudioHardware()
    }

    fun playSoftTapChime() {
        scope.launch(Dispatchers.Default) {
            try {
                val sampleRate = 22050
                val leadIn = (sampleRate * 0.035f).toInt()
                val durationSamples = (sampleRate * 0.30f).toInt()
                val buf = ShortArray(leadIn + durationSamples)
                val note1End = (sampleRate * 0.10f).toInt()
                for (i in 0 until durationSamples) {
                    val t = i.toFloat() / sampleRate
                    val isSecondNote = i >= note1End
                    val localT = if (isSecondNote) (i - note1End).toFloat() / sampleRate else t
                    val freq = if (isSecondNote) 1046.50 else 783.99 // G5 -> C6 warm bubble pop
                    val env = if (localT < 0.012f) localT / 0.012f else Math.exp((-10.5 * localT)).toFloat()
                    val v = (sin(2.0 * PI * freq * localT) * 0.72 + sin(4.0 * PI * freq * localT) * 0.28).toFloat()
                    buf[leadIn + i] = (v * env * 28000f).toInt().coerceIn(-32768, 32767).toShort()
                }
                playSynthesizedBuffer(buf, sampleRate)
            } catch (_: Exception) {
                runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 90) }
            }
        }
    }

    /**
     * Soft teardrop anticipation blip when "+Xm" drops toward the Goal Ring orb.
     */
    fun playTimeCollectDropSfx() {
        scope.launch(Dispatchers.Default) {
            try {
                val sampleRate = 22050
                val leadIn = (sampleRate * 0.025f).toInt()
                val durationSamples = (sampleRate * 0.24f).toInt()
                val buf = ShortArray(leadIn + durationSamples)
                for (i in 0 until durationSamples) {
                    val t = i.toFloat() / sampleRate
                    val progress = t / 0.24f
                    val freq = 587.33f + (932.33f - 587.33f) * (progress * progress)
                    val env = if (t < 0.015f) t / 0.015f else Math.exp((-10.0 * (t - 0.015f))).toFloat()
                    val v = (sin(2.0 * PI * freq * t) * 0.78 + sin(3.0 * PI * freq * t) * 0.22).toFloat()
                    buf[leadIn + i] = (v * env * 27000f).toInt().coerceIn(-32768, 32767).toShort()
                }
                playSynthesizedBuffer(buf, sampleRate)
            } catch (_: Exception) {}
        }
    }

    /**
     * Ascending airy shimmer sparkle chime when Focus Goal Ring collects minutes & bursts sparkles.
     */
    fun playTimeCollectChime() {
        scope.launch(Dispatchers.Default) {
            try {
                val sampleRate = 22050
                val leadIn = (sampleRate * 0.02f).toInt()
                val durationSamples = (sampleRate * 0.78f).toInt()
                val buf = ShortArray(leadIn + durationSamples)
                // Overlapping ascending crystalline notes: C5 -> E5 -> G5 -> C6 -> E6
                val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f, 1318.51f)
                val starts = floatArrayOf(0.0f, 0.065f, 0.13f, 0.195f, 0.27f)
                for (i in 0 until durationSamples) {
                    val t = i.toFloat() / sampleRate
                    var mix = 0.0
                    for (n in notes.indices) {
                        val lt = t - starts[n]
                        if (lt >= 0f) {
                            val env = if (lt < 0.012f) lt / 0.012f else Math.exp(-5.4 * lt).toFloat()
                            mix += (sin(2.0 * PI * notes[n] * lt) * 0.55 + sin(4.0 * PI * notes[n] * lt) * 0.18) * env
                        }
                    }
                    buf[leadIn + i] = (mix * 13500.0).toInt().coerceIn(-32768, 32767).toShort()
                }
                playSynthesizedBuffer(buf, sampleRate)
            } catch (_: Exception) {}
        }
    }

    /**
     * Crisp parchment page-flip swish for notebook opening and date card flipping.
     */
    fun playNotebookPageFlipSfx() {
        scope.launch(Dispatchers.Default) {
            try {
                val sampleRate = 22050
                val durationSamples = (sampleRate * 0.19f).toInt()
                val buf = ShortArray(durationSamples)
                var lp = 0f
                for (i in 0 until durationSamples) {
                    val t = i.toFloat() / sampleRate
                    val env = sin(PI * (t / 0.19f)).toFloat() * 0.85f
                    val white = Random.nextFloat() * 2f - 1f
                    lp = lp * 0.62f + white * 0.38f
                    val shimmer = sin(2.0 * PI * 420.0 * t).toFloat() * 0.14f
                    buf[i] = ((lp * 0.7f + shimmer) * env * 22000f).toInt().coerceIn(-32768, 32767).toShort()
                }
                playSynthesizedBuffer(buf, sampleRate)
            } catch (_: Exception) {}
        }
    }

    /**
     * Wooden rubber stamp press thud + emerald certified ink chime.
     */
    fun playStampSealSound() {
        scope.launch(Dispatchers.Default) {
            try {
                val sampleRate = 22050
                val leadIn = (sampleRate * 0.02f).toInt()
                val durationSamples = (sampleRate * 0.48f).toInt()
                val buf = ShortArray(leadIn + durationSamples)
                var noiseLp = 0f
                for (i in 0 until durationSamples) {
                    val t = i.toFloat() / sampleRate
                    // Solid wooden desk stamp impact (0..90ms)
                    val white = Random.nextFloat() * 2f - 1f
                    noiseLp = noiseLp * 0.72f + white * 0.28f
                    val thud = sin(2.0 * PI * (108.0 * Math.exp(-8.0 * t) + 52.0) * t) * Math.exp(-12.0 * t)
                    val snap = noiseLp * 0.35f * Math.exp(-32.0 * t).toFloat()
                    // Crisp two-note confirmation bell right as rubber stamp lifts (85ms)
                    val ct = t - 0.085f
                    val bell = if (ct > 0f) {
                        val b1 = sin(2.0 * PI * 783.99 * ct) * Math.exp(-7.5 * ct)
                        val b2 = if (ct > 0.07f) sin(2.0 * PI * 1174.66 * (ct - 0.07f)) * Math.exp(-6.5 * (ct - 0.07f)) else 0.0
                        (b1 * 0.45 + b2 * 0.55)
                    } else 0.0
                    buf[leadIn + i] = ((thud * 0.95 + snap + bell) * 26500.0).toInt().coerceIn(-32768, 32767).toShort()
                }
                playSynthesizedBuffer(buf, sampleRate)
            } catch (_: Exception) {}
        }
    }

    fun startAmbientSound(enabled: Boolean) {
        if (!enabled) {
            isFocusAmbientActive = false
            if (!isSanctuaryRequested) {
                stopAudioHardware()
            }
            return
        }
        isFocusAmbientActive = true
        if (_sanctuaryMix.value.isPlaying && ambientJob?.isActive == true) return
        ensureStereoMixerRunning()
    }

    fun stopFocusAmbientOnly() {
        isFocusAmbientActive = false
        if (!isSanctuaryRequested) {
            pauseMixerPreserveElapsed()
        }
    }

    private fun requestMediaAudioFocus(): Boolean {
        val am = audioManager ?: return true
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(true)
                    .setOnAudioFocusChangeListener(audioFocusChangeListener)
                    .build()
                focusRequest = req
                val res = am.requestAudioFocus(req)
                res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED || res == AudioManager.AUDIOFOCUS_REQUEST_DELAYED
            } else {
                @Suppress("DEPRECATION")
                val res = am.requestAudioFocus(
                    audioFocusChangeListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN
                )
                res == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            }
        } catch (_: Exception) {
            true
        }
    }

    private fun abandonMediaAudioFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(audioFocusChangeListener)
            }
        }
    }

    private fun pauseMixerPreserveElapsed() {
        _sanctuaryMix.value = _sanctuaryMix.value.copy(
            isPlaying = false,
            isPaused = _sanctuaryMix.value.elapsedSeconds > 0L,
            isBuffering = false
        )
        pauseAudioHardwareKeepElapsed()
    }

    private fun resumeMixer() {
        _sanctuaryMix.value = _sanctuaryMix.value.copy(
            isPlaying = true,
            isPaused = false,
            lastError = null,
            isMediaVolumeZero = isSystemMediaMuted()
        )
        ensureStereoMixerRunning()
    }

    private fun pauseAudioHardwareKeepElapsed() {
        elapsedTickerJob?.cancel()
        elapsedTickerJob = null
        ambientJob?.cancel()
        ambientJob = null
        val track = audioTrack
        audioTrack = null
        runCatching { track?.pause() }
        runCatching { track?.flush() }
        runCatching { track?.stop() }
        runCatching { track?.release() }
        abandonMediaAudioFocus()
    }

    private fun stopAudioHardware() {
        elapsedTickerJob?.cancel()
        elapsedTickerJob = null
        ambientJob?.cancel()
        ambientJob = null
        val track = audioTrack
        audioTrack = null
        runCatching { track?.stop() }
        runCatching { track?.release() }
        abandonMediaAudioFocus()
    }

    private fun ensureStereoMixerRunning() {
        if (ambientJob?.isActive == true && audioTrack?.playState == AudioTrack.PLAYSTATE_PLAYING) {
            return
        }
        ambientJob?.cancel()
        elapsedTickerJob?.cancel()

        runCatching { requestMediaAudioFocus() }

        _sanctuaryMix.value = _sanctuaryMix.value.copy(
            isBuffering = true,
            lastError = null,
            isMediaVolumeZero = isSystemMediaMuted()
        )

        elapsedTickerJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(1000L)
                if (_sanctuaryMix.value.isPlaying) {
                    _sanctuaryMix.value = _sanctuaryMix.value.copy(
                        elapsedSeconds = _sanctuaryMix.value.elapsedSeconds + 1L,
                        isMediaVolumeZero = isSystemMediaMuted()
                    )
                }
            }
        }

        ambientJob = scope.launch(Dispatchers.Default) {
            var track: AudioTrack? = null
            try {
                // Standard 44.1 kHz hardware sample rate with strictly 4-byte-aligned stereo buffer
                val sampleRate = 44100
                val minBytes = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (minBytes <= 0) {
                    throw IllegalStateException("Audio device returned invalid buffer size ($minBytes)")
                }
                val frameCount = ((minBytes / 4) * 2).coerceAtLeast(4096)
                val bufferBytes = frameCount * 4
                val shortCount = frameCount * 2

                val attributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()

                val format = AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()

                track = AudioTrack(
                    attributes,
                    format,
                    bufferBytes,
                    AudioTrack.MODE_STREAM,
                    AudioManager.AUDIO_SESSION_ID_GENERATE
                )
                if (track.state != AudioTrack.STATE_INITIALIZED) {
                    throw IllegalStateException("AudioTrack failed initialization (state=${track.state})")
                }
                runCatching { track.setVolume(1.0f) }
                audioTrack = track
                track.play()

                _sanctuaryMix.value = _sanctuaryMix.value.copy(
                    isBuffering = false,
                    isPlaying = true,
                    isPaused = false,
                    lastError = null
                )

                val buffer = ShortArray(shortCount)
                var brownVal = 0f
                var whiteLp = 0f
                var rainFilter = 0f
                var pinkB0 = 0f
                var pinkB1 = 0f
                var pinkB2 = 0f
                var windEnvPhase = 0.0
                var leftPhase = 0.0
                var rightPhase = 0.0
                var chordSampleIdx = 0L
                var birdEnv = 0f
                var birdPhase = 0.0
                var birdBaseFreq = 2600.0
                val twoPi = 2.0 * PI
                val leftInc = twoPi * 200.0 / sampleRate
                val rightInc = twoPi * 240.0 / sampleRate
                val windInc = twoPi * 0.14 / sampleRate
                var activeRenderedTrackId = _sanctuaryMix.value.activeTrackId
                val pianoChords = arrayOf(
                    floatArrayOf(261.63f, 329.63f, 392.00f, 493.88f), // Cmaj7
                    floatArrayOf(220.00f, 261.63f, 329.63f, 392.00f), // Am7
                    floatArrayOf(174.61f, 220.00f, 261.63f, 329.63f), // Fmaj7
                    floatArrayOf(196.00f, 246.94f, 293.66f, 392.00f)  // G6
                )
                val sunsetChords = arrayOf(
                    floatArrayOf(146.83f, 220.00f, 293.66f, 369.99f), // Dsus/Maj9 warm
                    floatArrayOf(164.81f, 246.94f, 329.63f, 440.00f), // E open fifths
                    floatArrayOf(196.00f, 293.66f, 392.00f, 493.88f)  // G serene pad
                )
                val harpPentatonic = floatArrayOf(392.00f, 440.00f, 493.88f, 587.33f, 659.25f, 783.99f)
                val jazzChords = arrayOf(
                    floatArrayOf(293.66f, 349.23f, 440.00f, 523.25f), // Dm7
                    floatArrayOf(196.00f, 246.94f, 349.23f, 440.00f), // G13
                    floatArrayOf(261.63f, 329.63f, 392.00f, 493.88f), // Cmaj7
                    floatArrayOf(220.00f, 277.18f, 329.63f, 392.00f)  // A7
                )
                val chimeNotes = floatArrayOf(1046.50f, 1174.66f, 1318.51f, 1567.98f, 1760.00f, 2093.00f)
                val bowlFreqs = floatArrayOf(174.0f, 285.0f, 432.0f, 528.0f)

                while (isActive) {
                    val mix = _sanctuaryMix.value
                    if (mix.activeTrackId != activeRenderedTrackId) {
                        activeRenderedTrackId = mix.activeTrackId
                        chordSampleIdx = 0L
                        birdEnv = 0f
                    }
                    val master = mix.masterVolume.coerceIn(0.05f, 1.0f)
                    for (f in 0 until frameCount) {
                        smoothTrackCrossfadeGain = (smoothTrackCrossfadeGain + 0.00045f).coerceAtMost(1f)
                        val white = (Random.nextFloat() * 2f - 1f)
                        brownVal = ((brownVal * 0.965f) + (white * 0.035f)).coerceIn(-1f, 1f)
                        val brownSample = (brownVal * 6.8f).coerceIn(-0.92f, 0.92f) * mix.brownNoiseLevel

                        // Crisp studio-filtered White Noise for study masking
                        whiteLp = (whiteLp * 0.22f) + (white * 0.78f)
                        val whiteNoiseSample = (whiteLp * 0.62f) * mix.whiteNoiseLevel

                        // Warm 1/f Pink Noise filter
                        pinkB0 = 0.99765f * pinkB0 + white * 0.099046f
                        pinkB1 = 0.96300f * pinkB1 + white * 0.2965164f
                        pinkB2 = 0.57000f * pinkB2 + white * 1.0526913f
                        val pinkNoiseSample = ((pinkB0 + pinkB1 + pinkB2 + white * 0.1848f) * 0.11f).coerceIn(-0.92f, 0.92f) * mix.pinkNoiseLevel

                        rainFilter = (rainFilter * 0.45f) + (white * 0.55f)
                        val droplet = if (Random.nextInt(1900) == 0) 0.58f else 0f
                        val rainSample = ((rainFilter * 0.62f) + droplet) * mix.rainLevel

                        windEnvPhase = (windEnvPhase + windInc) % twoPi
                        val windMod = (0.45f + 0.55f * sin(windEnvPhase).toFloat())
                        val windSample = (brownVal * 5.8f).coerceIn(-0.90f, 0.90f) * windMod * mix.windLevel

                        // Distinct Track-Specific Musical Instruments & Progressions
                        val tSec = chordSampleIdx.toDouble() / sampleRate
                        val lofiSample = if (mix.lofiPadLevel > 0.01f) {
                            when (mix.activeTrackId) {
                                "calm_sunset" -> {
                                    // Lush slow-breathing dreamy ambient drone fifths (zero plucked notes)
                                    val cIdx = ((chordSampleIdx / (sampleRate * 7)) % sunsetChords.size).toInt()
                                    val barT = (chordSampleIdx % (sampleRate * 7)).toFloat() / (sampleRate * 7)
                                    val swell = sin(PI * barT).toFloat().coerceIn(0.18f, 1f)
                                    val freqs = sunsetChords[cIdx]
                                    var pad = 0.0
                                    for (hz in freqs) {
                                        pad += sin(twoPi * hz * tSec) * 0.30 + sin(twoPi * (hz * 0.5) * tSec) * 0.16
                                    }
                                    (pad.toFloat() * swell * 0.55f) * mix.lofiPadLevel
                                }
                                "acoustic_harp", "binaural_birdsong" -> {
                                    // Plucked bright pentatonic harp arpeggio notes
                                    val stepSamples = (sampleRate * 60) / 112
                                    val stepIdx = ((chordSampleIdx / stepSamples) % harpPentatonic.size).toInt()
                                    val pos = (chordSampleIdx % stepSamples).toFloat() / stepSamples
                                    val pluckEnv = Math.exp(-5.2 * pos).toFloat() * (1f - Math.exp(-60.0 * pos).toFloat())
                                    val noteHz = harpPentatonic[stepIdx]
                                    val harpTone = sin(twoPi * noteHz * tSec) * 0.48 +
                                        sin(twoPi * (noteHz * 2.0) * tSec) * 0.18 +
                                        sin(twoPi * (noteHz * 3.0) * tSec) * 0.06
                                    val warmBed = sin(twoPi * (noteHz * 0.25) * tSec) * 0.15
                                    ((harpTone.toFloat() * pluckEnv * 0.90f) + warmBed.toFloat()) * mix.lofiPadLevel
                                }
                                "cafe_jazz" -> {
                                    // Warm electric Rhodes with 4Hz gentle tremolo & chord voicings
                                    val cIdx = ((chordSampleIdx / (sampleRate * 4)) % jazzChords.size).toInt()
                                    val beatSamples = (sampleRate * 60) / 74
                                    val beatPos = (chordSampleIdx % beatSamples).toFloat() / beatSamples
                                    val tremolo = (0.78f + 0.22f * sin(twoPi * 4.2 * tSec).toFloat())
                                    val freqs = jazzChords[cIdx]
                                    var rhodes = 0.0
                                    val decay = Math.exp(-1.8 * beatPos).toFloat() * (1f - Math.exp(-35.0 * beatPos).toFloat())
                                    for ((ni, hz) in freqs.withIndex()) {
                                        val detune = 1.0 + ni * 0.0012
                                        rhodes += sin(twoPi * hz * detune * tSec) * 0.28 +
                                            sin(twoPi * (hz * 2.0) * tSec) * 0.08 * decay
                                    }
                                    (rhodes.toFloat() * tremolo * (0.45f + 0.45f * decay)) * mix.lofiPadLevel
                                }
                                "theta_zen" -> {
                                    // Meditative sustained Tibetan singing bowl overtones
                                    val strikeSamples = sampleRate * 3
                                    val strikeIdx = ((chordSampleIdx / strikeSamples) % bowlFreqs.size).toInt()
                                    val strikePos = (chordSampleIdx % strikeSamples).toFloat() / strikeSamples
                                    val env = Math.exp(-2.1 * strikePos).toFloat() * (1f - Math.exp(-18.0 * strikePos).toFloat())
                                    val baseHz = bowlFreqs[strikeIdx].toDouble()
                                    val bowl = sin(twoPi * baseHz * tSec) * 0.50 +
                                        sin(twoPi * (baseHz * 2.756) * tSec) * 0.20 * env +
                                        sin(twoPi * (baseHz * 0.5) * tSec) * 0.18
                                    (bowl.toFloat() * (0.35f + 0.65f * env)) * mix.lofiPadLevel
                                }
                                "serene_chimes" -> {
                                    // Delicate sparkling crystalline wind chimes
                                    val chimeSamples = (sampleRate * 60) / 84
                                    val noteIdx = (((chordSampleIdx / chimeSamples) * 3L) % chimeNotes.size).toInt()
                                    val pos = (chordSampleIdx % chimeSamples).toFloat() / chimeSamples
                                    val env = Math.exp(-3.8 * pos).toFloat() * (1f - Math.exp(-55.0 * pos).toFloat())
                                    val hz = chimeNotes[noteIdx].toDouble()
                                    val shimmer = sin(twoPi * hz * tSec) * 0.36 +
                                        sin(twoPi * (hz * 1.498) * tSec) * 0.16 * env
                                    (shimmer.toFloat() * env * 0.95f) * mix.lofiPadLevel
                                }
                                else -> {
                                    // Felt Study Piano ("lofi_beats") / Alpha / Binaural warm melody
                                    val cIdx = ((chordSampleIdx / (sampleRate * 5)) % pianoChords.size).toInt()
                                    val barT = (chordSampleIdx % (sampleRate * 5)).toFloat() / (sampleRate * 5)
                                    val beatSamples = (sampleRate * 60) / 68
                                    val beatPos = (chordSampleIdx % beatSamples).toFloat() / beatSamples
                                    val chordEnv = sin(PI * barT).toFloat().coerceIn(0.15f, 1f)
                                    val freqs = pianoChords[cIdx]
                                    var pad = 0.0
                                    for (hz in freqs) {
                                        pad += sin(twoPi * hz * tSec) * 0.26 + sin(twoPi * (hz * 2.0) * tSec) * 0.06
                                    }
                                    val melodyIdx = ((chordSampleIdx / beatSamples) % freqs.size).toInt()
                                    val melodyHz = freqs[melodyIdx] * 2.0
                                    val pianoEnv = Math.exp(-3.6 * beatPos).toFloat() * (1f - Math.exp(-44.0 * beatPos).toFloat())
                                    val feltNote = sin(twoPi * melodyHz * tSec).toFloat() * 0.28f * pianoEnv
                                    ((pad.toFloat() * chordEnv * 0.48f) + feltNote) * mix.lofiPadLevel
                                }
                            }
                        } else 0f

                        // Morning forest birdsong chirps
                        val birdSample = if (mix.birdsongLevel > 0.01f) {
                            if (birdEnv < 0.005f && Random.nextInt(32000) == 0) {
                                birdEnv = 0.95f
                                birdBaseFreq = 2150.0 + Random.nextInt(1350)
                            }
                            if (birdEnv > 0.005f) {
                                birdPhase += twoPi * (birdBaseFreq + sin(chordSampleIdx * 0.011) * 380.0) / sampleRate
                                birdEnv *= 0.99940f
                                (sin(birdPhase).toFloat() * birdEnv * 0.46f * mix.birdsongLevel)
                            } else 0f
                        } else 0f

                        chordSampleIdx++

                        leftPhase = (leftPhase + leftInc) % twoPi
                        rightPhase = (rightPhase + rightInc) % twoPi
                        val gammaL = sin(leftPhase).toFloat() * 0.24f * mix.gamma40HzLevel
                        val gammaR = sin(rightPhase).toFloat() * 0.24f * mix.gamma40HzLevel

                        val baseMono = (brownSample + whiteNoiseSample + pinkNoiseSample + rainSample + windSample + lofiSample + birdSample) * master * smoothTrackCrossfadeGain
                        val lMix = kotlin.math.tanh((baseMono + gammaL * master * smoothTrackCrossfadeGain).toDouble()).toFloat() * 0.92f
                        val rMix = kotlin.math.tanh((baseMono + gammaR * master * smoothTrackCrossfadeGain).toDouble()).toFloat() * 0.92f
                        buffer[f * 2] = (lMix * 32767f).toInt().toShort()
                        buffer[f * 2 + 1] = (rMix * 32767f).toInt().toShort()
                    }
                    val written = track.write(buffer, 0, buffer.size)
                    if (written < 0) {
                        throw IllegalStateException("AudioTrack write failed (code=$written)")
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _sanctuaryMix.value = _sanctuaryMix.value.copy(
                    isPlaying = false,
                    isBuffering = false,
                    lastError = e.localizedMessage ?: "Audio playback failed on this device."
                )
            } finally {
                runCatching { track?.stop() }
                runCatching { track?.release() }
                if (audioTrack === track) {
                    audioTrack = null
                }
            }
        }
    }

    fun stopAmbientSound() {
        isFocusAmbientActive = false
        isSanctuaryRequested = false
        pausedByAudioFocusLoss = false
        _sanctuaryMix.value = _sanctuaryMix.value.copy(
            isPlaying = false,
            isPaused = false,
            isBuffering = false
        )
        stopAudioHardware()
    }

    fun release() {
        stopAmbientSound()
        try {
            toneGenerator?.release()
        } catch (_: Exception) {}
        toneGenerator = null
    }
}
