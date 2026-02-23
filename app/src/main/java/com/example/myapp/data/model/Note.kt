package com.example.myapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Not (Note) veritabanı tablosu.
 *
 * @param id Benzersiz kimlik (otomatik üretilir)
 * @param content Notun içeriği
 * @param createdAt Oluşturulma tarihi (milisaniye cinsinden)
 */
@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)
