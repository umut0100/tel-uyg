package com.example.myapp.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.myapp.MyApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Bildirim üzerindeki "Tamamla (+XP)" butonundan tetiklenen receiver.
 *
 * 1. Time slot'u tamamlar (DB güncellenir, +3 XP)
 * 2. Bildirimi kapatır
 */
class ActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != "com.example.myapp.ACTION_COMPLETE_SLOT") return

        val habitId = intent.getLongExtra("habit_id", -1L)
        val timeSlot = intent.getStringExtra("time_slot") ?: return
        if (habitId == -1L) return

        val app = context.applicationContext as MyApp
        val repository = app.habitRepository

        // Arka planda coroutine ile DB işlemi yap
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val habit = repository.getHabitById(habitId).first() ?: return@launch
                repository.completeTimeSlot(habit, timeSlot)
            } catch (_: Exception) {
                // Hata durumunda sessizce atla
            }
        }

        // Bildirimi kapat
        val notificationId = NotificationHelper.generateNotificationId(habitId, timeSlot, 0)
        NotificationHelper.cancelNotification(context, notificationId)
    }
}
