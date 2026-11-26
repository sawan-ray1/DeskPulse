package com.deskpulse.wellness.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.deskpulse.wellness.model.BreakPhase
import com.deskpulse.wellness.model.ExerciseVisual
import com.deskpulse.wellness.model.MicroExercise
import com.deskpulse.wellness.ui.components.CategoryBadge
import com.deskpulse.wellness.ui.components.ExercisePhoto
import com.deskpulse.wellness.ui.components.GlassCard
import com.deskpulse.wellness.ui.components.categoryColors
import com.deskpulse.wellness.ui.components.formatMmSs
import com.deskpulse.wellness.ui.theme.DeskColors
import com.deskpulse.wellness.viewmodel.ActiveBreakSession

@Composable
fun GuidedBreakOverlay(
    session: ActiveBreakSession,
    recommendedSipMl: Int,
    onTogglePhaseTimer: () -> Unit,
    onSwapStretch: () -> Unit,
    onAdvancePhase: () -> Unit,
    onLogWaterAndAdvance: () -> Unit,
    onFinishAndStartNext: (Boolean) -> Unit,
    onCancel: () -> Unit
) {
    val phaseAccent = when (session.phase) {
        BreakPhase.EYE_RESET -> DeskColors.Cyan
        BreakPhase.HYDRATE -> DeskColors.Cyan
        BreakPhase.STRETCH -> DeskColors.Mint
        BreakPhase.COMPLETED -> DeskColors.Mint
    }

    val currentVisual = when (session.phase) {
        BreakPhase.EYE_RESET -> session.eyeExercise.visual
        BreakPhase.HYDRATE -> ExerciseVisual.HYDRATE
        BreakPhase.STRETCH -> session.stretchExercise.visual
        BreakPhase.COMPLETED -> ExerciseVisual.BRISK_WALK
    }

    val ringProgress = if (session.phaseTotalSeconds > 0) {
        1f - (session.phaseRemainingSeconds.toFloat() / session.phaseTotalSeconds.toFloat())
    } else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeskColors.HeroTintTop, DeskColors.HeroTintBottom, DeskColors.BgDeep)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (session.isPowerBreak) DeskColors.AmberSoft else DeskColors.MintSoft
                ) {
                    Text(
                        text = if (session.isPowerBreak) "5-MIN METABOLIC RESET ⚡" else "2-MIN DESK RESET",
                        color = if (session.isPowerBreak) DeskColors.Amber else DeskColors.Mint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                if (session.phase != BreakPhase.COMPLETED) {
                    IconButton(onClick = onCancel) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Exit break",
                            tint = DeskColors.TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Phase stepper pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PhaseStepBar("1. Eyes", session.phase == BreakPhase.EYE_RESET, session.phase.ordinal > 0, Modifier.weight(1f))
                PhaseStepBar("2. Water", session.phase == BreakPhase.HYDRATE, session.phase.ordinal > 1, Modifier.weight(1f))
                PhaseStepBar("3. Stretch", session.phase == BreakPhase.STRETCH, session.phase.ordinal > 2, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = session.phase.title,
                color = phaseAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = when (session.phase) {
                    BreakPhase.EYE_RESET -> session.eyeExercise.title
                    BreakPhase.HYDRATE -> "Stand Up & Drink ~${recommendedSipMl} ml Water"
                    BreakPhase.STRETCH -> session.stretchExercise.title
                    BreakPhase.COMPLETED -> "Awesome! Body & Eyes Reset"
                },
                color = DeskColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (session.phase != BreakPhase.COMPLETED) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    ExercisePhoto(
                        visual = currentVisual,
                        contentDescription = session.phase.title,
                        accentColor = phaseAccent,
                        cornerRadius = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                    )

                    if (session.phase != BreakPhase.HYDRATE) {
                        val badgeText = when {
                            session.isPhaseTimerDone -> "DONE ✓"
                            session.isPhaseTimerRunning -> formatMmSs(session.phaseRemainingSeconds)
                            else -> "READY · ${formatMmSs(session.phaseRemainingSeconds)}"
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DeskColors.BgElevated.copy(alpha = 0.94f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = badgeText,
                                color = if (session.isPhaseTimerDone) DeskColors.Mint else phaseAccent,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                if (session.phase != BreakPhase.HYDRATE) {
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { ringProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (session.isPhaseTimerDone) DeskColors.Mint else phaseAccent,
                        trackColor = DeskColors.CardSurfaceBright
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .background(DeskColors.MintSoft, RoundedCornerShape(58.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = DeskColors.Mint,
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Instructions card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = phaseAccent.copy(alpha = 0.4f)
            ) {
                when (session.phase) {
                    BreakPhase.EYE_RESET -> {
                        Text(
                            text = if (session.isPhaseTimerRunning) {
                                "Follow the steps below while the timer runs:"
                            } else if (session.isPhaseTimerDone) {
                                "Eye reset complete! Continue whenever you're ready."
                            } else {
                                "Read the steps first, then tap Start when you look away from the screen."
                            },
                            color = DeskColors.Cyan,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ExerciseInstructionsList(session.eyeExercise)
                    }
                    BreakPhase.HYDRATE -> {
                        Text(
                            text = "Take Your Time — Stand & Sip",
                            color = DeskColors.Cyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "No rush or countdown here. Stand up from your chair, walk to grab your water, sip ~${recommendedSipMl} ml, then tap below when you're ready to stretch.",
                            color = DeskColors.TextSecondary,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Source: WHO & Mayo Clinic",
                            color = DeskColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    BreakPhase.STRETCH -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryBadge(session.stretchExercise.category)
                            if (!session.isPhaseTimerRunning) {
                                TextButton(onClick = onSwapStretch) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapHoriz,
                                        contentDescription = null,
                                        tint = DeskColors.Amber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Switch Stretch",
                                        color = DeskColors.Amber,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (session.isPhaseTimerRunning) {
                                "Move gently and breathe steadily:"
                            } else if (session.isPhaseTimerDone) {
                                "Great job! Tap below to claim your XP."
                            } else {
                                "Get into the pose shown above, then tap Start Timer."
                            },
                            color = DeskColors.Mint,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        ExerciseInstructionsList(session.stretchExercise)
                    }
                    BreakPhase.COMPLETED -> {
                        val xp = if (session.isPowerBreak) 45 else 25
                        Text(
                            text = "+$xp XP Earned",
                            color = DeskColors.Mint,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "You relieved eye focus spasm, hydrated, and woke up your leg & spine circulation. Ready for the next clean 30-minute sprint?",
                            color = DeskColors.TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // User-controlled action buttons
            when (session.phase) {
                BreakPhase.EYE_RESET -> {
                    if (session.isPhaseTimerDone) {
                        Button(
                            onClick = onAdvancePhase,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeskColors.Mint, contentColor = DeskColors.OnMint)
                        ) {
                            Text("Eyes Refreshed · Go to Water", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = onTogglePhaseTimer) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = DeskColors.Cyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Repeat ${session.phaseTotalSeconds}s Eye Timer", color = DeskColors.Cyan)
                        }
                    } else {
                        Button(
                            onClick = onTogglePhaseTimer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeskColors.Cyan, contentColor = DeskColors.OnCyan)
                        ) {
                            Icon(
                                imageVector = if (session.isPhaseTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (session.isPhaseTimerRunning) {
                                    "Pause (${formatMmSs(session.phaseRemainingSeconds)})"
                                } else if (session.phaseRemainingSeconds < session.phaseTotalSeconds) {
                                    "Resume Eye Timer (${formatMmSs(session.phaseRemainingSeconds)})"
                                } else {
                                    "Start ${session.phaseTotalSeconds}s Eye Timer"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = onAdvancePhase) {
                            Text("Already done · Skip to Water", color = DeskColors.TextSecondary)
                        }
                    }
                }
                BreakPhase.HYDRATE -> {
                    Button(
                        onClick = onLogWaterAndAdvance,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeskColors.Cyan, contentColor = DeskColors.OnCyan)
                    ) {
                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Drank ${recommendedSipMl}ml · Next: Stretch", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(onClick = onAdvancePhase) {
                        Text("Skip water this break", color = DeskColors.TextSecondary)
                    }
                }
                BreakPhase.STRETCH -> {
                    val xp = if (session.isPowerBreak) 45 else 25
                    if (session.isPhaseTimerDone) {
                        Button(
                            onClick = onAdvancePhase,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeskColors.Mint, contentColor = DeskColors.OnMint)
                        ) {
                            Text("Complete Break (+$xp XP)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = onTogglePhaseTimer) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = DeskColors.Cyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Do Another Round", color = DeskColors.Cyan)
                        }
                    } else {
                        Button(
                            onClick = onTogglePhaseTimer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeskColors.Mint, contentColor = DeskColors.OnMint)
                        ) {
                            Icon(
                                imageVector = if (session.isPhaseTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (session.isPhaseTimerRunning) {
                                    "Pause Stretch (${formatMmSs(session.phaseRemainingSeconds)})"
                                } else if (session.phaseRemainingSeconds < session.phaseTotalSeconds) {
                                    "Resume Stretch (${formatMmSs(session.phaseRemainingSeconds)})"
                                } else {
                                    "Start ${session.phaseTotalSeconds}s Stretch Timer"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = onAdvancePhase) {
                            Text("Finished early · Complete Break (+$xp XP)", color = DeskColors.TextSecondary)
                        }
                    }
                }
                BreakPhase.COMPLETED -> {
                    Button(
                        onClick = { onFinishAndStartNext(true) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeskColors.Mint, contentColor = DeskColors.OnMint)
                    ) {
                        Text("Start Next 30m Sprint", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { onFinishAndStartNext(false) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Back to Dashboard", color = DeskColors.TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun PhaseStepBar(
    label: String,
    isCurrent: Boolean,
    isDone: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = when {
        isDone -> DeskColors.MintSoft
        isCurrent -> DeskColors.CyanSoft
        else -> DeskColors.CardSurface
    }
    val fg = when {
        isDone -> DeskColors.Mint
        isCurrent -> DeskColors.Cyan
        else -> DeskColors.TextMuted
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bg
    ) {
        Text(
            text = if (isDone) "✓ $label" else label,
            color = fg,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun ExerciseInstructionsList(exercise: MicroExercise) {
    exercise.steps.forEachIndexed { idx, step ->
        Row(
            modifier = Modifier.padding(bottom = 8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = "${idx + 1}.",
                color = DeskColors.Mint,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.width(20.dp)
            )
            Text(
                text = step,
                color = DeskColors.TextPrimary,
                fontSize = 13.sp
            )
        }
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Why: ${exercise.whyItWorks}",
        color = DeskColors.TextSecondary,
        fontSize = 12.sp
    )
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "${exercise.verifiedSource} · ${exercise.safetyNote}",
        color = DeskColors.TextMuted,
        fontSize = 11.sp
    )
}

@Composable
fun QuickExerciseDialog(
    exercise: MicroExercise,
    remainingSeconds: Int,
    isRunning: Boolean,
    isDone: Boolean,
    onToggleTimer: () -> Unit,
    onCompleteNow: () -> Unit,
    onDismiss: () -> Unit
) {
    val (_, accent) = categoryColors(exercise.category)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            accentBorder = accent.copy(alpha = 0.55f),
            backgroundColor = DeskColors.BgElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryBadge(exercise.category)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = DeskColors.TextSecondary)
                    }
                }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ExercisePhoto(
                        visual = exercise.visual,
                        contentDescription = exercise.title,
                        accentColor = accent,
                        cornerRadius = 18.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isDone) "DONE ✓" else formatMmSs(remainingSeconds),
                        color = if (isDone) DeskColors.Mint else accent,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = exercise.title,
                        color = DeskColors.TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ExerciseInstructionsList(exercise)
                Spacer(modifier = Modifier.height(12.dp))

                if (!isDone) {
                    Button(
                        onClick = onToggleTimer,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = DeskColors.OnMint)
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRunning) {
                                "Pause Timer"
                            } else if (remainingSeconds < exercise.durationSeconds) {
                                "Resume Timer"
                            } else {
                                "Start ${exercise.durationSeconds}s Timer"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                OutlinedButton(
                    onClick = onCompleteNow,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Mark Done (+15 XP)", color = DeskColors.Mint, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
