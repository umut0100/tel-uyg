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
 * Cihaz yeniden başlatıldığında (BOOT_COMPLETED) tetiklenen receiver.
 * Veritabanından tüm aktif alışkanlıkları çekip alarmlarını yeniden kurar.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val app = context.applicationContext as MyApp
        val repository = app.habitRepository

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val habits = repository.getAllHabits().first()
                AlarmScheduler.rescheduleAllAlarms(context, habits)
            } catch (_: Exception) {
                // Hata durumunda sessizce atla
            }
        }
    }
}
