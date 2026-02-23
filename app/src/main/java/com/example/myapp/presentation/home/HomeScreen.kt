package com.example.myapp.presentation.home

import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.data.model.Period
import com.example.myapp.presentation.components.HabitCard
import com.example.myapp.presentation.components.TimeSlotChips
import com.example.myapp.presentation.components.getPeriodColor
import com.example.myapp.presentation.components.getPeriodLabel
import com.example.myapp.presentation.components.ConfettiAnimation
import com.example.myapp.ui.theme.NeonBackground
import com.example.myapp.ui.theme.NeonCard
import com.example.myapp.ui.theme.NeonCyan
import com.example.myapp.ui.theme.NeonCyanGlow
import com.example.myapp.ui.theme.NeonGreen
import com.example.myapp.ui.theme.NeonPurple
import com.example.myapp.ui.theme.NeonPurpleGlow
import com.example.myapp.ui.theme.NeonYellow
import com.example.myapp.ui.theme.StreakFire
import com.example.myapp.ui.theme.TextDimmed
import com.example.myapp.ui.theme.TextGray
import com.example.myapp.ui.theme.TextWhite
import androidx.compose.foundation.border

// ═══════════════════════════════════════════
//  ANA SAYFA
// ═══════════════════════════════════════════

@Composable
fun HomeScreen(
    onNavigateToNotes: () -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NeonBackground)
        ) {
            // Header
            NeonHeader(
                habitCount = uiState.habits.size,
                completedCount = uiState.habits.count { it.isCompletedToday },
                totalStreak = uiState.habits.sumOf { it.currentStreak }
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
                EmptyState()
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.habits, key = { it.id }) { habit ->
                        if (habit.scheduledTimes.isNotEmpty()) {
                            // Saatli görev — time slot chip'leri göster
                            HabitCard(
                                habit = habit,
                                onComplete = { viewModel.completeHabit(habit) },
                                onDelete = { viewModel.deleteHabit(habit) },
                                extraContent = {
                                    TimeSlotChips(
                                        scheduledTimes = habit.scheduledTimes,
                                        completedTimes = habit.completedTimes,
                                        onSlotClick = { time ->
                                            viewModel.completeTimeSlot(habit, time)
                                        }
                                    )
                                }
                            )
                        } else {
                            // Saatsiz görev — mevcut davranış
                            HabitCard(
                                habit = habit,
                                onComplete = { viewModel.completeHabit(habit) },
                                onDelete = { viewModel.deleteHabit(habit) }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }

        // FAB'lar — Dikey hizalı (üstte küçük Not butonu, altta büyük + butonu)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 16.dp, bottom = 16.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Küçük Not FAB
                NeonSmallFAB(onClick = onNavigateToNotes)
                // Büyük Görev Ekleme FAB
                NeonFAB(onClick = { showAddDialog = true })
            }
        }

        // Tebrik / Level Up overlay
        AnimatedVisibility(
            visible = uiState.showConfetti,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.showLevelUp) {
                    // Level Up animasyonu
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "⚡", fontSize = 72.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "LEVEL UP!",
                            color = NeonPurple,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Seviye ${uiState.newLevel}",
                            color = NeonCyan,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "+${uiState.xpGained} XP kazanıldı!",
                            color = NeonGreen,
                            fontSize = 16.sp
                        )
                    }
                } else {
                    // Normal tamamlama
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "🎉", fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tebrikler!",
                            color = NeonGreen,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "\"${uiState.completedHabitName}\" tamamlandı!",
                            color = TextGray,
                            fontSize = 16.sp
                        )
                        if (uiState.xpGained > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "+${uiState.xpGained} XP",
                                color = NeonCyan,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                ConfettiAnimation(
                    isActive = true,
                    onFinished = viewModel::dismissConfetti
                )
            }
        }

        // Ekleme dialogu
        if (showAddDialog) {
            AddHabitDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, desc, period, times ->
                    viewModel.addHabit(name, desc, period, times)
                    showAddDialog = false
                }
            )
        }
    }
}

// ═══════════════════════════════════════════
//  HEADER
// ═══════════════════════════════════════════

@Composable
private fun NeonHeader(
    habitCount: Int,
    completedCount: Int,
    totalStreak: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.08f),
                        NeonBackground
                    )
                )
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column {
            Text(
                text = "⚡ Habit Tracker",
                color = NeonCyan,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Alışkanlıklarını takip et, serileri kır!",
                color = TextGray,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatChip(
                    label = "Toplam",
                    value = "$habitCount",
                    color = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    label = "Bugün",
                    value = "$completedCount/$habitCount",
                    color = NeonGreen,
                    modifier = Modifier.weight(1f)
                )
                StatChip(
                    label = "Seri 🔥",
                    value = "$totalStreak",
                    color = StreakFire,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatChip(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.1f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                color = color,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                color = color.copy(alpha = 0.7f),
                fontSize = 11.sp
            )
        }
    }
}

// ═══════════════════════════════════════════
//  FAB
// ═══════════════════════════════════════════

@Composable
private fun NeonFAB(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = NeonCyan,
        contentColor = NeonBackground,
        shape = CircleShape,
        modifier = Modifier
            .size(60.dp)
            .drawBehind {
                drawCircle(
                    color = NeonCyanGlow,
                    radius = size.minDimension / 1.5f
                )
            }
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Ekle",
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
private fun NeonSmallFAB(onClick: () -> Unit) {
    SmallFloatingActionButton(
        onClick = onClick,
        containerColor = NeonPurple,
        contentColor = NeonBackground,
        shape = CircleShape,
        modifier = Modifier
            .size(44.dp)
            .drawBehind {
                drawCircle(
                    color = NeonPurpleGlow,
                    radius = size.minDimension / 1.5f
                )
            }
    ) {
        Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "Notlar",
            modifier = Modifier.size(20.dp)
        )
    }
}

// ═══════════════════════════════════════════
//  BOŞ DURUM
// ═══════════════════════════════════════════

@Composable
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(text = "🌙", fontSize = 56.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Tüm görevler tamamlandı!",
                color = TextGray,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Sağ alttaki + butonuna tıklayarak\nyeni alışkanlık ekle!",
                color = TextDimmed,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ═══════════════════════════════════════════
//  EKLEME DİALOGU (Zamanlayıcı destekli)
// ═══════════════════════════════════════════

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddHabitDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Period, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedPeriod by remember { mutableStateOf(Period.GUNLUK) }
    var expanded by remember { mutableStateOf(false) }
    val scheduledTimes = remember { mutableStateListOf<String>() }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NeonCard,
        titleContentColor = NeonCyan,
        title = {
            Text("⚡ Yeni Alışkanlık", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                NeonTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Alışkanlık adı",
                    color = NeonCyan
                )
                NeonTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Açıklama (opsiyonel)",
                    color = NeonPurple
                )

                // Periyot seçimi
                Box {
                    Button(
                        onClick = { expanded = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = getPeriodColor(selectedPeriod).copy(alpha = 0.15f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            getPeriodColor(selectedPeriod).copy(alpha = 0.4f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Periyot: ${getPeriodLabel(selectedPeriod)}",
                            color = getPeriodColor(selectedPeriod)
                        )
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        Period.entries.forEach { period ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        getPeriodLabel(period),
                                        color = getPeriodColor(period)
                                    )
                                },
                                onClick = {
                                    selectedPeriod = period
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                // ── Zamanlayıcı / Saat Ekle ──
                Button(
                    onClick = {
                        val cal = java.util.Calendar.getInstance()
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                val timeStr = String.format("%02d:%02d", hour, minute)
                                if (timeStr !in scheduledTimes) {
                                    scheduledTimes.add(timeStr)
                                    scheduledTimes.sort()
                                }
                            },
                            cal.get(java.util.Calendar.HOUR_OF_DAY),
                            cal.get(java.util.Calendar.MINUTE),
                            true // 24 saat formatı
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonYellow.copy(alpha = 0.15f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        NeonYellow.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⏰ Saat Ekle",
                        color = NeonYellow,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Seçilen saatleri göster
                if (scheduledTimes.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        scheduledTimes.forEach { time ->
                            TimeChipRemovable(
                                time = time,
                                onRemove = { scheduledTimes.remove(time) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name.trim(), description.trim(), selectedPeriod, scheduledTimes.toList())
                    }
                }
            ) {
                Text("EKLE", color = NeonGreen, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İPTAL", color = TextGray)
            }
        }
    )
}

/**
 * Dialog içinde seçilen saati gösteren, kaldırılabilir chip.
 */
@Composable
private fun TimeChipRemovable(
    time: String,
    onRemove: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(NeonYellow.copy(alpha = 0.12f))
            .border(0.5.dp, NeonYellow.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(start = 10.dp, top = 4.dp, bottom = 4.dp, end = 2.dp)
    ) {
        Text(
            text = "⏰ $time",
            color = NeonYellow,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.width(2.dp))
        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Kaldır",
                tint = NeonYellow.copy(alpha = 0.6f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun NeonTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    color: Color
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextDimmed) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextWhite,
            unfocusedTextColor = TextGray,
            focusedBorderColor = color,
            unfocusedBorderColor = TextDimmed,
            cursorColor = color,
            focusedLabelColor = color
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
