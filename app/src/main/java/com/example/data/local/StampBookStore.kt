package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

enum class StampFilterPreset(val id: String, val label: String) {
    ORIGINAL("original", "Original"),
    WARM("warm", "Warm"),
    VINTAGE("vintage", "Vintage"),
    MONO("mono", "Mono"),
    COOL("cool", "Cool"),
    GRAINY("grainy", "Film");

    companion object {
        fun fromId(id: String): StampFilterPreset =
            entries.firstOrNull { it.id == id } ?: ORIGINAL
    }
}

data class StampEntry(
    val id: Long,
    val title: String,
    val notes: String,
    val tag: String,
    val focusMinutes: Int,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val createdAtMs: Long,
    val imagePath: String,
    val hasBorder: Boolean = true,
    val filterId: String = StampFilterPreset.ORIGINAL.id,
    val isProductive: Boolean = true,
    val cloudImageBase64: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("notes", notes)
        put("tag", tag)
        put("focusMinutes", focusMinutes)
        put("startTimeMs", startTimeMs)
        put("endTimeMs", endTimeMs)
        put("createdAtMs", createdAtMs)
        put("imagePath", imagePath)
        put("hasBorder", hasBorder)
        put("filterId", filterId)
        put("isProductive", isProductive)
    }

    companion object {
        fun fromJson(obj: JSONObject): StampEntry = StampEntry(
            id = obj.optLong("id", System.currentTimeMillis()),
            title = obj.optString("title", "Focus Session"),
            notes = obj.optString("notes", ""),
            tag = obj.optString("tag", "Study"),
            focusMinutes = obj.optInt("focusMinutes", 0),
            startTimeMs = obj.optLong("startTimeMs", 0L),
            endTimeMs = obj.optLong("endTimeMs", 0L),
            createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis()),
            imagePath = obj.optString("imagePath", ""),
            hasBorder = obj.optBoolean("hasBorder", true),
            filterId = obj.optString("filterId", StampFilterPreset.ORIGINAL.id),
            isProductive = obj.optBoolean("isProductive", true)
        )

        fun serializeList(entries: List<StampEntry>): String {
            val arr = JSONArray()
            entries.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun parseList(rawJson: String?): List<StampEntry> {
            if (rawJson.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(rawJson)
                buildList {
                    for (i in 0 until arr.length()) {
                        arr.optJSONObject(i)?.let { add(fromJson(it)) }
                    }
                }.sortedByDescending { it.createdAtMs }
            }.getOrDefault(emptyList())
        }
    }
}

class StampBookStore(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _stamps = MutableStateFlow(loadFromDisk())
    val stamps: StateFlow<List<StampEntry>> = _stamps.asStateFlow()

    private fun loadFromDisk(): List<StampEntry> =
        StampEntry.parseList(prefs.getString(KEY_STAMPS_JSON, null))

    fun saveStampBitmap(source: Bitmap, filter: StampFilterPreset): String {
        val dir = File(context.filesDir, "stamps").apply { mkdirs() }
        val file = File(dir, "stamp_${System.currentTimeMillis()}.jpg")
        val filtered = applyFilterToBitmap(source, filter)
        FileOutputStream(file).use { out ->
            filtered.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        return file.absolutePath
    }

    fun addStamp(entry: StampEntry) {
        val updated = (listOf(entry) + _stamps.value.filterNot { it.id == entry.id })
            .take(MAX_STAMPS)
        persist(updated)
    }

    fun updateStampNotes(id: Long, newNotes: String) {
        val updated = _stamps.value.map { entry ->
            if (entry.id == id) entry.copy(notes = newNotes.trim()) else entry
        }
        persist(updated)
    }

    fun deleteStamp(id: Long) {
        val target = _stamps.value.firstOrNull { it.id == id }
        if (target != null && target.imagePath.isNotBlank()) {
            runCatching { File(target.imagePath).delete() }
        }
        persist(_stamps.value.filterNot { it.id == id })
    }

    fun replaceAllFromCloud(cloudStamps: List<StampEntry>) {
        val currentMap = _stamps.value.associateBy { it.id }
        val normalized = cloudStamps
            .sortedByDescending { it.createdAtMs }
            .take(MAX_STAMPS)
            .map { entry ->
                val existingPath = entry.imagePath.takeIf { it.isNotBlank() && File(it).exists() }
                    ?: currentMap[entry.id]?.imagePath?.takeIf { it.isNotBlank() && File(it).exists() }
                    ?: if (entry.cloudImageBase64.isNotBlank()) {
                        restoreImageFromBase64(entry.id, entry.cloudImageBase64)
                    } else ""
                entry.copy(imagePath = existingPath, cloudImageBase64 = "")
            }
        persist(normalized)
    }

    fun clearAllLocal() {
        val dir = File(context.filesDir, "stamps")
        if (dir.exists()) {
            runCatching { dir.listFiles()?.forEach { it.delete() } }
        }
        persist(emptyList())
    }

    fun restoreImageFromBase64(stampId: Long, base64: String): String {
        if (base64.isBlank()) return ""
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            val dir = File(context.filesDir, "stamps").apply { mkdirs() }
            val file = File(dir, "stamp_$stampId.jpg")
            FileOutputStream(file).use { it.write(bytes) }
            file.absolutePath
        }.getOrDefault("")
    }

    fun encodeImageFileToBase64(imagePath: String): String {
        if (imagePath.isBlank()) return ""
        val file = File(imagePath)
        if (!file.exists()) return ""
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(imagePath, bounds)
            val maxDim = 540
            var sample = 1
            while ((bounds.outWidth / sample) > maxDim * 2 || (bounds.outHeight / sample) > maxDim * 2) {
                sample *= 2
            }
            val bmp = BitmapFactory.decodeFile(
                imagePath,
                BitmapFactory.Options().apply { inSampleSize = sample }
            ) ?: return ""
            val scale = minOf(1f, maxDim.toFloat() / maxOf(bmp.width, bmp.height).coerceAtLeast(1))
            val scaled = if (scale < 0.99f) {
                Bitmap.createScaledBitmap(
                    bmp,
                    maxOf(1, (bmp.width * scale).toInt()),
                    maxOf(1, (bmp.height * scale).toInt()),
                    true
                )
            } else bmp
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 74, out)
            if (scaled !== bmp) scaled.recycle()
            bmp.recycle()
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }.getOrDefault("")
    }

    private fun persist(list: List<StampEntry>) {
        prefs.edit().putString(KEY_STAMPS_JSON, StampEntry.serializeList(list)).apply()
        _stamps.value = list
    }

    companion object {
        private const val PREFS_NAME = "foxus_stamp_book_prefs"
        private const val KEY_STAMPS_JSON = "stamps_json"
        private const val MAX_STAMPS = 120

        fun buildColorMatrixValues(filter: StampFilterPreset): FloatArray = when (filter) {
            StampFilterPreset.ORIGINAL -> floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            StampFilterPreset.WARM -> floatArrayOf(
                1.12f, 0f, 0f, 0f, 8f,
                0f, 1.03f, 0f, 0f, 4f,
                0f, 0f, 0.88f, 0f, -6f,
                0f, 0f, 0f, 1f, 0f
            )
            StampFilterPreset.VINTAGE -> floatArrayOf(
                0.92f, 0.22f, 0.08f, 0f, 10f,
                0.08f, 0.88f, 0.06f, 0f, 6f,
                0.04f, 0.08f, 0.68f, 0f, 2f,
                0f, 0f, 0f, 1f, 0f
            )
            StampFilterPreset.MONO -> floatArrayOf(
                0.33f, 0.59f, 0.11f, 0f, 0f,
                0.33f, 0.59f, 0.11f, 0f, 0f,
                0.33f, 0.59f, 0.11f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
            StampFilterPreset.COOL -> floatArrayOf(
                0.88f, 0f, 0f, 0f, -4f,
                0f, 1.01f, 0f, 0f, 4f,
                0f, 0f, 1.16f, 0f, 12f,
                0f, 0f, 0f, 1f, 0f
            )
            StampFilterPreset.GRAINY -> floatArrayOf(
                1.08f, 0.06f, 0f, 0f, -6f,
                0.04f, 1.06f, 0.04f, 0f, -4f,
                0f, 0.06f, 0.94f, 0f, 4f,
                0f, 0f, 0f, 1f, 0f
            )
        }

        fun applyFilterToBitmap(source: Bitmap, filter: StampFilterPreset): Bitmap {
            val maxDim = 960
            val scale = minOf(1f, maxDim.toFloat() / maxOf(source.width, source.height))
            val w = maxOf(1, (source.width * scale).toInt())
            val h = maxOf(1, (source.height * scale).toInt())
            val scaled = if (scale < 0.99f) Bitmap.createScaledBitmap(source, w, h, true) else source
            val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(ColorMatrix(buildColorMatrixValues(filter)))
            }
            canvas.drawBitmap(scaled, 0f, 0f, paint)
            return out
        }
    }
}
