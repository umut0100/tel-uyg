package com.example.myapp.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp.data.model.Habit
import com.example.myapp.data.model.Period
import com.example.myapp.ui.theme.NeonBackground
import com.example.myapp.ui.theme.NeonCard
import com.example.myapp.ui.theme.NeonGreen
import com.example.myapp.ui.theme.NeonYellow
import com.example.myapp.ui.theme.PeriodDaily
import com.example.myapp.ui.theme.PeriodMonthly
import com.example.myapp.ui.theme.PeriodWeekly
import com.example.myapp.ui.theme.StreakFire
import com.example.myapp.ui.theme.TextDimmed
import com.example.myapp.ui.theme.TextGray
import com.example.myapp.ui.theme.TextWhite
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow

// ═══════════════════════════════════════════
//  PAYLAŞILAN COMPOSABLE'LAR
// ═══════════════════════════════════════════

/**
 * Neon glow efektli alışkanlık kartı.
 * Hem Ana Sayfa hem de Alışkanlıklar sekmesinde kullanılır.
 *
 * @param extraContent Kart içeriğine (periyot/streak satırının altına) ek içerik eklemek için slot.
 */
@Composable
fun HabitCard(
    habit: Habit,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    dimmed: Boolean = false,
    extraContent: @Composable (() -> Unit)? = null
) {
    val periodColor = getPeriodColor(habit.period)
    val isCompleted = habit.isCompletedToday

    val borderColor by animateColorAsState(
        targetValue = when {
            dimmed -> TextDimmed.copy(alpha = 0.15f)
            isCompleted -> NeonGreen.copy(alpha = 0.6f)
            else -> periodColor.copy(alpha = 0.2f)
        },
        animationSpec = tween(500),
        label = "borderColor"
    )

    val scale by animateFloatAsState(
        targetValue = if (isCompleted || dimmed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .drawBehind {
                if (!isCompleted && !dimmed) {
                    drawRoundRect(
                        color = periodColor.copy(alpha = 0.08f),
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        size = size,
                        style = Stroke(width = 3.dp.toPx())
                    )
                }
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                dimmed -> NeonCard.copy(alpha = 0.5f)
                isCompleted -> NeonGreen.copy(alpha = 0.08f)
                else -> NeonCard
            }
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tamamlama butonu
            CompletionButton(
                isCompleted = isCompleted,
                color = periodColor,
                onClick = onComplete,
                enabled = !dimmed
            )

            Spacer(modifier = Modifier.width(14.dp))

            // İçerik
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    color = when {
                        dimmed -> TextGray
                        isCompleted -> NeonGreen
                        else -> TextWhite
                    },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (habit.description.isNotEmpty()) {
                    Text(
                        text = habit.description,
                        color = if (dimmed) TextDimmed else TextGray,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PeriodBadge(period = habit.period)

                    if (habit.currentStreak > 0) {
                        Text(
                            text = "🔥 ${habit.currentStreak} gün",
                            color = StreakFire,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (habit.bestStreak > 0) {
                        Text(
                            text = "⭐ ${habit.bestStreak}",
                            color = TextDimmed,
                            fontSize = 11.sp
                        )
                    }
                }

                // Ekstra içerik slot (geri sayım sayacı vb.)
                if (extraContent != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    extraContent()
                }
            }

            // Silme butonu
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Sil",
                    tint = TextDimmed,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun CompletionButton(
    isCompleted: Boolean,
    color: Color,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    val bgColor by animateColorAsState(
        targetValue = if (isCompleted) NeonGreen else Color.Transparent,
        animationSpec = tween(400),
        label = "completionBg"
    )

    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                2.dp,
                if (isCompleted) NeonGreen else color.copy(alpha = 0.5f),
                CircleShape
            )
            .clickable(enabled = enabled && !isCompleted) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isCompleted) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Tamamlandı",
                tint = NeonBackground,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun PeriodBadge(period: Period) {
    val color = getPeriodColor(period)
    val label = getPeriodLabel(period)

    Text(
        text = label,
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.12f))
            .border(0.5.dp, color.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

// ═══════════════════════════════════════════
//  YARDIMCI FONKSİYONLAR
// ═══════════════════════════════════════════

fun getPeriodColor(period: Period): Color {
    return when (period) {
        Period.GUNLUK -> PeriodDaily
        Period.HAFTALIK -> PeriodWeekly
        Period.AYLIK -> PeriodMonthly
    }
}

fun getPeriodLabel(period: Period): String {
    return when (period) {
        Period.GUNLUK -> "📅 Günlük"
        Period.HAFTALIK -> "📆 Haftalık"
        Period.AYLIK -> "🗓️ Aylık"
    }
}

// ═══════════════════════════════════════════
//  ZAMAN SLOT CHIP'LERİ
// ═══════════════════════════════════════════

/**
 * Bir alışkanlığın atanmış saatlerini alt alta Chip'ler olarak gösterir.
 * Her chip tıklanabilir — tamamlanmış ise yeşil + onay, bekleyen ise sarı.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimeSlotChips(
    scheduledTimes: List<String>,
    completedTimes: List<String>,
    onSlotClick: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        scheduledTimes.forEach { time ->
            val isCompleted = time in completedTimes
            TimeSlotChip(
                time = time,
                isCompleted = isCompleted,
                onClick = { if (!isCompleted) onSlotClick(time) }
            )
        }
    }
}

@Composable
private fun TimeSlotChip(
    time: String,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val chipColor by animateColorAsState(
        targetValue = if (isCompleted) NeonGreen else NeonYellow,
        animationSpec = tween(400),
        label = "chipColor"
    )
    val bgAlpha = if (isCompleted) 0.15f else 0.10f

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(chipColor.copy(alpha = bgAlpha))
            .border(0.5.dp, chipColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .clickable(enabled = !isCompleted) { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        if (isCompleted) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Tamamlandı",
                tint = NeonGreen,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = "⏰ $time",
            color = chipColor,
            fontSize = 12.sp,
            fontWeight = if (isCompleted) FontWeight.Bold else FontWeight.Medium
        )
    }
}

