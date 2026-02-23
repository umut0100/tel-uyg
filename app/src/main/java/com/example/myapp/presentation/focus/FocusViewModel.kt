package com.example.myapp.presentation.focus

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.MyApp
import com.example.myapp.data.repository.UserProfileRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Odak Modu durumları.
 */
enum class FocusState {
    IDLE,      // Süre seçimi bekliyor
    RUNNING,   // Geri sayım çalışıyor
    FINISHED   // Süre bitti — XP kazanıldı
}

/**
 * Odak Modu UI state'i.
 */
data class FocusUiState(
    val focusState: FocusState = FocusState.IDLE,
    val totalSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val xpEarned: Int = 0
)

/**
 * Odak Modu ViewModel.
 * Geri sayım mantığını yönetir ve süre bittiğinde XP kazandırır.
 */
class FocusViewModel(application: Application) : AndroidViewModel(application) {

    private val userProfileRepository: UserProfileRepository =
        (application as MyApp).userProfileRepository

    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    /**
     * Geri sayımı başlatır.
     * @param minutes Odaklanma süresi (dakika)
     */
    fun startFocus(minutes: Int) {
        if (minutes <= 0) return

        val totalSec = minutes * 60
        _uiState.value = FocusUiState(
            focusState = FocusState.RUNNING,
            totalSeconds = totalSec,
            remainingSeconds = totalSec
        )

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var remaining = totalSec
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _uiState.value = _uiState.value.copy(remainingSeconds = remaining)
            }
            // Süre bitti — XP kazandır
            val xp = calculateXp(minutes)
            userProfileRepository.addXp(xp)
            _uiState.value = _uiState.value.copy(
                focusState = FocusState.FINISHED,
                xpEarned = xp
            )
        }
    }

    /**
     * Pes Et — geri sayımı iptal eder.
     */
    fun giveUp() {
        timerJob?.cancel()
        _uiState.value = FocusUiState() // IDLE'a dön
    }

    /**
     * Bitti ekranından IDLE'a dön.
     */
    fun reset() {
        _uiState.value = FocusUiState()
    }

    /**
     * Dakika bazlı XP hesapla.
     * 15dk → 10 XP, 25dk → 20 XP, 45dk → 40 XP, özel → dk * 0.8
     */
    private fun calculateXp(minutes: Int): Int {
        return when (minutes) {
            15 -> 10
            25 -> 20
            45 -> 40
            else -> (minutes * 0.8).toInt().coerceAtLeast(5)
        }
    }
}
