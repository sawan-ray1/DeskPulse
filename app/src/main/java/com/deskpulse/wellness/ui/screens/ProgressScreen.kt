package com.deskpulse.wellness.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deskpulse.wellness.model.DailyStats
import com.deskpulse.wellness.model.SymptomCategory
import com.deskpulse.wellness.ui.components.GlassCard
import com.deskpulse.wellness.ui.theme.DeskColors
import com.deskpulse.wellness.viewmodel.DeskPulseUiState
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ProgressScreen(
    state: DeskPulseUiState,
    onRateComfort: (SymptomCategory, Int) -> Unit
) {
    val summary = state.summary
    val today = state.todayStats
    val weekly = state.weeklyStats

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeskColors.BgDeep),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Progress & Streaks",
                    color = DeskColors.TextPrimary,
                    style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Track daily consistency, hydration, and pain relief",
                    color = DeskColors.TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        // Level & XP Banner
        item {
            GlassCard(accentBorder = DeskColors.Mint.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Level ${summary.levelNumber} · ${summary.levelTitle}",
                            color = DeskColors.Mint,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                        Text(
                            text = "${summary.xpIntoCurrentLevel} / ${summary.xpNeededForNextLevel} XP to next rank",
                            color = DeskColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "${state.currentStreak}d Streak",
                        color = DeskColors.Amber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = {
                        (summary.xpIntoCurrentLevel.toFloat() / summary.xpNeededForNextLevel.toFloat()).coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = DeskColors.Mint,
                    trackColor = DeskColors.CardSurfaceBright
                )
            }
        }

        // 7-Day Activity Bar Chart
        item {
            GlassCard(accentBorder = DeskColors.Cyan.copy(alpha = 0.35f)) {
                Text(
                    text = "Last 7 Days · Microbreaks Completed",
                    color = DeskColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Target: ${summary.targetBreaks} breaks / workday",
                    color = DeskColors.TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                WeeklyBarChart(
                    days = weekly,
                    targetBreaks = summary.targetBreaks
                )
            }
        }

        // Daily Symptom Comfort Check-In (1..5)
        item {
            GlassCard(accentBorder = DeskColors.Violet.copy(alpha = 0.35f)) {
                Text(
                    text = "Today's Comfort Check-in",
                    color = DeskColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Tap 1 (Sore/Blurry) to 5 (Fresh/Pain-free)",
                    color = DeskColors.TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                ComfortRatingRow(
                    label = "Eyes Clarity",
                    current = today.eyeComfortRating,
                    accent = DeskColors.Cyan,
                    onSelect = { onRateComfort(SymptomCategory.EYES, it) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                ComfortRatingRow(
                    label = "Back & Spine",
                    current = today.backComfortRating,
                    accent = DeskColors.Mint,
                    onSelect = { onRateComfort(SymptomCategory.BACK, it) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                ComfortRatingRow(
                    label = "Knees & Legs",
                    current = today.legComfortRating,
                    accent = DeskColors.Violet,
                    onSelect = { onRateComfort(SymptomCategory.KNEES_LEGS, it) }
                )
            }
        }

        // Achievement Badges
        item {
            Text(
                text = "Habit Milestones",
                color = DeskColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }

        items(state.badges.size) { index ->
            val badge = state.badges[index]
            GlassCard(
                accentBorder = if (badge.unlocked) DeskColors.Amber.copy(alpha = 0.5f) else DeskColors.CardBorder,
                cornerRadius = 18.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (badge.unlocked) DeskColors.AmberSoft else DeskColors.CardSurfaceBright),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (badge.unlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (badge.unlocked) DeskColors.Amber else DeskColors.TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = badge.title,
                            color = if (badge.unlocked) DeskColors.TextPrimary else DeskColors.TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = badge.description,
                            color = DeskColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = if (badge.unlocked) "Unlocked" else badge.progressLabel,
                        color = if (badge.unlocked) DeskColors.Amber else DeskColors.TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun WeeklyBarChart(
    days: List<DailyStats>,
    targetBreaks: Int
) {
    val maxVal = maxOf(targetBreaks, days.maxOfOrNull { it.breaksCompleted } ?: 1, 1)
    val trackBarColor = DeskColors.CardSurfaceBright
    val todayBarColor = DeskColors.Mint
    val pastBarColor = DeskColors.Cyan

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            val count = days.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = (slotWidth * 0.44f).coerceAtMost(28.dp.toPx())

            days.forEachIndexed { i, day ->
                val ratio = (day.breaksCompleted.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val barHeight = (size.height * 0.85f) * ratio
                val x = i * slotWidth + (slotWidth - barWidth) / 2f

                // Track bar
                drawRoundRect(
                    color = trackBarColor,
                    topLeft = Offset(x, size.height * 0.15f),
                    size = Size(barWidth, size.height * 0.85f),
                    cornerRadius = CornerRadius(12f, 12f)
                )

                if (day.breaksCompleted > 0) {
                    val isToday = i == days.lastIndex
                    drawRoundRect(
                        color = if (isToday) todayBarColor else pastBarColor,
                        topLeft = Offset(x, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEach { day ->
                val label = runCatching {
                    LocalDate.parse(day.dateKey).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                }.getOrDefault("-")
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${day.breaksCompleted}",
                        color = DeskColors.TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = label,
                        color = DeskColors.TextMuted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ComfortRatingRow(
    label: String,
    current: Int,
    accent: Color,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = DeskColors.TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..5).forEach { value ->
                val selected = current == value
                Surface(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(value) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) accent.copy(alpha = 0.28f) else DeskColors.CardSurfaceBright
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "$value",
                            color = if (selected) accent else DeskColors.TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

