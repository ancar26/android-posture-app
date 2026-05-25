package com.postureapp.postureguard.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.postureapp.postureguard.MainActivity

class NotificationHelper(private val context: Context) {

    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createChannels()
    }

    private fun createChannels() {
        // Posture alert channel — high importance so it heads-up pops
        val alertChannel = NotificationChannel(
            CHANNEL_ALERT,
            "Posture Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts when bad posture is detected"
            enableVibration(true)
        }
        notificationManager.createNotificationChannel(alertChannel)
    }

    fun sendPostureAlert() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ALERT)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Lift your phone")
            .setContentText("You've been holding your phone too low. Raise it to eye level.")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Raise your phone to chest or eye level and relax your neck. Your cervical spine will thank you."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID_ALERT, notification)
    }

    fun cancelAlert() {
        notificationManager.cancel(NOTIFICATION_ID_ALERT)
    }

    companion object {
        const val CHANNEL_ALERT = "posture_alert"
        const val NOTIFICATION_ID_ALERT = 1001
    }
}
