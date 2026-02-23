package com.example.myapp.presentation.habits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.MyApp
import com.example.myapp.data.model.Habit
import com.example.myapp.data.repository.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Alışkanlıklar sekmesinin UI state'i.
 */
data class AllHabitsUiState(
    val habits: List<Habit> = emptyList(),
    val isLoading: Boolean = false
)

/**
 * Alışkanlıklar sekmesinin ViewModel'i.
 * Tüm alışkanlıkları (aktif + bekleyen) listeler.
 */
class HabitsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository =
        (application as MyApp).habitRepository

    private val _uiState = MutableStateFlow(AllHabitsUiState())
    val uiState: StateFlow<AllHabitsUiState> = _uiState.asStateFlow()

    init {
        loadAllHabits()
    }

    /**
     * Tüm alışkanlıkları yükler ve gözlemler.
     */
    private fun loadAllHabits() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.getAllHabits().collectLatest { habits ->
                _uiState.value = _uiState.value.copy(
                    habits = habits,
                    isLoading = false
                )
            }
        }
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
