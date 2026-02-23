package com.example.myapp.presentation.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.MyApp
import com.example.myapp.data.model.Habit
import com.example.myapp.data.model.Period
import com.example.myapp.data.repository.HabitRepository
import com.example.myapp.notification.AlarmScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Home ekranının UI state'i.
 */
data class HomeUiState(
    val habits: List<Habit> = emptyList(),
    val isLoading: Boolean = false,
    val showConfetti: Boolean = false,
    val completedHabitName: String = "",
    val showLevelUp: Boolean = false,
    val newLevel: Int = 0,
    val xpGained: Int = 0,
    val errorMessage: String? = null
)

/**
 * Home ekranının ViewModel'i.
 * Room veritabanı ile entegre çalışır.
 * Periyod bazlı görünürlük: yalnızca zamanı gelmiş görevler listelenir.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository =
        (application as MyApp).habitRepository

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHabits()
    }

    /**
     * Veritabanından zamanı gelmiş alışkanlıkları yükler ve gözlemler.
     */
    private fun loadHabits() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.getDueHabits().collectLatest { habits ->
                _uiState.value = _uiState.value.copy(
                    habits = habits,
                    isLoading = false
                )
            }
        }
    }

    /**
     * Yeni alışkanlık ekler (opsiyonel zamanlayıcı ile).
     * Saatli görevler için AlarmScheduler ile alarmları kurar.
     */
    fun addHabit(name: String, description: String, period: Period, scheduledTimes: List<String> = emptyList()) {
        viewModelScope.launch {
            val habit = Habit(
                name = name,
                description = description,
                period = period,
                scheduledTimes = scheduledTimes
            )
            val id = repository.insertHabit(habit)

            // Saatli görev ise alarm kur
            if (scheduledTimes.isNotEmpty()) {
                val savedHabit = habit.copy(id = id)
                AlarmScheduler.scheduleHabitAlarms(getApplication(), savedHabit)
            }
        }
    }

    /**
     * Saatsiz alışkanlığı tamamlar.
     * Seviye atlanırsa Level Up animasyonu gösterilir.
     */
    fun completeHabit(habit: Habit) {
        if (habit.isCompletedToday) return
        viewModelScope.launch {
            val newStreak = habit.currentStreak + 1
            val xpAmount = 5 + (2 * newStreak)
            val newLevel = repository.completeHabit(habit)

            if (newLevel != null) {
                _uiState.value = _uiState.value.copy(
                    showLevelUp = true,
                    newLevel = newLevel,
                    xpGained = xpAmount,
                    showConfetti = true,
                    completedHabitName = habit.name
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    showConfetti = true,
                    completedHabitName = habit.name,
                    xpGained = xpAmount
                )
            }
        }
    }

    /**
     * Tek bir zaman slot'unu tamamlar (+3 XP).
     * Tüm slotlar bitince alışkanlık da tamamlanır.
     */
    fun completeTimeSlot(habit: Habit, time: String) {
        if (time in habit.completedTimes) return
        viewModelScope.launch {
            val newLevel = repository.completeTimeSlot(habit, time)

            val allDone = (habit.completedTimes.size + 1) >= habit.scheduledTimes.size

            if (newLevel != null) {
                _uiState.value = _uiState.value.copy(
                    showLevelUp = true,
                    newLevel = newLevel,
                    xpGained = 3,
                    showConfetti = true,
                    completedHabitName = habit.name
                )
            } else if (allDone) {
                val newStreak = habit.currentStreak + 1
                _uiState.value = _uiState.value.copy(
                    showConfetti = true,
                    completedHabitName = habit.name,
                    xpGained = 5 + (2 * newStreak) + 3
                )
            }
        }
    }

    /**
     * Konfeti animasyonunu kapatır.
     */
    fun dismissConfetti() {
        _uiState.value = _uiState.value.copy(
            showConfetti = false,
            completedHabitName = "",
            showLevelUp = false,
            newLevel = 0,
            xpGained = 0
        )
    }

    /**
     * Alışkanlığı siler.
     */
    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            repository.deleteHabit(habit)
        }
    }
}
