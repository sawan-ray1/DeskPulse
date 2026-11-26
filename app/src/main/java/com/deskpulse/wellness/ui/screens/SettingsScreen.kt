package com.deskpulse.wellness.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deskpulse.wellness.model.SymptomCategory
import com.deskpulse.wellness.model.TimerTone
import com.deskpulse.wellness.model.UserSettings
import com.deskpulse.wellness.ui.components.GlassCard
import com.deskpulse.wellness.ui.components.categoryColors
import com.deskpulse.wellness.ui.theme.AppThemeStyle
import com.deskpulse.wellness.ui.theme.BotanicalDaylightPalette
import com.deskpulse.wellness.ui.theme.DeskColors
import com.deskpulse.wellness.ui.theme.EspressoCopperPalette
import com.deskpulse.wellness.ui.theme.NordicMistPalette
import com.deskpulse.wellness.viewmodel.DeskPulseUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: DeskPulseUiState,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onToggleFocusArea: (SymptomCategory) -> Unit,
    onSelectAndPreviewTone: (TimerTone) -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val settings = state.settings
    val summary = state.summary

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
                    text = "Workday Rules",
                    color = DeskColors.TextPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tailored to your 9-10h IT schedule without breaking flow",
                    color = DeskColors.TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        // Appearance Theme Picker
        item {
            GlassCard {
                Text(
                    text = "Studio Theme",
                    color = DeskColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Choose the daylight or warm evening palette that feels best on your eyes",
                    color = DeskColors.TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeStyle.entries.forEach { style ->
                        val selected = settings.themeStyleName == style.name
                        val preview = when (style) {
                            AppThemeStyle.BOTANICAL_DAYLIGHT -> BotanicalDaylightPalette
                            AppThemeStyle.ESPRESSO_COPPER -> EspressoCopperPalette
                            AppThemeStyle.NORDIC_MIST -> NordicMistPalette
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onUpdateSettings { it.copy(themeStyleName = style.name) }
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) DeskColors.MintSoft else DeskColors.CardSurfaceBright
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(preview.bgDeep)
                                            .border(1.dp, DeskColors.CardBorder, CircleShape)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(preview.mint)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(preview.amber)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = style.label,
                                        color = if (selected) DeskColors.Mint else DeskColors.TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = style.subtitle,
                                        color = DeskColors.TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                if (selected) {
                                    Text(
                                        text = "Active",
                                        color = DeskColors.Mint,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Workday Math Summary
        item {
            GlassCard(accentBorder = DeskColors.Mint.copy(alpha = 0.35f)) {
                Text(
                    text = "Your Calculated Daily Blueprint",
                    color = DeskColors.Mint,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• ${settings.workHoursPerDay}h workday → ${summary.targetBreaks} microbreaks (${settings.sprintMinutes}m sprint)\n" +
                        "• Sip ~${summary.recommendedSipMl} ml water each break → ${settings.waterGoalMl} ml total\n" +
                        "• Every ${settings.powerBreakEveryN}rd break upgrades to a ${settings.powerBreakMinutes}-min Columbia metabolic walk",
                    color = DeskColors.TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }
        }

        // Timing & Hydration Selectors
        item {
            GlassCard {
                OptionChipSelector(
                    title = "Daily Sitting Hours",
                    options = listOf(8, 9, 10, 11),
                    selected = settings.workHoursPerDay,
                    format = { "${it}h" },
                    onSelect = { hrs -> onUpdateSettings { it.copy(workHoursPerDay = hrs) } }
                )
                Spacer(modifier = Modifier.height(14.dp))
                OptionChipSelector(
                    title = "Focus Sprint Length",
                    options = listOf(20, 25, 30, 45),
                    selected = settings.sprintMinutes,
                    format = { "${it}m" },
                    onSelect = { mins -> onUpdateSettings { it.copy(sprintMinutes = mins) } }
                )
                Spacer(modifier = Modifier.height(14.dp))
                OptionChipSelector(
                    title = "Daily Water Goal",
                    options = listOf(2000, 2400, 2800, 3200),
                    selected = settings.waterGoalMl,
                    format = { "${it} ml" },
                    onSelect = { ml -> onUpdateSettings { it.copy(waterGoalMl = ml) } }
                )
            }
        }

        // Pain Focus Areas
        item {
            GlassCard {
                Text(
                    text = "Prioritize Pain & Relief Areas",
                    color = DeskColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "DeskPulse rotates stretches specifically for what bothers you most.",
                    color = DeskColors.TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SymptomCategory.entries.forEach { cat ->
                        val selected = cat in settings.focusAreas
                        val (_, accent) = categoryColors(cat)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onToggleFocusArea(cat) },
                            shape = RoundedCornerShape(50),
                            color = if (selected) accent.copy(alpha = 0.22f) else DeskColors.CardSurfaceBright
                        ) {
                            Text(
                                text = if (selected) "✓ ${cat.shortLabel}" else cat.shortLabel,
                                color = if (selected) accent else DeskColors.TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Alerts & Reminders
        item {
            GlassCard {
                Text(
                    text = "Reminders & Feedback",
                    color = DeskColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                ToggleSettingRow(
                    title = "Break Push Notifications",
                    subtitle = "Nudge even when your phone is locked",
                    checked = settings.notificationsEnabled,
                    onCheckedChange = { enabled ->
                        if (enabled) onRequestNotificationPermission()
                        onUpdateSettings { it.copy(notificationsEnabled = enabled) }
                    }
                )
                ToggleSettingRow(
                    title = "20-Min Eye Blink Ping",
                    subtitle = "Subtle nudge at minute 20 during 30m+ sprints",
                    checked = settings.eye20MinPingEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(eye20MinPingEnabled = enabled) }
                    }
                )
                ToggleSettingRow(
                    title = "Gentle Chime",
                    subtitle = "Play soft audio cue when break starts/ends",
                    checked = settings.soundEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(soundEnabled = enabled) }
                    }
                )
                ToggleSettingRow(
                    title = "Haptic Vibration",
                    subtitle = "Tactile pulse for break transitions",
                    checked = settings.vibrationEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(vibrationEnabled = enabled) }
                    }
                )
            }
        }

        // Timer Tone Selector (6 synthesized tones with instant preview)
        item {
            GlassCard(accentBorder = DeskColors.Mint.copy(alpha = 0.35f)) {
                Text(
                    text = "Timer & Break Tone",
                    color = DeskColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Tap any tone to preview and set it for sprint & break chimes",
                    color = DeskColors.TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimerTone.entries.forEach { tone ->
                        val selected = settings.timerToneName == tone.name
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectAndPreviewTone(tone) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) DeskColors.MintSoft else DeskColors.CardSurfaceBright
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) DeskColors.Mint else DeskColors.BgElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Preview ${tone.title}",
                                        tint = if (selected) DeskColors.OnMint else DeskColors.TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tone.title,
                                        color = if (selected) DeskColors.Mint else DeskColors.TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = tone.description,
                                        color = DeskColors.TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = DeskColors.Mint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Verified Medical Sources Card
        item {
            GlassCard(accentBorder = DeskColors.Cyan.copy(alpha = 0.3f)) {
                Text(
                    text = "Verified Medical & Ergonomic Sources",
                    color = DeskColors.Cyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• American Academy of Ophthalmology (AAO): 20-20-20 rule, blink rate reset, closed-eye cool compress & artificial tears.\n" +
                        "• Columbia University (Dr. Keith Diaz): Breaking sitting every 30 min with light movement cuts post-meal blood sugar spikes by ~58%.\n" +
                        "• Mayo Clinic & NHS: Microbreaks every 30 min, lumbar twists, chest openers, seated knee extensions, calf pumps & 2-finger seat gap.\n" +
                        "• WHO & National Academies: Reduce <=1.5 MET sedentary blocks and pace steady fluid intake.",
                    color = DeskColors.TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun <T> OptionChipSelector(
    title: String,
    options: List<T>,
    selected: T,
    format: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column {
        Text(
            text = title,
            color = DeskColors.TextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(option) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) DeskColors.MintSoft else DeskColors.CardSurfaceBright
                ) {
                    Text(
                        text = format(option),
                        color = if (isSelected) DeskColors.Mint else DeskColors.TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(vertical = 10.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, color = DeskColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(text = subtitle, color = DeskColors.TextMuted, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeskColors.OnMint,
                checkedTrackColor = DeskColors.Mint
            )
        )
    }
}

