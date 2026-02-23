package com.example.myapp.presentation.focus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp.ui.theme.NeonBackground
import com.example.myapp.ui.theme.NeonCyan
import com.example.myapp.ui.theme.NeonGreen
import com.example.myapp.ui.theme.NeonPurple
import com.example.myapp.ui.theme.NeonYellow
import com.example.myapp.ui.theme.TextDimmed
import com.example.myapp.ui.theme.TextGray
import com.example.myapp.ui.theme.TextWhite

// ═══════════════════════════════════════════
//  ODAK MODU EKRANI
// ═══════════════════════════════════════════

@Composable
fun FocusScreen(
    viewModel: FocusViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonBackground),
        contentAlignment = Alignment.Center
    ) {
        when (uiState.focusState) {
            FocusState.IDLE -> IdleView(onStart = viewModel::startFocus)
            FocusState.RUNNING -> RunningView(
                totalSeconds = uiState.totalSeconds,
                remainingSeconds = uiState.remainingSeconds,
                onGiveUp = viewModel::giveUp
            )
            FocusState.FINISHED -> FinishedView(
                xpEarned = uiState.xpEarned,
                onReset = viewModel::reset
            )
        }
    }
}

// ═══════════════════════════════════════════
//  IDLE — SÜRE SEÇİMİ
// ═══════════════════════════════════════════

@Composable
private fun IdleView(onStart: (Int) -> Unit) {
    var inputMinutes by remember { mutableStateOf("") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(32.dp)
    ) {
        // Başlık
        Text(text = "🧠", fontSize = 56.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Odak Modu",
            color = NeonCyan,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Dikkatini topla, XP kazan!",
            color = TextGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Süre girişi
        OutlinedTextField(
            value = inputMinutes,
            onValueChange = { value ->
                // Sadece rakam kabul et
                if (value.all { it.isDigit() } && value.length <= 3) {
                    inputMinutes = value
                }
            },
            label = { Text("Süre (dakika)", color = TextDimmed) },
            placeholder = { Text("ör: 25", color = TextDimmed.copy(alpha = 0.5f)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextGray,
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = TextDimmed,
                cursorColor = NeonCyan,
                focusedLabelColor = NeonCyan
            ),
            modifier = Modifier.width(200.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Hızlı seçim butonları
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PresetButton("15 Dk", 15, NeonGreen) { inputMinutes = "15" }
            PresetButton("25 Dk", 25, NeonCyan) { inputMinutes = "25" }
            PresetButton("45 Dk", 45, NeonPurple) { inputMinutes = "45" }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Başla butonu
        Button(
            onClick = {
                val mins = inputMinutes.toIntOrNull() ?: 0
                if (mins > 0) onStart(mins)
            },
            enabled = (inputMinutes.toIntOrNull() ?: 0) > 0,
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonCyan,
                contentColor = NeonBackground,
                disabledContainerColor = TextDimmed.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(52.dp)
        ) {
            Text(
                text = "🚀 Başla",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // XP bilgisi
        val previewXp = when (inputMinutes.toIntOrNull()) {
            15 -> 10; 25 -> 20; 45 -> 40
            else -> ((inputMinutes.toIntOrNull() ?: 0) * 0.8).toInt().coerceAtLeast(0)
        }
        if (previewXp > 0) {
            Text(
                text = "Başarılı tamamlama: +$previewXp XP",
                color = NeonGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun PresetButton(
    label: String,
    @Suppress("UNUSED_PARAMETER") minutes: Int,
    color: Color,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = color
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(label, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    }
}

// ═══════════════════════════════════════════
//  RUNNING — GERİ SAYIM
// ═══════════════════════════════════════════

@Composable
private fun RunningView(
    totalSeconds: Int,
    remainingSeconds: Int,
    onGiveUp: () -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f,
        animationSpec = tween(800),
        label = "timerProgress"
    )

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val timeText = String.format("%02d:%02d", minutes, seconds)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(32.dp)
    ) {
        Text(
            text = "Odaklan...",
            color = NeonCyan.copy(alpha = 0.7f),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Devasa dairesel geri sayım
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(260.dp)
        ) {
            // Arka plan dairesi
            CircularProgressIndicator(
                progress = { 1f },
                modifier = Modifier.fillMaxSize(),
                color = TextDimmed.copy(alpha = 0.15f),
                strokeWidth = 8.dp,
                strokeCap = StrokeCap.Round
            )

            // İlerleme dairesi
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawCircle(
                            color = NeonCyan.copy(alpha = 0.05f),
                            radius = size.minDimension / 2.2f
                        )
                    },
                color = NeonCyan,
                strokeWidth = 8.dp,
                strokeCap = StrokeCap.Round
            )

            // Süre yazısı
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = timeText,
                    color = TextWhite,
                    fontSize = 56.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp
                )
                Text(
                    text = "kalan",
                    color = TextDimmed,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Pes Et butonu
        OutlinedButton(
            onClick = onGiveUp,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFFFF4F6D)
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                Color(0xFFFF4F6D).copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(48.dp)
        ) {
            Text(
                text = "🏳️ Pes Et",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ═══════════════════════════════════════════
//  FINISHED — TAMAMLANDI
// ═══════════════════════════════════════════

@Composable
private fun FinishedView(
    xpEarned: Int,
    onReset: () -> Unit
) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + scaleIn()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            // Başarı ikonu
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                NeonGreen.copy(alpha = 0.2f),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
                    .border(2.dp, NeonGreen.copy(alpha = 0.3f), CircleShape)
            ) {
                Text(text = "🏆", fontSize = 56.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Harika! Tamamlandı!",
                color = NeonGreen,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Odak modunu başarıyla bitirdin.",
                color = TextGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            // XP kazanımı
            Box(
                modifier = Modifier
                    .background(
                        NeonCyan.copy(alpha = 0.1f),
                        RoundedCornerShape(16.dp)
                    )
                    .border(
                        1.dp,
                        NeonCyan.copy(alpha = 0.3f),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 32.dp, vertical = 16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "+$xpEarned XP",
                        color = NeonCyan,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "kazanıldı!",
                        color = NeonCyan.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tekrar butonlar
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onReset,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = NeonBackground
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = "🔄 Tekrar Başla",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
