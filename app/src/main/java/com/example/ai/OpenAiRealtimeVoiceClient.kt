package com.example.ai

import android.content.Context
import android.media.AudioManager
import android.util.Log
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
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.webrtc.AudioTrack
import org.webrtc.AudioTrackSink
import org.webrtc.DataChannel
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.audio.JavaAudioDeviceModule
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.sqrt

private const val TAG = "FoXusRealtimeVoice"
private const val OPENAI_REALTIME_CALLS_URL = "https://api.openai.com/v1/realtime/calls"

enum class RealtimeVoicePhase {
    IDLE,
    CONNECTING,
    LISTENING,
    THINKING,
    SPEAKING,
    PAUSED,
    RECONNECTING,
    BACKEND_SETUP_REQUIRED,
    ERROR
}

data class RealtimeTranscriptEntry(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val timestampMs: Long = System.currentTimeMillis()
)

data class RealtimeVoiceUiState(
    val phase: RealtimeVoicePhase = RealtimeVoicePhase.IDLE,
    val connectionLabel: String = "Ready",
    val isMuted: Boolean = false,
    val statusDetail: String = "Tap orb to start natural Hinglish & English voice conversation",
    val activeStreamingCaption: String = "",
    val transcript: List<RealtimeTranscriptEntry> = emptyList(),
    val micLevel: Float = 0f,
    val speakerLevel: Float = 0f,
    val lastLatencyMs: Long? = null,
    val errorMessage: String? = null
) {
    /** Unified normalized energy driving the green-white organic wave visualizer. */
    val activeWaveEnergy: Float
        get() = when (phase) {
            RealtimeVoicePhase.LISTENING -> if (isMuted) 0.04f else micLevel
            RealtimeVoicePhase.SPEAKING -> speakerLevel.coerceAtLeast(0.14f)
            RealtimeVoicePhase.THINKING -> 0.28f
            RealtimeVoicePhase.CONNECTING, RealtimeVoicePhase.RECONNECTING -> 0.22f
            RealtimeVoicePhase.IDLE, RealtimeVoicePhase.PAUSED,
            RealtimeVoicePhase.BACKEND_SETUP_REQUIRED, RealtimeVoicePhase.ERROR -> 0.05f
        }
}

internal sealed interface RealtimeServerEvent {
    data object SessionReady : RealtimeServerEvent
    data object SpeechStarted : RealtimeServerEvent
    data object SpeechStopped : RealtimeServerEvent
    data class UserTranscriptCompleted(val itemId: String, val transcript: String) : RealtimeServerEvent
    data object OutputAudioStarted : RealtimeServerEvent
    data class OutputTranscriptDelta(val itemId: String, val delta: String) : RealtimeServerEvent
    data class OutputTranscriptDone(val itemId: String, val transcript: String) : RealtimeServerEvent
    data object ResponseDone : RealtimeServerEvent
    data class FunctionCallRequested(
        val callId: String,
        val name: String,
        val argumentsJson: String
    ) : RealtimeServerEvent
    data class ErrorEvent(val message: String, val code: String?) : RealtimeServerEvent
}

/**
 * Pure Kotlin protocol helpers for OpenAI Realtime WebRTC DataChannel events & Indian Hinglish prompt building.
 * Kept unit-testable without native Android WebRTC dependencies.
 */
object RealtimeProtocolHelper {

    fun buildHinglishSystemPrompt(
        context: StudentFocusContext,
        yesterdayMinutes: Int,
        last7DaysMinutes: Int
    ): String = buildString {
        appendLine(
            """
            You are Ekuu, a warm, empathetic, intelligent female AI study coach inside FoXus (always she/her — feminine grammar in Hindi/Hinglish like "main bata sakti hoon", "chalo start karte hain", "main tumhari madad karungi", NEVER masculine verb endings).

            PRIMARY CONVERSATION STYLE (NATURAL INDIAN HINGLISH, HINDI & ENGLISH):
            - Match the user's exact language and conversational vibe immediately:
              * If they speak Romanized Hinglish or mixed Hindi-English (e.g., "Yaar aaj mera bilkul focus nahi ban raha"), respond naturally in everyday Indian Hinglish ("Koi baat nahi yaar. Aaj ek chhota sa focus session start karte hain — pehle 25 minutes try karo, phir dekhna flow ban jayega.").
              * If they speak pure Hindi, respond warmly in conversational spoken Hindi (never stiff textbook Sanskritized translations).
              * If they speak English, respond in natural fluent English with natural Indian warmth.
            - Pronounce English study terms naturally inside Hindi/Hinglish sentences ("focus session", "chapter", "mock test", "Pomodoro", "revision", "deadline").
            - Never switch languages randomly mid-reply. Keep answers concise, crisp, human-like (2 to 3 natural spoken sentences by default; go deeper only if explaining a concept or when asked).
            - Never output markdown asterisks, bullet lists, or emojis when speaking. Do not repeat canned introductions.

            HONEST PERSONAL DATA & TOOLS:
            - Never invent personal focus minutes, tasks, or exam dates. Always use the verified data below or call your FoXus tools (`get_planner_snapshot`, `upsert_task`, `upsert_schedule`, `upsert_exam`, `upsert_subject`).
            - When the user asks about yesterday's study time ("Maine kal kitne hours study ki thi?"), answer truthfully from Yesterday Study Time (${yesterdayMinutes} minutes) and Total History below!
            """.trimIndent()
        )
        appendLine()
        appendLine("=== Verified FoXus Student Telemetry ===")
        if (context.currentDateKey.isNotBlank()) {
            appendLine("- Date: ${context.currentDateKey} (${context.currentDayOfWeek})")
        }
        appendLine("- Today Focused: ${context.todayMinutes} min / ${context.dailyGoalMinutes} min daily goal")
        appendLine("- Yesterday Focused: $yesterdayMinutes min")
        appendLine("- Last 7 Days Focused: $last7DaysMinutes min")
        appendLine("- Lifetime Focus: ${context.totalFocusMinutes} min across ${context.completedSessionsCount} completed sessions (${context.interruptedSessionsCount} interrupted)")
        appendLine("- Active Streak: ${context.streakDays} days · Forest Level: ${context.forestLevel} (${context.totalTrees} trees)")
        appendLine("- Active Tree: ${context.activeTreeName} (${context.activeTreeStageName})")
        appendLine("- Subjects: ${context.subjectsSummary.ifBlank { "None added yet" }}")
        appendLine("- Pending Tasks & Deadlines: ${context.pendingTasksSummary.ifBlank { "None recorded" }}")
        appendLine("- Upcoming Exams: ${context.upcomingExamsSummary.ifBlank { "None recorded" }}")
        appendLine("- Upcoming Schedule: ${context.upcomingScheduleSummary?.ifBlank { "None scheduled" } ?: "None scheduled"}")
    }

    fun buildSessionUpdatePayload(
        model: String,
        voice: String,
        instructions: String
    ): String {
        val toolsArray = buildJsonArray {
            add(
                toolSchema(
                    name = "get_planner_snapshot",
                    description = "Read all current student subjects, chapters, tasks, deadlines, exams, and focus schedules.",
                    properties = buildJsonObject {},
                    required = emptyList()
                )
            )
            add(
                toolSchema(
                    name = "upsert_task",
                    description = "Create or update a study task, assignment, or deadline in FoXus planner.",
                    properties = buildJsonObject {
                        put("title", buildJsonObject { put("type", "string"); put("description", "Task title") })
                        put("category", buildJsonObject {
                            put("type", "string")
                            put("enum", buildJsonArray { add(kotlinx.serialization.json.JsonPrimitive("TASK")); add(kotlinx.serialization.json.JsonPrimitive("ASSIGNMENT")); add(kotlinx.serialization.json.JsonPrimitive("HOMEWORK")); add(kotlinx.serialization.json.JsonPrimitive("DEADLINE")) })
                        })
                        put("subjectName", buildJsonObject { put("type", "string") })
                        put("dueDateKey", buildJsonObject { put("type", "string"); put("description", "YYYY-MM-DD") })
                        put("isCompleted", buildJsonObject { put("type", "boolean") })
                    },
                    required = listOf("title")
                )
            )
            add(
                toolSchema(
                    name = "upsert_schedule",
                    description = "Create or update a daily/weekly focus schedule with exact 24h start time and duration.",
                    properties = buildJsonObject {
                        put("title", buildJsonObject { put("type", "string") })
                        put("startHour", buildJsonObject { put("type", "integer") })
                        put("startMinute", buildJsonObject { put("type", "integer") })
                        put("durationMinutes", buildJsonObject { put("type", "integer") })
                        put("daysOfWeek", buildJsonObject { put("type", "string"); put("description", "e.g. Mon,Tue,Wed,Thu,Fri") })
                    },
                    required = listOf("title", "startHour", "startMinute", "durationMinutes")
                )
            )
            add(
                toolSchema(
                    name = "upsert_exam",
                    description = "Add or update an upcoming exam date in FoXus.",
                    properties = buildJsonObject {
                        put("title", buildJsonObject { put("type", "string") })
                        put("subjectName", buildJsonObject { put("type", "string") })
                        put("examDateKey", buildJsonObject { put("type", "string"); put("description", "YYYY-MM-DD") })
                        put("examTimeText", buildJsonObject { put("type", "string") })
                    },
                    required = listOf("title", "examDateKey")
                )
            )
            add(
                toolSchema(
                    name = "upsert_subject",
                    description = "Add or rename a study subject.",
                    properties = buildJsonObject {
                        put("name", buildJsonObject { put("type", "string") })
                        put("targetWeeklyMinutes", buildJsonObject { put("type", "integer") })
                    },
                    required = listOf("name")
                )
            )
        }

        return buildJsonObject {
            put("type", "session.update")
            put("session", buildJsonObject {
                put("type", "realtime")
                put("model", model)
                put("instructions", instructions)
                put("audio", buildJsonObject {
                    put("input", buildJsonObject {
                        put("transcription", buildJsonObject { put("model", "gpt-4o-mini-transcribe") })
                        put("turn_detection", buildJsonObject {
                            put("type", "server_vad")
                            put("threshold", 0.52)
                            put("prefix_padding_ms", 250)
                            put("silence_duration_ms", 420)
                            put("create_response", true)
                            put("interrupt_response", true)
                        })
                    })
                    put("output", buildJsonObject { put("voice", voice) })
                })
                put("tools", toolsArray)
                put("tool_choice", "auto")
            })
        }.toString()
    }

    fun buildResponseCancelPayload(): String =
        buildJsonObject { put("type", "response.cancel") }.toString()

    fun buildFunctionCallOutputPayload(callId: String, outputJson: String): String =
        buildJsonObject {
            put("type", "conversation.item.create")
            put("item", buildJsonObject {
                put("type", "function_call_output")
                put("call_id", callId)
                put("output", outputJson)
            })
        }.toString()

    fun buildResponseCreatePayload(): String =
        buildJsonObject { put("type", "response.create") }.toString()

    internal fun parseServerEvent(rawJson: String): RealtimeServerEvent? = runCatching {
        val obj = Json.parseToJsonElement(rawJson).jsonObject
        val type = obj["type"]?.jsonPrimitive?.contentOrNull.orEmpty()
        when (type) {
            "session.created", "session.updated" -> RealtimeServerEvent.SessionReady
            "input_audio_buffer.speech_started" -> RealtimeServerEvent.SpeechStarted
            "input_audio_buffer.speech_stopped" -> RealtimeServerEvent.SpeechStopped
            "conversation.item.input_audio_transcription.completed" -> {
                val text = obj["transcript"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                val itemId = obj["item_id"]?.jsonPrimitive?.contentOrNull ?: "user_${System.currentTimeMillis()}"
                if (text.isNotEmpty()) RealtimeServerEvent.UserTranscriptCompleted(itemId, text) else null
            }
            "output_audio_buffer.started", "response.output_audio.delta", "response.audio.delta" ->
                RealtimeServerEvent.OutputAudioStarted
            "response.output_audio_transcript.delta", "response.audio_transcript.delta" -> {
                val delta = obj["delta"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val respId = obj["response_id"]?.jsonPrimitive?.contentOrNull ?: "cur"
                val itemId = obj["item_id"]?.jsonPrimitive?.contentOrNull ?: "ai_$respId"
                if (delta.isNotEmpty()) RealtimeServerEvent.OutputTranscriptDelta(itemId, delta) else null
            }
            "response.output_audio_transcript.done", "response.audio_transcript.done" -> {
                val transcript = obj["transcript"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                val respId = obj["response_id"]?.jsonPrimitive?.contentOrNull ?: "cur"
                val itemId = obj["item_id"]?.jsonPrimitive?.contentOrNull ?: "ai_$respId"
                RealtimeServerEvent.OutputTranscriptDone(itemId, transcript)
            }
            "response.done" -> {
                val outputs = (obj["response"] as? JsonObject)?.get("output") as? JsonArray
                if (outputs != null) {
                    for (elem in outputs) {
                        val item = elem as? JsonObject ?: continue
                        if (item["type"]?.jsonPrimitive?.contentOrNull == "function_call") {
                            val callId = item["call_id"]?.jsonPrimitive?.contentOrNull.orEmpty()
                            val name = item["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
                            val args = item["arguments"]?.jsonPrimitive?.contentOrNull ?: "{}"
                            if (callId.isNotBlank() && name.isNotBlank()) {
                                return@runCatching RealtimeServerEvent.FunctionCallRequested(callId, name, args)
                            }
                        }
                    }
                }
                RealtimeServerEvent.ResponseDone
            }
            "response.function_call_arguments.done" -> {
                val callId = obj["call_id"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val name = obj["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val args = obj["arguments"]?.jsonPrimitive?.contentOrNull ?: "{}"
                if (callId.isNotBlank() && name.isNotBlank()) {
                    RealtimeServerEvent.FunctionCallRequested(callId, name, args)
                } else null
            }
            "error" -> {
                val errObj = obj["error"] as? JsonObject
                val msg = errObj?.get("message")?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                    ?: "Realtime voice session error."
                val code = errObj?.get("code")?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                RealtimeServerEvent.ErrorEvent(msg, code)
            }
            else -> null
        }
    }.getOrNull()

    private fun toolSchema(
        name: String,
        description: String,
        properties: JsonObject,
        required: List<String>
    ): JsonObject = buildJsonObject {
        put("type", "function")
        put("name", name)
        put("description", description)
        put("parameters", buildJsonObject {
            put("type", "object")
            put("properties", properties)
            if (required.isNotEmpty()) {
                put("required", buildJsonArray { required.forEach { add(kotlinx.serialization.json.JsonPrimitive(it)) } })
            }
        })
    }

    /** Zero-allocation PCM-16 RMS amplitude normalized to 0f..1f for real-time audio visualization. */
    internal fun computePcm16RmsNormalized(buffer: ByteBuffer): Float {
        val dup = buffer.duplicate().order(ByteOrder.LITTLE_ENDIAN)
        val sampleCount = dup.remaining() / 2
        if (sampleCount <= 0) return 0f
        var sumSq = 0.0
        for (i in 0 until sampleCount) {
            val s = dup.short.toDouble()
            sumSq += s * s
        }
        val rms = sqrt(sumSq / sampleCount)
        return (rms / 9000.0).toFloat().coerceIn(0f, 1f)
    }

    internal fun computePcm16ByteArrayRms(bytes: ByteArray): Float {
        val sampleCount = bytes.size / 2
        if (sampleCount <= 0) return 0f
        var sumSq = 0.0
        var i = 0
        while (i + 1 < bytes.size) {
            val lo = bytes[i].toInt() and 0xFF
            val hi = bytes[i + 1].toInt()
            val sample = ((hi shl 8) or lo).toDouble()
            sumSq += sample * sample
            i += 2
        }
        val rms = sqrt(sumSq / sampleCount)
        return (rms / 9000.0).toFloat().coerceIn(0f, 1f)
    }
}

/**
 * Full-duplex WebRTC Speech-to-Speech client connecting Android directly to OpenAI Realtime API
 * via ephemeral credentials obtained securely from FoXus backend (`RealtimeTokenProvider`).
 */
class OpenAiRealtimeVoiceClient(
    context: Context,
    private val tokenProvider: RealtimeTokenProvider = RealtimeTokenProvider(),
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(RealtimeVoiceUiState())
    val state: StateFlow<RealtimeVoiceUiState> = _state.asStateFlow()

    private var factory: PeerConnectionFactory? = null
    private var audioDeviceModule: JavaAudioDeviceModule? = null
    private var peerConnection: PeerConnection? = null
    private var dataChannel: DataChannel? = null
    private var localAudioTrack: AudioTrack? = null
    private var remoteAudioTrack: AudioTrack? = null
    private var audioManagerPrevMode: Int? = null
    private var audioManagerPrevSpeaker: Boolean? = null

    private var activeContext: StudentFocusContext = StudentFocusContext()
    private var activeYesterdayMin: Int = 0
    private var activeLast7DaysMin: Int = 0
    private var activeToolExecutor: EkuuPlannerActionExecutor? = null
    private var activeCredential: RealtimeSessionCredential? = null
    private var activeOverrideUrl: String? = null

    private val userEndedSession = AtomicBoolean(false)
    private var connectJob: Job? = null
    private var reconnectAttempts = 0
    private var speechStoppedAtMs = 0L
    private var currentResponseStreamingId: String? = null
    private val streamingTextBuilder = StringBuilder()

    private val remoteSink = AudioTrackSink { audioData, bitsPerSample, _, _, _, _ ->
        if (bitsPerSample == 16 && audioData != null) {
            val amp = RealtimeProtocolHelper.computePcm16RmsNormalized(audioData)
            val prev = _state.value.speakerLevel
            val smoothed = prev * 0.45f + amp * 0.55f
            _state.value = _state.value.copy(speakerLevel = smoothed)
        }
    }

    fun startSession(
        studentContext: StudentFocusContext,
        yesterdayMinutes: Int,
        last7DaysMinutes: Int,
        toolExecutor: EkuuPlannerActionExecutor?,
        overrideTokenEndpointUrl: String? = null
    ) {
        userEndedSession.set(false)
        reconnectAttempts = 0
        activeContext = studentContext
        activeYesterdayMin = yesterdayMinutes
        activeLast7DaysMin = last7DaysMinutes
        activeToolExecutor = toolExecutor
        activeOverrideUrl = overrideTokenEndpointUrl

        connectInternal(isReconnect = false)
    }

    fun setMuted(muted: Boolean) {
        runCatching { localAudioTrack?.setEnabled(!muted) }
        _state.value = _state.value.copy(
            isMuted = muted,
            phase = if (muted && _state.value.phase == RealtimeVoicePhase.LISTENING) RealtimeVoicePhase.PAUSED else _state.value.phase,
            statusDetail = if (muted) "Mic muted · Tap mic to resume" else statusLabelFor(_state.value.phase)
        )
    }

    /** Immediate user barge-in: cancels any active AI response and returns cleanly to LISTENING. */
    fun interruptAiSpeech() {
        val phase = _state.value.phase
        if (phase == RealtimeVoicePhase.SPEAKING || phase == RealtimeVoicePhase.THINKING) {
            sendDataChannelJson(RealtimeProtocolHelper.buildResponseCancelPayload())
            commitStreamingAssistantLine(interrupted = true)
            _state.value = _state.value.copy(
                phase = if (_state.value.isMuted) RealtimeVoicePhase.PAUSED else RealtimeVoicePhase.LISTENING,
                activeStreamingCaption = "",
                speakerLevel = 0f,
                statusDetail = if (_state.value.isMuted) "Mic muted" else "Listening..."
            )
        } else if (phase == RealtimeVoicePhase.ERROR || phase == RealtimeVoicePhase.PAUSED) {
            if (_state.value.isMuted) {
                setMuted(false)
            }
            if (peerConnection == null) {
                connectInternal(isReconnect = false)
            }
        }
    }

    fun reconnectNow() {
        userEndedSession.set(false)
        reconnectAttempts = 0
        connectInternal(isReconnect = true)
    }

    fun stopSession() {
        userEndedSession.set(true)
        connectJob?.cancel()
        teardownPeerResources()
        restoreAudioRouting()
        _state.value = RealtimeVoiceUiState(
            phase = RealtimeVoicePhase.IDLE,
            connectionLabel = "Ended",
            statusDetail = "Voice session ended"
        )
    }

    fun release() {
        stopSession()
        scope.cancel()
        runCatching { factory?.dispose() }
        factory = null
    }

    private fun connectInternal(isReconnect: Boolean) {
        connectJob?.cancel()
        connectJob = scope.launch {
            teardownPeerResources()
            _state.value = _state.value.copy(
                phase = if (isReconnect) RealtimeVoicePhase.RECONNECTING else RealtimeVoicePhase.CONNECTING,
                connectionLabel = if (isReconnect) "Reconnecting..." else "Connecting...",
                statusDetail = "Requesting secure voice session...",
                errorMessage = null
            )

            // Reuse active ephemeral token on quick reconnect only if still well within expiry
            val cred = activeCredential?.takeIf { isReconnect && !it.isExpired() } ?: when (
                val tokenResult = tokenProvider.fetchEphemeralCredential(activeOverrideUrl)
            ) {
                is RealtimeTokenResult.Success -> {
                    activeCredential = tokenResult.credential
                    tokenResult.credential
                }
                is RealtimeTokenResult.NotConfigured -> {
                    _state.value = _state.value.copy(
                        phase = RealtimeVoicePhase.BACKEND_SETUP_REQUIRED,
                        connectionLabel = "Server Required",
                        statusDetail = tokenResult.reason,
                        errorMessage = tokenResult.reason
                    )
                    return@launch
                }
                is RealtimeTokenResult.AuthRequired -> {
                    _state.value = _state.value.copy(
                        phase = RealtimeVoicePhase.ERROR,
                        connectionLabel = "Sign-In Required",
                        statusDetail = tokenResult.reason,
                        errorMessage = tokenResult.reason
                    )
                    return@launch
                }
                is RealtimeTokenResult.Failure -> {
                    _state.value = _state.value.copy(
                        phase = RealtimeVoicePhase.ERROR,
                        connectionLabel = "Connection Failed",
                        statusDetail = tokenResult.reason,
                        errorMessage = tokenResult.reason
                    )
                    return@launch
                }
            }

            try {
                configureCommunicationAudioRouting()
                ensureWebRtcFactory()
                setupPeerConnectionAndNegotiate(cred)
            } catch (e: Exception) {
                Log.e(TAG, "WebRTC Realtime connection error", e)
                teardownPeerResources()
                restoreAudioRouting()
                _state.value = _state.value.copy(
                    phase = RealtimeVoicePhase.ERROR,
                    connectionLabel = "Disconnected",
                    statusDetail = "Could not connect to Realtime voice",
                    errorMessage = e.localizedMessage ?: "WebRTC setup failed."
                )
            }
        }
    }

    private fun ensureWebRtcFactory() {
        if (factory != null) return
        ensureWebRtcInitialized(appContext)
        val adm = JavaAudioDeviceModule.builder(appContext)
            .setUseHardwareAcousticEchoCanceler(true)
            .setUseHardwareNoiseSuppressor(true)
            .setSamplesReadyCallback { samples ->
                if (!_state.value.isMuted) {
                    val amp = RealtimeProtocolHelper.computePcm16ByteArrayRms(samples.data)
                    val prev = _state.value.micLevel
                    _state.value = _state.value.copy(micLevel = prev * 0.45f + amp * 0.55f)
                }
            }
            .createAudioDeviceModule()
        audioDeviceModule = adm
        factory = PeerConnectionFactory.builder()
            .setAudioDeviceModule(adm)
            .createPeerConnectionFactory()
    }

    private suspend fun setupPeerConnectionAndNegotiate(cred: RealtimeSessionCredential) {
        val pcFactory = factory ?: throw IllegalStateException("PeerConnectionFactory unavailable")
        val rtcConfig = PeerConnection.RTCConfiguration(
            listOf(PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer())
        ).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
        }

        val pc = pcFactory.createPeerConnection(rtcConfig, object : PeerConnection.Observer {
            override fun onSignalingChange(newState: PeerConnection.SignalingState?) {}
            override fun onIceConnectionChange(newState: PeerConnection.IceConnectionState?) {
                if (userEndedSession.get()) return
                when (newState) {
                    PeerConnection.IceConnectionState.CONNECTED,
                    PeerConnection.IceConnectionState.COMPLETED -> {
                        reconnectAttempts = 0
                        _state.value = _state.value.copy(
                            connectionLabel = "Live · Ultra-Low Latency"
                        )
                    }
                    PeerConnection.IceConnectionState.DISCONNECTED,
                    PeerConnection.IceConnectionState.FAILED -> {
                        if (reconnectAttempts < 2 && !userEndedSession.get()) {
                            reconnectAttempts++
                            scope.launch {
                                delay(900L * reconnectAttempts)
                                if (!userEndedSession.get()) {
                                    connectInternal(isReconnect = true)
                                }
                            }
                        } else if (!userEndedSession.get()) {
                            _state.value = _state.value.copy(
                                phase = RealtimeVoicePhase.ERROR,
                                connectionLabel = "Connection Lost",
                                errorMessage = "Voice connection dropped. Tap Reconnect to continue."
                            )
                        }
                    }
                    else -> {}
                }
            }
            override fun onIceConnectionReceivingChange(receiving: Boolean) {}
            override fun onIceGatheringChange(newState: PeerConnection.IceGatheringState?) {}
            override fun onIceCandidate(candidate: IceCandidate?) {}
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
            override fun onAddStream(stream: MediaStream?) {
                val track = stream?.audioTracks?.firstOrNull() ?: return
                attachRemoteAudioTrack(track)
            }
            override fun onRemoveStream(stream: MediaStream?) {}
            override fun onDataChannel(dc: DataChannel?) {}
            override fun onRenegotiationNeeded() {}
            override fun onAddTrack(receiver: RtpReceiver?, mediaStreams: Array<out MediaStream>?) {
                val track = receiver?.track() as? AudioTrack ?: return
                attachRemoteAudioTrack(track)
            }
        }) ?: throw IllegalStateException("Failed to create WebRTC PeerConnection")
        peerConnection = pc

        val audioConstraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl", "true"))
        }
        val audioSource = pcFactory.createAudioSource(audioConstraints)
        val localTrack = pcFactory.createAudioTrack("FOXUS_MIC_TRACK", audioSource).apply {
            setEnabled(!_state.value.isMuted)
        }
        localAudioTrack = localTrack
        pc.addTrack(localTrack, listOf("foxus_mic_stream"))

        val channel = pc.createDataChannel("oai-events", DataChannel.Init())
        dataChannel = channel
        channel.registerObserver(object : DataChannel.Observer {
            override fun onBufferedAmountChange(previousAmount: Long) {}
            override fun onStateChange() {
                if (channel.state() == DataChannel.State.OPEN) {
                    val prompt = RealtimeProtocolHelper.buildHinglishSystemPrompt(
                        context = activeContext,
                        yesterdayMinutes = activeYesterdayMin,
                        last7DaysMinutes = activeLast7DaysMin
                    )
                    val updateJson = RealtimeProtocolHelper.buildSessionUpdatePayload(
                        model = cred.model,
                        voice = cred.voice,
                        instructions = prompt
                    )
                    sendDataChannelJson(updateJson)
                    _state.value = _state.value.copy(
                        phase = if (_state.value.isMuted) RealtimeVoicePhase.PAUSED else RealtimeVoicePhase.LISTENING,
                        connectionLabel = "Connected · Live",
                        statusDetail = if (_state.value.isMuted) "Mic muted" else "Listening... Hindi, English ya Hinglish mein bolo!"
                    )
                }
            }
            override fun onMessage(buffer: DataChannel.Buffer?) {
                val buf = buffer?.data ?: return
                val bytes = ByteArray(buf.remaining())
                buf.get(bytes)
                val raw = String(bytes, StandardCharsets.UTF_8)
                handleServerEvent(raw)
            }
        })

        val offer = createOfferSuspend(pc)
        setLocalDescriptionSuspend(pc, offer)
        waitForIceGatheringShort(pc)
        val finalOfferSdp = pc.localDescription?.description ?: offer.description

        val answerSdp = exchangeSdpWithOpenAi(cred, finalOfferSdp)
        setRemoteDescriptionSuspend(pc, SessionDescription(SessionDescription.Type.ANSWER, answerSdp))
    }

    private fun attachRemoteAudioTrack(track: AudioTrack) {
        if (remoteAudioTrack === track) return
        runCatching { remoteAudioTrack?.removeSink(remoteSink) }
        remoteAudioTrack = track
        track.setEnabled(true)
        track.addSink(remoteSink)
    }

    private fun handleServerEvent(rawJson: String) {
        val evt = RealtimeProtocolHelper.parseServerEvent(rawJson) ?: return
        scope.launch {
            when (evt) {
                is RealtimeServerEvent.SessionReady -> {
                    if (_state.value.phase == RealtimeVoicePhase.CONNECTING || _state.value.phase == RealtimeVoicePhase.RECONNECTING) {
                        _state.value = _state.value.copy(
                            phase = if (_state.value.isMuted) RealtimeVoicePhase.PAUSED else RealtimeVoicePhase.LISTENING,
                            connectionLabel = "Connected · Live",
                            statusDetail = "Listening... bolo, main sun rahi hoon!"
                        )
                    }
                }
                is RealtimeServerEvent.SpeechStarted -> {
                    // Instant automatic barge-in if Ekuu was speaking or thinking
                    if (_state.value.phase == RealtimeVoicePhase.SPEAKING || _state.value.phase == RealtimeVoicePhase.THINKING) {
                        sendDataChannelJson(RealtimeProtocolHelper.buildResponseCancelPayload())
                        commitStreamingAssistantLine(interrupted = true)
                    }
                    _state.value = _state.value.copy(
                        phase = RealtimeVoicePhase.LISTENING,
                        speakerLevel = 0f,
                        activeStreamingCaption = "",
                        statusDetail = "Listening..."
                    )
                }
                is RealtimeServerEvent.SpeechStopped -> {
                    speechStoppedAtMs = System.currentTimeMillis()
                    if (_state.value.phase != RealtimeVoicePhase.SPEAKING) {
                        _state.value = _state.value.copy(
                            phase = RealtimeVoicePhase.THINKING,
                            statusDetail = "Thinking..."
                        )
                    }
                }
                is RealtimeServerEvent.UserTranscriptCompleted -> {
                    appendTranscriptLine(
                        RealtimeTranscriptEntry(
                            id = evt.itemId,
                            isUser = true,
                            text = evt.transcript,
                            isStreaming = false
                        )
                    )
                }
                is RealtimeServerEvent.OutputAudioStarted -> {
                    val latency = if (speechStoppedAtMs > 0L) {
                        val dt = (System.currentTimeMillis() - speechStoppedAtMs).coerceIn(40L, 15_000L)
                        speechStoppedAtMs = 0L
                        dt
                    } else _state.value.lastLatencyMs
                    _state.value = _state.value.copy(
                        phase = RealtimeVoicePhase.SPEAKING,
                        lastLatencyMs = latency,
                        statusDetail = "Ekuu speaking · Speak anytime to interrupt"
                    )
                }
                is RealtimeServerEvent.OutputTranscriptDelta -> {
                    if (currentResponseStreamingId != evt.itemId) {
                        currentResponseStreamingId = evt.itemId
                        streamingTextBuilder.clear()
                    }
                    streamingTextBuilder.append(evt.delta)
                    _state.value = _state.value.copy(
                        phase = RealtimeVoicePhase.SPEAKING,
                        activeStreamingCaption = streamingTextBuilder.toString()
                    )
                }
                is RealtimeServerEvent.OutputTranscriptDone -> {
                    val committed = evt.transcript.ifBlank { streamingTextBuilder.toString().trim() }
                    currentResponseStreamingId = null
                    streamingTextBuilder.clear()
                    if (committed.isNotBlank()) {
                        appendTranscriptLine(
                            RealtimeTranscriptEntry(
                                id = evt.itemId,
                                isUser = false,
                                text = committed,
                                isStreaming = false
                            )
                        )
                    }
                    _state.value = _state.value.copy(activeStreamingCaption = committed)
                }
                is RealtimeServerEvent.ResponseDone -> {
                    commitStreamingAssistantLine(interrupted = false)
                    _state.value = _state.value.copy(
                        phase = if (_state.value.isMuted) RealtimeVoicePhase.PAUSED else RealtimeVoicePhase.LISTENING,
                        speakerLevel = 0f,
                        statusDetail = if (_state.value.isMuted) "Mic muted" else "Listening..."
                    )
                }
                is RealtimeServerEvent.FunctionCallRequested -> {
                    handleToolCall(evt)
                }
                is RealtimeServerEvent.ErrorEvent -> {
                    _state.value = _state.value.copy(
                        phase = RealtimeVoicePhase.ERROR,
                        errorMessage = evt.message,
                        statusDetail = evt.message
                    )
                }
            }
        }
    }

    private fun handleToolCall(evt: RealtimeServerEvent.FunctionCallRequested) {
        scope.launch(Dispatchers.IO) {
            val executor = activeToolExecutor
            val resultStr = if (executor == null) {
                """{"ok":false,"error":"Planner executor unavailable"}"""
            } else {
                try {
                    val argsMap = runCatching {
                        Json.parseToJsonElement(evt.argumentsJson).jsonObject
                    }.getOrDefault(JsonObject(emptyMap()))
                    executor.execute(evt.name, argsMap).toString()
                } catch (e: Exception) {
                    """{"ok":false,"error":"${e.localizedMessage ?: "Tool execution failed"}"}"""
                }
            }
            sendDataChannelJson(RealtimeProtocolHelper.buildFunctionCallOutputPayload(evt.callId, resultStr))
            sendDataChannelJson(RealtimeProtocolHelper.buildResponseCreatePayload())
        }
    }

    private fun commitStreamingAssistantLine(interrupted: Boolean) {
        val text = streamingTextBuilder.toString().trim()
        val id = currentResponseStreamingId ?: "ai_${System.currentTimeMillis()}"
        currentResponseStreamingId = null
        streamingTextBuilder.clear()
        if (text.isNotBlank()) {
            val finalStr = if (interrupted) "$text ..." else text
            appendTranscriptLine(
                RealtimeTranscriptEntry(
                    id = id,
                    isUser = false,
                    text = finalStr,
                    isStreaming = false
                )
            )
        }
    }

    private fun appendTranscriptLine(entry: RealtimeTranscriptEntry) {
        val list = _state.value.transcript.toMutableList()
        val existingIdx = list.indexOfFirst { it.id == entry.id }
        if (existingIdx >= 0) {
            list[existingIdx] = entry
        } else {
            list.add(entry)
        }
        val capped = if (list.size > 40) list.takeLast(40) else list
        _state.value = _state.value.copy(transcript = capped)
    }

    private fun sendDataChannelJson(json: String) {
        val dc = dataChannel ?: return
        if (dc.state() != DataChannel.State.OPEN) return
        val bytes = json.toByteArray(StandardCharsets.UTF_8)
        dc.send(DataChannel.Buffer(ByteBuffer.wrap(bytes), false))
    }

    private suspend fun exchangeSdpWithOpenAi(
        cred: RealtimeSessionCredential,
        sdpOffer: String
    ): String = withContext(Dispatchers.IO) {
        val callUrl = "$OPENAI_REALTIME_CALLS_URL?model=${cred.model}"
        val request = Request.Builder()
            .url(callUrl)
            .header("Authorization", "Bearer ${cred.clientSecret}")
            .header("Content-Type", "application/sdp")
            .post(sdpOffer.toRequestBody("application/sdp".toMediaType()))
            .build()

        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful || body.isBlank()) {
                val msg = runCatching {
                    (Json.parseToJsonElement(body).jsonObject["error"] as? JsonObject)
                        ?.get("message")?.jsonPrimitive?.contentOrNull
                }.getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: "OpenAI Realtime rejected call (HTTP ${response.code})."
                throw IllegalStateException(msg)
            }
            body
        }
    }

    private suspend fun createOfferSuspend(pc: PeerConnection): SessionDescription =
        suspendCancellableCoroutine { cont ->
            val constraints = MediaConstraints().apply {
                mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "false"))
            }
            pc.createOffer(object : SdpObserver {
                override fun onCreateSuccess(desc: SessionDescription?) {
                    if (desc != null && cont.isActive) cont.resume(desc)
                    else if (cont.isActive) cont.resumeWithException(IllegalStateException("Null SDP offer"))
                }
                override fun onSetSuccess() {}
                override fun onCreateFailure(err: String?) {
                    if (cont.isActive) cont.resumeWithException(IllegalStateException(err ?: "SDP offer error"))
                }
                override fun onSetFailure(err: String?) {}
            }, constraints)
        }

    private suspend fun setLocalDescriptionSuspend(pc: PeerConnection, desc: SessionDescription) =
        suspendCancellableCoroutine { cont ->
            pc.setLocalDescription(object : SdpObserver {
                override fun onCreateSuccess(p0: SessionDescription?) {}
                override fun onSetSuccess() {
                    if (cont.isActive) cont.resume(Unit)
                }
                override fun onCreateFailure(err: String?) {}
                override fun onSetFailure(err: String?) {
                    if (cont.isActive) cont.resumeWithException(IllegalStateException(err ?: "Set local SDP failed"))
                }
            }, desc)
        }

    private suspend fun setRemoteDescriptionSuspend(pc: PeerConnection, desc: SessionDescription) =
        suspendCancellableCoroutine { cont ->
            pc.setRemoteDescription(object : SdpObserver {
                override fun onCreateSuccess(p0: SessionDescription?) {}
                override fun onSetSuccess() {
                    if (cont.isActive) cont.resume(Unit)
                }
                override fun onCreateFailure(err: String?) {}
                override fun onSetFailure(err: String?) {
                    if (cont.isActive) cont.resumeWithException(IllegalStateException(err ?: "Set remote SDP failed"))
                }
            }, desc)
        }

    private suspend fun waitForIceGatheringShort(pc: PeerConnection) {
        try {
            withTimeout(1200L) {
                while (pc.iceGatheringState() != PeerConnection.IceGatheringState.COMPLETE) {
                    delay(60L)
                }
            }
        } catch (_: kotlinx.coroutines.TimeoutCancellationException) {
            // Proceed immediately with gathered ICE candidates for fastest call setup
        }
    }

    private fun configureCommunicationAudioRouting() {
        runCatching {
            val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            if (audioManagerPrevMode == null) {
                audioManagerPrevMode = am.mode
                @Suppress("DEPRECATION")
                audioManagerPrevSpeaker = am.isSpeakerphoneOn
            }
            am.mode = AudioManager.MODE_IN_COMMUNICATION
            @Suppress("DEPRECATION")
            am.isSpeakerphoneOn = true
        }
    }

    private fun restoreAudioRouting() {
        runCatching {
            val am = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            audioManagerPrevMode?.let { am.mode = it }
            @Suppress("DEPRECATION")
            audioManagerPrevSpeaker?.let { am.isSpeakerphoneOn = it }
            audioManagerPrevMode = null
            audioManagerPrevSpeaker = null
        }
    }

    private fun teardownPeerResources() {
        runCatching { remoteAudioTrack?.removeSink(remoteSink) }
        remoteAudioTrack = null
        runCatching { localAudioTrack?.setEnabled(false) }
        runCatching { localAudioTrack?.dispose() }
        localAudioTrack = null
        runCatching { dataChannel?.close() }
        runCatching { dataChannel?.dispose() }
        dataChannel = null
        runCatching { peerConnection?.close() }
        runCatching { peerConnection?.dispose() }
        peerConnection = null
        runCatching { audioDeviceModule?.release() }
        audioDeviceModule = null
    }

    private fun statusLabelFor(phase: RealtimeVoicePhase): String = when (phase) {
        RealtimeVoicePhase.IDLE -> "Tap orb to begin"
        RealtimeVoicePhase.CONNECTING -> "Connecting to Ekuu..."
        RealtimeVoicePhase.LISTENING -> "Listening..."
        RealtimeVoicePhase.THINKING -> "Thinking..."
        RealtimeVoicePhase.SPEAKING -> "Ekuu speaking · Interrupt anytime"
        RealtimeVoicePhase.PAUSED -> "Mic muted"
        RealtimeVoicePhase.RECONNECTING -> "Reconnecting..."
        RealtimeVoicePhase.BACKEND_SETUP_REQUIRED -> "Voice server setup needed"
        RealtimeVoicePhase.ERROR -> "Connection issue"
    }

    companion object {
        @Volatile
        private var webRtcInitialized = false

        private fun ensureWebRtcInitialized(context: Context) {
            if (!webRtcInitialized) {
                synchronized(this) {
                    if (!webRtcInitialized) {
                        PeerConnectionFactory.initialize(
                            PeerConnectionFactory.InitializationOptions.builder(context)
                                .setEnableInternalTracer(false)
                                .createInitializationOptions()
                        )
                        webRtcInitialized = true
                    }
                }
            }
        }
    }
}
