package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Locale

object BusAlertNotifier {

    const val CHANNEL_ID = "maluti_bus_alerts"
    const val EXTRA_TARGET_TAB = "extra_target_tab"
    const val TAB_BUSES = "BUSES"

    private var cachedRoundedHero: Bitmap? = null

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notification_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun sendUpcomingBusAlert(
        context: Context,
        busCode: String,
        routeName: String,
        targetLabel: String,
        stopName: String,
        etaMinutes: Int,
        whereabouts: String,
        departureTime: String = "",
        arrivalTime: String = ""
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val openBusesIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_TAB, TAB_BUSES)
        }
        val openBusesPendingIntent = PendingIntent.getActivity(
            context,
            busCode.hashCode(),
            openBusesIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "$targetLabel Bus $busCode arriving in $etaMinutes min"
        val body = "$routeName • $whereabouts toward $stopName"
        val scheduleLine = if (departureTime.isNotBlank() && arrivalTime.isNotBlank()) {
            "Dep $departureTime  •  Arr $arrivalTime"
        } else {
            "Active Corridor • Tap View Buses"
        }

        val collapsedViews = RemoteViews(context.packageName, R.layout.notification_bus_collapsed).apply {
            setTextViewText(R.id.notif_collapsed_title, "$targetLabel Bus $busCode • $routeName")
            setTextViewText(R.id.notif_collapsed_subtitle, "$whereabouts toward $stopName")
            setTextViewText(R.id.notif_collapsed_eta, "$etaMinutes min")
        }

        val expandedViews = RemoteViews(context.packageName, R.layout.notification_bus_expanded).apply {
            setTextViewText(
                R.id.notif_expanded_target,
                "$busCode • ${targetLabel.uppercase(Locale.ROOT)} COMMUTE ALERT"
            )
            setTextViewText(R.id.notif_expanded_eta, "IN $etaMinutes MIN")
            setTextViewText(R.id.notif_expanded_route, routeName)
            setTextViewText(R.id.notif_expanded_whereabouts, "$whereabouts toward $stopName")
            setTextViewText(R.id.notif_expanded_times, scheduleLine)
            setTextViewText(R.id.notif_expanded_stop_badge, "Stop: $stopName")
            loadRoundedHeroBitmap(context)?.let { heroBmp ->
                setImageViewBitmap(R.id.notif_expanded_image, heroBmp)
            }
            setOnClickPendingIntent(R.id.notif_expanded_cta, openBusesPendingIntent)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bus_notification)
            .setColor(0xFF1A326E.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setCustomContentView(collapsedViews)
            .setCustomBigContentView(expandedViews)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openBusesPendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(busCode.hashCode(), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun loadRoundedHeroBitmap(context: Context): Bitmap? {
        cachedRoundedHero?.let { if (!it.isRecycled) return it }
        return try {
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            val raw = BitmapFactory.decodeResource(context.resources, R.drawable.img_transit_hero, opts)
                ?: return null
            val targetW = 318
            val targetH = 228
            val scaled = Bitmap.createScaledBitmap(raw, targetW, targetH, true)
            if (scaled != raw) raw.recycle()

            val output = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(output)
            val radius = 34f
            val rect = RectF(0f, 0f, targetW.toFloat(), targetH.toFloat())
            val clipPath = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
            canvas.clipPath(clipPath)
            canvas.drawBitmap(scaled, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
            if (scaled != output) scaled.recycle()

            cachedRoundedHero = output
            output
        } catch (_: Exception) {
            null
        }
    }
}
