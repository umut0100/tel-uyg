package com.example.myapp.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.myapp.MainActivity

/**
 * Bildirim oluşturma ve kanal yönetimi.
 *
 * İki tip bildirim:
 * 1. Pre-notification → sessiz, düşük öncelik, hatırlatma
 * 2. Alarm notification → yüksek öncelik, titreşim, "Tamamla (+XP)" action butonu
 */
object NotificationHelper {

    const val CHANNEL_ID = "habit_alarm_channel"
    private const val CHANNEL_NAME = "Görev Alarmları"
    private const val CHANNEL_DESC = "Alışkanlık hatırlatmaları ve alarmlar"

    /**
     * Bildirim kanalını oluşturur.
     * Uygulama başlangıcında (MyApp.onCreate) çağrılmalı.
     */
    fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESC
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 300, 200, 300)
        }

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    /**
     * Ön bildirim — sessiz hatırlatma (15/10/5 dk önce).
     * "Görevine az kaldı, hazırlan!"
     */
    fun showPreNotification(
        context: Context,
        habitId: Long,
        habitName: String,
        timeSlot: String,
        minutesBefore: Int
    ) {
        // Ana uygulamaya yönlendiren intent
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context, habitId.toInt(), openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("⏰ $habitName — $minutesBefore dk kaldı!")
            .setContentText("Görevine az kaldı, hazırlan! Saat: $timeSlot")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setSilent(true) // Sessiz bildirim
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .build()

        val notificationId = generateNotificationId(habitId, timeSlot, minutesBefore)

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS izni verilmemiş — sessizce atla
        }
    }

    /**
     * Tam zamanlı alarm bildirimi — yüksek öncelik + titreşim + "Tamamla (+XP)" action.
     */
    fun showAlarmNotification(
        context: Context,
        habitId: Long,
        habitName: String,
        timeSlot: String
    ) {
        // Titreşim
        triggerVibration(context)

        // Ana uygulamaya yönlendiren intent
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context, habitId.toInt(), openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // "Tamamla (+XP)" action butonu
        val completeIntent = Intent(context, ActionReceiver::class.java).apply {
            action = "com.example.myapp.ACTION_COMPLETE_SLOT"
            putExtra("habit_id", habitId)
            putExtra("time_slot", timeSlot)
        }
        val completePending = PendingIntent.getBroadcast(
            context,
            generateNotificationId(habitId, timeSlot, 0),
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("🔔 $habitName — Görev Zamanı!")
            .setContentText("Saat $timeSlot geldi! Görevini tamamla ve XP kazan.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVibrate(longArrayOf(0, 300, 200, 300, 200, 300))
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(
                android.R.drawable.ic_input_add,
                "✅ Tamamla (+XP)",
                completePending
            )
            .build()

        val notificationId = generateNotificationId(habitId, timeSlot, 0)

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS izni verilmemiş
        }
    }

    /**
     * Bildirimi kapat (action butonundan sonra).
     */
    fun cancelNotification(context: Context, notificationId: Int) {
        NotificationManagerCompat.from(context).cancel(notificationId)
    }

    /**
     * Telefonu titret — alarm anında çağrılır.
     */
    private fun triggerVibration(context: Context) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        val effect = VibrationEffect.createWaveform(
            longArrayOf(0, 400, 200, 400, 200, 400),
            -1 // tekrarlama yok
        )
        vibrator.vibrate(effect)
    }

    /**
     * Benzersiz bildirim ID'si üretir.
     * habitId + timeSlot hash + minutesBefore birleşimi.
     */
    fun generateNotificationId(habitId: Long, timeSlot: String, minutesBefore: Int): Int {
        return (habitId * 10000 + timeSlot.hashCode() + minutesBefore).toInt()
    }
}
