package com.example.myapp.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.myapp.data.model.Habit
import java.util.Calendar

/**
 * AlarmManager ile alarm kurma, iptal ve yeniden kurma işlemleri.
 *
 * Her zaman slot'u için 4 alarm kurulur:
 *   -15 dk (pre), -10 dk (pre), -5 dk (pre), 0 dk (tam alarm)
 */
object AlarmScheduler {

    private val PRE_OFFSETS = intArrayOf(15, 10, 5) // dakika

    /**
     * Bir alışkanlığın tüm zaman slot'ları için alarmları kurar.
     * Mevcut zamandan sonraki slot'lar için alarm kurulur.
     */
    fun scheduleHabitAlarms(context: Context, habit: Habit) {
        if (habit.scheduledTimes.isEmpty()) return

        for (timeSlot in habit.scheduledTimes) {
            scheduleSlotAlarms(context, habit.id, habit.name, timeSlot)
        }
    }

    /**
     * Tek bir zaman slot'u için 4 alarm kurar (15/10/5 dk + tam saat).
     */
    private fun scheduleSlotAlarms(
        context: Context,
        habitId: Long,
        habitName: String,
        timeSlot: String
    ) {
        val parts = timeSlot.split(":")
        if (parts.size != 2) return
        val hour = parts[0].toIntOrNull() ?: return
        val minute = parts[1].toIntOrNull() ?: return

        // Tam saat milisaniye cinsinden (bugün)
        val slotCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val now = System.currentTimeMillis()

        // Ön bildirimler: -15, -10, -5 dk
        for (offset in PRE_OFFSETS) {
            val triggerTime = slotCal.timeInMillis - (offset * 60 * 1000L)
            if (triggerTime > now) {
                scheduleExactAlarm(
                    context = context,
                    triggerTime = triggerTime,
                    habitId = habitId,
                    habitName = habitName,
                    timeSlot = timeSlot,
                    isPreNotification = true,
                    minutesBefore = offset
                )
            }
        }

        // Tam zamanlı alarm
        if (slotCal.timeInMillis > now) {
            scheduleExactAlarm(
                context = context,
                triggerTime = slotCal.timeInMillis,
                habitId = habitId,
                habitName = habitName,
                timeSlot = timeSlot,
                isPreNotification = false,
                minutesBefore = 0
            )
        }
    }

    /**
     * AlarmManager ile tam zamanlı (exact) alarm kurar.
     */
    private fun scheduleExactAlarm(
        context: Context,
        triggerTime: Long,
        habitId: Long,
        habitName: String,
        timeSlot: String,
        isPreNotification: Boolean,
        minutesBefore: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("habit_id", habitId)
            putExtra("habit_name", habitName)
            putExtra("time_slot", timeSlot)
            putExtra("is_pre", isPreNotification)
            putExtra("minutes_before", minutesBefore)
        }

        val requestCode = generateRequestCode(habitId, timeSlot, minutesBefore)

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } catch (_: SecurityException) {
            // Tam zamanlı alarm izni verilmemiş — sessizce atla
        }
    }

    /**
     * Bir alışkanlığın tüm alarmlarını iptal eder.
     */
    fun cancelHabitAlarms(context: Context, habitId: Long, scheduledTimes: List<String>) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        for (timeSlot in scheduledTimes) {
            // Ön bildirim alarmları
            for (offset in PRE_OFFSETS) {
                val requestCode = generateRequestCode(habitId, timeSlot, offset)
                val intent = Intent(context, AlarmReceiver::class.java)
                val pending = PendingIntent.getBroadcast(
                    context, requestCode, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.cancel(pending)
            }
            // Tam alarm
            val requestCode = generateRequestCode(habitId, timeSlot, 0)
            val intent = Intent(context, AlarmReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pending)
        }
    }

    /**
     * Tüm alışkanlıkların alarmlarını yeniden kurar.
     * Boot sonrası veya uygulama açılışında çağrılabilir.
     */
    fun rescheduleAllAlarms(context: Context, habits: List<Habit>) {
        for (habit in habits) {
            if (habit.scheduledTimes.isNotEmpty() && !habit.isCompletedToday) {
                scheduleHabitAlarms(context, habit)
            }
        }
    }

    /**
     * Benzersiz request code üretir.
     */
    private fun generateRequestCode(habitId: Long, timeSlot: String, minutesBefore: Int): Int {
        return (habitId * 10000 + timeSlot.hashCode() + minutesBefore).toInt()
    }
}
