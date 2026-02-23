package com.example.myapp.data.repository

import com.example.myapp.data.local.UserProfileDao
import com.example.myapp.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

import kotlinx.coroutines.flow.first

/**
 * Kullanıcı profili repository.
 * XP ekleme ve seviye hesaplama mantığını barındırır.
 *
 * Seviye formülü (ilerleyici):
 *   Level N → N+1 için N × 10 XP gerekir.
 *   Toplam XP (Level N'e ulaşmak için) = sum(1..N-1) × 10 = (N-1)×N/2 × 10
 */
class UserProfileRepository(private val dao: UserProfileDao) {

    /** Profili gözlemler. Yoksa default değerler döner. */
    fun getProfile(): Flow<UserProfile> =
        dao.getProfile().map { it ?: UserProfile() }

    /**
     * XP ekler ve seviye kontrolü yapar.
     * @return Yeni seviye atlandıysa yeni level, atlanmadıysa null
     */
    suspend fun addXp(amount: Int): Int? {
        // Mevcut profili al veya oluştur
        val existing = dao.getProfile().first()
        val profile = if (existing == null) {
            val newProfile = UserProfile()
            dao.upsertProfile(newProfile)
            newProfile
        } else {
            existing
        }

        val newTotalXp = profile.totalXp + amount
        val oldLevel = profile.level
        val newLevel = calculateLevel(newTotalXp)

        dao.updateXpAndLevel(totalXp = newTotalXp, level = newLevel)

        return if (newLevel > oldLevel) newLevel else null
    }

    /**
     * Toplam XP'den seviyeyi hesaplar.
     * Level 1 → 2: 10 XP, Level 2 → 3: 20 XP, Level 3 → 4: 30 XP ...
     * Yani Level N'e ulaşmak için toplam: (N-1)*N/2 * 10 XP
     */
    fun calculateLevel(totalXp: Int): Int {
        var level = 1
        var xpUsed = 0
        while (true) {
            val xpForNext = level * 10
            if (xpUsed + xpForNext > totalXp) break
            xpUsed += xpForNext
            level++
        }
        return level
    }

    /**
     * Mevcut seviye içinde ilerleme yüzdesi (0f..1f)
     */
    fun calculateProgress(totalXp: Int, level: Int): Float {
        val xpToReachCurrentLevel = (level - 1) * level / 2 * 10
        val xpInCurrentLevel = totalXp - xpToReachCurrentLevel
        val xpNeededForNext = level * 10
        return (xpInCurrentLevel.toFloat() / xpNeededForNext).coerceIn(0f, 1f)
    }

    /**
     * Bir sonraki seviyeye kalan XP
     */
    fun xpRemainingForNextLevel(totalXp: Int, level: Int): Int {
        val xpToReachCurrentLevel = (level - 1) * level / 2 * 10
        val xpInCurrentLevel = totalXp - xpToReachCurrentLevel
        val xpNeededForNext = level * 10
        return (xpNeededForNext - xpInCurrentLevel).coerceAtLeast(0)
    }
}
