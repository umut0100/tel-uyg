package com.example.myapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapp.data.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * Not (Note) veritabanı işlemleri için Data Access Object.
 */
@Dao
interface NoteDao {

    /**
     * Tüm notları oluşturulma tarihine göre (en yeniden en eskiye) getirir.
     */
    @Query("SELECT * FROM notes ORDER BY createdAt DESC")
    fun getAllNotes(): Flow<List<Note>>

    /**
     * Yeni not ekler.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note): Long

    /**
     * Notu siler.
     */
    @Delete
    suspend fun deleteNote(note: Note)
}
