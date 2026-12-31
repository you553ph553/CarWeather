package com.example.data.remote

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * Posts a clickable system notification whenever a newer GitHub Release version is detected.
 * Tapping the notification opens the app directly into the update panel and starts downloading
 * & installing the APK in-app.
 */
class UpdateNotificationHelper(private val context: Context) {

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Mises à jour Météo Auto",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerte dès qu'une nouvelle version est publiée sur GitHub"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showUpdateNotification(release: AppReleaseInfo) {
        if (!canPostNotifications()) return
        ensureChannel()

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_UPDATE_MODAL, true)
            putExtra(EXTRA_AUTO_INSTALL_UPDATE, release.apkDownloadUrl != null)
            putExtra(EXTRA_UPDATE_TAG, release.tagName)
        }

        val pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            tapIntent,
            pendingFlags
        )

        val bodyText = if (release.apkDownloadUrl != null) {
            "Touchez pour télécharger et installer ${release.tagName} directement."
        } else {
            "Touchez pour voir la nouvelle version ${release.tagName} sur GitHub."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_car_refresh)
            .setContentTitle("Mise à jour disponible : ${release.tagName}")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(
                R.drawable.ic_car_refresh,
                "Télécharger & installer",
                pendingIntent
            )
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    companion object {
        const val CHANNEL_ID = "meteo_auto_updates"
        const val NOTIFICATION_ID = 4201
        const val EXTRA_OPEN_UPDATE_MODAL = "extra_open_update_modal"
        const val EXTRA_AUTO_INSTALL_UPDATE = "extra_auto_install_update"
        const val EXTRA_UPDATE_TAG = "extra_update_tag"
    }
}
