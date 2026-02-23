package com.example.myapp.presentation.gelisim

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.ui.theme.NeonBackground
import com.example.myapp.ui.theme.NeonCard
import com.example.myapp.ui.theme.NeonCyan
import com.example.myapp.ui.theme.NeonGreen
import com.example.myapp.ui.theme.NeonPurple
import com.example.myapp.ui.theme.NeonPurpleGlow
import com.example.myapp.ui.theme.NeonYellow
import com.example.myapp.ui.theme.TextDimmed
import com.example.myapp.ui.theme.TextGray
import com.example.myapp.ui.theme.TextWhite

// ═══════════════════════════════════════════
//  GELİŞİM SEKMESİ
// ═══════════════════════════════════════════

@Composable
fun GelisimScreen(
    viewModel: GelisimViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NeonBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = NeonCyan)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // ── Başlık ──
        Text(
            text = "🚀 Gelişim",
            color = NeonPurple,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Seviyeni yükselt, güçlen!",
            color = TextGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(36.dp))

        // ── Seviye Göstergesi ──
        LevelBadge(level = uiState.level)

        Spacer(modifier = Modifier.height(32.dp))

        // ── XP Progress Bar ──
        XpProgressSection(
            progress = uiState.progress,
            totalXp = uiState.totalXp,
            xpRemaining = uiState.xpRemaining
        )

        Spacer(modifier = Modifier.height(32.dp))

        // ── İstatistik Kartları ──
        StatsSection(
            totalXp = uiState.totalXp,
            level = uiState.level,
            xpForNextLevel = uiState.xpForNextLevel
        )

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ═══════════════════════════════════════════
//  SEVİYE BADGE
// ═══════════════════════════════════════════

@Composable
private fun LevelBadge(level: Int) {
    Box(
        modifier = Modifier
            .size(140.dp)
            .drawBehind {
                // Dış neon glow
                drawCircle(
                    color = NeonPurpleGlow,
                    radius = size.minDimension / 1.6f
                )
            }
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        NeonPurple.copy(alpha = 0.25f),
                        NeonCard
                    )
                )
            )
            .border(2.dp, NeonPurple.copy(alpha = 0.6f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "LVL",
                color = TextGray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$level",
                color = NeonPurple,
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

// ═══════════════════════════════════════════
//  XP İLERLEME ÇUBUĞU
// ═══════════════════════════════════════════

@Composable
private fun XpProgressSection(
    progress: Float,
    totalXp: Int,
    xpRemaining: Int
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(800),
        label = "xpProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NeonCard)
            .border(1.dp, NeonPurple.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "⚡ Deneyim Puanı",
                color = TextWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                color = NeonPurple,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Linear Progress Indicator
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = NeonPurple,
            trackColor = NeonPurple.copy(alpha = 0.12f),
            strokeCap = StrokeCap.Round
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Toplam: $totalXp XP",
                color = TextGray,
                fontSize = 13.sp
            )
            Text(
                text = "Kalan: $xpRemaining XP",
                color = NeonYellow,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ═══════════════════════════════════════════
//  İSTATİSTİK KARTLARI
// ═══════════════════════════════════════════

@Composable
private fun StatsSection(
    totalXp: Int,
    level: Int,
    xpForNextLevel: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            emoji = "⚡",
            label = "Toplam XP",
            value = "$totalXp",
            color = NeonCyan,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            emoji = "🎯",
            label = "Sonraki Seviye",
            value = "${xpForNextLevel} XP",
            color = NeonPurple,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            emoji = "🏆",
            label = "Seviye",
            value = "$level",
            color = NeonGreen,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(
    emoji: String,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NeonCard)
            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = emoji, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            color = color,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = TextDimmed,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}
