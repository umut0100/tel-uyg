package com.example.myapp.data.repository

import com.example.myapp.data.local.HabitDao
import com.example.myapp.data.model.Habit
import com.example.myapp.data.model.Period
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

/**
 * Alışkanlık verileri için Repository.
 * DAO ile ViewModel arasında soyutlama katmanı sağlar.
 * Görev tamamlandığında XP kazanımını da tetikler.
 */
class HabitRepository(
    private val habitDao: HabitDao,
    private val userProfileRepository: UserProfileRepository
) {

    /** Tüm alışkanlıkları Flow olarak getirir */
    fun getAllHabits(): Flow<List<Habit>> = habitDao.getAllHabits()

    /** Zamanı gelmiş alışkanlıkları getirir (periyod bazlı görünürlük) */
    fun getDueHabits(): Flow<List<Habit>> =
        habitDao.getDueHabits(System.currentTimeMillis())

    /** Belirli bir alışkanlığı ID ile getirir */
    fun getHabitById(id: Long): Flow<Habit?> = habitDao.getHabitById(id)

    /** Periyoda göre filtreler */
    fun getHabitsByPeriod(period: Period): Flow<List<Habit>> =
        habitDao.getHabitsByPeriod(period.name)

    /** Bugün tamamlanan alışkanlıkları getirir */
    fun getCompletedTodayHabits(): Flow<List<Habit>> = habitDao.getCompletedTodayHabits()

    /** Yeni alışkanlık ekler */
    suspend fun insertHabit(habit: Habit): Long = habitDao.insertHabit(habit)

    /** Alışkanlığı günceller */
    suspend fun updateHabit(habit: Habit) = habitDao.updateHabit(habit)

    /** Alışkanlığı siler */
    suspend fun deleteHabit(habit: Habit) = habitDao.deleteHabit(habit)

    /** Günlük tamamlanma durumlarını sıfırlar */
    suspend fun resetDailyCompletions() = habitDao.resetDailyCompletions()

    /**
     * Tek bir zaman slot'unu tamamlar ve XP kazandırır.
     *
     * - Her slot: +3 XP
     * - Tüm slotlar tamamlanınca: alışkanlık tamamlanır (+5 + streak bonusu)
     *
     * @return Yeni seviye atlandıysa yeni level, atlanmadıysa null
     */
    suspend fun completeTimeSlot(habit: Habit, time: String): Int? {
        if (time in habit.completedTimes) return null // zaten tamamlanmış

        val newCompletedTimes = habit.completedTimes + time
        val completedTimesStr = newCompletedTimes.joinToString(",")
        habitDao.updateCompletedTimes(habit.id, completedTimesStr)

        // Slot XP: +3
        var levelUp = userProfileRepository.addXp(3)

        // Tüm slotlar tamamlandıysa alışkanlığı tamamla
        if (newCompletedTimes.size >= habit.scheduledTimes.size) {
            val completionLevel = completeHabit(habit)
            if (completionLevel != null) levelUp = completionLevel
        }

        return levelUp
    }

    /**
     * Alışkanlığı tamamla, seri'yi güncelle ve XP kazan.
     *
     * XP Formülü:
     * - Görev tamamlama: +5 XP
     * - Seri bonusu: +2 × yeni streak
     *
     * @return Yeni seviye atlandıysa yeni level, atlanmadıysa null
     */
    suspend fun completeHabit(habit: Habit): Int? {
        val newStreak = habit.currentStreak + 1
        val newBestStreak = maxOf(newStreak, habit.bestStreak)
        val now = System.currentTimeMillis()
        val nextDueAt = calculateNextDueAt(habit.period, now)

        habitDao.completeHabit(
            habitId = habit.id,
            streak = newStreak,
            bestStreak = newBestStreak,
            completedAt = now,
            nextDueAt = nextDueAt
        )

        // XP hesapla ve ekle
        val xpAmount = 5 + (2 * newStreak)
        return userProfileRepository.addXp(xpAmount)
    }

    /** Seri'yi sıfırla */
    suspend fun resetStreak(habitId: Long) = habitDao.resetStreak(habitId)

    /**
     * Periyoda göre bir sonraki görünür olma tarihini hesaplar.
     */
    private fun calculateNextDueAt(period: Period, now: Long): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = now }

        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)

        when (period) {
            Period.GUNLUK -> {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            Period.HAFTALIK -> {
                cal.add(Calendar.DAY_OF_YEAR, 7)
            }
            Period.AYLIK -> {
                cal.add(Calendar.MONTH, 1)
                cal.set(Calendar.DAY_OF_MONTH, 1)
            }
        }
        return cal.timeInMillis
    }
}
