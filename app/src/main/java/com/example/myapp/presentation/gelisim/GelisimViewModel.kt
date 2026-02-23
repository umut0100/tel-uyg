package com.example.myapp.presentation.gelisim

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp.MyApp
import com.example.myapp.data.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Gelişim ekranının UI state'i.
 */
data class GelisimUiState(
    val level: Int = 1,
    val totalXp: Int = 0,
    val xpForNextLevel: Int = 10,
    val xpRemaining: Int = 10,
    val progress: Float = 0f,
    val isLoading: Boolean = true
)

/**
 * Gelişim sekmesinin ViewModel'i.
 * Kullanıcının XP, seviye ve ilerleme bilgilerini gözlemler.
 */
class GelisimViewModel(application: Application) : AndroidViewModel(application) {

    private val userProfileRepository: UserProfileRepository =
        (application as MyApp).userProfileRepository

    private val _uiState = MutableStateFlow(GelisimUiState())
    val uiState: StateFlow<GelisimUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            userProfileRepository.getProfile().collectLatest { profile ->
                val progress = userProfileRepository.calculateProgress(profile.totalXp, profile.level)
                val remaining = userProfileRepository.xpRemainingForNextLevel(profile.totalXp, profile.level)
                val xpForNext = profile.level * 10

                _uiState.value = GelisimUiState(
                    level = profile.level,
                    totalXp = profile.totalXp,
                    xpForNextLevel = xpForNext,
                    xpRemaining = remaining,
                    progress = progress,
                    isLoading = false
                )
            }
        }
    }
}
