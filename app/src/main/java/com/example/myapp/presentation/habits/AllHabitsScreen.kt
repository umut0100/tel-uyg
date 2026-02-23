package com.example.myapp.presentation.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.data.model.Habit
import com.example.myapp.presentation.components.HabitCard
import com.example.myapp.ui.theme.NeonBackground
import com.example.myapp.ui.theme.NeonCyan
import com.example.myapp.ui.theme.NeonGreen
import com.example.myapp.ui.theme.NeonPurple
import com.example.myapp.ui.theme.NeonYellow
import com.example.myapp.ui.theme.TextDimmed
import com.example.myapp.ui.theme.TextGray
import kotlinx.coroutines.delay
import java.util.Calendar

// ═══════════════════════════════════════════
//  ALIŞKANLIKLAR SEKMESİ
// ═══════════════════════════════════════════

@Composable
fun AllHabitsScreen(
    viewModel: HabitsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Geri sayım sayacı için her dakika güncellenen zaman
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L) // 1 dakikada bir güncelle
            currentTime = System.currentTimeMillis()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonBackground)
    ) {
        // Header
        AllHabitsHeader(
            totalCount = uiState.habits.size,
            waitingCount = uiState.habits.count {
                getHabitDisplayState(it, currentTime) != HabitDisplayState.ACTIVE
            }
        )

        // İçerik
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = NeonCyan)
            }
        } else if (uiState.habits.isEmpty()) {
            AllHabitsEmptyState()
        } else {
            AllHabitsList(
                habits = uiState.habits,
                currentTime = currentTime,
                onDelete = viewModel::deleteHabit
            )
        }
    }
}

// ═══════════════════════════════════════════
//  HEADER
// ═══════════════════════════════════════════

@Composable
private fun AllHabitsHeader(
    totalCount: Int,
    waitingCount: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        NeonPurple.copy(alpha = 0.08f),
                        NeonBackground
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column {
            Text(
                text = "📋 Tüm Alışkanlıklar",
                color = NeonPurple,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$totalCount kayıtlı · $waitingCount bekliyor",
                color = TextGray,
                fontSize = 14.sp
            )
        }
    }
}

// ═══════════════════════════════════════════
//  LİSTE
// ═══════════════════════════════════════════

@Composable
private fun AllHabitsList(
    habits: List<Habit>,
    currentTime: Long,
    onDelete: (Habit) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(habits, key = { it.id }) { habit ->
            val displayState = getHabitDisplayState(habit, currentTime)

            HabitCard(
                habit = habit,
                onComplete = { /* Alışkanlıklar sekmesinde tamamlama yok */ },
                onDelete = { onDelete(habit) },
                dimmed = displayState != HabitDisplayState.ACTIVE,
                extraContent = when (displayState) {
                    is HabitDisplayState.WaitingForNextSlot -> {
                        { NextSlotCountdown(targetTime = displayState.nextSlotTime, nextSlotLabel = displayState.slotLabel, currentTime = currentTime) }
                    }
                    is HabitDisplayState.WaitingForPeriod -> {
                        { CountdownTimer(targetTime = displayState.nextDueAt, currentTime = currentTime) }
                    }
                    HabitDisplayState.ACTIVE -> null
                }
            )
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

// ═══════════════════════════════════════════
//  DURUM HESAPLAMA
// ═══════════════════════════════════════════

/**
 * Bir alışkanlığın görüntüleme durumunu belirler:
 * - ACTIVE → görev aktif ve beklemede değil
 * - WaitingForNextSlot → saatli görev, bir sonraki slot'a geri sayım
 * - WaitingForPeriod → periyodu geçmiş, bir sonraki periyoda geri sayım
 */
private sealed interface HabitDisplayState {
    data object ACTIVE : HabitDisplayState

    data class WaitingForNextSlot(
        val nextSlotTime: Long,
        val slotLabel: String
    ) : HabitDisplayState

    data class WaitingForPeriod(
        val nextDueAt: Long
    ) : HabitDisplayState
}

/**
 * Alışkanlığın mevcut durumunu hesaplar.
 *
 * Mantık:
 * 1. nextDueAt > currentTime ise → periyod bekliyor (WaitingForPeriod)
 * 2. scheduledTimes doluysa:
 *    - Tamamlanmamış en yakın gelecek saati bul → WaitingForNextSlot
 *    - Tüm gelecek saatler tamamlanmışsa → ACTIVE (geri kalan geçmiş saatler hemen yapılabilir)
 *    - Hiç gelecek saat kalmamışsa → ACTIVE
 * 3. Aksi halde → ACTIVE
 */
private fun getHabitDisplayState(habit: Habit, currentTime: Long): HabitDisplayState {
    // Periyod bazlı bekleme (günlük/haftalık/aylık periyod geçmemiş)
    if (habit.nextDueAt > currentTime) {
        return HabitDisplayState.WaitingForPeriod(habit.nextDueAt)
    }

    // Tamamlanmış ise
    if (habit.isCompletedToday) {
        return HabitDisplayState.ACTIVE
    }

    // Saatli görev kontrolü
    if (habit.scheduledTimes.isNotEmpty()) {
        val nextSlot = findNextUncompletedSlot(habit.scheduledTimes, habit.completedTimes, currentTime)
        if (nextSlot != null) {
            return HabitDisplayState.WaitingForNextSlot(
                nextSlotTime = nextSlot.first,
                slotLabel = nextSlot.second
            )
        }
    }

    return HabitDisplayState.ACTIVE
}

/**
 * Tamamlanmamış en yakın gelecek zaman slot'unu bulur.
 *
 * @return Pair(hedef milisaniye, saat etiketi "HH:mm") veya null
 */
private fun findNextUncompletedSlot(
    scheduledTimes: List<String>,
    completedTimes: List<String>,
    currentTime: Long
): Pair<Long, String>? {
    val cal = Calendar.getInstance().apply { timeInMillis = currentTime }
    val nowHour = cal.get(Calendar.HOUR_OF_DAY)
    val nowMinute = cal.get(Calendar.MINUTE)
    val nowTotalMinutes = nowHour * 60 + nowMinute

    // Tamamlanmamış ve gelecekte olan saatleri filtrele
    val futureSlots = scheduledTimes
        .filter { it !in completedTimes }
        .mapNotNull { timeStr ->
            val parts = timeStr.split(":")
            if (parts.size != 2) return@mapNotNull null
            val hour = parts[0].toIntOrNull() ?: return@mapNotNull null
            val minute = parts[1].toIntOrNull() ?: return@mapNotNull null
            val slotTotalMinutes = hour * 60 + minute

            if (slotTotalMinutes > nowTotalMinutes) {
                // Gelecek saat — geri sayım hedefi
                val targetCal = Calendar.getInstance().apply {
                    timeInMillis = currentTime
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                Pair(targetCal.timeInMillis, timeStr)
            } else {
                null // Geçmiş saat — hemen yapılabilir, geri sayıma gerek yok
            }
        }
        .sortedBy { it.first }

    return futureSlots.firstOrNull()
}

// ═══════════════════════════════════════════
//  GERİ SAYIM SAYAÇLARI
// ═══════════════════════════════════════════

/**
 * Bir sonraki zaman slot'una geri sayım.
 * "⏰ Sonraki: 15:00 — 2 saat 30 dk kaldı"
 */
@Composable
private fun NextSlotCountdown(
    targetTime: Long,
    nextSlotLabel: String,
    currentTime: Long
) {
    val remainingMs = (targetTime - currentTime).coerceAtLeast(0)
    val totalMinutes = remainingMs / (60 * 1000)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    val timeText = buildString {
        append("⏰ Sonraki: $nextSlotLabel — ")
        if (hours > 0) append("${hours} saat ")
        append("${minutes} dk kaldı")
    }

    Text(
        text = timeText,
        color = NeonGreen,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
    )
}

/**
 * Periyoda göre geri sayım (gün/saat/dakika).
 * Periyod bazlı bekleme durumları için kullanılır.
 */
@Composable
private fun CountdownTimer(
    targetTime: Long,
    currentTime: Long
) {
    val remainingMs = (targetTime - currentTime).coerceAtLeast(0)
    val totalMinutes = remainingMs / (60 * 1000)
    val days = totalMinutes / (24 * 60)
    val hours = (totalMinutes % (24 * 60)) / 60
    val minutes = totalMinutes % 60

    val timeText = buildString {
        append("⏳ Kalan Süre: ")
        if (days > 0) append("${days} gün ")
        if (hours > 0 || days > 0) append("${hours} saat ")
        append("${minutes} dk")
    }

    Text(
        text = timeText,
        color = NeonYellow,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
    )
}

// ═══════════════════════════════════════════
//  BOŞ DURUM
// ═══════════════════════════════════════════

@Composable
private fun AllHabitsEmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(text = "📋", fontSize = 56.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Henüz alışkanlık yok",
                color = TextGray,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ana Sayfa'dan yeni alışkanlık ekleyebilirsin.",
                color = TextDimmed,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
