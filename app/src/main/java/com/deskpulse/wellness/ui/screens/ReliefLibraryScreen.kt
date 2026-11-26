package com.deskpulse.wellness.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deskpulse.wellness.model.MicroExercise
import com.deskpulse.wellness.model.SymptomCategory
import com.deskpulse.wellness.model.WellnessCatalog
import com.deskpulse.wellness.ui.components.CategoryBadge
import com.deskpulse.wellness.ui.components.ExercisePhoto
import com.deskpulse.wellness.ui.components.GlassCard
import com.deskpulse.wellness.ui.components.categoryColors
import com.deskpulse.wellness.ui.theme.DeskColors
import com.deskpulse.wellness.viewmodel.DeskPulseUiState

@Composable
fun ReliefLibraryScreen(
    state: DeskPulseUiState,
    onSelectCategory: (SymptomCategory?) -> Unit,
    onToggleErgoCheck: (String) -> Unit,
    onStartExercise: (MicroExercise) -> Unit
) {
    val filteredExercises = if (state.selectedCategoryFilter == null) {
        WellnessCatalog.allExercises
    } else {
        WellnessCatalog.allExercises.filter { it.category == state.selectedCategoryFilter }
    }

    val checkedErgoCount = state.ergonomicChecklist.count { it.isChecked }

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
                    text = "Relief & Ergonomics",
                    color = DeskColors.TextPrimary,
                    style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Desk-friendly fixes backed by AAO, Mayo Clinic, NHS & Columbia",
                    color = DeskColors.TextSecondary,
                    fontSize = 13.sp
                )
            }
        }

        // Interactive 5-Point Desk Setup Checklist
        item {
            GlassCard(accentBorder = DeskColors.Mint.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "5-Point Desk Audit",
                            color = DeskColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Fix root posture before pain starts",
                            color = DeskColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DeskColors.MintSoft
                    ) {
                        Text(
                            text = "$checkedErgoCount / ${state.ergonomicChecklist.size}",
                            color = DeskColors.Mint,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                state.ergonomicChecklist.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggleErgoCheck(item.id) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (item.isChecked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (item.isChecked) DeskColors.Mint else DeskColors.TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                color = if (item.isChecked) DeskColors.Mint else DeskColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${item.detail} (${item.source})",
                                color = DeskColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Category Filter Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipPill(
                    label = "All",
                    selected = state.selectedCategoryFilter == null,
                    accent = DeskColors.Mint,
                    onClick = { onSelectCategory(null) }
                )
                SymptomCategory.entries.forEach { cat ->
                    val (_, accent) = categoryColors(cat)
                    FilterChipPill(
                        label = cat.shortLabel,
                        selected = state.selectedCategoryFilter == cat,
                        accent = accent,
                        onClick = { onSelectCategory(cat) }
                    )
                }
            }
        }

        items(filteredExercises, key = { it.id }) { exercise ->
            val (_, accent) = categoryColors(exercise.category)
            GlassCard(accentBorder = accent.copy(alpha = 0.28f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExercisePhoto(
                        visual = exercise.visual,
                        contentDescription = exercise.title,
                        accentColor = accent,
                        cornerRadius = 14.dp,
                        modifier = Modifier
                            .width(104.dp)
                            .height(78.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryBadge(exercise.category)
                            Text(
                                text = "${exercise.durationSeconds}s",
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = exercise.title,
                            color = DeskColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = exercise.subtitle,
                            color = DeskColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                exercise.steps.forEachIndexed { idx, step ->
                    Text(
                        text = "${idx + 1}. $step",
                        color = DeskColors.TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Science: ${exercise.whyItWorks}",
                    color = DeskColors.TextMuted,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { onStartExercise(exercise) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent.copy(alpha = 0.16f),
                        contentColor = accent
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Start ${exercise.durationSeconds}s Guided Timer", fontWeight = FontWeight.Bold)
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) accent.copy(alpha = 0.22f) else DeskColors.CardSurface
    ) {
        Text(
            text = label,
            color = if (selected) accent else DeskColors.TextSecondary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

