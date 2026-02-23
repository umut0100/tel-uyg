package com.example.myapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Periyot enum'u — görevin tekrar sıklığı.
 */
enum class Period {
    GUNLUK,     // Günlük
    HAFTALIK,   // Haftalık
    AYLIK       // Aylık
}

/**
 * Alışkanlık (Habit) veritabanı tablosu.
 *
 * @param id Benzersiz kimlik (otomatik üretilir)
 * @param name Alışkanlığın adı (ör. "Spor Yap", "Kitap Oku")
 * @param description Alışkanlığın açıklaması
 * @param period Tekrar periyodu (Günlük, Haftalık, Aylık)
 * @param currentStreak Mevcut seri sayısı (ardışık periyot)
 * @param bestStreak En iyi seri sayısı
 * @param isCompletedToday Bu periyotta tamamlandı mı?
 * @param totalCompletions Toplam tamamlanma sayısı
 * @param createdAt Oluşturulma tarihi (milisaniye cinsinden)
 * @param lastCompletedAt Son tamamlanma tarihi (milisaniye cinsinden)
 * @param nextDueAt Bir sonraki görünür olacağı tarih (milisaniye). 0L = hemen görünür.
 * @param scheduledTimes Atanmış saatler listesi (ör. ["11:00", "15:00", "20:00"]). Boşsa tek butonlu.
 * @param completedTimes Bu periyotta tamamlanan saatler listesi.
 */
@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val period: Period = Period.GUNLUK,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val isCompletedToday: Boolean = false,
    val totalCompletions: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastCompletedAt: Long? = null,
    val nextDueAt: Long = 0L,
    val scheduledTimes: List<String> = emptyList(),
    val completedTimes: List<String> = emptyList()
)
