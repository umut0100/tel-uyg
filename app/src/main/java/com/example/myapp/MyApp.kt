package com.example.myapp

import android.app.Application
import com.example.myapp.data.local.AppDatabase
import com.example.myapp.data.repository.HabitRepository
import com.example.myapp.data.repository.NoteRepository
import com.example.myapp.data.repository.UserProfileRepository
import com.example.myapp.notification.NotificationHelper

/**
 * Ana uygulama sınıfı.
 * Veritabanı ve Repository burada başlatılır (Manual DI).
 */
class MyApp : Application() {

    /** Uygulama genelinde erişilebilir veritabanı instance'ı */
    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(this)
    }

    /** Kullanıcı profili repository */
    val userProfileRepository: UserProfileRepository by lazy {
        UserProfileRepository(database.userProfileDao())
    }

    /** Uygulama genelinde erişilebilir repository instance'ı */
    val habitRepository: HabitRepository by lazy {
        HabitRepository(database.habitDao(), userProfileRepository)
    }

    /** Not repository */
    val noteRepository: NoteRepository by lazy {
        NoteRepository(database.noteDao())
    }

    override fun onCreate() {
        super.onCreate()
        // Bildirim kanalını oluştur
        NotificationHelper.createNotificationChannel(this)
    }
}
