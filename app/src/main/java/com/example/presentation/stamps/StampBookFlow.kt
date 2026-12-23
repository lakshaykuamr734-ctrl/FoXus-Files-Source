package com.example.presentation.stamps

import android.Manifest
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.util.Log
import android.util.LruCache
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FlipCameraAndroid
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.util.concurrent.Executors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.StampBookStore
import com.example.data.local.StampEntry
import com.example.data.local.StampFilterPreset
import com.example.ui.theme.EmeraldAmbientBackdrop
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.ObsidianInk
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "StampBookFlow"

private object StampThumbnailCache {
    private val cache = object : LruCache<String, Bitmap>(12 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun getOrLoad(path: String, reqSize: Int): Bitmap? {
        if (path.isBlank()) return null
        val key = "${path}_$reqSize"
        cache.get(key)?.takeIf { !it.isRecycled }?.let { return it }
        val decoded = decodeSampledFromPath(path, reqSize, preferRgb565 = reqSize <= 520) ?: return null
        cache.put(key, decoded)
        return decoded
    }
}

/**
 * Lightweight hardware-safe perforated postage stamp card drawn with crisp edge teeth in Canvas
 * (never triggers non-convex RenderNode outline shadow ANRs).
 */
@Composable
fun PostageStampCard(
    hasBorder: Boolean,
    modifier: Modifier = Modifier,
    toothColor: Color = Color(0xFFF6F2E9),
    holeColor: Color = Color(0xFF15251D),
    innerContent: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (hasBorder) toothColor else Color.Transparent)
    ) {
        if (hasBorder) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = 4.dp.toPx()
                val step = r * 3.1f
                val bg = holeColor
                var x = step * 0.6f
                while (x < size.width - r) {
                    drawCircle(bg, radius = r, center = Offset(x, 0f))
                    drawCircle(bg, radius = r, center = Offset(x, size.height))
                    x += step
                }
                var y = step * 0.6f
                while (y < size.height - r) {
                    drawCircle(bg, radius = r, center = Offset(0f, y))
                    drawCircle(bg, radius = r, center = Offset(size.width, y))
                    y += step
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (hasBorder) 9.dp else 0.dp)
                .clip(RoundedCornerShape(8.dp)),
            content = innerContent
        )
    }
}

private enum class StampFlowStage {
    CAMERA,
    FILTER_EDITOR,
    NOTEBOOK
}

@Composable
fun StampCaptureAndNotebookScreen(
    sessionTitle: String,
    sessionNotes: String,
    sessionTag: String,
    focusMinutes: Int,
    startTimeMs: Long,
    endTimeMs: Long,
    onPlayStampSound: () -> Unit,
    onPlayPageFlipSound: () -> Unit = {},
    onSaveStamp: (bitmap: Bitmap, filter: StampFilterPreset, hasBorder: Boolean) -> StampEntry,
    onSaveStampAsync: (suspend (bitmap: Bitmap, filter: StampFilterPreset, hasBorder: Boolean) -> StampEntry)? = null,
    onUpdateStampNotes: (id: Long, newNotes: String) -> Unit = { _, _ -> },
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var stage by remember { mutableStateOf(StampFlowStage.CAMERA) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedFilter by remember { mutableStateOf(StampFilterPreset.ORIGINAL) }
    var hasBorder by remember { mutableStateOf(true) }
    var savedEntry by remember { mutableStateOf<StampEntry?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var useFrontCamera by remember { mutableStateOf(false) }
    var isSavingStamp by remember { mutableStateOf(false) }

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPerm = granted
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            scope.launch(Dispatchers.IO) {
                val bmp = decodeSampledFromUri(context, it, 1080)
                if (bmp != null) {
                    withContext(Dispatchers.Main) {
                        capturedBitmap = bmp
                        stage = StampFlowStage.FILTER_EDITOR
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPerm) {
            camPermLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060C09))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("stamp_capture_flow")
    ) {
        AnimatedContent(
            targetState = stage,
            transitionSpec = {
                fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(110))
            },
            label = "stamp_stage"
        ) { activeStage ->
            when (activeStage) {
                StampFlowStage.CAMERA -> {
                    StampCameraStage(
                        hasCameraPerm = hasCameraPerm,
                        useFrontCamera = useFrontCamera,
                        cameraError = cameraError,
                        onRequestPermission = { camPermLauncher.launch(Manifest.permission.CAMERA) },
                        onToggleCamera = { useFrontCamera = !useFrontCamera },
                        onOpenGallery = { galleryLauncher.launch("image/*") },
                        onPhotoCaptured = { bmp ->
                            capturedBitmap = bmp
                            cameraError = null
                            stage = StampFlowStage.FILTER_EDITOR
                        },
                        onCameraError = { cameraError = it },
                        onClose = onClose
                    )
                }

                StampFlowStage.FILTER_EDITOR -> {
                    val bmp = capturedBitmap
                    if (bmp != null) {
                        StampFilterEditorStage(
                            bitmap = bmp,
                            selectedFilter = selectedFilter,
                            hasBorder = hasBorder,
                            isSaving = isSavingStamp,
                            onSelectFilter = { selectedFilter = it },
                            onToggleBorder = { hasBorder = it },
                            onRetake = { stage = StampFlowStage.CAMERA },
                            onSaveToNotebook = {
                                if (!isSavingStamp) {
                                    isSavingStamp = true
                                    scope.launch {
                                        val entry = try {
                                            onSaveStampAsync?.invoke(bmp, selectedFilter, hasBorder)
                                                ?: withContext(Dispatchers.IO) {
                                                    onSaveStamp(bmp, selectedFilter, hasBorder)
                                                }
                                        } finally {
                                            isSavingStamp = false
                                        }
                                        savedEntry = entry
                                        stage = StampFlowStage.NOTEBOOK
                                    }
                                }
                            },
                            onClose = onClose
                        )
                    }
                }

                StampFlowStage.NOTEBOOK -> {
                    val entry = savedEntry
                    val bmp = capturedBitmap
                    StampNotebookCelebrationStage(
                        entryId = entry?.id,
                        entryTitle = entry?.title ?: sessionTitle,
                        entryNotes = entry?.notes ?: sessionNotes,
                        entryTag = entry?.tag ?: sessionTag,
                        focusMinutes = entry?.focusMinutes ?: focusMinutes,
                        createdAtMs = entry?.createdAtMs ?: System.currentTimeMillis(),
                        bitmap = bmp,
                        filter = selectedFilter,
                        hasBorder = hasBorder,
                        imagePath = entry?.imagePath,
                        onTriggerPageFlipSfx = onPlayPageFlipSound,
                        onTriggerStampSfx = onPlayStampSound,
                        onSaveNotes = { updatedNotes ->
                            entry?.let {
                                onUpdateStampNotes(it.id, updatedNotes)
                                savedEntry = it.copy(notes = updatedNotes)
                            }
                        },
                        onShare = {
                            scope.launch {
                                shareStampEntry(context, entry, bmp, selectedFilter)
                            }
                        },
                        onDone = onClose
                    )
                }
            }
        }
    }
}

@Composable
private fun StampCameraStage(
    hasCameraPerm: Boolean,
    useFrontCamera: Boolean,
    cameraError: String?,
    onRequestPermission: () -> Unit,
    onToggleCamera: () -> Unit,
    onOpenGallery: () -> Unit,
    onPhotoCaptured: (Bitmap) -> Unit,
    onCameraError: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val resolutionSelector = remember {
        ResolutionSelector.Builder()
            .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
            .setResolutionStrategy(
                ResolutionStrategy(
                    android.util.Size(1280, 960),
                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                )
            )
            .build()
    }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setResolutionSelector(resolutionSelector)
            .build()
    }
    val captureExecutor = remember { Executors.newSingleThreadExecutor() }
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    var isCameraBound by remember { mutableStateOf(false) }
    var isCapturingPhoto by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { captureExecutor.shutdown() }
        }
    }

    DisposableEffect(hasCameraPerm, useFrontCamera) {
        var provider: ProcessCameraProvider? = null
        isCameraBound = false
        if (hasCameraPerm) {
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({
                runCatching {
                    provider = future.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val selector = if (useFrontCamera) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                    provider?.unbindAll()
                    provider?.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
                    isCameraBound = true
                }.onFailure { err ->
                    Log.w(TAG, "Camera bind failed", err)
                    isCameraBound = false
                    onCameraError("Camera preview unavailable here — you can choose a desk photo from Gallery.")
                }
            }, ContextCompat.getMainExecutor(context))
        }
        onDispose {
            isCameraBound = false
            runCatching { provider?.unbindAll() }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
            }
            Text(
                text = "Desk Stamp",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 18.sp
            )
            IconButton(onClick = onOpenGallery) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Choose photo", tint = EmeraldBright)
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Text(
                text = "Frame your desk. Tap to stamp.",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color(0xFFD6E5DC)
            )

            PostageStampCard(
                hasBorder = true,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .aspectRatio(0.84f)
            ) {
                if (hasCameraPerm && cameraError == null) {
                    AndroidView(
                        factory = { previewView },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF141E19)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(48.dp))
                            Text(
                                text = cameraError ?: "Allow Camera access to capture your study desk stamp",
                                textAlign = TextAlign.Center,
                                color = Color(0xFFC5D5CB),
                                fontSize = 13.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (!hasCameraPerm) {
                                    Button(
                                        onClick = onRequestPermission,
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianInk)
                                    ) { Text("Allow Camera", fontWeight = FontWeight.Bold) }
                                }
                                OutlinedButton(onClick = onOpenGallery) {
                                    Text("Gallery", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onOpenGallery,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF151E19))
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Gallery", tint = Color.White)
            }

            val mainExecutor = ContextCompat.getMainExecutor(context)
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .border(3.dp, if (isCameraBound) Color.White else Color(0x66FFFFFF), CircleShape)
                    .padding(5.dp)
                    .clip(CircleShape)
                    .background(if (isCapturingPhoto) EmeraldBright else if (isCameraBound) Color.White else Color(0x99FFFFFF))
                    .clickable(enabled = hasCameraPerm && cameraError == null && !isCapturingPhoto) {
                        if (!isCameraBound) {
                            Toast.makeText(context, "Camera warming up, please tap again in a second.", Toast.LENGTH_SHORT).show()
                            return@clickable
                        }
                        isCapturingPhoto = true
                        imageCapture.takePicture(
                            captureExecutor,
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val bmp = try {
                                        imageProxyToRotatedBitmap(image)
                                    } finally {
                                        image.close()
                                    }
                                    mainExecutor.execute {
                                        isCapturingPhoto = false
                                        if (bmp != null) {
                                            onPhotoCaptured(bmp)
                                        } else {
                                            Toast.makeText(context, "Could not decode camera photo — try again or use Gallery.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    mainExecutor.execute {
                                        isCapturingPhoto = false
                                        Toast.makeText(
                                            context,
                                            exception.localizedMessage ?: "Capture failed — tap again or pick from Gallery.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        )
                    }
                    .testTag("stamp_shutter_button"),
                contentAlignment = Alignment.Center
            ) {
                if (isCapturingPhoto) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        color = ObsidianInk,
                        strokeWidth = 2.5.dp
                    )
                }
            }

            IconButton(
                onClick = onToggleCamera,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF151E19))
            ) {
                Icon(Icons.Rounded.FlipCameraAndroid, contentDescription = "Flip camera", tint = Color.White)
            }
        }
    }
}

@Composable
private fun StampFilterEditorStage(
    bitmap: Bitmap,
    selectedFilter: StampFilterPreset,
    hasBorder: Boolean,
    isSaving: Boolean = false,
    onSelectFilter: (StampFilterPreset) -> Unit,
    onToggleBorder: (Boolean) -> Unit,
    onRetake: () -> Unit,
    onSaveToNotebook: () -> Unit,
    onClose: () -> Unit
) {
    val filterMatrix = remember(selectedFilter) {
        ColorFilter.colorMatrix(ColorMatrix(StampBookStore.buildColorMatrixValues(selectedFilter)))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
            }
            Text("Edit Desk Stamp", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 17.sp)
            Text(
                text = "Retake",
                color = EmeraldBright,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onRetake() }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }

        PostageStampCard(
            hasBorder = hasBorder,
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(0.84f)
        ) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Captured stamp preview",
                contentScale = ContentScale.Crop,
                colorFilter = filterMatrix,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF151E19),
                border = BorderStroke(1.dp, Color(0x28FFFFFF))
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    listOf(true to "Border", false to "Borderless").forEach { (borderVal, label) ->
                        val active = hasBorder == borderVal
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) Color(0xFF28372F) else Color.Transparent,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onToggleBorder(borderVal) }
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else Color(0xFF8B9C92),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StampFilterPreset.entries.forEach { preset ->
                    val active = preset == selectedFilter
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectFilter(preset) }
                            .padding(4.dp)
                    ) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = preset.label,
                            contentScale = ContentScale.Crop,
                            colorFilter = ColorFilter.colorMatrix(
                                ColorMatrix(StampBookStore.buildColorMatrixValues(preset))
                            ),
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (active) 2.dp else 1.dp,
                                    color = if (active) EmeraldBright else Color(0x33FFFFFF),
                                    shape = RoundedCornerShape(10.dp)
                                )
                        )
                        Text(
                            text = preset.label,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            color = if (active) EmeraldBright else Color(0xFF9EB0A6)
                        )
                    }
                }
            }

            Button(
                onClick = onSaveToNotebook,
                enabled = !isSaving,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ObsidianInk),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_stamp_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ObsidianInk, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saving...", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                } else {
                    Text("Save stamp", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun StampNotebookCelebrationStage(
    entryId: Long? = null,
    entryTitle: String,
    entryNotes: String,
    entryTag: String,
    focusMinutes: Int,
    createdAtMs: Long,
    bitmap: Bitmap?,
    filter: StampFilterPreset,
    hasBorder: Boolean,
    imagePath: String?,
    onTriggerPageFlipSfx: () -> Unit = {},
    onTriggerStampSfx: () -> Unit,
    onSaveNotes: ((String) -> Unit)? = null,
    onShare: () -> Unit,
    onDone: () -> Unit
) {
    BackHandler { onDone() }

    val coverFlipDeg = remember(imagePath, createdAtMs) { Animatable(0f) }
    val pageFlipDeg = remember(imagePath, createdAtMs) { Animatable(0f) }
    var dateStepIndex by remember(imagePath, createdAtMs) { mutableIntStateOf(0) }
    var typedChars by remember(imagePath, createdAtMs) { mutableIntStateOf(0) }
    var stickerLanded by remember(imagePath, createdAtMs) { mutableStateOf(false) }
    var woodenStampPressed by remember(imagePath, createdAtMs) { mutableStateOf(false) }
    var woodenStampLifted by remember(imagePath, createdAtMs) { mutableStateOf(false) }
    var sealVisible by remember(imagePath, createdAtMs) { mutableStateOf(false) }
    var footerVisible by remember(imagePath, createdAtMs) { mutableStateOf(false) }
    var currentNotes by remember(entryId, entryNotes) { mutableStateOf(entryNotes) }
    var showNoteEditor by remember { mutableStateOf(false) }

    val loadedBitmap by produceState<Bitmap?>(initialValue = bitmap, bitmap, imagePath) {
        if (bitmap != null) {
            value = bitmap
        } else if (!imagePath.isNullOrBlank()) {
            value = withContext(Dispatchers.IO) { decodeSampledFromPath(imagePath, 900) }
        }
    }

    val fullHeadline = remember(entryTitle, focusMinutes) {
        "${entryTitle.ifBlank { "Focus Session" }}: ${focusMinutes}m"
    }
    val dateLabelsSequence = remember(createdAtMs) {
        val fmt = SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
        val dayMs = 86_400_000L
        listOf(
            fmt.format(Date(createdAtMs - dayMs * 2L)),
            fmt.format(Date(createdAtMs - dayMs)),
            fmt.format(Date(createdAtMs))
        )
    }

    LaunchedEffect(imagePath, createdAtMs) {
        coverFlipDeg.snapTo(0f)
        pageFlipDeg.snapTo(0f)
        dateStepIndex = 0
        typedChars = 0
        stickerLanded = false
        woodenStampPressed = false
        woodenStampLifted = false
        sealVisible = false
        footerVisible = false

        // Stage 1: Textured hardcover holds briefly, then physically swings open smoothly around left spine
        delay(420L)
        onTriggerPageFlipSfx()
        coverFlipDeg.animateTo(
            targetValue = -168f,
            animationSpec = tween(durationMillis = 1150, easing = FastOutSlowInEasing)
        )

        // Stage 2: Turning cream ruled sheet showing yesterday's date bends & flips over smoothly
        delay(160L)
        dateStepIndex = 1
        onTriggerPageFlipSfx()
        pageFlipDeg.animateTo(
            targetValue = -175f,
            animationSpec = tween(durationMillis = 1100, easing = FastOutSlowInEasing)
        )
        dateStepIndex = 2

        // Stage 3: Type session summary onto clean ruled paper line gracefully
        delay(180L)
        val total = fullHeadline.length.coerceAtLeast(1)
        val perCharDelay = (850L / total).coerceIn(24L, 62L)
        for (c in 1..total) {
            typedChars = c
            delay(perCharDelay)
        }

        // Stage 4: Perforated stamp sticker swoops down onto top-left page unhurriedly
        delay(180L)
        stickerLanded = true
        delay(820L)

        // Stage 5: 3D wooden rubber stamp presses smoothly bottom-right, lifts, leaves CERTIFIED FOXUS ink seal
        woodenStampPressed = true
        delay(340L)
        sealVisible = true
        onTriggerStampSfx()
        delay(280L)
        woodenStampLifted = true
        delay(220L)
        footerVisible = true
    }

    val stickerX by animateFloatAsState(
        targetValue = if (stickerLanded) 0f else 170f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "sticker_x"
    )
    val stickerY by animateFloatAsState(
        targetValue = if (stickerLanded) 0f else -290f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "sticker_y"
    )
    val stickerScale by animateFloatAsState(
        targetValue = if (stickerLanded) 1f else 0.28f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "sticker_scale"
    )
    val knobScale by animateFloatAsState(
        targetValue = when {
            woodenStampLifted -> 1.35f
            woodenStampPressed -> 0.94f
            else -> 1.65f
        },
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "wood_knob_scale"
    )
    val knobAlpha by animateFloatAsState(
        targetValue = when {
            woodenStampLifted -> 0f
            woodenStampPressed -> 1f
            else -> 0f
        },
        animationSpec = tween(durationMillis = 280),
        label = "wood_knob_alpha"
    )
    val sealScale by animateFloatAsState(
        targetValue = if (sealVisible) 1f else 1.25f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "seal_scale"
    )
    val footerAlpha by animateFloatAsState(
        targetValue = if (footerVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 280),
        label = "footer_alpha"
    )
    val isBookOpen = coverFlipDeg.value < -82f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0D0B))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Minimal Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = EmeraldBright)
                Text(
                    text = "My Stamps",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 19.sp
                )
            }
            IconButton(onClick = onDone) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
            }
        }

        // Physical Regain-Style 3D Hinged Hardcover + 3D Turning Page + Editable Ruled Sheet
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(468.dp),
                contentAlignment = Alignment.Center
            ) {
                // Base Open Hardcover with Left Spine Edge + Final Cream Ruled Page Underneath
                Surface(
                    shape = RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp, topEnd = 22.dp, bottomEnd = 22.dp),
                    color = Color(0xFF1A4B33),
                    border = BorderStroke(2.dp, Color(0xFF2D7150)),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 10.dp, bottom = 10.dp, start = 6.dp, end = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFE7E1D3), Color(0xFFF6F1E6), Color(0xFFD5CEBF))
                                    )
                                )
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            RuledNotebookPaper(modifier = Modifier.fillMaxSize()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Top Row: Date Box + Tag
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFE5EFE8),
                                            border = BorderStroke(1.dp, Color(0xFFBFD7C6))
                                        ) {
                                            Text(
                                                text = entryTag.ifBlank { "Study" },
                                                color = Color(0xFF1F543A),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFFBF8F1),
                                            border = BorderStroke(1.dp, Color(0xFFDAD3C5))
                                        ) {
                                            Text(
                                                text = dateLabelsSequence.last(),
                                                color = Color(0xFF3E4440),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }

                                    // Center Composition Area: Top-Left Stamp + Ruled Headline & Editable Handwritten Notes + Seal
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .padding(top = 8.dp)
                                    ) {
                                        val bmpToDraw = loadedBitmap
                                        if (bmpToDraw != null && stickerLanded) {
                                            PostageStampCard(
                                                hasBorder = hasBorder,
                                                toothColor = Color.White,
                                                holeColor = Color(0xFFFBF8F1),
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(top = 4.dp, start = 2.dp)
                                                    .size(138.dp, 160.dp)
                                                    .rotate(-3f)
                                            ) {
                                                Image(
                                                    bitmap = bmpToDraw.asImageBitmap(),
                                                    contentDescription = "Desk study stamp",
                                                    contentScale = ContentScale.Crop,
                                                    colorFilter = ColorFilter.colorMatrix(
                                                        ColorMatrix(StampBookStore.buildColorMatrixValues(filter))
                                                    ),
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }

                                        // Typewriter-revealed Line + Tappable Anytime Notebook Note Block
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.CenterStart)
                                                .fillMaxWidth()
                                                .padding(top = 122.dp, end = 98.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val shownLine = fullHeadline.take(typedChars)
                                            Text(
                                                text = shownLine,
                                                fontFamily = PlusJakartaSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 16.sp,
                                                color = Color(0xFF1F2622),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (typedChars >= fullHeadline.length) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable(enabled = onSaveNotes != null) { showNoteEditor = true }
                                                        .padding(vertical = 3.dp)
                                                ) {
                                                    Text(
                                                        text = currentNotes.ifBlank {
                                                            if (onSaveNotes != null) "Tap to write notebook notes..." else ""
                                                        },
                                                        fontSize = 13.5.sp,
                                                        lineHeight = 19.sp,
                                                        fontFamily = PlusJakartaSansFontFamily,
                                                        fontWeight = FontWeight.Medium,
                                                        color = if (currentNotes.isNotBlank()) Color(0xFF1A2F24) else Color(0xFF6B7B72),
                                                        maxLines = 4,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    if (onSaveNotes != null) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Edit,
                                                            contentDescription = "Edit notes",
                                                            tint = Color(0xFF2D6A4A),
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (sealVisible) {
                                            CertifiedFoxusInkSealCanvas(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(end = 6.dp, bottom = 6.dp)
                                                    .size(92.dp)
                                                    .scale(sealScale)
                                            )
                                        }

                                        if (woodenStampPressed && !woodenStampLifted || knobAlpha > 0.02f) {
                                            WoodenRubberStampKnobCanvas(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(end = 4.dp, bottom = 4.dp)
                                                    .size(100.dp)
                                                    .scale(knobScale)
                                                    .alpha(knobAlpha)
                                            )
                                        }
                                    }
                                }
                            }

                            // 3D Turning Page Sheet (visible during pageFlipDeg 0..-175°, showing yesterday's date card turning over like f_035!)
                            if (pageFlipDeg.value > -165f && isBookOpen) {
                                val turnNorm = (kotlin.math.abs(pageFlipDeg.value) / 180f).coerceIn(0f, 1f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            transformOrigin = TransformOrigin(0f, 0.5f)
                                            rotationY = pageFlipDeg.value
                                            cameraDistance = 14f * density
                                        }
                                ) {
                                    RuledNotebookPaper(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFFBF8F1),
                                                border = BorderStroke(1.dp, Color(0xFFDAD3C5))
                                            ) {
                                                Text(
                                                    text = dateLabelsSequence[1],
                                                    color = Color(0xFF3E4440),
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(
                                                            Color.Black.copy(alpha = 0.08f + 0.16f * turnNorm),
                                                            Color.Transparent
                                                        )
                                                    )
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3D Hinged Textured Emerald Leather Hardcover Front Leaf (swings open 0 -> -168° around left spine!)
                if (coverFlipDeg.value > -110f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                rotationY = coverFlipDeg.value
                                cameraDistance = 14f * density
                            }
                            .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 22.dp, bottomEnd = 22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF1F543A), Color(0xFF163D2A), Color(0xFF112E20))
                                )
                            )
                            .border(
                                1.5.dp,
                                Color(0xFF2F7552),
                                RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 22.dp, bottomEnd = 22.dp)
                            )
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            var x = 6.dp.toPx()
                            while (x < size.width) {
                                drawLine(Color(0x10FFFFFF), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                                x += 4.dp.toPx()
                            }
                            drawRect(
                                color = Color(0xFFE7E0D0),
                                topLeft = Offset(0f, size.height - 9.dp.toPx()),
                                size = Size(size.width - 10.dp.toPx(), 9.dp.toPx())
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(28.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.padding(top = 18.dp)) {
                                Text(
                                    text = "My\nStamps",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 32.sp,
                                    lineHeight = 36.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = dateLabelsSequence.last(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFA7D4BA)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = Color(0x368DEB75),
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .size(64.dp)
                            )
                        }
                    }
                }
            }

            // Flying Corner Sticker overlay before it settles onto top-left page
            val previewBmp = loadedBitmap
            if (previewBmp != null && !stickerLanded) {
                PostageStampCard(
                    hasBorder = hasBorder,
                    toothColor = Color.White,
                    holeColor = Color(0xFF0A0D0B),
                    modifier = Modifier
                        .size(134.dp, 156.dp)
                        .graphicsLayer {
                            translationX = stickerX
                            translationY = stickerY
                            scaleX = stickerScale
                            scaleY = stickerScale
                            rotationZ = if (isBookOpen) -3f else 6f
                        }
                ) {
                    Image(
                        bitmap = previewBmp.asImageBitmap(),
                        contentDescription = "Floating sticker",
                        contentScale = ContentScale.Crop,
                        colorFilter = ColorFilter.colorMatrix(
                            ColorMatrix(StampBookStore.buildColorMatrixValues(filter))
                        ),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Bottom Bar matching f_042.jpg: Wide White "Save" Pill + Circular Share Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(footerAlpha)
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    onSaveNotes?.invoke(currentNotes)
                    onDone()
                },
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ObsidianInk),
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("notebook_save_done_button")
            ) {
                Text("Save", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            IconButton(
                onClick = onShare,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1A211D))
                    .border(1.dp, Color(0x33FFFFFF), CircleShape)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = "Share stamp", tint = Color.White)
            }
        }
    }

    if (showNoteEditor && onSaveNotes != null) {
        NotebookNotesEditDialog(
            title = entryTitle.ifBlank { "Focus Session" },
            initialNotes = currentNotes,
            onDismiss = { showNoteEditor = false },
            onSave = { edited ->
                currentNotes = edited
                onSaveNotes(edited)
                showNoteEditor = false
            }
        )
    }
}

@Composable
private fun NotebookNotesEditDialog(
    title: String,
    initialNotes: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var draft by remember(initialNotes) { mutableStateOf(initialNotes) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF101914),
        titleContentColor = Color.White,
        title = {
            Text(
                text = "Notebook Notes · $title",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                label = { Text("Write key points, formulas or reflection...") },
                minLines = 4,
                maxLines = 8,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldBright,
                    unfocusedBorderColor = Color(0x33FFFFFF),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(draft) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianInk)
            ) {
                Text("Save Note", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFF9EB0A6))
            }
        }
    )
}

@Composable
private fun RuledNotebookPaper(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 16.dp, bottomEnd = 16.dp),
        color = Color(0xFFFBF7EE),
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gap = 27.dp.toPx()
                var y = 62.dp.toPx()
                while (y < size.height - 16f) {
                    drawLine(
                        color = Color(0xFFEBE4D4),
                        start = Offset(14.dp.toPx(), y),
                        end = Offset(size.width - 14.dp.toPx(), y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += gap
                }
            }
            content()
        }
    }
}

@Composable
private fun WoodenRubberStampKnobCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f
        // Drop shadow
        drawCircle(
            color = Color(0x4D000000),
            radius = r * 0.98f,
            center = Offset(c.x + 4f, c.y + 8f)
        )
        // Turned wood outer rim
        drawCircle(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFB38659),
                    0.48f to Color(0xFF8B623B),
                    0.82f to Color(0xFF6B4727),
                    1.0f to Color(0xFF4F3219)
                ),
                center = Offset(c.x - r * 0.14f, c.y - r * 0.14f),
                radius = r
            ),
            radius = r * 0.94f,
            center = c
        )
        // Wood lathe grain rings matching f_041
        listOf(0.84f, 0.72f, 0.56f, 0.36f).forEach { factor ->
            drawCircle(
                color = Color(0x383A220F),
                radius = r * factor,
                center = c,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }
        // Central handle highlight
        drawCircle(
            color = Color(0x33F5DEC2),
            radius = r * 0.24f,
            center = Offset(c.x - r * 0.05f, c.y - r * 0.05f)
        )
    }
}

@Composable
private fun CertifiedFoxusInkSealCanvas(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension / 2f
            val ink = Color(0xFF28824B)
            // Outer double stamp rings
            drawCircle(color = ink, radius = r * 0.92f, center = c, style = Stroke(width = 2.dp.toPx()))
            drawCircle(color = ink.copy(alpha = 0.72f), radius = r * 0.62f, center = c, style = Stroke(width = 1.4.dp.toPx()))
            // Perimeter micro dots
            for (k in 0 until 20) {
                val rad = k * (2.0 * PI / 20.0)
                val dx = cos(rad).toFloat() * (r * 0.77f)
                val dy = sin(rad).toFloat() * (r * 0.77f)
                drawCircle(color = ink.copy(alpha = 0.78f), radius = 1.2.dp.toPx(), center = Offset(c.x + dx, c.y + dy))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = Color(0xFF28824B),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "CERTIFIED\nFOXUS",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 7.5.sp,
                lineHeight = 9.sp,
                color = Color(0xFF28824B),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun StampBookGalleryScreen(
    stamps: List<StampEntry>,
    onNewStampClicked: () -> Unit,
    onUpdateStampNotes: (id: Long, newNotes: String) -> Unit = { _, _ -> },
    onDeleteStamp: (Long) -> Unit,
    onPlayPageFlipSound: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inspectingPhotoStamp by remember { mutableStateOf<StampEntry?>(null) }
    var replayingStamp by remember { mutableStateOf<StampEntry?>(null) }
    var editingNotesStamp by remember { mutableStateOf<StampEntry?>(null) }
    var useNotebookView by remember { mutableStateOf(true) }

    val dateKeyFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val dateHeaderFormat = remember { SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault()) }
    val chipFormat = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }

    val groupedByDate = remember(stamps) {
        stamps.groupBy { dateKeyFormat.format(Date(it.createdAtMs)) }
            .entries
            .sortedByDescending { it.key }
            .map { (key, list) ->
                val sampleTime = list.maxOf { it.createdAtMs }
                Triple(key, sampleTime, list.sortedByDescending { it.createdAtMs })
            }
    }
    var selectedDateIndex by remember(groupedByDate.size) { mutableIntStateOf(0) }
    val clampedDateIndex = selectedDateIndex.coerceIn(0, (groupedByDate.size - 1).coerceAtLeast(0))

    EmeraldAmbientBackdrop(modifier = Modifier.testTag("stamp_book_gallery")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Column {
                        Text("My Stamps", fontFamily = PlusJakartaSansFontFamily, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 20.sp)
                        Text("${stamps.size} study memory ${if (stamps.size == 1) "stamp" else "stamps"}", color = Color(0xFF93A59B), fontSize = 11.5.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (stamps.isNotEmpty()) {
                        IconButton(
                            onClick = { useNotebookView = !useNotebookView },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF15221B))
                                .border(1.dp, Color(0x28FFFFFF), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (useNotebookView) Icons.Rounded.GridView else Icons.Rounded.AutoStories,
                                contentDescription = if (useNotebookView) "Grid View" else "Notebook View",
                                tint = EmeraldBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Button(
                        onClick = onNewStampClicked,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianInk),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Stamp", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (stamps.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(56.dp))
                        Text("Your Stamp Book is waiting", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            text = "Finish a focus session or snap your study setup to press your first certified desk stamp into My Stamps.",
                            color = Color(0xFF94A69C),
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = onNewStampClicked,
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ObsidianInk)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Capture First Stamp", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (useNotebookView && groupedByDate.isNotEmpty()) {
                // Horizontal Date Page Selector Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groupedByDate.forEachIndexed { idx, (_, ms, list) ->
                        val active = idx == clampedDateIndex
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) EmeraldBright else Color(0xFF142019),
                            border = BorderStroke(1.dp, if (active) EmeraldBright else Color(0x28FFFFFF)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    if (selectedDateIndex != idx) {
                                        onPlayPageFlipSound()
                                        selectedDateIndex = idx
                                    }
                                }
                        ) {
                            Text(
                                text = "${chipFormat.format(Date(ms))} · ${list.size}",
                                color = if (active) ObsidianInk else Color(0xFFD5E1DA),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Date-Wise Open Cream Hardcover Notebook Page
                val (_, activeDateMs, dayStamps) = groupedByDate[clampedDateIndex]
                Surface(
                    shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp, topEnd = 22.dp, bottomEnd = 22.dp),
                    color = Color(0xFF1A4B33),
                    border = BorderStroke(2.dp, Color(0xFF2D7150)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 10.dp, bottom = 10.dp, start = 6.dp, end = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFFE7E1D3), Color(0xFFD5CEBF))))
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        RuledNotebookPaper(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp)
                            ) {
                                // Date Navigation Bar on Paper Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        enabled = clampedDateIndex < groupedByDate.lastIndex,
                                        onClick = {
                                            onPlayPageFlipSound()
                                            selectedDateIndex = (clampedDateIndex + 1).coerceAtMost(groupedByDate.lastIndex)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                            contentDescription = "Older page",
                                            tint = if (clampedDateIndex < groupedByDate.lastIndex) Color(0xFF1F543A) else Color(0x401F543A)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFFFBF8F1),
                                        border = BorderStroke(1.dp, Color(0xFFDAD3C5))
                                    ) {
                                        Text(
                                            text = dateHeaderFormat.format(Date(activeDateMs)),
                                            color = Color(0xFF28302B),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }

                                    IconButton(
                                        enabled = clampedDateIndex > 0,
                                        onClick = {
                                            onPlayPageFlipSound()
                                            selectedDateIndex = (clampedDateIndex - 1).coerceAtLeast(0)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                            contentDescription = "Newer page",
                                            tint = if (clampedDateIndex > 0) Color(0xFF1F543A) else Color(0x401F543A)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(dayStamps, key = { it.id }) { entry ->
                                        NotebookDayEntryRow(
                                            entry = entry,
                                            onInspect = { inspectingPhotoStamp = entry },
                                            onEditNotes = { editingNotesStamp = entry },
                                            onShare = {
                                                scope.launch {
                                                    shareStampEntry(context, entry, null, StampFilterPreset.fromId(entry.filterId))
                                                }
                                            },
                                            onDelete = { onDeleteStamp(entry.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(stamps, key = { it.id }) { entry ->
                        StampGalleryCard(
                            entry = entry,
                            onClick = { inspectingPhotoStamp = entry },
                            onDelete = { onDeleteStamp(entry.id) }
                        )
                    }
                }
            }
        }

        inspectingPhotoStamp?.let { entry ->
            StampFullImageDetailDialog(
                entry = entry,
                onEditNotes = { editingNotesStamp = entry },
                onReplayBookAnimation = {
                    inspectingPhotoStamp = null
                    replayingStamp = entry
                },
                onShare = {
                    scope.launch {
                        shareStampEntry(context, entry, null, StampFilterPreset.fromId(entry.filterId))
                    }
                },
                onDelete = {
                    inspectingPhotoStamp = null
                    onDeleteStamp(entry.id)
                },
                onDismiss = { inspectingPhotoStamp = null }
            )
        }

        replayingStamp?.let { entry ->
            StampNotebookCelebrationStage(
                entryId = entry.id,
                entryTitle = entry.title,
                entryNotes = entry.notes,
                entryTag = entry.tag,
                focusMinutes = entry.focusMinutes,
                createdAtMs = entry.createdAtMs,
                bitmap = null,
                filter = StampFilterPreset.fromId(entry.filterId),
                hasBorder = entry.hasBorder,
                imagePath = entry.imagePath,
                onTriggerPageFlipSfx = onPlayPageFlipSound,
                onTriggerStampSfx = {},
                onSaveNotes = { updatedNotes ->
                    onUpdateStampNotes(entry.id, updatedNotes)
                    replayingStamp = entry.copy(notes = updatedNotes)
                },
                onShare = {
                    scope.launch {
                        shareStampEntry(context, entry, null, StampFilterPreset.fromId(entry.filterId))
                    }
                },
                onDone = { replayingStamp = null }
            )
        }

        editingNotesStamp?.let { entry ->
            NotebookNotesEditDialog(
                title = entry.title.ifBlank { "Focus Session" },
                initialNotes = entry.notes,
                onDismiss = { editingNotesStamp = null },
                onSave = { updated ->
                    onUpdateStampNotes(entry.id, updated)
                    if (inspectingPhotoStamp?.id == entry.id) {
                        inspectingPhotoStamp = inspectingPhotoStamp?.copy(notes = updated)
                    }
                    editingNotesStamp = null
                }
            )
        }
    }
}

@Composable
private fun NotebookDayEntryRow(
    entry: StampEntry,
    onInspect: () -> Unit,
    onEditNotes: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val timeLabel = remember(entry.createdAtMs) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(entry.createdAtMs))
    }
    val thumbBmp by produceState<Bitmap?>(initialValue = null, entry.imagePath) {
        if (entry.imagePath.isNotBlank()) {
            value = withContext(Dispatchers.IO) { StampThumbnailCache.getOrLoad(entry.imagePath, 320) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onInspect)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PostageStampCard(
                hasBorder = entry.hasBorder,
                toothColor = Color.White,
                holeColor = Color(0xFFFBF7EE),
                modifier = Modifier
                    .size(96.dp, 112.dp)
                    .rotate(-2.5f)
            ) {
                val bmp = thumbBmp
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = entry.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFE7DFD0)))
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFE2EFE6)) {
                        Text(
                            text = "${entry.focusMinutes}m · ${entry.tag}",
                            color = Color(0xFF1F543A),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(timeLabel, fontSize = 11.sp, color = Color(0xFF69766E))
                }
                Text(
                    text = "${entry.title}: ${entry.focusMinutes}m",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF1B231E),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onEditNotes)
                        .padding(vertical = 2.dp)
                ) {
                    Text(
                        text = entry.notes.ifBlank { "+ Write notebook note..." },
                        fontSize = 13.5.sp,
                        lineHeight = 18.5.sp,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = if (entry.notes.isNotBlank()) FontWeight.Medium else FontWeight.SemiBold,
                        color = if (entry.notes.isNotBlank()) Color(0xFF1A2F24) else Color(0xFF4F6B5B),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit notebook note",
                        tint = Color(0xFF285C41),
                        modifier = Modifier.size(13.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CertifiedFoxusInkSealCanvas(modifier = Modifier.size(44.dp))
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onEditNotes, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.EditNote, contentDescription = "Write Notes", tint = Color(0xFF1F543A), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onShare, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share", tint = Color(0xFF285C41), modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = Color(0xFF8A5454), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StampGalleryCard(
    entry: StampEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = remember(entry.createdAtMs) {
        SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(entry.createdAtMs))
    }
    val thumbBmp by produceState<Bitmap?>(initialValue = null, entry.imagePath) {
        if (entry.imagePath.isNotBlank()) {
            value = withContext(Dispatchers.IO) { StampThumbnailCache.getOrLoad(entry.imagePath, 360) }
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF101814),
        border = BorderStroke(1.dp, Color(0x24FFFFFF)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PostageStampCard(
                hasBorder = entry.hasBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.9f)
            ) {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF18241E))) {
                    val bmp = thumbBmp
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = entry.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xC80C1510),
                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                    ) {
                        Text(
                            text = "${entry.focusMinutes}m",
                            color = EmeraldBright,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(entry.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("$dateLabel · ${entry.tag}", color = Color(0xFF8FA197), fontSize = 11.sp)
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete stamp",
                    tint = Color(0xFF7D8E84),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(onClick = onDelete)
                )
            }
        }
    }
}

@Composable
private fun StampFullImageDetailDialog(
    entry: StampEntry,
    onEditNotes: () -> Unit,
    onReplayBookAnimation: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val fullBmp by produceState<Bitmap?>(initialValue = null, entry.imagePath) {
        if (entry.imagePath.isNotBlank()) {
            value = withContext(Dispatchers.IO) { decodeSampledFromPath(entry.imagePath, 1440, preferRgb565 = false) }
        }
    }
    var zoomScale by remember(entry.id) { mutableStateOf(1f) }
    var panOffset by remember(entry.id) { mutableStateOf(Offset.Zero) }
    val dateText = remember(entry.createdAtMs) {
        SimpleDateFormat("EEE, dd MMM yyyy · h:mm a", Locale.getDefault()).format(Date(entry.createdAtMs))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF5050B08))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.title.ifBlank { "Focus Session" },
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$dateText · ${entry.focusMinutes}m · ${entry.tag}",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = EmeraldBright
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 10.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF0B1410))
                        .pointerInput(entry.id) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (zoomScale > 1.05f) {
                                        zoomScale = 1f
                                        panOffset = Offset.Zero
                                    } else {
                                        zoomScale = 2.4f
                                    }
                                }
                            )
                        }
                        .pointerInput(entry.id) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val nextZoom = (zoomScale * zoom).coerceIn(1f, 4f)
                                zoomScale = nextZoom
                                panOffset = if (nextZoom > 1.02f) panOffset + pan else Offset.Zero
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = fullBmp
                    if (bmp != null) {
                        PostageStampCard(
                            hasBorder = entry.hasBorder,
                            toothColor = Color(0xFFF6F2E9),
                            holeColor = Color(0xFF0B1410),
                            modifier = Modifier
                                .fillMaxWidth(0.95f)
                                .aspectRatio((bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.62f, 1.35f))
                                .graphicsLayer {
                                    scaleX = zoomScale
                                    scaleY = zoomScale
                                    translationX = panOffset.x
                                    translationY = panOffset.y
                                }
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = entry.title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(44.dp))
                            Text(
                                text = "Stamp image file is syncing or unavailable locally",
                                color = Color(0xFF9EB0A6),
                                fontSize = 13.sp
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0x9E0A120E),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                    ) {
                        Text(
                            text = if (zoomScale > 1.05f) "Pinch or double-tap to reset zoom" else "Pinch or double-tap photo to zoom",
                            color = Color(0xFFD5E2DA),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF101A15),
                    border = BorderStroke(1.dp, Color(0x288DEB75)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onEditNotes)
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "STUDY NOTE",
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = EmeraldBright
                                )
                                Text(
                                    text = entry.notes.ifBlank { "Tap to write clear notes or key formulas for this stamp..." },
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.5.sp,
                                    lineHeight = 20.sp,
                                    color = if (entry.notes.isNotBlank()) Color.White else Color(0xFF8FA197)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Note", tint = EmeraldBright, modifier = Modifier.size(18.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onReplayBookAnimation,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Book View", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                            Button(
                                onClick = onShare,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = ObsidianInk),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Share", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF211414))
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Stamp", tint = Color(0xFFFF7A7A), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun decodeSampledFromPath(path: String, reqSize: Int, preferRgb565: Boolean = false): Bitmap? = runCatching {
    val f = File(path)
    if (!f.exists()) return null
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, opts)
    var inSample = 1
    while ((opts.outWidth / inSample) > reqSize * 2 || (opts.outHeight / inSample) > reqSize * 2) {
        inSample *= 2
    }
    BitmapFactory.decodeFile(
        path,
        BitmapFactory.Options().apply {
            inSampleSize = inSample
            if (preferRgb565) inPreferredConfig = Bitmap.Config.RGB_565
        }
    )
}.getOrNull()

private fun decodeSampledFromUri(context: Context, uri: Uri, reqSize: Int): Bitmap? = runCatching {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    var inSample = 1
    while ((opts.outWidth / inSample) > reqSize * 2 || (opts.outHeight / inSample) > reqSize * 2) {
        inSample *= 2
    }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = inSample })
    }
}.getOrNull()

private fun imageProxyToRotatedBitmap(image: ImageProxy): Bitmap? = runCatching {
    val buffer = image.planes.firstOrNull()?.buffer ?: return null
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    var inSample = 1
    while ((bounds.outWidth / inSample) > 1440 || (bounds.outHeight / inSample) > 1440) {
        inSample *= 2
    }
    val raw = BitmapFactory.decodeByteArray(
        bytes,
        0,
        bytes.size,
        BitmapFactory.Options().apply { inSampleSize = inSample }
    ) ?: return null
    val rotation = image.imageInfo.rotationDegrees.toFloat()
    if (rotation == 0f) raw else {
        val m = Matrix().apply { postRotate(rotation) }
        val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
        if (rotated !== raw) raw.recycle()
        rotated
    }
}.getOrNull()

private suspend fun shareStampEntry(
    context: Context,
    entry: StampEntry?,
    fallbackBitmap: Bitmap?,
    filter: StampFilterPreset
) {
    val title = entry?.title?.ifBlank { "Focus Session" } ?: "Focus Session"
    val mins = entry?.focusMinutes ?: 0
    val msg = "Just logged ${mins}m of deep focus on FoXus ($title)! Stay locked in: https://foxus-web.netlify.app"

    val shareFile = withContext(Dispatchers.IO) {
        runCatching {
            val rawBmp = fallbackBitmap?.let { StampBookStore.applyFilterToBitmap(it, filter) }
                ?: entry?.imagePath?.takeIf { it.isNotBlank() }?.let { decodeSampledFromPath(it, 900) }
                ?: return@runCatching null

            // Render shareable dark emerald FoXus Stamp Card composite in cacheDir
            val outW = 720
            val outH = 880
            val out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
            val c = AndroidCanvas(out)
            c.drawColor(AndroidColor.parseColor("#0B1510"))

            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#F6F2E9") }
            c.drawRoundRect(RectF(40f, 40f, outW - 40f, outH - 40f), 32f, 32f, cardPaint)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.parseColor("#132019")
                textSize = 38f
                isFakeBoldText = true
            }
            c.drawText(title, 76f, 118f, titlePaint)

            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.parseColor("#2B6A44")
                textSize = 26f
                isFakeBoldText = true
            }
            c.drawText("${mins}m focused · FoXus Certified", 76f, 162f, subPaint)

            val imgRect = RectF(76f, 196f, outW - 76f, outH - 120f)
            c.drawBitmap(rawBmp, null, imgRect, Paint(Paint.ANTI_ALIAS_FLAG))

            val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.parseColor("#4F5E55")
                textSize = 22f
            }
            c.drawText("FoXus App · foxus-web.netlify.app", 76f, outH - 68f, footPaint)

            val f = File(context.cacheDir, "foxus_stamp_share_${System.currentTimeMillis()}.jpg")
            FileOutputStream(f).use { out.compress(Bitmap.CompressFormat.JPEG, 92, it) }
            f
        }.getOrNull()
    }

    withContext(Dispatchers.Main) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_TEXT, msg)
            if (shareFile != null && shareFile.exists()) {
                val uri = runCatching {
                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", shareFile)
                }.getOrNull()
                if (uri != null) {
                    type = "image/jpeg"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = ClipData.newRawUri("FoXus Stamp", uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } else {
                    type = "text/plain"
                }
            } else {
                type = "text/plain"
            }
        }
        runCatching {
            val chooser = Intent.createChooser(intent, "Share FoXus Stamp").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }.onFailure {
            Toast.makeText(context, "Unable to open share sheet on this device.", Toast.LENGTH_SHORT).show()
        }
    }
}
