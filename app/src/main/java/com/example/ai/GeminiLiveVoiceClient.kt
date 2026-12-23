@file:OptIn(PublicPreviewAPI::class)

package com.example.ai

import android.content.Context
import android.media.AudioManager
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AudioTranscriptionConfig
import com.google.firebase.ai.type.FunctionResponsePart
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.LiveSession
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.liveAudioConversationConfig
import com.google.firebase.ai.type.liveGenerationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiLiveVoice"

/**
 * Free real-time bidirectional native-audio AI Voice client powered directly by
 * Firebase AI Logic Live API (`liveModel`) using Google's native female HD voice (`AOEDE`).
 * Requires ZERO paid OpenAI API key and speaks fluent Hindi, Hinglish, and English naturally.
 */
class GeminiLiveVoiceClient(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(RealtimeVoiceUiState())
    val state: StateFlow<RealtimeVoiceUiState> = _state.asStateFlow()

    @Volatile
    private var liveSession: LiveSession? = null
    private var sessionJob: Job? = null
    private var audioWaveDecayJob: Job? = null
    private var prevAudioMode: Int? = null
    private var prevSpeakerOn: Boolean? = null
    private var prevMicMute: Boolean? = null

    fun startSession(
        studentContext: StudentFocusContext,
        yesterdayMinutes: Int,
        last7DaysMinutes: Int,
        toolExecutor: EkuuPlannerActionExecutor?,
        onFallbackNeeded: (reason: String) -> Unit
    ) {
        sessionJob?.cancel()
        audioWaveDecayJob?.cancel()
        closeSessionResources()

        _state.value = RealtimeVoiceUiState(
            phase = RealtimeVoicePhase.CONNECTING,
            connectionLabel = "Gemini Live Audio",
            statusDetail = "Connecting Ekuu Live HD Voice...",
            transcript = emptyList()
        )

        val indianAccentInstructions = buildString {
            appendLine(
                RealtimeProtocolHelper.buildHinglishSystemPrompt(
                    context = studentContext,
                    yesterdayMinutes = yesterdayMinutes,
                    last7DaysMinutes = last7DaysMinutes
                )
            )
            appendLine()
            appendLine("CRITICAL VOCAL ACCENT & PRONUNCIATION INSTRUCTION:")
            appendLine("- Speak with an authentic warm North Indian female vocal tone and natural Indian cadence.")
            appendLine("- Pronounce Hindi words ('haan', 'chalo', 'padhai', 'karte', 'samjho', 'yaar', 'bilkul') with genuine Indian Hindi phonetics (crisp dental t/d and aspirated kh/gh/bh) — NEVER speak Hindi words with a Western/US/British English accent.")
            appendLine("- Blend English study terms smoothly in an Indian English accent.")
        }

        sessionJob = scope.launch {
            val userAcc = StringBuilder()
            val assistantAcc = StringBuilder()
            var connectedModel: String? = null
            var lastErr: Throwable? = null

            configureVoiceAudioRouting()

            for ((modelName, langCode) in LIVE_AUDIO_MODELS) {
                try {
                    val speechCfg = if (langCode != null) {
                        SpeechConfig(voice = Voice("AOEDE"), languageCode = langCode)
                    } else {
                        SpeechConfig(voice = Voice("AOEDE"))
                    }
                    val liveModel = Firebase.ai(backend = GenerativeBackend.googleAI()).liveModel(
                        modelName = modelName,
                        generationConfig = liveGenerationConfig {
                            responseModality = ResponseModality.AUDIO
                            speechConfig = speechCfg
                            inputAudioTranscription = AudioTranscriptionConfig()
                            outputAudioTranscription = AudioTranscriptionConfig()
                        },
                        tools = listOf(EkuuPlannerTools.plannerTool),
                        systemInstruction = content { text(indianAccentInstructions) }
                    )

                    val connected = withTimeout(6_000L) {
                        liveModel.connect()
                    }
                    liveSession = connected
                    connectedModel = modelName
                    break
                } catch (ce: CancellationException) {
                    throw ce
                } catch (e: Exception) {
                    Log.w(TAG, "Gemini Live model $modelName unavailable: ${e.message}")
                    lastErr = e
                }
            }

            val activeSession = liveSession
            if (activeSession == null || connectedModel == null) {
                restoreVoiceAudioRouting()
                val msg = lastErr?.localizedMessage ?: "Live native audio model unavailable"
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    onFallbackNeeded(msg)
                }
                return@launch
            }

            _state.value = _state.value.copy(
                phase = RealtimeVoicePhase.LISTENING,
                connectionLabel = "Gemini Live HD",
                statusDetail = "Listening in Hindi, Hinglish & English..."
            )

            val convConfig = liveAudioConversationConfig {
                enableInterruptions = true
                functionCallHandler = { call ->
                    val resultJson = runBlocking(Dispatchers.IO) {
                        toolExecutor?.execute(call.name, call.args) ?: kotlinx.serialization.json.buildJsonObject {}
                    }
                    FunctionResponsePart(call.name, resultJson, call.id)
                }
                transcriptHandler = { inputTranscription, outputTranscription ->
                    val inText = inputTranscription?.text.orEmpty()
                    val outText = outputTranscription?.text.orEmpty()

                    if (inText.isNotEmpty()) {
                        // Commit previous assistant turn if still buffered
                        if (assistantAcc.isNotEmpty()) {
                            appendFinalTranscript(isUser = false, text = assistantAcc.toString())
                            assistantAcc.clear()
                        }
                        userAcc.append(inText)
                        val liveUser = userAcc.toString().trim()
                        _state.value = _state.value.copy(
                            phase = if (_state.value.isMuted) RealtimeVoicePhase.PAUSED else RealtimeVoicePhase.LISTENING,
                            statusDetail = "Listening...",
                            activeStreamingCaption = liveUser,
                            micLevel = 0.62f,
                            speakerLevel = 0f
                        )
                        scheduleWaveDecay()
                    }

                    if (outText.isNotEmpty()) {
                        // Commit user turn first when AI starts speaking
                        if (userAcc.isNotEmpty()) {
                            appendFinalTranscript(isUser = true, text = userAcc.toString())
                            userAcc.clear()
                        }
                        assistantAcc.append(outText)
                        val liveAi = assistantAcc.toString().trim()
                        _state.value = _state.value.copy(
                            phase = RealtimeVoicePhase.SPEAKING,
                            statusDetail = "Ekuu speaking · Interrupt anytime",
                            activeStreamingCaption = liveAi,
                            micLevel = 0f,
                            speakerLevel = 0.72f
                        )
                        scheduleWaveDecay(finalizeAi = assistantAcc)
                    }
                }
                goAwayHandler = {
                    Log.w(TAG, "Gemini Live GoAway received")
                }
            }

            try {
                activeSession.startAudioConversation(convConfig)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.w(TAG, "Gemini Live audio conversation ended/failed: ${e.message}")
                if (assistantAcc.isNotEmpty()) {
                    appendFinalTranscript(isUser = false, text = assistantAcc.toString())
                    assistantAcc.clear()
                }
                closeSessionResources()
                restoreVoiceAudioRouting()
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    onFallbackNeeded(e.localizedMessage ?: "Live audio stream interrupted")
                }
            }
        }
    }

    fun setMuted(muted: Boolean) {
        runCatching {
            val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            am?.isMicrophoneMute = muted
        }
        _state.value = _state.value.copy(
            isMuted = muted,
            phase = if (muted) RealtimeVoicePhase.PAUSED else RealtimeVoicePhase.LISTENING,
            statusDetail = if (muted) "Mic muted" else "Listening in Hindi, Hinglish & English..."
        )
    }

    fun stopSession() {
        sessionJob?.cancel()
        audioWaveDecayJob?.cancel()
        closeSessionResources()
        restoreVoiceAudioRouting()
        _state.value = RealtimeVoiceUiState(phase = RealtimeVoicePhase.IDLE)
    }

    fun release() {
        stopSession()
        scope.cancel()
    }

    private fun scheduleWaveDecay(finalizeAi: StringBuilder? = null) {
        audioWaveDecayJob?.cancel()
        audioWaveDecayJob = scope.launch {
            delay(1_150L)
            if (finalizeAi != null && finalizeAi.isNotEmpty()) {
                val finalReply = finalizeAi.toString().trim()
                finalizeAi.clear()
                appendFinalTranscript(isUser = false, text = finalReply)
            }
            _state.value = _state.value.copy(
                phase = if (_state.value.isMuted) RealtimeVoicePhase.PAUSED else RealtimeVoicePhase.LISTENING,
                statusDetail = if (_state.value.isMuted) "Mic muted" else "Listening in Hindi, Hinglish & English...",
                micLevel = 0.08f,
                speakerLevel = 0f
            )
        }
    }

    private fun appendFinalTranscript(isUser: Boolean, text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        val current = _state.value.transcript
        val last = current.lastOrNull()
        val updated = if (last != null && last.isUser == isUser && last.text == clean) {
            current
        } else {
            (current + RealtimeTranscriptEntry(
                id = "${System.nanoTime()}_${if (isUser) 'u' else 'a'}",
                isUser = isUser,
                text = clean,
                isStreaming = false
            )).takeLast(40)
        }
        _state.value = _state.value.copy(transcript = updated)
    }

    private fun closeSessionResources() {
        val sess = liveSession
        liveSession = null
        if (sess != null) {
            runCatching { sess.stopAudioConversation() }
            scope.launch { runCatching { sess.close() } }
        }
    }

    private fun configureVoiceAudioRouting() {
        runCatching {
            val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            if (prevAudioMode == null) {
                prevAudioMode = am.mode
                @Suppress("DEPRECATION")
                prevSpeakerOn = am.isSpeakerphoneOn
                prevMicMute = am.isMicrophoneMute
            }
            am.mode = AudioManager.MODE_IN_COMMUNICATION
            @Suppress("DEPRECATION")
            am.isSpeakerphoneOn = true
            am.isMicrophoneMute = false
        }
    }

    private fun restoreVoiceAudioRouting() {
        runCatching {
            val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            prevMicMute?.let { am.isMicrophoneMute = it }
            prevAudioMode?.let { am.mode = it }
            @Suppress("DEPRECATION")
            prevSpeakerOn?.let { am.isSpeakerphoneOn = it }
            prevMicMute = null
            prevAudioMode = null
            prevSpeakerOn = null
        }
    }

    companion object {
        // Prefer production Live model with explicit hi-IN SpeechConfig first for authentic Indian vocal tone,
        // then fallback cleanly to preview native audio models with Indian vocal accent instruction.
        val LIVE_AUDIO_MODELS = listOf(
            "gemini-live-1" to "hi-IN",
            "gemini-2.5-flash-native-audio-preview-12-2025" to null,
            "gemini-2.5-flash-native-audio-preview-09-2025" to null,
            "gemini-live-2.5-flash-preview" to null
        )
    }
}
