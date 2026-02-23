package com.example.myapp.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * AlarmManager tarafından tetiklenen BroadcastReceiver.
 *
 * Intent extra'larına göre iki mod:
 * 1. is_pre = true  → Sessiz ön bildirim (15/10/5 dk hatırlatma)
 * 2. is_pre = false → Tam zamanlı alarm (titreşim + yüksek öncelikli bildirim)
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getLongExtra("habit_id", -1L)
        val habitName = intent.getStringExtra("habit_name") ?: return
        val timeSlot = intent.getStringExtra("time_slot") ?: return
        val isPre = intent.getBooleanExtra("is_pre", false)
        val minutesBefore = intent.getIntExtra("minutes_before", 0)

        if (habitId == -1L) return

        if (isPre) {
            // Sessiz ön bildirim
            NotificationHelper.showPreNotification(
                context = context,
                habitId = habitId,
                habitName = habitName,
                timeSlot = timeSlot,
                minutesBefore = minutesBefore
            )
        } else {
            // Tam zamanlı alarm — titreşim + yüksek öncelikli bildirim
            NotificationHelper.showAlarmNotification(
                context = context,
                habitId = habitId,
                habitName = habitName,
                timeSlot = timeSlot
            )
        }
    }
}
