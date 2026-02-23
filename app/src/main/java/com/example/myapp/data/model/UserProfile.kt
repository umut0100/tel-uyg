package com.example.myapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Kullanıcı profili — XP ve seviye bilgilerini tutar.
 * Singleton pattern: id her zaman 1.
 */
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1,
    val totalXp: Int = 0,
    val level: Int = 1
)
