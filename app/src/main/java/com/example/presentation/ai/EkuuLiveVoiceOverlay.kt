package com.example.presentation.ai

import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.GeminiLiveVoiceClient
import com.example.ai.OpenAiRealtimeVoiceClient
import com.example.ai.RealtimeTranscriptEntry
import com.example.ai.RealtimeVoicePhase
import com.example.ai.RealtimeVoiceUiState
import com.example.presentation.MainViewModel
import com.example.ui.theme.EmeraldAuroraBright
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldElectric
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.PureWhiteCta
import com.example.ui.theme.RedInterrupted
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Strict FoXus Green-White palette (zero blue or generic spinner colors)
private val VoiceBackdropDark = Color(0xFF040A06)
private val VoiceForestGreen = Color(0xFF16A34A)
private val VoiceMintHighlight = Color(0xFFDCFCE7)
private val VoiceSoftWhite = Color(0xFFF6FFF9)

private enum class VoiceEngineMode {
    OPENAI_WEBRTC,
    GEMINI_LIVE_AUDIO,
    GEMINI_NEURAL_TTS
}

/**
 * FoXus AI Coach 2.0 — Full-Duplex Free & Realtime Conversational Voice Screen.
 * Supports:
 * 1. OpenAI WebRTC Realtime Voice (when server endpoint is configured in Admin Console),
 * 2. Free Gemini Live Native Audio (`Firebase.ai.liveModel` with natural female HD voice `AOEDE`),
 * 3. Instant Devanagari-Hinglish + Google Neural `hi-IN`/`en-IN` Female Voice fallback.
 */
@Composable
fun EkuuLiveVoiceOverlay(
    viewModel: MainViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launchParams = remember { viewModel.buildRealtimeVoiceLaunchParams() }
    val realtimeClient = remember(context) { OpenAiRealtimeVoiceClient(context) }
    val geminiLiveClient = remember(context) { GeminiLiveVoiceClient(context) }
    val realtimeState by realtimeClient.state.collectAsStateWithLifecycle()
    val geminiLiveState by geminiLiveClient.state.collectAsStateWithLifecycle()

    var engineMode by remember { mutableStateOf(VoiceEngineMode.OPENAI_WEBRTC) }
    var geminiPhase by remember { mutableStateOf(RealtimeVoicePhase.IDLE) }
    var geminiStatusDetail by remember { mutableStateOf("Tap orb or speak naturally in Hindi, Hinglish or English") }
    var geminiError by remember { mutableStateOf<String?>(null) }
    var geminiMuted by remember { mutableStateOf(false) }
    var geminiEnergy by remember { mutableFloatStateOf(0f) }
    var geminiCaption by remember { mutableStateOf("") }
    val geminiTranscript = remember { mutableStateListOf<RealtimeTranscriptEntry>() }
    var geminiTurnJob by remember { mutableStateOf<Job?>(null) }

    var showTranscriptDrawer by remember { mutableStateOf(true) }
    val transcriptListState = rememberLazyListState()

    var hindiFemaleVoice by remember { mutableStateOf<android.speech.tts.Voice?>(null) }
    var englishIndiaFemaleVoice by remember { mutableStateOf<android.speech.tts.Voice?>(null) }

    val geminiTts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val allVoices = runCatching { engine?.voices?.toList().orEmpty() }.getOrDefault(emptyList())

                fun pickBestFemaleVoice(lang: String, country: String, preferredIds: List<String>): android.speech.tts.Voice? {
                    return allVoices
                        .filter { v ->
                            v.locale.language.equals(lang, ignoreCase = true) &&
                                (country.isBlank() || v.locale.country.equals(country, ignoreCase = true))
                        }
                        .sortedWith(
                            compareByDescending<android.speech.tts.Voice> { v ->
                                val n = v.name.lowercase()
                                var score = 0
                                if (preferredIds.any { n.contains(it) }) score += 25
                                if (n.contains("female") || n.contains("-hia-") || n.contains("-hic-") || n.contains("-hie-") || n.contains("-ena-") || n.contains("-enc-") || n.contains("-ene-")) score += 15
                                if (n.contains("network") || n.contains("wavenet") || n.contains("neural")) score += 10
                                if (v.quality >= android.speech.tts.Voice.QUALITY_HIGH) score += 6
                                if (n.contains("male") && !n.contains("female")) score -= 30
                                if (n.contains("-hib-") || n.contains("-hid-") || n.contains("-enb-") || n.contains("-end-")) score -= 20
                                score
                            }
                        )
                        .firstOrNull()
                }

                hindiFemaleVoice = pickBestFemaleVoice(
                    lang = "hi",
                    country = "IN",
                    preferredIds = listOf("hia", "hic", "hie")
                ) ?: pickBestFemaleVoice(lang = "hi", country = "", preferredIds = emptyList())

                englishIndiaFemaleVoice = pickBestFemaleVoice(
                    lang = "en",
                    country = "IN",
                    preferredIds = listOf("ena", "enc", "ene")
                )

                val initialVoice = hindiFemaleVoice ?: englishIndiaFemaleVoice
                if (initialVoice != null) {
                    engine?.voice = initialVoice
                } else {
                    engine?.language = Locale("hi", "IN")
                }
                engine?.setPitch(1.02f)
                engine?.setSpeechRate(1.03f)
            }
        }
        engine
    }
    val geminiRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) SpeechRecognizer.createSpeechRecognizer(context) else null
    }
    var activeVoiceTurnId by remember { mutableStateOf(0L) }

    fun speakVoiceSegment(text: String, flush: Boolean, utteranceId: String) {
        val clean = text.replace("*", "").replace("#", "").trim()
        if (clean.isBlank()) return
        val useHindiVoice = com.example.ai.HinglishSpeechTransliterator.shouldUseIndianHindiVoice(clean)
        val spokenPhonetics = if (useHindiVoice) {
            com.example.ai.HinglishSpeechTransliterator.toIndianSpeechPhonetics(clean)
        } else {
            clean
        }

        val chosenVoice = if (useHindiVoice) hindiFemaleVoice else (englishIndiaFemaleVoice ?: hindiFemaleVoice)
        val targetLocale = if (useHindiVoice) Locale("hi", "IN") else Locale("en", "IN")
        runCatching {
            if (chosenVoice != null) {
                geminiTts.voice = chosenVoice
            } else {
                geminiTts.language = targetLocale
            }
        }
        geminiTts.speak(
            spokenPhonetics,
            if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
            null,
            utteranceId
        )
    }

    fun startGeminiListening() {
        if (geminiMuted || engineMode != VoiceEngineMode.GEMINI_NEURAL_TTS) return
        val sr = geminiRecognizer ?: run {
            geminiPhase = RealtimeVoicePhase.ERROR
            geminiStatusDetail = "Speech recognizer unavailable on this device"
            return
        }
        runCatching { sr.cancel() }
        geminiPhase = RealtimeVoicePhase.LISTENING
        geminiStatusDetail = "Listening in Hindi, Hinglish & English..."
        geminiError = null
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {
                geminiEnergy = 0.35f
            }
            override fun onRmsChanged(rmsdB: Float) {
                geminiEnergy = ((rmsdB + 2f) / 10f).coerceIn(0.08f, 1f)
            }
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                geminiEnergy = 0.1f
            }
            override fun onError(error: Int) {
                geminiEnergy = 0f
                if (engineMode == VoiceEngineMode.GEMINI_NEURAL_TTS &&
                    !geminiMuted &&
                    geminiPhase != RealtimeVoicePhase.SPEAKING &&
                    geminiPhase != RealtimeVoicePhase.THINKING
                ) {
                    geminiPhase = RealtimeVoicePhase.PAUSED
                    geminiStatusDetail = when (error) {
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT,
                        SpeechRecognizer.ERROR_NO_MATCH -> "No speech heard — tap orb or Speak Now"
                        else -> "Tap orb or Speak Now to continue"
                    }
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (partial.isNotBlank()) geminiCaption = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
            override fun onResults(results: Bundle?) {
                geminiEnergy = 0f
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty().trim()
                if (spoken.isBlank()) {
                    geminiPhase = RealtimeVoicePhase.PAUSED
                    geminiStatusDetail = "Didn't catch that — tap Speak Now"
                    return
                }
                geminiTranscript.add(RealtimeTranscriptEntry(id = System.nanoTime().toString(), isUser = true, text = spoken))
                geminiPhase = RealtimeVoicePhase.THINKING
                geminiStatusDetail = "Ekuu is thinking..."
                geminiCaption = ""
                val turnId = System.currentTimeMillis()
                activeVoiceTurnId = turnId
                geminiTurnJob?.cancel()
                geminiTurnJob = scope.launch {
                    val fullBuf = StringBuilder()
                    val sentenceBuf = StringBuilder()
                    var spokenAnySentence = false
                    var lastUtteranceId = ""
                    var streamCompleted = false

                    geminiTts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            geminiEnergy = 0.72f
                        }
                        override fun onDone(utteranceId: String?) {
                            if (activeVoiceTurnId == turnId && streamCompleted && utteranceId == lastUtteranceId) {
                                geminiEnergy = 0f
                                if (engineMode == VoiceEngineMode.GEMINI_NEURAL_TTS && !geminiMuted) {
                                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                                        startGeminiListening()
                                    }
                                } else {
                                    geminiPhase = RealtimeVoicePhase.PAUSED
                                }
                            }
                        }
                        @Deprecated("Deprecated")
                        override fun onError(utteranceId: String?) {
                            if (activeVoiceTurnId == turnId && streamCompleted && utteranceId == lastUtteranceId) {
                                geminiEnergy = 0f
                                geminiPhase = RealtimeVoicePhase.PAUSED
                            }
                        }
                    })

                    try {
                        val history = geminiTranscript.takeLast(8).map {
                            com.example.ai.CoachMessage(id = it.id.toLongOrNull() ?: 0L, isUser = it.isUser, text = it.text)
                        }
                        viewModel.streamVoiceOnlyTurn(
                            spokenPrompt = spoken,
                            voiceHistory = history,
                            voiceConversationalMode = true,
                            includePlannerTools = true,
                            spokenDevanagariScript = false
                        ).collect { chunk ->
                            fullBuf.append(chunk)
                            sentenceBuf.append(chunk)
                            geminiCaption = fullBuf.toString()

                            while (true) {
                                val current = sentenceBuf.toString()
                                val splitIdx = current.indexOfAny(charArrayOf('.', '?', '!', '।', '\n'))
                                if (splitIdx >= 6) {
                                    val segment = current.substring(0, splitIdx + 1).trim()
                                    sentenceBuf.delete(0, splitIdx + 1)
                                    if (segment.isNotBlank()) {
                                        val flushNow = !spokenAnySentence
                                        spokenAnySentence = true
                                        geminiPhase = RealtimeVoicePhase.SPEAKING
                                        geminiStatusDetail = "Ekuu is speaking..."
                                        geminiEnergy = 0.68f
                                        val uid = "ekuu_${turnId}_${System.nanoTime()}"
                                        lastUtteranceId = uid
                                        speakVoiceSegment(segment, flush = flushNow, utteranceId = uid)
                                    }
                                } else break
                            }
                        }

                        val tail = sentenceBuf.toString().trim()
                        if (tail.isNotBlank()) {
                            val flushNow = !spokenAnySentence
                            spokenAnySentence = true
                            geminiPhase = RealtimeVoicePhase.SPEAKING
                            geminiStatusDetail = "Ekuu is speaking..."
                            geminiEnergy = 0.68f
                            val uid = "ekuu_${turnId}_end"
                            lastUtteranceId = uid
                            streamCompleted = true
                            speakVoiceSegment(tail, flush = flushNow, utteranceId = uid)
                        } else {
                            streamCompleted = true
                            if (!spokenAnySentence) {
                                geminiPhase = RealtimeVoicePhase.PAUSED
                                geminiStatusDetail = "Empty AI reply — tap Speak Now"
                            }
                        }

                        val reply = fullBuf.toString().replace("*", "").replace("#", "").trim()
                        if (reply.isNotBlank()) {
                            geminiTranscript.add(RealtimeTranscriptEntry(id = System.nanoTime().toString(), isUser = false, text = reply))
                        }
                    } catch (e: Exception) {
                        streamCompleted = true
                        geminiError = e.localizedMessage ?: "Voice turn failed"
                        geminiPhase = RealtimeVoicePhase.ERROR
                        geminiStatusDetail = geminiError ?: "Error"
                    }
                }
            }
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        runCatching { sr.startListening(intent) }
    }

    fun startGeminiLiveSession() {
        engineMode = VoiceEngineMode.GEMINI_LIVE_AUDIO
        geminiLiveClient.startSession(
            studentContext = launchParams.studentContext,
            yesterdayMinutes = launchParams.yesterdayMinutes,
            last7DaysMinutes = launchParams.last7DaysMinutes,
            toolExecutor = launchParams.plannerExecutor,
            onFallbackNeeded = {
                if (engineMode == VoiceEngineMode.GEMINI_LIVE_AUDIO) {
                    engineMode = VoiceEngineMode.GEMINI_NEURAL_TTS
                    startGeminiListening()
                }
            }
        )
    }

    val voiceState = when (engineMode) {
        VoiceEngineMode.OPENAI_WEBRTC -> realtimeState
        VoiceEngineMode.GEMINI_LIVE_AUDIO -> geminiLiveState
        VoiceEngineMode.GEMINI_NEURAL_TTS -> RealtimeVoiceUiState(
            phase = geminiPhase,
            connectionLabel = "Ekuu HD Hindi/Hinglish",
            statusDetail = geminiStatusDetail,
            activeStreamingCaption = geminiCaption,
            transcript = geminiTranscript.toList(),
            isMuted = geminiMuted,
            micLevel = if (geminiPhase == RealtimeVoicePhase.LISTENING) geminiEnergy else 0f,
            speakerLevel = if (geminiPhase == RealtimeVoicePhase.SPEAKING) geminiEnergy else 0f,
            errorMessage = geminiError
        )
    }

    // Tiered Automatic Connection:
    // 1) OpenAI WebRTC if server endpoint URL is configured;
    // 2) Free Gemini Live Native Audio (`AOEDE` HD voice via Firebase AI Logic);
    // 3) Free Devanagari-Hinglish + Google Neural `hi-IN` Female Voice fallback.
    LaunchedEffect(realtimeState.phase, realtimeState.errorMessage, engineMode) {
        if (engineMode == VoiceEngineMode.OPENAI_WEBRTC) {
            val noCustomServer = realtimeState.phase == RealtimeVoicePhase.BACKEND_SETUP_REQUIRED ||
                (realtimeState.phase == RealtimeVoicePhase.ERROR &&
                    realtimeState.errorMessage.orEmpty().contains("Sign in", ignoreCase = true))
            if (noCustomServer) {
                realtimeClient.stopSession()
                startGeminiLiveSession()
            }
        }
    }

    LaunchedEffect(Unit) {
        realtimeClient.startSession(
            studentContext = launchParams.studentContext,
            yesterdayMinutes = launchParams.yesterdayMinutes,
            last7DaysMinutes = launchParams.last7DaysMinutes,
            toolExecutor = launchParams.plannerExecutor
        )
    }

    LaunchedEffect(voiceState.transcript.size, voiceState.activeStreamingCaption.length) {
        if (voiceState.transcript.isNotEmpty()) {
            runCatching {
                transcriptListState.animateScrollToItem((voiceState.transcript.size - 1).coerceAtLeast(0))
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            geminiTurnJob?.cancel()
            runCatching { geminiRecognizer?.stopListening(); geminiRecognizer?.destroy() }
            runCatching { geminiTts.stop(); geminiTts.shutdown() }
            geminiLiveClient.release()
            realtimeClient.release()
        }
    }

    val targetOrbColor = when (voiceState.phase) {
        RealtimeVoicePhase.SPEAKING -> EmeraldAuroraBright
        RealtimeVoicePhase.LISTENING -> EmeraldBright
        RealtimeVoicePhase.THINKING,
        RealtimeVoicePhase.CONNECTING,
        RealtimeVoicePhase.RECONNECTING -> VoiceForestGreen
        RealtimeVoicePhase.PAUSED,
        RealtimeVoicePhase.IDLE -> Color(0xFF2D593D)
        RealtimeVoicePhase.BACKEND_SETUP_REQUIRED,
        RealtimeVoicePhase.ERROR -> Color(0xFF996515)
    }
    val glowColor by animateColorAsState(
        targetValue = targetOrbColor,
        animationSpec = tween(280),
        label = "voice_glow_color"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF06130B), VoiceBackdropDark, Color(0xFF020503))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("ekuu_realtime_voice_overlay")
    ) {
        // Top Header: Title, Live Phase, Connection Status & Transcript Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Ekuu Voice 2.0",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 19.sp,
                        color = VoiceSoftWhite
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = glowColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, glowColor.copy(alpha = 0.45f))
                    ) {
                        val badgeText = buildString {
                            append(voiceState.connectionLabel)
                            voiceState.lastLatencyMs?.let { ms ->
                                if (voiceState.phase == RealtimeVoicePhase.SPEAKING ||
                                    voiceState.phase == RealtimeVoicePhase.LISTENING
                                ) {
                                    append(" · ${ms}ms")
                                }
                            }
                        }
                        Text(
                            text = badgeText,
                            color = VoiceMintHighlight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = voiceState.statusDetail,
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = Color(0x1EFFFFFF),
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { showTranscriptDrawer = !showTranscriptDrawer }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Subtitles,
                        contentDescription = "Toggle Live Transcript",
                        tint = if (showTranscriptDrawer) EmeraldBright else Color(0xFF7B8880),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Centerpiece: ChatGPT-Inspired Audio-Reactive Green-White Wave Visualizer + Transcript
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(top = 56.dp, bottom = 92.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            GreenWhiteVoiceWaveOrb(
                state = voiceState,
                glowColor = glowColor,
                onTapOrb = {
                    when (engineMode) {
                        VoiceEngineMode.GEMINI_NEURAL_TTS -> {
                            when (voiceState.phase) {
                                RealtimeVoicePhase.SPEAKING,
                                RealtimeVoicePhase.THINKING -> {
                                    geminiTurnJob?.cancel()
                                    runCatching { geminiTts.stop() }
                                    geminiEnergy = 0f
                                    startGeminiListening()
                                }
                                else -> startGeminiListening()
                            }
                        }
                        VoiceEngineMode.GEMINI_LIVE_AUDIO -> {
                            if (voiceState.phase == RealtimeVoicePhase.PAUSED) {
                                geminiLiveClient.setMuted(false)
                            }
                        }
                        VoiceEngineMode.OPENAI_WEBRTC -> {
                            when (voiceState.phase) {
                                RealtimeVoicePhase.SPEAKING,
                                RealtimeVoicePhase.THINKING -> realtimeClient.interruptAiSpeech()
                                RealtimeVoicePhase.PAUSED -> realtimeClient.setMuted(false)
                                RealtimeVoicePhase.ERROR,
                                RealtimeVoicePhase.BACKEND_SETUP_REQUIRED,
                                RealtimeVoicePhase.IDLE -> realtimeClient.reconnectNow()
                                RealtimeVoicePhase.LISTENING,
                                RealtimeVoicePhase.CONNECTING,
                                RealtimeVoicePhase.RECONNECTING -> Unit
                            }
                        }
                    }
                }
            )

            // Error or Fallback Action Card
            if (voiceState.phase == RealtimeVoicePhase.BACKEND_SETUP_REQUIRED ||
                voiceState.phase == RealtimeVoicePhase.ERROR
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF0E1B13),
                    border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.42f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (voiceState.phase == RealtimeVoicePhase.BACKEND_SETUP_REQUIRED) {
                                "Switching to Free Ekuu Live Voice"
                            } else {
                                "Voice Connection Interrupted"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = VoiceSoftWhite
                        )
                        Text(
                            text = voiceState.errorMessage ?: voiceState.statusDetail,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC2D6C9),
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    when (engineMode) {
                                        VoiceEngineMode.GEMINI_NEURAL_TTS -> startGeminiListening()
                                        VoiceEngineMode.GEMINI_LIVE_AUDIO -> startGeminiLiveSession()
                                        VoiceEngineMode.OPENAI_WEBRTC -> realtimeClient.reconnectNow()
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldBright,
                                    contentColor = ObsidianInk
                                )
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (engineMode == VoiceEngineMode.GEMINI_NEURAL_TTS) "Retry Mic" else "Reconnect",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Button(
                                onClick = {
                                    runCatching { geminiTts.stop(); geminiRecognizer?.stopListening() }
                                    geminiLiveClient.stopSession()
                                    realtimeClient.stopSession()
                                    onClose()
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF1D2C22),
                                    contentColor = VoiceSoftWhite
                                )
                            ) {
                                Text("Use Text Chat")
                            }
                        }
                    }
                }
            } else {
                // Live Streaming Caption Highlight
                AnimatedVisibility(
                    visible = voiceState.activeStreamingCaption.isNotBlank(),
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(180))
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xCC0D1C13),
                        border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = voiceState.activeStreamingCaption,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                lineHeight = 20.sp
                            ),
                            color = VoiceSoftWhite,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }

                // Scrollable Live Multi-Turn Conversation Transcript
                if (showTranscriptDrawer && voiceState.transcript.isNotEmpty()) {
                    LazyColumn(
                        state = transcriptListState,
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 175.dp)
                    ) {
                        items(voiceState.transcript, key = { it.id }) { line ->
                            VoiceTranscriptBubble(entry = line)
                        }
                    }
                }
            }
        }

        // Bottom Voice Controls: Mute, Interrupt/Talk, End Call
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Mute / Unmute Mic
            Surface(
                shape = CircleShape,
                color = if (voiceState.isMuted) Color(0x33EF5350) else Color(0xFF132219),
                border = BorderStroke(1.dp, if (voiceState.isMuted) RedInterrupted else GlassBorderSubtle),
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .clickable {
                        when (engineMode) {
                            VoiceEngineMode.GEMINI_NEURAL_TTS -> {
                                geminiMuted = !geminiMuted
                                if (geminiMuted) {
                                    runCatching { geminiRecognizer?.stopListening(); geminiTts.stop() }
                                    geminiPhase = RealtimeVoicePhase.PAUSED
                                    geminiStatusDetail = "Microphone muted"
                                } else {
                                    startGeminiListening()
                                }
                            }
                            VoiceEngineMode.GEMINI_LIVE_AUDIO -> {
                                geminiLiveClient.setMuted(!voiceState.isMuted)
                            }
                            VoiceEngineMode.OPENAI_WEBRTC -> {
                                realtimeClient.setMuted(!voiceState.isMuted)
                            }
                        }
                    }
                    .testTag("voice_mute_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (voiceState.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = if (voiceState.isMuted) "Unmute Mic" else "Mute Mic",
                        tint = if (voiceState.isMuted) RedInterrupted else VoiceSoftWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Interrupt AI / Reconnect quick action pill
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = when (voiceState.phase) {
                    RealtimeVoicePhase.SPEAKING -> PureWhiteCta
                    else -> Color(0xFF162B1E)
                },
                border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.45f)),
                modifier = Modifier
                    .height(54.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .clickable {
                        when (engineMode) {
                            VoiceEngineMode.GEMINI_NEURAL_TTS -> {
                                when (voiceState.phase) {
                                    RealtimeVoicePhase.SPEAKING,
                                    RealtimeVoicePhase.THINKING -> {
                                        geminiTurnJob?.cancel()
                                        runCatching { geminiTts.stop() }
                                        geminiEnergy = 0f
                                        startGeminiListening()
                                    }
                                    else -> startGeminiListening()
                                }
                            }
                            VoiceEngineMode.GEMINI_LIVE_AUDIO -> {
                                when (voiceState.phase) {
                                    RealtimeVoicePhase.PAUSED -> geminiLiveClient.setMuted(false)
                                    RealtimeVoicePhase.ERROR,
                                    RealtimeVoicePhase.IDLE -> startGeminiLiveSession()
                                    else -> startGeminiLiveSession()
                                }
                            }
                            VoiceEngineMode.OPENAI_WEBRTC -> {
                                when (voiceState.phase) {
                                    RealtimeVoicePhase.SPEAKING,
                                    RealtimeVoicePhase.THINKING -> realtimeClient.interruptAiSpeech()
                                    RealtimeVoicePhase.ERROR,
                                    RealtimeVoicePhase.BACKEND_SETUP_REQUIRED,
                                    RealtimeVoicePhase.IDLE -> realtimeClient.reconnectNow()
                                    RealtimeVoicePhase.PAUSED -> realtimeClient.setMuted(false)
                                    else -> Unit
                                }
                            }
                        }
                    }
                    .testTag("voice_interrupt_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = if (voiceState.phase == RealtimeVoicePhase.SPEAKING) ObsidianInk else EmeraldBright,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = when (voiceState.phase) {
                            RealtimeVoicePhase.SPEAKING -> "Tap to Interrupt"
                            RealtimeVoicePhase.THINKING -> "Cancel Turn"
                            RealtimeVoicePhase.PAUSED -> "Resume Mic"
                            RealtimeVoicePhase.ERROR,
                            RealtimeVoicePhase.BACKEND_SETUP_REQUIRED -> "Reconnect"
                            RealtimeVoicePhase.CONNECTING,
                            RealtimeVoicePhase.RECONNECTING -> "Connecting"
                            else -> "Speak Now"
                        },
                        color = if (voiceState.phase == RealtimeVoicePhase.SPEAKING) ObsidianInk else VoiceSoftWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            // End Call
            Surface(
                shape = CircleShape,
                color = RedInterrupted,
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .clickable {
                        geminiTurnJob?.cancel()
                        runCatching { geminiTts.stop(); geminiRecognizer?.stopListening() }
                        geminiLiveClient.stopSession()
                        realtimeClient.stopSession()
                        onClose()
                    }
                    .testTag("voice_end_call_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "End Conversation",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

/**
 * Original FoXus ChatGPT-inspired Green-White fluid harmonic wave visualizer.
 * Reacts cleanly in real time to genuine microphone & speaker audio RMS amplitude.
 * Uses pre-allocated Path instances inside a single hardware Canvas for smooth FPS on low-end phones.
 */
@Composable
private fun GreenWhiteVoiceWaveOrb(
    state: RealtimeVoiceUiState,
    glowColor: Color,
    onTapOrb: () -> Unit
) {
    val smoothEnergy by animateFloatAsState(
        targetValue = state.activeWaveEnergy,
        animationSpec = tween(durationMillis = 85, easing = FastOutSlowInEasing),
        label = "voice_energy"
    )

    val inf = rememberInfiniteTransition(label = "white_green_designer_orb")
    val wavePhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val breathe by inf.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idle_breathe"
    )

    // Pre-allocated Path objects to keep Canvas allocations zero across frames
    val bloomBlobPaths = remember { List(2) { Path() } }
    val designerRibbons = remember { List(3) { Path() } }

    Box(
        modifier = Modifier
            .size(276.dp)
            .clip(CircleShape)
            .clickable { onTapOrb() }
            .testTag("ekuu_voice_wave_orb"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = 1f + smoothEnergy * 0.08f
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val baseR = size.minDimension * 0.275f * breathe

            // 1. Soft Luminous White-Emerald Outer Ambient Aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f + smoothEnergy * 0.34f),
                        EmeraldBright.copy(alpha = 0.24f + smoothEnergy * 0.28f),
                        glowColor.copy(alpha = 0.12f + smoothEnergy * 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = size.minDimension * (0.48f + smoothEnergy * 0.10f)
                ),
                radius = size.minDimension * 0.52f,
                center = Offset(cx, cy)
            )

            // 2. ChatGPT-style Translucent Blooming White+Mint Petals (filled organic fluid shapes!)
            val points = 90
            val thetaStep = (2f * PI.toFloat()) / points.toFloat()
            val speedFactor = when (state.phase) {
                RealtimeVoicePhase.SPEAKING -> 1.8f
                RealtimeVoicePhase.LISTENING -> 1.35f
                RealtimeVoicePhase.THINKING -> 2.1f
                else -> 0.75f
            }

            for (b in bloomBlobPaths.indices) {
                val blob = bloomBlobPaths[b]
                blob.reset()
                val freqA = if (b == 0) 3f else 5f
                val freqB = if (b == 0) 2f else 3f
                val amp = baseR * (0.06f + smoothEnergy * (0.24f - b * 0.05f))
                val shift = wavePhase * speedFactor * (if (b == 0) 1f else -1.15f) + b * 1.1f
                val petalR = baseR * (1.16f + b * 0.11f + smoothEnergy * 0.18f)

                for (p in 0..points) {
                    val theta = p * thetaStep
                    val harmonic = sin(theta * freqA + shift) * 0.65f +
                        cos(theta * freqB - shift * 0.8f) * 0.35f
                    val r = petalR + amp * harmonic
                    val px = cx + r * cos(theta)
                    val py = cy + r * sin(theta)
                    if (p == 0) blob.moveTo(px, py) else blob.lineTo(px, py)
                }
                blob.close()
                drawPath(
                    path = blob,
                    brush = Brush.radialGradient(
                        colors = if (b == 0) {
                            listOf(
                                Color(0x55FFFFFF),
                                Color(0x388DEB75),
                                Color(0x14FFFFFF)
                            )
                        } else {
                            listOf(
                                Color(0x42D8FFE6),
                                Color(0x2843C86A),
                                Color.Transparent
                            )
                        },
                        center = Offset(cx, cy),
                        radius = petalR + amp
                    )
                )
            }

            // 3. Designer White -> Emerald Gradient Sweep Aura Ribbons
            val ribbonGradient = Brush.sweepGradient(
                colorStops = arrayOf(
                    0.00f to Color.White.copy(alpha = 0.92f),
                    0.22f to EmeraldBright.copy(alpha = 0.78f),
                    0.48f to Color(0xFFE9FFF2).copy(alpha = 0.90f),
                    0.74f to VoiceForestGreen.copy(alpha = 0.55f),
                    1.00f to Color.White.copy(alpha = 0.92f)
                ),
                center = Offset(cx, cy)
            )
            for (idx in designerRibbons.indices) {
                val path = designerRibbons[idx]
                path.reset()
                val freq = (4 + idx * 2).toFloat()
                val ampPx = baseR * (0.032f + smoothEnergy * (0.22f - idx * 0.03f))
                val shift = wavePhase * speedFactor * (if (idx % 2 == 0) 1.2f else -1.45f) + idx * 0.85f
                val ringR = baseR * (1.06f + idx * 0.13f + smoothEnergy * 0.16f)

                for (p in 0..points) {
                    val theta = p * thetaStep
                    val harmonic = sin(theta * freq + shift) * (0.72f + 0.28f * cos(theta * 3f - wavePhase))
                    val r = ringR + ampPx * harmonic
                    val px = cx + r * cos(theta)
                    val py = cy + r * sin(theta)
                    if (p == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(
                    path = path,
                    brush = ribbonGradient,
                    alpha = (0.78f - idx * 0.20f).coerceIn(0.24f, 0.85f),
                    style = Stroke(
                        width = (2.6f - idx * 0.45f).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                )
            }

            // 4. Orbiting Luminous White-Mint Voice Motes
            val moteCount = 10
            for (m in 0 until moteCount) {
                val angle = wavePhase * 0.55f + (m * (2f * PI.toFloat() / moteCount))
                val dist = baseR * (1.36f + smoothEnergy * 0.30f + 0.06f * sin(wavePhase * 2f + m))
                val mx = cx + dist * cos(angle)
                val my = cy + dist * sin(angle)
                val dotRadius = (1.6f + smoothEnergy * 2.1f).dp.toPx()
                drawCircle(
                    color = if (m % 2 == 0) Color.White.copy(alpha = 0.72f) else EmeraldBright.copy(alpha = 0.75f),
                    radius = dotRadius,
                    center = Offset(mx, my)
                )
            }

            // 5. Pearlescent White-Center + Fresh Mint-Emerald Rim Orb Core (never muddy dark green!)
            val coreR = baseR * (0.94f + smoothEnergy * 0.11f)
            val driftX = cos(wavePhase) * coreR * 0.18f
            val driftY = sin(wavePhase) * coreR * 0.16f
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.00f to Color.White,
                        0.42f to Color(0xFFF3FFF7),
                        0.72f to Color(0xFFA7F3C0),
                        0.91f to Color(0xFF4ADE80),
                        1.00f to Color(0xFF16A34A)
                    ),
                    center = Offset(cx - coreR * 0.18f + driftX, cy - coreR * 0.18f + driftY),
                    radius = coreR * 1.18f
                ),
                radius = coreR,
                center = Offset(cx, cy)
            )
            // Crisp specular glass rim arc
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        Color(0x558DEB75),
                        Color.White.copy(alpha = 0.45f)
                    )
                ),
                radius = coreR,
                center = Offset(cx, cy),
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

        Image(
            painter = painterResource(id = R.drawable.ekuu_cutout_idle),
            contentDescription = "Ekuu AI Coach",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size((98f + smoothEnergy * 18f).dp)
        )
    }
}

@Composable
private fun VoiceTranscriptBubble(entry: RealtimeTranscriptEntry) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (entry.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = if (entry.isUser) 16.dp else 6.dp,
                topEnd = if (entry.isUser) 6.dp else 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 16.dp
            ),
            color = if (entry.isUser) EmeraldElectric.copy(alpha = 0.20f) else Color(0xCC0D1B12),
            border = BorderStroke(
                1.dp,
                if (entry.isUser) EmeraldBright.copy(alpha = 0.45f) else Color(0x24FFFFFF)
            ),
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = if (entry.isUser) "You" else "Ekuu",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (entry.isUser) VoiceMintHighlight else EmeraldBright
                )
                Text(
                    text = entry.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = VoiceSoftWhite
                )
            }
        }
    }
}
