package com.example.myapp.data.repository

import com.example.myapp.data.local.NoteDao
import com.example.myapp.data.model.Note
import kotlinx.coroutines.flow.Flow

/**
 * Not verileri için Repository.
 * NoteDao ile ViewModel arasında soyutlama katmanı sağlar.
 */
class NoteRepository(private val noteDao: NoteDao) {

    /** Tüm notları Flow olarak getirir (en yeniden en eskiye) */
    fun getAllNotes(): Flow<List<Note>> = noteDao.getAllNotes()

    /** Yeni not ekler */
    suspend fun insertNote(note: Note): Long = noteDao.insertNote(note)

    /** Notu siler */
    suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)
}
