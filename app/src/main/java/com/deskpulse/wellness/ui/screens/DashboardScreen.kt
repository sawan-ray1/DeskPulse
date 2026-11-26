package com.deskpulse.wellness.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deskpulse.wellness.model.MicroExercise
import com.deskpulse.wellness.model.TimerMode
import com.deskpulse.wellness.model.WellnessCalculator
import com.deskpulse.wellness.ui.components.CategoryBadge
import com.deskpulse.wellness.ui.components.ExercisePhoto
import com.deskpulse.wellness.ui.components.GlassCard
import com.deskpulse.wellness.ui.components.GlowingProgressRing
import com.deskpulse.wellness.ui.components.categoryColors
import com.deskpulse.wellness.ui.components.formatMmSs
import com.deskpulse.wellness.ui.theme.DeskColors
import com.deskpulse.wellness.viewmodel.DeskPulseUiState

@Composable
fun DashboardScreen(
    state: DeskPulseUiState,
    onStartOrToggleSprint: () -> Unit,
    onSnoozeMeeting: () -> Unit,
    onTakeBreakNow: () -> Unit,
    onDismissEyePing: () -> Unit,
    onAddWater: (Int) -> Unit,
    onStartQuickExercise: (MicroExercise) -> Unit
) {
    val summary = state.summary
    val stats = state.todayStats
    val settings = state.settings

    val isNextPower = (stats.breaksCompleted + 1) % settings.powerBreakEveryN.coerceAtLeast(2) == 0
    val nextExercise = WellnessCalculator.pickNextStretch(
        completedBreaksToday = stats.breaksCompleted,
        settings = settings,
        isPowerBreak = isNextPower
    )

    val ringProgress = if (state.totalSprintSeconds > 0) {
        when (state.timerMode) {
            TimerMode.IDLE -> (summary.wellnessScore / 100f).coerceAtLeast(0.08f)
            else -> 1f - (state.remainingSeconds.toFloat() / state.totalSprintSeconds.toFloat())
        }
    } else 0f

    val ringPrimary = when (state.timerMode) {
        TimerMode.MEETING_SNOOZE -> DeskColors.Amber
        TimerMode.WORKING -> DeskColors.Cyan
        else -> DeskColors.Mint
    }
    val ringSecondary = when (state.timerMode) {
        TimerMode.MEETING_SNOOZE -> DeskColors.Coral
        else -> DeskColors.Mint
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeskColors.BgDeep),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Brand + Streak + Level XP
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DeskPulse",
                        color = DeskColors.TextPrimary,
                        style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Lv.${summary.levelNumber} · ${summary.levelTitle}",
                        color = DeskColors.Mint,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChipPill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        text = "${state.currentStreak}d",
                        bg = DeskColors.AmberSoft,
                        fg = DeskColors.Amber
                    )
                    StatusChipPill(
                        icon = Icons.Rounded.Bolt,
                        text = "${summary.wellnessScore}%",
                        bg = DeskColors.MintSoft,
                        fg = DeskColors.Mint
                    )
                }
            }
        }

        // Optional 20-minute eye blink ping banner
        item {
            AnimatedVisibility(visible = state.eyePingAlertVisible) {
                GlassCard(
                    accentBorder = DeskColors.Cyan,
                    backgroundColor = DeskColors.CardSurfaceBright
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "20-20-20 Eye Check",
                                color = DeskColors.Cyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Look 20 ft away for 20 sec & blink 10 times slowly.",
                                color = DeskColors.TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                        TextButton(onClick = onDismissEyePing) {
                            Text("Done +5 XP", color = DeskColors.Mint, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Hero Work Sprint & Microbreak Cockpit
        item {
            GlassCard(
                accentBorder = ringPrimary.copy(alpha = 0.45f),
                backgroundColor = DeskColors.CardSurface
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ringPrimary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = when (state.timerMode) {
                                TimerMode.WORKING -> if (isNextPower) {
                                    "FOCUS SPRINT · NEXT: 5-MIN POWER WALK ⚡"
                                } else {
                                    "FOCUS SPRINT · NEXT: ${settings.microBreakSeconds / 60}-MIN RESET"
                                }
                                TimerMode.MEETING_SNOOZE -> "MEETING SNOOZE ACTIVE · NO INTERRUPTIONS"
                                TimerMode.ON_BREAK -> "BREAK IN PROGRESS"
                                TimerMode.IDLE -> "READY FOR ${settings.sprintMinutes}-MIN HEALTHY SPRINT"
                            },
                            color = ringPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GlowingProgressRing(
                        progress = ringProgress,
                        primaryColor = ringPrimary,
                        secondaryColor = ringSecondary,
                        size = 216.dp,
                        strokeWidth = 14.dp,
                        isPulsing = state.timerMode == TimerMode.WORKING
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = formatMmSs(state.remainingSeconds),
                                color = DeskColors.TextPrimary,
                                fontSize = 42.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${stats.breaksCompleted} / ${summary.targetBreaks} breaks today",
                                color = DeskColors.TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onStartOrToggleSprint,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeskColors.Mint,
                                contentColor = DeskColors.OnMint
                            )
                        ) {
                            Icon(
                                imageVector = if (state.timerMode == TimerMode.WORKING) {
                                    Icons.Rounded.Pause
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (state.timerMode) {
                                    TimerMode.WORKING -> "Pause"
                                    TimerMode.MEETING_SNOOZE -> "Resume Sprint"
                                    else -> "Start ${settings.sprintMinutes}m"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = onTakeBreakNow,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SelfImprovement,
                                contentDescription = null,
                                tint = DeskColors.Cyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Break Now",
                                color = DeskColors.Cyan,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = onSnoozeMeeting) {
                        Icon(
                            imageVector = Icons.Rounded.Coffee,
                            contentDescription = null,
                            tint = DeskColors.Amber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "In a live call? Snooze 15 min",
                            color = DeskColors.Amber,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 1-Tap Hydration Tracker
        item {
            val waterGoal = settings.waterGoalMl.coerceAtLeast(500)
            val waterFraction = (stats.waterMl.toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f)
            GlassCard(accentBorder = DeskColors.Cyan.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DeskColors.CyanSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = null,
                                tint = DeskColors.Cyan
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Workday Hydration",
                                color = DeskColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "${stats.waterMl} / $waterGoal ml · ~${summary.recommendedSipMl}ml per break",
                                color = DeskColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Text(
                        text = "${(waterFraction * 100).toInt()}%",
                        color = DeskColors.Cyan,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { waterFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = DeskColors.Cyan,
                    trackColor = DeskColors.CardSurfaceBright
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WaterQuickButton("+150 ml", Modifier.weight(1f)) { onAddWater(150) }
                    WaterQuickButton("+250 ml", Modifier.weight(1f)) { onAddWater(250) }
                    WaterQuickButton("+500 ml", Modifier.weight(1f)) { onAddWater(500) }
                }
            }
        }

        // 4 IT Symptom Shield Cards (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricMiniCard(
                        title = "Eye Protection",
                        value = "${stats.eyeResets} resets",
                        subtitle = "20-20-20 & blinks",
                        icon = Icons.Rounded.RemoveRedEye,
                        accent = DeskColors.Cyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "Spine & Back",
                        value = "${stats.backStretches} stretches",
                        subtitle = "Lumbar & chest",
                        icon = Icons.Rounded.SelfImprovement,
                        accent = DeskColors.Mint,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricMiniCard(
                        title = "Knees & Legs",
                        value = "${stats.legStretches} pumps",
                        subtitle = "Calf & quad flow",
                        icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                        accent = DeskColors.Violet,
                        modifier = Modifier.weight(1f)
                    )
                    MetricMiniCard(
                        title = "Metabolic Burn",
                        value = "-${summary.glucoseProtectionPercent}% spike",
                        subtitle = "${summary.neatCaloriesBurned} kcal NEAT",
                        icon = Icons.Rounded.LocalFireDepartment,
                        accent = DeskColors.Amber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Next Smart Micro-Stretch Card
        item {
            GlassCard(
                accentBorder = DeskColors.Mint.copy(alpha = 0.35f),
                backgroundColor = DeskColors.CardSurfaceBright
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryBadge(nextExercise.category)
                    Text(
                        text = "${nextExercise.durationSeconds}s · ${nextExercise.verifiedSource}",
                        color = DeskColors.TextMuted,
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                val (_, nextAccent) = categoryColors(nextExercise.category)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExercisePhoto(
                        visual = nextExercise.visual,
                        contentDescription = nextExercise.title,
                        accentColor = nextAccent,
                        cornerRadius = 14.dp,
                        modifier = Modifier
                            .width(96.dp)
                            .height(72.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Up Next: ${nextExercise.title}",
                            color = DeskColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = nextExercise.whyItWorks,
                            color = DeskColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onStartQuickExercise(nextExercise) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeskColors.MintSoft,
                        contentColor = DeskColors.Mint
                    )
                ) {
                    Text(
                        text = "Do This Quick Relief Now",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun StatusChipPill(
    icon: ImageVector,
    text: String,
    bg: Color,
    fg: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = text, color = fg, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun WaterQuickButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = DeskColors.CyanSoft
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = DeskColors.Cyan,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun MetricMiniCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        accentBorder = accent.copy(alpha = 0.28f),
        cornerRadius = 18.dp
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                color = DeskColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            color = DeskColors.TextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = subtitle,
            color = DeskColors.TextMuted,
            fontSize = 11.sp
        )
    }
}

