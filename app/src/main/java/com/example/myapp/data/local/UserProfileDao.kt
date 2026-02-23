package com.example.myapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapp.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * UserProfile DAO — XP ve seviye veritabanı işlemleri.
 */
@Dao
interface UserProfileDao {

    /** Profili gözlemler (henüz yoksa null döner) */
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfile(): Flow<UserProfile?>

    /** Profili ekler veya günceller */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfile)

    /** XP ve seviyeyi günceller */
    @Query("UPDATE user_profile SET totalXp = :totalXp, level = :level WHERE id = 1")
    suspend fun updateXpAndLevel(totalXp: Int, level: Int)
}
