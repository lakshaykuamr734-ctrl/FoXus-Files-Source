package com.example.presentation.focus

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.material3.Slider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.tutor.AcademicStream
import com.example.domain.tutor.CbseClassLevel
import com.example.domain.tutor.CurriculumBook
import com.example.domain.tutor.CurriculumChapter
import com.example.domain.tutor.CurriculumQuizMcq
import com.example.domain.tutor.CurriculumSubject
import com.example.domain.tutor.PrepTrack
import com.example.domain.tutor.StudyCurriculumCatalog
import com.example.domain.tutor.VisualConceptCard
import com.example.domain.tutor.VisualDetailColumn
import com.example.domain.tutor.VisualFlowDiagram
import com.example.domain.tutor.VisualStudyNote
import com.example.presentation.MainViewModel
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GoldPro
import com.example.ui.theme.LiquidGlassCard
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.PureWhiteCta
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.util.Locale

@Composable
fun LiveSessionTutorOverlay(
    viewModel: MainViewModel,
    initialTopic: String,
    remainingSeconds: Long,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val savedTrackRaw by viewModel.prepTrackFlow.collectAsStateWithLifecycle()
    val savedClassRaw by viewModel.prepClassFlow.collectAsStateWithLifecycle()
    val savedStreamRaw by viewModel.prepStreamFlow.collectAsStateWithLifecycle()

    var activeTrack by remember(savedTrackRaw) { mutableStateOf(PrepTrack.fromId(savedTrackRaw)) }
    var activeClass by remember(savedClassRaw) { mutableStateOf(CbseClassLevel.fromId(savedClassRaw)) }
    var activeStream by remember(savedStreamRaw) { mutableStateOf(AcademicStream.fromId(savedStreamRaw)) }

    val availableSubjects = remember(activeTrack, activeClass, activeStream) {
        StudyCurriculumCatalog.getSubjectsFor(activeTrack, activeClass, activeStream)
    }

    var selectedSubjectId by remember(availableSubjects) {
        mutableStateOf(
            availableSubjects.firstOrNull { subj ->
                initialTopic.isNotBlank() && subj.name.contains(initialTopic, ignoreCase = true)
            }?.id ?: availableSubjects.first().id
        )
    }

    val selectedSubject: CurriculumSubject = remember(availableSubjects, selectedSubjectId) {
        availableSubjects.firstOrNull { it.id == selectedSubjectId } ?: availableSubjects.first()
    }

    var selectedBookId by remember(selectedSubject) {
        mutableStateOf(selectedSubject.books.first().id)
    }
    val selectedBook: CurriculumBook = remember(selectedSubject, selectedBookId) {
        selectedSubject.books.firstOrNull { it.id == selectedBookId } ?: selectedSubject.books.first()
    }

    var selectedChapterId by remember(selectedBook) {
        mutableStateOf(selectedBook.chapters.first().id)
    }
    val selectedChapter: CurriculumChapter = remember(selectedBook, selectedChapterId) {
        selectedBook.chapters.firstOrNull { it.id == selectedChapterId } ?: selectedBook.chapters.first()
    }

    // Instant zero-latency curated visual note (never errors, never shows loading spinner)
    val visualNote: VisualStudyNote = remember(activeTrack, activeClass, activeStream, selectedSubject, selectedBook, selectedChapter) {
        StudyCurriculumCatalog.getVisualNote(
            track = activeTrack,
            classLevel = activeClass,
            stream = activeStream,
            subject = selectedSubject,
            book = selectedBook,
            chapter = selectedChapter
        )
    }

    var showNavigator by remember { mutableStateOf(false) }
    var showTrackSwitcher by remember { mutableStateOf(false) }
    var isFullScreenNotes by remember { mutableStateOf(false) }
    var fontScale by remember { mutableFloatStateOf(1.0f) }

    var activeTab by remember { mutableIntStateOf(0) } // 0: Visual Notes, 1: Quiz, 2: Ask Doubt
    var doubtInput by remember { mutableStateOf("") }
    var doubtAnswer by remember { mutableStateOf<String?>(null) }
    var isStreamingDoubt by remember { mutableStateOf(false) }

    var quizQuestions by remember(selectedChapter) {
        mutableStateOf(
            StudyCurriculumCatalog.getChapterQuiz(
                track = activeTrack,
                subject = selectedSubject,
                book = selectedBook,
                chapter = selectedChapter
            )
        )
    }
    var isLoadingQuiz by remember { mutableStateOf(false) }
    val selectedQuizAnswers = remember(selectedChapter) { mutableStateMapOf<Int, Int>() }

    var isSpeaking by remember { mutableStateOf(false) }
    var isListeningDoubt by remember { mutableStateOf(false) }
    var micStatusHint by remember { mutableStateOf<String?>(null) }
    var doubtJob by remember { mutableStateOf<Job?>(null) }
    var quizJob by remember { mutableStateOf<Job?>(null) }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var holder: TextToSpeech? = null
        holder = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                holder?.language = Locale("en", "IN")
                holder?.setPitch(1.06f)
                holder?.setSpeechRate(1.0f)
                ttsReady = true
            }
        }
        holder
    }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    fun speakVisualSummary(note: VisualStudyNote) {
        if (!ttsReady) return
        val spoken = buildString {
            append("${note.headerLabel}. ${note.title}. ")
            append("${note.section1Title}: ${note.section1Body}. ")
            note.conceptCards.forEach { card ->
                append("${card.title}: ${card.description}. Example ${card.exampleTag}. ")
            }
            if (note.comparisonTable.trickNote.isNotBlank()) {
                append("Exam trick: ${note.comparisonTable.trickNote}. ")
            }
            append("Remember: ${note.rememberQuote}")
        }
        tts.speak(spoken.take(3600), TextToSpeech.QUEUE_FLUSH, null, "visual_tutor_tts")
        isSpeaking = true
    }

    fun speakRawText(text: String) {
        if (!ttsReady || text.isBlank()) return
        tts.speak(text.replace("*", "").take(3600), TextToSpeech.QUEUE_FLUSH, null, "doubt_tts")
        isSpeaking = true
    }

    fun stopSpeaking() {
        runCatching { tts.stop() }
        isSpeaking = false
    }

    fun askAiDoubt(question: String) {
        val cleanQ = question.trim()
        if (cleanQ.isBlank()) return
        doubtInput = ""
        doubtJob?.cancel()
        isStreamingDoubt = true
        doubtAnswer = ""
        val trackContext = if (activeTrack == PrepTrack.CBSE) {
            "${activeClass.title} ${if (activeClass.requiresStream) activeStream.shortTitle else ""}"
        } else activeTrack.title
        val prompt = """
            You are FoXus AI Tutor for $trackContext.
            Subject: ${selectedSubject.name}
            Book: ${selectedBook.name}
            Chapter: ${selectedChapter.title}
            Answer the student's question clearly with formulas, points, and a concrete solved example (no markdown ** clutter):
            $cleanQ
        """.trimIndent()
        doubtJob = scope.launch {
            val sb = StringBuilder()
            try {
                viewModel.streamVoiceOnlyTurn(
                    spokenPrompt = prompt,
                    voiceHistory = emptyList(),
                    voiceConversationalMode = false,
                    includePlannerTools = false
                ).collect { chunk ->
                    sb.append(chunk)
                    doubtAnswer = sb.toString()
                }
                if (sb.isBlank()) {
                    doubtAnswer = buildInstantDoubtFallback(selectedSubject, selectedBook, selectedChapter, cleanQ, visualNote)
                }
            } catch (_: Exception) {
                doubtAnswer = buildInstantDoubtFallback(selectedSubject, selectedBook, selectedChapter, cleanQ, visualNote)
            } finally {
                isStreamingDoubt = false
            }
        }
    }

    fun generateExtraAiQuiz() {
        quizJob?.cancel()
        isLoadingQuiz = true
        selectedQuizAnswers.clear()
        val prompt = """
            Generate exactly 4 exam-level MCQs on:
            Track: ${activeTrack.title} | Subject: ${selectedSubject.name} | Book: ${selectedBook.name} | Chapter: ${selectedChapter.title}
            Respond ONLY with valid JSON array:
            [{"q":"question","options":["A","B","C","D"],"correct":0,"why":"1-line explanation"}]
        """.trimIndent()
        quizJob = scope.launch {
            val sb = StringBuilder()
            try {
                viewModel.streamVoiceOnlyTurn(
                    spokenPrompt = prompt,
                    voiceHistory = emptyList(),
                    voiceConversationalMode = false,
                    includePlannerTools = false
                ).collect { chunk -> sb.append(chunk) }
                val parsed = parseTutorQuizJson(sb.toString())
                if (parsed.isNotEmpty()) {
                    quizQuestions = parsed
                }
            } catch (_: Exception) {
                // Keep curated quiz intact
            } finally {
                isLoadingQuiz = false
            }
        }
    }

    fun startVoiceDoubtCapture() {
        if (speechRecognizer == null) {
            micStatusHint = "Voice input not available on this device."
            return
        }
        micStatusHint = "Speak your doubt on ${selectedChapter.title}..."
        isListeningDoubt = true
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                micStatusHint = "Listening..."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListeningDoubt = false }
            override fun onError(error: Int) {
                isListeningDoubt = false
                micStatusHint = "Didn't catch that — type your doubt below."
            }
            override fun onResults(results: Bundle?) {
                isListeningDoubt = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (spoken.isNotBlank()) {
                    micStatusHint = "Asked: \"$spoken\""
                    activeTab = 2
                    askAiDoubt(spoken)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        runCatching { speechRecognizer.startListening(intent) }.onFailure {
            isListeningDoubt = false
            micStatusHint = "Voice input unavailable."
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceDoubtCapture()
        else micStatusHint = "Microphone permission required for voice doubts."
    }

    DisposableEffect(Unit) {
        onDispose {
            doubtJob?.cancel()
            quizJob?.cancel()
            runCatching { tts.stop(); tts.shutdown() }
            runCatching { speechRecognizer?.destroy() }
        }
    }

    BackHandler(enabled = !isFullScreenNotes) {
        stopSpeaking()
        onClose()
    }

    val trackSummaryBadge = remember(activeTrack, activeClass, activeStream) {
        when {
            activeTrack != PrepTrack.CBSE -> activeTrack.title
            activeClass.requiresStream -> "CBSE · ${activeClass.title} · ${activeStream.shortTitle}"
            else -> "CBSE · ${activeClass.title}"
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF0050A07))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val isTablet = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isTablet) 24.dp else 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 980.dp)
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ekuu_cutout_idle),
                            contentDescription = "Ekuu Tutor",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(40.dp)
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Live AI Study Tutor",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 15.5.sp
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF173624),
                                    border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showTrackSwitcher = !showTrackSwitcher }
                                ) {
                                    Text(
                                        text = trackSummaryBadge,
                                        color = EmeraldBright,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Session %02d:%02d left · %s".format(
                                    remainingSeconds / 60,
                                    remainingSeconds % 60,
                                    selectedBook.shortLabel
                                ),
                                color = Color(0xFF9EB5A6),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF15251C),
                            border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showNavigator = !showNavigator }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Subjects & Books",
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (showNavigator) "Hide Books" else "Books",
                                    color = EmeraldBright,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                    startVoiceDoubtCapture()
                                } else {
                                    micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (isListeningDoubt) EmeraldBright else Color(0xFF17271E))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "Voice Doubt",
                                tint = if (isListeningDoubt) ObsidianInk else Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                stopSpeaking()
                                onClose()
                            },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF18221D))
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(17.dp))
                        }
                    }
                }

                // Inline Quick Track / Class / Stream Switcher (optional toggle)
                AnimatedVisibility(visible = showTrackSwitcher) {
                    LiquidGlassCard(
                        cornerRadius = 16.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Switch Study Track / Class / Stream",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                                Text(
                                    text = "Save & Apply",
                                    color = EmeraldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    modifier = Modifier.clickable {
                                        viewModel.saveAcademicProfile(activeTrack.id, activeClass.id, activeStream.id)
                                        showTrackSwitcher = false
                                    }
                                )
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PrepTrack.entries.forEach { t ->
                                    TutorSelectorChip(
                                        label = t.title,
                                        selected = activeTrack == t,
                                        accent = GoldPro,
                                        onClick = { activeTrack = t }
                                    )
                                }
                            }
                            if (activeTrack == PrepTrack.CBSE) {
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    CbseClassLevel.entries.forEach { cls ->
                                        TutorSelectorChip(
                                            label = cls.title,
                                            selected = activeClass == cls,
                                            accent = EmeraldBright,
                                            onClick = { activeClass = cls }
                                        )
                                    }
                                }
                                if (activeClass.requiresStream) {
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AcademicStream.entries.forEach { st ->
                                            TutorSelectorChip(
                                                label = st.shortTitle,
                                                selected = activeStream == st,
                                                accent = Color(0xFF7DD3FC),
                                                onClick = { activeStream = st }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Always-visible streamlined Subject -> Book -> Chapter Hierarchy Bar!
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Row 1: Subjects for user's Track / Class / Stream
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SUBJECT",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFF8AA494)
                        )
                        availableSubjects.forEach { subj ->
                            TutorSelectorChip(
                                label = subj.name,
                                selected = subj.id == selectedSubject.id,
                                accent = EmeraldBright,
                                onClick = { selectedSubjectId = subj.id }
                            )
                        }
                    }

                    // Row 2: Dedicated BOOKS Row BEFORE Chapters (e.g., Macroeconomics & Indian Economic Dev!)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BOOK",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = GoldPro
                        )
                        selectedSubject.books.forEach { book ->
                            TutorSelectorChip(
                                label = book.name,
                                selected = book.id == selectedBook.id,
                                accent = GoldPro,
                                onClick = { selectedBookId = book.id }
                            )
                        }
                    }

                    // Row 3: Chapters inside selected Book (or expanded full picker if user taps Books)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CHAPTER",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFF7DD3FC)
                        )
                        selectedBook.chapters.forEach { chap ->
                            TutorSelectorChip(
                                label = "${chap.numberLabel}: ${chap.title}",
                                selected = chap.id == selectedChapter.id,
                                accent = Color(0xFF7DD3FC),
                                onClick = {
                                    selectedChapterId = chap.id
                                    activeTab = 0
                                }
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showNavigator) {
                    LiquidGlassCard(
                        cornerRadius = 16.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${selectedSubject.name} · ${selectedBook.name} — All Chapters",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                            selectedBook.chapters.forEach { chap ->
                                val isCur = chap.id == selectedChapter.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isCur) Color(0xFF173624) else Color(0xFF0E1712),
                                    border = BorderStroke(1.dp, if (isCur) EmeraldBright else GlassBorderSubtle),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            selectedChapterId = chap.id
                                            showNavigator = false
                                            activeTab = 0
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${chap.numberLabel} · ${chap.title}",
                                            color = if (isCur) EmeraldBright else Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = chap.weightage,
                                            color = GoldPro,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                micStatusHint?.let { hint ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = hint, color = EmeraldBright, fontSize = 11.5.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3 Mode Tabs: Visual Notes | Chapter Quiz | Ask Doubt
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = listOf(
                        Triple(0, Icons.AutoMirrored.Rounded.MenuBook, "Visual Notes"),
                        Triple(1, Icons.Rounded.Quiz, "Chapter Quiz"),
                        Triple(2, Icons.Rounded.AutoAwesome, "Ask Doubt")
                    )
                    tabs.forEach { (idx, icon, title) ->
                        val selected = activeTab == idx
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) PureWhiteCta else Color(0xFF132018),
                            border = BorderStroke(1.dp, if (selected) PureWhiteCta else GlassBorderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { activeTab = idx }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) ObsidianInk else Color(0xFFD6E2DA),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = title,
                                    color = if (selected) ObsidianInk else Color(0xFFD6E2DA),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Body Area
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activeTab) {
                        0 -> {
                            // Top Toolbar for Notes: Listen + Font Scale + Fullscreen
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSpeaking) Color(0xFF542020) else Color(0xFF172B20),
                                        border = BorderStroke(1.dp, if (isSpeaking) Color(0xFFFF8A80) else EmeraldBright.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { if (isSpeaking) stopSpeaking() else speakVisualSummary(visualNote) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.RecordVoiceOver,
                                                contentDescription = null,
                                                tint = if (isSpeaking) Color(0xFFFF8A80) else EmeraldBright,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = if (isSpeaking) "Stop Voice" else "Listen Notes",
                                                color = if (isSpeaking) Color(0xFFFFB4AB) else EmeraldBright,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF142119),
                                        border = BorderStroke(1.dp, GlassBorderSubtle)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "A-",
                                                color = Color(0xFFD0DDD5),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                modifier = Modifier.clickable { fontScale = (fontScale - 0.08f).coerceAtLeast(0.85f) }
                                            )
                                            Text(
                                                text = "${(fontScale * 100).toInt()}%",
                                                color = EmeraldBright,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                            Text(
                                                text = "A+",
                                                color = Color(0xFFD0DDD5),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                modifier = Modifier.clickable { fontScale = (fontScale + 0.08f).coerceAtMost(1.35f) }
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PureWhiteCta,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { isFullScreenNotes = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Fullscreen, contentDescription = null, tint = ObsidianInk, modifier = Modifier.size(16.dp))
                                        Text("Full Page", color = ObsidianInk, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                    }
                                }
                            }

                            VisualStudyInfographicPage(
                                note = visualNote,
                                isTablet = isTablet,
                                fontScale = fontScale
                            )
                        }

                        1 -> {
                            // Chapter Quiz Tab
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { generateExtraAiQuiz() },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PureWhiteCta, contentColor = ObsidianInk),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Generate Fresh AI Quiz (${selectedChapter.title})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                val correctCount = quizQuestions.indices.count { i ->
                                    selectedQuizAnswers[i] == quizQuestions[i].correctIndex
                                }
                                if (selectedQuizAnswers.isNotEmpty()) {
                                    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFF173624), border = BorderStroke(1.dp, EmeraldBright)) {
                                        Text(
                                            text = "$correctCount/${quizQuestions.size}",
                                            color = EmeraldBright,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.5.sp,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            if (isLoadingQuiz) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = EmeraldBright, strokeWidth = 2.dp)
                                    Text("Refreshing AI MCQs for ${selectedChapter.title}...", color = EmeraldBright, fontSize = 12.sp)
                                }
                            }

                            quizQuestions.forEachIndexed { qIdx, q ->
                                val picked = selectedQuizAnswers[qIdx]
                                LiquidGlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Q${qIdx + 1}. ${q.question}",
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 14.sp
                                        )
                                        q.options.forEachIndexed { optIdx, optText ->
                                            val isChosen = picked == optIdx
                                            val isRight = optIdx == q.correctIndex
                                            val bg = when {
                                                picked == null -> Color(0xFF141E19)
                                                isRight -> Color(0x364EE37D)
                                                isChosen -> Color(0x36FF6B6B)
                                                else -> Color(0xFF111815)
                                            }
                                            val border = when {
                                                picked != null && isRight -> EmeraldBright
                                                picked != null && isChosen -> Color(0xFFFF6B6B)
                                                else -> GlassBorderSubtle
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = bg,
                                                border = BorderStroke(1.dp, border),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable(enabled = picked == null) {
                                                        selectedQuizAnswers[qIdx] = optIdx
                                                    }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "${('A' + optIdx)}. $optText",
                                                        color = Color(0xFFE7F0EA),
                                                        fontSize = 13.sp,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (picked != null && isRight) {
                                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                        }
                                        if (picked != null) {
                                            Text(
                                                text = "Explanation: ${q.explanation}",
                                                color = if (picked == q.correctIndex) EmeraldBright else Color(0xFFFFB26B),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            // Ask Doubt Tab
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = doubtInput,
                                    onValueChange = { doubtInput = it },
                                    label = { Text("Ask any doubt in ${selectedChapter.title}...") },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EmeraldBright,
                                        unfocusedBorderColor = GlassBorderSubtle,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { askAiDoubt(doubtInput) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFF173624))
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Ask Tutor", tint = EmeraldBright)
                                }
                            }

                            if (isStreamingDoubt) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = EmeraldBright, strokeWidth = 2.dp)
                                    Text("Solving doubt step-by-step...", color = EmeraldBright, fontSize = 12.sp)
                                }
                            }

                            doubtAnswer?.takeIf { it.isNotBlank() }?.let { ans ->
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color(0xFFFBF7EB),
                                    border = BorderStroke(1.5.dp, Color(0xFF23302A)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "TUTOR SOLUTION · ${selectedChapter.title}",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 11.sp,
                                                color = Color(0xFF1F3B2D)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFF17271E),
                                                modifier = Modifier.clickable {
                                                    if (isSpeaking) stopSpeaking() else speakRawText(ans)
                                                }
                                            ) {
                                                Text(
                                                    text = if (isSpeaking) "Stop" else "Listen",
                                                    color = EmeraldBright,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = ans,
                                            color = Color(0xFF1A221D),
                                            fontSize = (14.5f * fontScale).sp,
                                            lineHeight = (22f * fontScale).sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }

    // Full-Screen Visual Infographic Reader Dialog
    if (isFullScreenNotes) {
        Dialog(
            onDismissRequest = { isFullScreenNotes = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF3EFE4))
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF11181F))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${visualNote.headerLabel} · ${visualNote.chapterBadge}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldBright
                            )
                            Text(
                                text = visualNote.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Slider(
                                value = fontScale,
                                onValueChange = { fontScale = it },
                                valueRange = 0.85f..1.4f,
                                modifier = Modifier.width(88.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF1E3228),
                                modifier = Modifier.clickable {
                                    if (isSpeaking) stopSpeaking() else speakVisualSummary(visualNote)
                                }
                            ) {
                                Text(
                                    text = if (isSpeaking) "Stop" else "Listen",
                                    color = EmeraldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            IconButton(onClick = { isFullScreenNotes = false }) {
                                Icon(Icons.Rounded.FullscreenExit, contentDescription = "Exit Fullscreen", tint = Color.White)
                            }
                        }
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        VisualStudyInfographicPage(
                            note = visualNote,
                            isTablet = maxWidth >= 600.dp,
                            fontScale = fontScale,
                            modifier = Modifier.widthIn(max = 940.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorSelectorChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accent.copy(alpha = 0.18f) else Color(0xFF111C16),
        border = BorderStroke(if (selected) 1.4.dp else 1.dp, if (selected) accent else GlassBorderSubtle),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) accent else Color(0xFFD5E1DA),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

/**
 * High-clarity Visual Infographic Study Sheet modeled directly after the user's
 * uploaded "Class 12th Economics — Chapter 1: National Income and Related Aggregates" layout.
 * Works across both smartphones (clean stacked layout) and tablets (multi-column infographic spread).
 */
@Composable
fun VisualStudyInfographicPage(
    note: VisualStudyNote,
    isTablet: Boolean,
    fontScale: Float = 1.0f,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFFBF9F1),
        border = BorderStroke(1.5.dp, Color(0xFFD7D2C3)),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle lined notebook grid background (clean vector lines, lightweight on GPU)
            Canvas(modifier = Modifier.matchParentSize()) {
                val step = 28.dp.toPx()
                var y = step
                val gridInk = Color(0xFFE7E2D4).copy(alpha = 0.55f)
                while (y < size.height) {
                    drawLine(gridInk, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Row: Subject pill | Book badge | Chapter pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF151923)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = Color(0xFF8DEB75), modifier = Modifier.size(14.dp))
                            Text(
                                text = note.headerLabel,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = (11.5f * fontScale).sp
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF5B3FA6)
                    ) {
                        Text(
                            text = note.chapterBadge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = (11.5f * fontScale).sp,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }

                // Book sub-banner so student always sees the exact Book name clearly!
                Text(
                    text = "Book: ${note.bookLabel}",
                    color = Color(0xFF42524A),
                    fontWeight = FontWeight.Bold,
                    fontSize = (11f * fontScale).sp
                )

                // Dark Headline Pill + Purple Weightage Tag (like "National Income and Related Aggregates" + "(10 Marks)")
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color(0xFF14171F)
                    ) {
                        Text(
                            text = note.title,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = (17.5f * fontScale).sp,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFDCD0FF)
                    ) {
                        Text(
                            text = "(${note.marksTag})",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1F1638),
                            fontSize = (12f * fontScale).sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                        )
                    }
                }

                // Section 1 + Visual Flow Diagram (side-by-side on tablets, stacked cleanly on phones)
                if (isTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        InfographicSection1Card(note = note, fontScale = fontScale, modifier = Modifier.weight(0.46f))
                        InfographicFlowDiagramBox(flow = note.flowDiagram, fontScale = fontScale, modifier = Modifier.weight(0.54f))
                    }
                } else {
                    InfographicSection1Card(note = note, fontScale = fontScale, modifier = Modifier.fillMaxWidth())
                    InfographicFlowDiagramBox(flow = note.flowDiagram, fontScale = fontScale, modifier = Modifier.fillMaxWidth())
                }

                // Section 2 Header + 4 Concept Cards + Comparison Table
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFE7DAFF),
                    border = BorderStroke(1.2.dp, Color(0xFF6A4FB8))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFEAB308), modifier = Modifier.size(16.dp))
                        Text(
                            text = note.section2Title,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1F1733),
                            fontSize = (13.5f * fontScale).sp
                        )
                    }
                }

                if (isTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(0.60f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (note.conceptCards.isNotEmpty()) {
                                    InfographicConceptCardItem(note.conceptCards[0], fontScale, Modifier.weight(1f))
                                }
                                if (note.conceptCards.size > 1) {
                                    InfographicConceptCardItem(note.conceptCards[1], fontScale, Modifier.weight(1f))
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (note.conceptCards.size > 2) {
                                    InfographicConceptCardItem(note.conceptCards[2], fontScale, Modifier.weight(1f))
                                }
                                if (note.conceptCards.size > 3) {
                                    InfographicConceptCardItem(note.conceptCards[3], fontScale, Modifier.weight(1f))
                                }
                            }
                        }
                        InfographicComparisonCard(
                            table = note.comparisonTable,
                            fontScale = fontScale,
                            modifier = Modifier.weight(0.40f)
                        )
                    }
                } else {
                    // Phone 2x2 grid + Pink Comparison card below
                    for (i in note.conceptCards.indices step 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InfographicConceptCardItem(note.conceptCards[i], fontScale, Modifier.weight(1f))
                            if (i + 1 < note.conceptCards.size) {
                                InfographicConceptCardItem(note.conceptCards[i + 1], fontScale, Modifier.weight(1f))
                            }
                        }
                    }
                    InfographicComparisonCard(
                        table = note.comparisonTable,
                        fontScale = fontScale,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Section 3: Important Terms in Detail
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFE7DAFF),
                    border = BorderStroke(1.2.dp, Color(0xFF6A4FB8))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.PushPin, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                        Text(
                            text = note.section3Title,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF1F1733),
                            fontSize = (13.5f * fontScale).sp
                        )
                    }
                }

                if (isTablet && note.detailColumns.size >= 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        note.detailColumns.forEach { col ->
                            InfographicDetailColumnBox(col = col, fontScale = fontScale, modifier = Modifier.weight(1f))
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        note.detailColumns.forEach { col ->
                            InfographicDetailColumnBox(col = col, fontScale = fontScale, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                // Bottom 3 Cards: Pink Formulas | Sky Blue Exam Point | Dark "Remember!"
                if (isTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        InfographicFormulaCard(note.section4Title, note.formulasOrRules, fontScale, Modifier.weight(1f))
                        InfographicExamPointCard(note.section5Title, note.examChecklist, fontScale, Modifier.weight(1f))
                        InfographicRememberCard(note.rememberQuote, fontScale, Modifier.weight(0.95f))
                    }
                } else {
                    InfographicFormulaCard(note.section4Title, note.formulasOrRules, fontScale, Modifier.fillMaxWidth())
                    InfographicExamPointCard(note.section5Title, note.examChecklist, fontScale, Modifier.fillMaxWidth())
                    InfographicRememberCard(note.rememberQuote, fontScale, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun InfographicSection1Card(
    note: VisualStudyNote,
    fontScale: Float,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFFE7DAFF),
            border = BorderStroke(1.2.dp, Color(0xFF6A4FB8))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = Color(0xFFEAB308), modifier = Modifier.size(16.dp))
                Text(
                    text = note.section1Title,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1F1733),
                    fontSize = (13f * fontScale).sp
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFFF8DF),
            border = BorderStroke(1.dp, Color(0xFFEAD99B))
        ) {
            Text(
                text = note.section1Body,
                color = Color(0xFF1B1F1D),
                fontSize = (13f * fontScale).sp,
                lineHeight = (19f * fontScale).sp,
                modifier = Modifier.padding(11.dp)
            )
        }
    }
}

@Composable
private fun InfographicFlowDiagramBox(
    flow: VisualFlowDiagram,
    fontScale: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF6FAFF),
        border = BorderStroke(1.5.dp, Color(0xFF2B6CB0)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF161A24)
            ) {
                Text(
                    text = flow.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = (11.5f * fontScale).sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Node Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE3F1FF),
                    border = BorderStroke(1.dp, Color(0xFF60A5FA)),
                    modifier = Modifier.weight(0.37f)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = flow.leftTitle,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF111827),
                            fontSize = (11.5f * fontScale).sp
                        )
                        Text(
                            text = flow.leftSubtitle,
                            color = Color(0xFF334155),
                            fontSize = (9.5f * fontScale).sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        flow.leftBullets.forEach { b ->
                            Text(
                                text = "✓ $b",
                                color = Color(0xFF1E3A5F),
                                fontSize = (9.8f * fontScale).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Bidirectional Arrow Bridge
                Column(
                    modifier = Modifier
                        .weight(0.26f)
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = flow.topArrowLabel,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D4ED8),
                        fontSize = (9.5f * fontScale).sp
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                    ) {
                        val w = size.width
                        // Top blue arrow (left -> right)
                        val bluePath = Path().apply {
                            moveTo(2f, 8f)
                            quadraticBezierTo(w / 2f, 0f, w - 6f, 8f)
                        }
                        drawPath(bluePath, color = Color(0xFF2563EB), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                        drawLine(Color(0xFF2563EB), Offset(w - 14f, 3f), Offset(w - 4f, 8f), strokeWidth = 2.5.dp.toPx())
                        drawLine(Color(0xFF2563EB), Offset(w - 14f, 13f), Offset(w - 4f, 8f), strokeWidth = 2.5.dp.toPx())

                        // Bottom red arrow (right -> left)
                        val redPath = Path().apply {
                            moveTo(w - 2f, size.height - 8f)
                            quadraticBezierTo(w / 2f, size.height, 6f, size.height - 8f)
                        }
                        drawPath(redPath, color = Color(0xFFDC2626), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                        drawLine(Color(0xFFDC2626), Offset(14f, size.height - 13f), Offset(4f, size.height - 8f), strokeWidth = 2.5.dp.toPx())
                        drawLine(Color(0xFFDC2626), Offset(14f, size.height - 3f), Offset(4f, size.height - 8f), strokeWidth = 2.5.dp.toPx())
                    }
                    Text(
                        text = flow.bottomArrowLabel,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDC2626),
                        fontSize = (9.5f * fontScale).sp
                    )
                }

                // Right Node Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFEAEB),
                    border = BorderStroke(1.dp, Color(0xFFF87171)),
                    modifier = Modifier.weight(0.37f)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = flow.rightTitle,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF111827),
                            fontSize = (11.5f * fontScale).sp
                        )
                        Text(
                            text = flow.rightSubtitle,
                            color = Color(0xFF475569),
                            fontSize = (9.5f * fontScale).sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        flow.rightBullets.forEach { b ->
                            Text(
                                text = "✓ $b",
                                color = Color(0xFF6B1E1E),
                                fontSize = (9.8f * fontScale).sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfographicConceptCardItem(
    card: VisualConceptCard,
    fontScale: Float,
    modifier: Modifier = Modifier
) {
    val palette = when (card.toneIndex % 4) {
        0 -> Triple(Color(0xFFE9F8EC), Color(0xFF34A853), Color(0xFFC2EBD0))
        1 -> Triple(Color(0xFFE6F1FF), Color(0xFF3B82F6), Color(0xFFC5DFFF))
        2 -> Triple(Color(0xFFF1E8FF), Color(0xFF7C3AED), Color(0xFFDFCEFF))
        else -> Triple(Color(0xFFFFF1E2), Color(0xFFEA580C), Color(0xFFFFD8B0))
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.first,
        border = BorderStroke(1.2.dp, palette.second),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Bookmark,
                contentDescription = null,
                tint = palette.second,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = card.title,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF14181F),
                fontSize = (12.5f * fontScale).sp
            )
            Text(
                text = card.description,
                color = Color(0xFF28303A),
                fontSize = (11.2f * fontScale).sp,
                lineHeight = (15.5f * fontScale).sp
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.third
            ) {
                Text(
                    text = card.exampleTag,
                    color = Color(0xFF14181F),
                    fontWeight = FontWeight.Bold,
                    fontSize = (10.5f * fontScale).sp,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun InfographicComparisonCard(
    table: com.example.domain.tutor.VisualComparisonTable,
    fontScale: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFFF0F5),
        border = BorderStroke(1.3.dp, Color(0xFFEC4899)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFDE2EC),
                border = BorderStroke(1.dp, Color(0xFFF472B6))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFEAB308), modifier = Modifier.size(14.dp))
                    Text(
                        text = table.title,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1F1625),
                        fontSize = (12.5f * fontScale).sp
                    )
                }
            }

            // Table Header
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFBCFE8),
                border = BorderStroke(1.dp, Color(0xFF9D174D))
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp, horizontal = 8.dp)) {
                    Text(
                        text = table.leftHeader,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF14181F),
                        fontSize = (11.5f * fontScale).sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = table.rightHeader,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF14181F),
                        fontSize = (11.5f * fontScale).sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            table.rows.forEach { (l, r) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = l,
                        color = Color(0xFF28202B),
                        fontSize = (11f * fontScale).sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = r,
                        color = Color(0xFF28202B),
                        fontSize = (11f * fontScale).sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFCE7F3),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFF43F5E)) {
                        Text(
                            text = "Trick:",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = (10f * fontScale).sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = table.trickNote,
                        color = Color(0xFF1F1625),
                        fontWeight = FontWeight.Bold,
                        fontSize = (11f * fontScale).sp
                    )
                }
            }
        }
    }
}

@Composable
private fun InfographicDetailColumnBox(
    col: VisualDetailColumn,
    fontScale: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF6F5EE),
        border = BorderStroke(1.dp, Color(0xFFD5D2C6)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = col.heading,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF14181F),
                fontSize = (12.8f * fontScale).sp
            )
            col.bullets.forEach { b ->
                Text(
                    text = "• $b",
                    color = Color(0xFF28303A),
                    fontSize = (11.5f * fontScale).sp,
                    lineHeight = (16f * fontScale).sp
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFDE68A)
            ) {
                Text(
                    text = col.example,
                    color = Color(0xFF1F1A10),
                    fontWeight = FontWeight.Bold,
                    fontSize = (11f * fontScale).sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun InfographicFormulaCard(
    title: String,
    formulas: List<String>,
    fontScale: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFFEAF0),
        border = BorderStroke(1.2.dp, Color(0xFFF43F5E)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.TrackChanges, contentDescription = null, tint = Color(0xFFE11D48), modifier = Modifier.size(16.dp))
                Text(
                    text = title,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1F1625),
                    fontSize = (13f * fontScale).sp
                )
            }
            formulas.forEach { f ->
                Text(
                    text = "• $f",
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1E222B),
                    fontSize = (11.5f * fontScale).sp
                )
            }
        }
    }
}

@Composable
private fun InfographicExamPointCard(
    title: String,
    items: List<String>,
    fontScale: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFE5F6FC),
        border = BorderStroke(1.2.dp, Color(0xFF0EA5E9)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                Text(
                    text = title,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF11202A),
                    fontSize = (13f * fontScale).sp
                )
            }
            items.forEach { item ->
                Text(
                    text = "✅ $item",
                    color = Color(0xFF162734),
                    fontSize = (11.5f * fontScale).sp
                )
            }
        }
    }
}

@Composable
private fun InfographicRememberCard(
    quote: String,
    fontScale: Float,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF141820),
        border = BorderStroke(1.4.dp, Color(0xFF2B3442)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFFACC15), modifier = Modifier.size(18.dp))
                Text(
                    text = "Remember!",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFACC15),
                    fontSize = (14.5f * fontScale).sp
                )
            }
            Text(
                text = quote,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (12.5f * fontScale).sp,
                lineHeight = (18f * fontScale).sp
            )
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(3.5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFACC15))
            )
        }
    }
}

private fun buildInstantDoubtFallback(
    subject: CurriculumSubject,
    book: CurriculumBook,
    chapter: CurriculumChapter,
    question: String,
    note: VisualStudyNote
): String = buildString {
    appendLine("Chapter Focus: ${chapter.title} (${book.name} — ${subject.name})")
    appendLine()
    appendLine("For your question: \"$question\"")
    appendLine("1. Core Rule: ${note.section1Body}")
    appendLine("2. Key Formula / Identity:")
    note.formulasOrRules.take(2).forEach { appendLine("   • $it") }
    appendLine("3. Trick to Remember: ${note.comparisonTable.trickNote}")
    append("4. Summary: ${note.rememberQuote}")
}

private fun parseTutorQuizJson(raw: String): List<CurriculumQuizMcq> {
    val start = raw.indexOf('[')
    val end = raw.lastIndexOf(']')
    if (start < 0 || end <= start) return emptyList()
    return runCatching {
        val arr = JSONArray(raw.substring(start, end + 1))
        buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val q = obj.optString("q").trim()
                val optsJson = obj.optJSONArray("options") ?: continue
                val opts = buildList {
                    for (j in 0 until optsJson.length()) add(optsJson.optString(j))
                }
                if (q.isNotBlank() && opts.size >= 2) {
                    add(
                        CurriculumQuizMcq(
                            question = q,
                            options = opts,
                            correctIndex = obj.optInt("correct", 0).coerceIn(0, opts.lastIndex),
                            explanation = obj.optString("why", "Review the chapter infographic note.")
                        )
                    )
                }
            }
        }
    }.getOrDefault(emptyList())
}
