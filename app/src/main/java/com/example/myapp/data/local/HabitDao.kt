package com.example.myapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myapp.data.model.Habit
import kotlinx.coroutines.flow.Flow

/**
 * Alışkanlık (Habit) veritabanı işlemleri için Data Access Object.
 * Flow döndüren sorgular, veritabanı değişikliklerini otomatik olarak gözlemler.
 */
@Dao
interface HabitDao {

    /**
     * Tüm alışkanlıkları oluşturulma tarihine göre sıralayarak getirir.
     */
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun getAllHabits(): Flow<List<Habit>>

    /**
     * Zamanı gelmiş (nextDueAt <= şu anki zaman) alışkanlıkları getirir.
     * Periyoduna göre görünürlük filtresi — yoklama gibi çalışır.
     */
    @Query("SELECT * FROM habits WHERE nextDueAt <= :currentTime ORDER BY createdAt DESC")
    fun getDueHabits(currentTime: Long): Flow<List<Habit>>

    /**
     * Belirli bir alışkanlığı ID'sine göre getirir.
     */
    @Query("SELECT * FROM habits WHERE id = :habitId")
    fun getHabitById(habitId: Long): Flow<Habit?>

    /**
     * Periyoda göre alışkanlıkları filtreler.
     */
    @Query("SELECT * FROM habits WHERE period = :period ORDER BY createdAt DESC")
    fun getHabitsByPeriod(period: String): Flow<List<Habit>>

    /**
     * Bugün tamamlanan alışkanlıkları getirir.
     */
    @Query("SELECT * FROM habits WHERE isCompletedToday = 1")
    fun getCompletedTodayHabits(): Flow<List<Habit>>

    /**
     * Yeni alışkanlık ekler.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit): Long

    /**
     * Mevcut alışkanlığı günceller.
     */
    @Update
    suspend fun updateHabit(habit: Habit)

    /**
     * Alışkanlığı siler.
     */
    @Delete
    suspend fun deleteHabit(habit: Habit)

    /**
     * Tüm alışkanlıkların "bugün tamamlandı" durumunu ve completedTimes'ı sıfırlar.
     * Günlük sıfırlama için kullanılır (gece yarısı vb.).
     */
    @Query("UPDATE habits SET isCompletedToday = 0, completedTimes = ''")
    suspend fun resetDailyCompletions()

    /**
     * Alışkanlığı tamamla: seri, tamamlanma sayısı ve nextDueAt güncellenir.
     */
    @Query("UPDATE habits SET currentStreak = :streak, bestStreak = :bestStreak, isCompletedToday = 1, totalCompletions = totalCompletions + 1, lastCompletedAt = :completedAt, nextDueAt = :nextDueAt WHERE id = :habitId")
    suspend fun completeHabit(habitId: Long, streak: Int, bestStreak: Int, completedAt: Long, nextDueAt: Long)

    /**
     * Tamamlanan saatleri günceller (zaman slot'u tamamlandığında).
     */
    @Query("UPDATE habits SET completedTimes = :completedTimes WHERE id = :habitId")
    suspend fun updateCompletedTimes(habitId: Long, completedTimes: String)

    /**
     * Seri'yi sıfırlar (periyot kaçırıldığında).
     */
    @Query("UPDATE habits SET currentStreak = 0 WHERE id = :habitId")
    suspend fun resetStreak(habitId: Long)
}
