package com.praisetechzw.netindicator.engine.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import com.praisetechzw.netindicator.MainActivity
import com.praisetechzw.netindicator.R
import com.praisetechzw.netindicator.engine.NetworkSpeed
import com.praisetechzw.netindicator.engine.NetworkState
import com.praisetechzw.netindicator.engine.SpeedFormatter
import com.praisetechzw.netindicator.utils.FormatUtils
import kotlin.math.ln

/**
 * Defines what speed metrics are shown in the persistent notification.
 */
enum class NotificationDisplayMode(val label: String) {
    TOTAL_SPEED("Total"),
    UPLOAD_AND_DOWNLOAD("Down + Up"),
    DOWNLOAD_ONLY("Down"),
    UPLOAD_ONLY("Up");

    companion object {
        fun fromName(name: String): NotificationDisplayMode =
            entries.firstOrNull { it.name == name } ?: UPLOAD_AND_DOWNLOAD
    }
}

/**
 * Distinct visual styles for the live status-bar speed indicator icon.
 */
enum class StatusBarIndicatorStyle(val label: String, val subtitle: String) {
    PILL_BADGE("Pill", "High-contrast capsule"),
    STACKED("Stacked", "Classic bold readout"),
    PULSE_BARS("Bars", "Speed + live load bars"),
    DUAL_SPLIT("Split", "Down & up micro rows"),
    MINIMAL_ARC("Arc", "NetPulse gauge symbol");

    companion object {
        fun fromName(name: String): StatusBarIndicatorStyle =
            entries.firstOrNull { it.name == name } ?: PILL_BADGE
    }
}

/**
 * Low-overhead notification renderer designed to minimize system_server CPU load & RAM churn:
 * - Reuses a single 96x96 Bitmap, Canvas, Paint set, and Typeface across updates.
 * - Diff-checks rendered state before invoking NotificationManager.notify().
 * - Uses IMPORTANCE_MIN silent channel when disconnected + hideWhenDisconnected is ON (no empty box/circle).
 * - Supports Compact Mode (single crisp line, no forced expanded chrome in the shade).
 */
class NetPulseNotificationManager(private val context: Context) {

    companion object {
        const val OFFLINE_HIDDEN_CHANNEL_ID = "net_pulse_hidden_offline_channel"
    }

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @Volatile var displayMode: NotificationDisplayMode = NotificationDisplayMode.UPLOAD_AND_DOWNLOAD
    @Volatile var indicatorStyle: StatusBarIndicatorStyle = StatusBarIndicatorStyle.PILL_BADGE
    @Volatile var hideWhenDisconnected: Boolean = true
    @Volatile var showDetailedSpeed: Boolean = true
    @Volatile var compactMode: Boolean = true
    @Volatile var todayTotalBytes: Long = 0L

    // Single reused graphics buffers to prevent per-second Bitmap/Paint GC churn & RAM growth
    private val iconBitmap: Bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
    private val iconCanvas: Canvas = Canvas(iconBitmap)
    private val boldTypeface: Typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    private val capsuleRect = RectF(2f, 8f, 94f, 88f)
    private val barRect = RectF()
    private val barHeights = floatArrayOf(12f, 19f, 26f, 34f)
    private val barXPositions = floatArrayOf(14f, 33f, 52f, 71f)

    private val solidWhitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = boldTypeface
    }
    private val clearTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        textAlign = Paint.Align.CENTER
        typeface = boldTypeface
    }

    // Track last pushed payload so identical ticks never hit system_server over Binder
    @Volatile private var lastRenderKey: String? = null

    private val openAppIntent: PendingIntent by lazy {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        PendingIntent.getActivity(
            context, 0, launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private val stopServiceIntent: PendingIntent by lazy {
        val stopIntent = Intent(context, NetPulseService::class.java).apply {
            action = NetPulseService.ACTION_STOP
        }
        PendingIntent.getService(
            context, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    init {
        createChannels()
    }

    fun resetDiffCache() {
        lastRenderKey = null
    }

    fun buildInitialNotification(): Notification {
        lastRenderKey = null
        return buildBaseNotification(
            channelId = NetPulseService.CHANNEL_ID,
            title = "NetPulse Active",
            content = "Measuring live bandwidth…",
            speed = NetworkSpeed(0, 0, 0),
            useMinimalIcon = true,
            isHiddenOffline = false
        )
    }

    fun updateNotification(speed: NetworkSpeed, state: NetworkState, force: Boolean = false) {
        val isOfflineHidden = state == NetworkState.DISCONNECTED && hideWhenDisconnected
        val isSilentMinimized = !showDetailedSpeed || isOfflineHidden

        if (isSilentMinimized) {
            val channelId = if (isOfflineHidden) OFFLINE_HIDDEN_CHANNEL_ID else NetPulseService.CHANNEL_ID
            val title = if (state == NetworkState.DISCONNECTED) "NetPulse • Offline" else "NetPulse"
            val content = if (state == NetworkState.DISCONNECTED) {
                "Waiting for network connection"
            } else {
                "Status bar readout paused"
            }
            val key = "silent|$channelId|$title|$content|$compactMode"
            if (!force && key == lastRenderKey) return
            lastRenderKey = key

            val notif = buildBaseNotification(
                channelId = channelId,
                title = title,
                content = content,
                speed = null,
                useMinimalIcon = true,
                isHiddenOffline = isOfflineHidden
            )
            notificationManager.notify(NetPulseService.NOTIFICATION_ID, notif)
            return
        }

        val effectiveSpeed = if (state == NetworkState.DISCONNECTED) NetworkSpeed(0, 0, 0) else speed
        val primaryBps = primarySpeedFor(effectiveSpeed)
        val (valueText, unitText) = splitSpeed(SpeedFormatter.formatSpeed(primaryBps))
        val title = formatTitle(state, effectiveSpeed)
        val content = formatContent(effectiveSpeed, state)
        val iconKey = when (indicatorStyle) {
            StatusBarIndicatorStyle.DUAL_SPLIT ->
                "${compactSpeedValue(SpeedFormatter.formatSpeed(effectiveSpeed.downloadBytesPerSec))}/${compactSpeedValue(SpeedFormatter.formatSpeed(effectiveSpeed.uploadBytesPerSec))}"
            StatusBarIndicatorStyle.PULSE_BARS -> "$valueText|${pulseLevel(primaryBps)}"
            StatusBarIndicatorStyle.MINIMAL_ARC -> "ARC"
            else -> "$valueText|$unitText"
        }

        val renderKey = "active|${indicatorStyle.name}|${displayMode.name}|$compactMode|$iconKey|$title|$content|${FormatUtils.formatBytes(todayTotalBytes)}"
        if (!force && renderKey == lastRenderKey) return
        lastRenderKey = renderKey

        val notification = buildBaseNotification(
            channelId = NetPulseService.CHANNEL_ID,
            title = title,
            content = content,
            speed = effectiveSpeed,
            useMinimalIcon = indicatorStyle == StatusBarIndicatorStyle.MINIMAL_ARC,
            isHiddenOffline = false
        )
        notificationManager.notify(NetPulseService.NOTIFICATION_ID, notification)
    }

    private fun primarySpeedFor(speed: NetworkSpeed): Long = when (displayMode) {
        NotificationDisplayMode.DOWNLOAD_ONLY -> speed.downloadBytesPerSec
        NotificationDisplayMode.UPLOAD_ONLY -> speed.uploadBytesPerSec
        else -> speed.totalBytesPerSec
    }

    private fun formatTitle(state: NetworkState, speed: NetworkSpeed): String {
        if (compactMode) {
            return if (state == NetworkState.DISCONNECTED) {
                "Offline"
            } else {
                val base = when (displayMode) {
                    NotificationDisplayMode.TOTAL_SPEED ->
                        "Total ${SpeedFormatter.formatSpeed(speed.totalBytesPerSec)}"
                    NotificationDisplayMode.DOWNLOAD_ONLY ->
                        "↓ ${SpeedFormatter.formatSpeed(speed.downloadBytesPerSec)}"
                    NotificationDisplayMode.UPLOAD_ONLY ->
                        "↑ ${SpeedFormatter.formatSpeed(speed.uploadBytesPerSec)}"
                    NotificationDisplayMode.UPLOAD_AND_DOWNLOAD ->
                        "↓ ${SpeedFormatter.formatSpeed(speed.downloadBytesPerSec)}  ↑ ${SpeedFormatter.formatSpeed(speed.uploadBytesPerSec)}"
                }
                if (todayTotalBytes > 0L) "$base  •  ${FormatUtils.formatBytes(todayTotalBytes)}" else base
            }
        }

        val prefix = when (state) {
            NetworkState.DISCONNECTED -> "Offline"
            NetworkState.UNKNOWN -> "Connecting…"
            else -> state.name.replace("_", " ")
        }
        return if (state != NetworkState.DISCONNECTED) {
            "$prefix • ${SpeedFormatter.formatSpeed(speed.totalBytesPerSec)}"
        } else {
            prefix
        }
    }

    private fun formatContent(speed: NetworkSpeed, state: NetworkState): String {
        if (state == NetworkState.DISCONNECTED) {
            return "Waiting for active network connection"
        }
        if (compactMode) {
            val typeLabel = state.name.replace("_", " ")
            return "$typeLabel • Tap to open NetPulse"
        }

        return when (displayMode) {
            NotificationDisplayMode.TOTAL_SPEED ->
                "Total: ${SpeedFormatter.formatSpeed(speed.totalBytesPerSec)}"
            NotificationDisplayMode.DOWNLOAD_ONLY ->
                "Download: ↓ ${SpeedFormatter.formatSpeed(speed.downloadBytesPerSec)}"
            NotificationDisplayMode.UPLOAD_ONLY ->
                "Upload: ↑ ${SpeedFormatter.formatSpeed(speed.uploadBytesPerSec)}"
            NotificationDisplayMode.UPLOAD_AND_DOWNLOAD ->
                "↓ ${SpeedFormatter.formatSpeed(speed.downloadBytesPerSec)}   ↑ ${SpeedFormatter.formatSpeed(speed.uploadBytesPerSec)}"
        }
    }

    private fun buildBaseNotification(
        channelId: String,
        title: String,
        content: String,
        speed: NetworkSpeed?,
        useMinimalIcon: Boolean,
        isHiddenOffline: Boolean
    ): Notification {
        val builder = NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentIntent(openAppIntent)
            .setPriority(if (isHiddenOffline) NotificationCompat.PRIORITY_MIN else NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setShowWhen(false)

        if (!compactMode || isHiddenOffline) {
            builder.setContentText(content)
            if (todayTotalBytes > 0L && showDetailedSpeed && !isHiddenOffline) {
                builder.setSubText("Today ${FormatUtils.formatBytes(todayTotalBytes)}")
            }
            if (!isHiddenOffline) {
                builder.addAction(
                    android.R.drawable.ic_media_pause,
                    "Stop",
                    stopServiceIntent
                )
            }
        }

        if (isHiddenOffline || useMinimalIcon || speed == null) {
            builder.setSmallIcon(R.drawable.ic_network_monitor)
        } else {
            builder.setSmallIcon(renderStatusBarIcon(speed, indicatorStyle))
        }

        return builder.build()
    }

    private fun renderStatusBarIcon(
        speed: NetworkSpeed,
        style: StatusBarIndicatorStyle
    ): IconCompat {
        synchronized(iconBitmap) {
            iconCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
            val primaryBps = primarySpeedFor(speed)
            val (valueText, unitText) = splitSpeed(SpeedFormatter.formatSpeed(primaryBps))

            when (style) {
                StatusBarIndicatorStyle.STACKED -> drawStacked(valueText, unitText)
                StatusBarIndicatorStyle.PILL_BADGE -> drawPillBadge(valueText, unitText)
                StatusBarIndicatorStyle.PULSE_BARS -> drawPulseBars(valueText, primaryBps)
                StatusBarIndicatorStyle.DUAL_SPLIT -> drawDualSplit(speed)
                StatusBarIndicatorStyle.MINIMAL_ARC -> drawStacked(valueText, unitText)
            }
            // Copy into an immutable snapshot only when iconKey actually changed
            return IconCompat.createWithBitmap(iconBitmap.copy(Bitmap.Config.ARGB_8888, false))
        }
    }

    private fun drawStacked(value: String, unit: String) {
        textPaint.alpha = 255
        textPaint.textSize = if (value.length >= 4) 38f else 48f
        iconCanvas.drawText(value, 48f, 44f, textPaint)
        textPaint.textSize = 28f
        iconCanvas.drawText(unit, 48f, 82f, textPaint)
    }

    private fun drawPillBadge(value: String, unit: String) {
        solidWhitePaint.alpha = 255
        iconCanvas.drawRoundRect(capsuleRect, 26f, 26f, solidWhitePaint)

        clearTextPaint.textSize = if (value.length >= 4) 34f else 42f
        iconCanvas.drawText(value, 48f, 48f, clearTextPaint)
        clearTextPaint.textSize = 24f
        iconCanvas.drawText(unit, 48f, 76f, clearTextPaint)
    }

    private fun pulseLevel(bps: Long): Int =
        if (bps <= 0L) 0 else ((ln(bps.toDouble() + 1.0) / ln(20_000_000.0)) * 4.0).toInt().coerceIn(1, 4)

    private fun drawPulseBars(value: String, bps: Long) {
        textPaint.alpha = 255
        textPaint.textSize = if (value.length >= 4) 36f else 46f
        iconCanvas.drawText(value, 48f, 44f, textPaint)

        val level = pulseLevel(bps)
        for (i in 0..3) {
            solidWhitePaint.alpha = if (i < level) 255 else 85
            val top = 90f - barHeights[i]
            barRect.set(barXPositions[i], top, barXPositions[i] + 12f, 90f)
            iconCanvas.drawRoundRect(barRect, 4f, 4f, solidWhitePaint)
        }
        solidWhitePaint.alpha = 255
    }

    private fun drawDualSplit(speed: NetworkSpeed) {
        val down = compactSpeedValue(SpeedFormatter.formatSpeed(speed.downloadBytesPerSec))
        val up = compactSpeedValue(SpeedFormatter.formatSpeed(speed.uploadBytesPerSec))
        textPaint.textSize = 29f
        textPaint.alpha = 255
        iconCanvas.drawText("↓$down", 48f, 40f, textPaint)
        textPaint.alpha = 210
        iconCanvas.drawText("↑$up", 48f, 80f, textPaint)
        textPaint.alpha = 255
    }

    private fun splitSpeed(speedText: String): Pair<String, String> {
        val parts = speedText.trim().split(" ")
        return if (parts.size >= 2) {
            val raw = parts[0]
            val unit = parts[1].replace("/s", "").uppercase()
            val trimmed = if (raw.length > 4) raw.substringBefore(".") else raw
            trimmed to unit
        } else {
            speedText.take(4) to ""
        }
    }

    private fun compactSpeedValue(speedText: String): String {
        val (value, unit) = splitSpeed(speedText)
        val shortUnit = when {
            unit.startsWith("G") -> "G"
            unit.startsWith("M") -> "M"
            unit.startsWith("K") -> "K"
            else -> "B"
        }
        return "$value$shortUnit"
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val activeChannel = NotificationChannel(
                NetPulseService.CHANNEL_ID,
                "NetPulse Speed Monitor",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Displays real-time internet speeds in the status bar"
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
            }
            val hiddenOfflineChannel = NotificationChannel(
                OFFLINE_HIDDEN_CHANNEL_ID,
                "NetPulse Offline (Hidden)",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Keeps the status bar clean when disconnected"
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
            }
            notificationManager.createNotificationChannel(activeChannel)
            notificationManager.createNotificationChannel(hiddenOfflineChannel)
        }
    }
}
