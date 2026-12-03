package com.example.senkron.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.senkron.R

object SyncNotificationHelper {

    private const val CHANNEL_ID = "cloud_sync_channel"
    private const val CHANNEL_NAME = "Bulut Senkronizasyon İlerlemesi"
    const val NOTIFICATION_ID = 1001

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Google Drive senkronizasyon ilerleme bildirimleri"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun showProgressNotification(
        context: Context,
        currentFileIndex: Int,
        totalFiles: Int,
        currentFileName: String,
        fileProgressPercent: Int = 0
    ) {
        createNotificationChannel(context)

        val title = "Google Drive Senkronizasyonu ($currentFileIndex/$totalFiles)"
        val content = "Yükleniyor: $currentFileName (%$fileProgressPercent)"

        val notificationProgress = if (fileProgressPercent > 0) {
            fileProgressPercent.coerceIn(0, 100)
        } else {
            if (totalFiles > 0) (currentFileIndex * 100 / totalFiles) else 0
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_app_logo)
            .setContentTitle(title)
            .setContentText(content)
            .setProgress(100, notificationProgress, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    fun showCompletedNotification(context: Context, totalUploaded: Int) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_app_logo)
            .setContentTitle("Senkronizasyon Tamamlandı 🎉")
            .setContentText("Toplam $totalUploaded dosya Google Drive'a yüklendi.")
            .setProgress(0, 0, false)
            .setOngoing(false)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    fun cancelNotification(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(NOTIFICATION_ID)
    }
}
