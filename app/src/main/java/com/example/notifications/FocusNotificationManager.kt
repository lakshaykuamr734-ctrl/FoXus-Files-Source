package com.example.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

internal object FoxusNotificationArt {
    @Volatile
    private var cachedEkuuLargeIcon: Bitmap? = null

    fun ekuuLargeIcon(context: Context): Bitmap? {
        cachedEkuuLargeIcon?.let { if (!it.isRecycled) return it }
        return runCatching {
            val size = 128
            val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF102018.toInt()
            }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF8DEB75.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
            val radius = size / 2f
            canvas.drawCircle(radius, radius, radius - 2f, bgPaint)
            canvas.drawCircle(radius, radius, radius - 3.5f, borderPaint)

            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            val raw = BitmapFactory.decodeResource(context.resources, R.drawable.ekuu_cutout_idle, opts)
            if (raw != null) {
                val pad = 12f
                val dst = RectF(pad, pad, size - pad, size - pad)
                canvas.drawBitmap(raw, null, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                raw.recycle()
            }
            cachedEkuuLargeIcon = out
            out
        }.getOrNull()
    }
}

class FocusNotificationManager(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_ID = "focus_forest_channel"
        const val CHANNEL_NAME = "Focus Session"
        const val NOTIFICATION_ID = 2001

        const val ACTION_PAUSE = "com.example.focusforest.ACTION_PAUSE"
        const val ACTION_RESUME = "com.example.focusforest.ACTION_RESUME"
        const val ACTION_STOP = "com.example.focusforest.ACTION_STOP"
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows ongoing focus progress and tree growth status."
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun buildFocusNotification(
        formattedRemaining: String,
        statusText: String,
        isPaused: Boolean,
        isPlacementMode: Boolean,
        progressPercent: Int = 50
    ): Notification {
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val pauseResumeIntent = Intent(context, com.example.service.FocusForegroundService::class.java).apply {
            action = if (isPaused) ACTION_RESUME else ACTION_PAUSE
        }
        val pauseResumePendingIntent = PendingIntent.getService(
            context,
            1,
            pauseResumeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, com.example.service.FocusForegroundService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            context,
            2,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val pauseResumeTitle = if (isPaused) "Resume" else "Pause"

        val modeLabel = if (isPlacementMode) "Placement Focus" else "Deep Focus"
        val titleText = if (isPaused) {
            "FoXus Paused · $formattedRemaining left"
        } else {
            "$formattedRemaining · $modeLabel"
        }
        val bodyText = if (isPaused) {
            "$statusText — Tap Resume when ready to continue growing."
        } else {
            "$statusText · Distractions shielded"
        }
        val clampedProgress = progressPercent.coerceIn(0, 100)

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(titleText)
            .setContentText(bodyText)
            .setSubText("FoXus Sanctuary")
            .setSmallIcon(R.drawable.ic_foxus_notification)
            .setLargeIcon(FoxusNotificationArt.ekuuLargeIcon(context))
            .setColor(0xFF8DEB75.toInt())
            .setProgress(100, clampedProgress, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                if (isPaused) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause,
                pauseResumeTitle,
                pauseResumePendingIntent
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "End",
                stopPendingIntent
            )
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    fun updateNotification(
        formattedRemaining: String,
        statusText: String,
        isPaused: Boolean,
        isPlacementMode: Boolean,
        progressPercent: Int = 50
    ) {
        val notification = buildFocusNotification(formattedRemaining, statusText, isPaused, isPlacementMode, progressPercent)
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun cancelNotification() {
        notificationManager.cancel(NOTIFICATION_ID)
    }
}
