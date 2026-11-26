package com.deskpulse.wellness.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deskpulse.wellness.R
import com.deskpulse.wellness.model.ExerciseVisual
import com.deskpulse.wellness.model.SymptomCategory
import com.deskpulse.wellness.ui.theme.DeskColors

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentBorder: Color = DeskColors.CardBorder,
    backgroundColor: Color = DeskColors.CardSurface,
    cornerRadius: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor,
        shadowElevation = if (DeskColors.IsDark) 0.dp else 3.dp,
        border = BorderStroke(1.dp, accentBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            content = content
        )
    }
}

@Composable
fun CategoryBadge(category: SymptomCategory, modifier: Modifier = Modifier) {
    val (bg, fg) = categoryColors(category)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = category.shortLabel,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun categoryColors(category: SymptomCategory): Pair<Color, Color> = when (category) {
    SymptomCategory.EYES -> DeskColors.CyanSoft to DeskColors.Cyan
    SymptomCategory.BACK -> DeskColors.MintSoft to DeskColors.Mint
    SymptomCategory.KNEES_LEGS -> DeskColors.VioletSoft to DeskColors.Violet
    SymptomCategory.METABOLISM -> DeskColors.AmberSoft to DeskColors.Amber
    SymptomCategory.NECK_WRISTS -> DeskColors.CoralSoft to DeskColors.Coral
}

@Composable
fun GlowingProgressRing(
    progress: Float,
    primaryColor: Color,
    secondaryColor: Color,
    size: Dp = 220.dp,
    strokeWidth: Dp = 14.dp,
    isPulsing: Boolean = false,
    centerContent: @Composable BoxScope.() -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "ringProgress"
    )
    val glowAlpha = if (isPulsing) 0.22f else 0.14f

    val trackRingColor = DeskColors.CardBorder.copy(alpha = 0.65f)
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 10.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = glowAlpha), Color.Transparent),
                    radius = this.size.minDimension * 0.52f
                )
            )

            drawArc(
                color = trackRingColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            if (animatedProgress > 0.005f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryColor, secondaryColor, primaryColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

@DrawableRes
fun exerciseDrawableRes(visual: ExerciseVisual): Int = when (visual) {
    ExerciseVisual.EYE_GAZE -> R.drawable.ex_eye_gaze
    ExerciseVisual.EYE_COOL_COMPRESS -> R.drawable.ex_eye_compress
    ExerciseVisual.EYE_PALMING -> R.drawable.ex_eye_compress
    ExerciseVisual.HYDRATE -> R.drawable.ex_hydrate
    ExerciseVisual.SPINAL_TWIST -> R.drawable.ex_spinal_twist
    ExerciseVisual.CHEST_OPENER -> R.drawable.ex_chest_opener
    ExerciseVisual.DESK_DECOMPRESS -> R.drawable.ex_desk_decompress
    ExerciseVisual.KNEE_EXTENSION -> R.drawable.ex_knee_extension
    ExerciseVisual.CALF_PUMP -> R.drawable.ex_calf_pump
    ExerciseVisual.QUAD_STRETCH -> R.drawable.ex_quad_stretch
    ExerciseVisual.SIT_TO_STAND -> R.drawable.ex_sit_to_stand
    ExerciseVisual.BRISK_WALK -> R.drawable.ex_brisk_walk
    ExerciseVisual.CHIN_TUCK -> R.drawable.ex_eye_gaze
}

/**
 * Displays a crisp, real-person photograph for the exercise with zero animation.
 */
@Composable
fun ExercisePhoto(
    visual: ExerciseVisual,
    contentDescription: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = DeskColors.BgElevated,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
    ) {
        Image(
            painter = painterResource(id = exerciseDrawableRes(visual)),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

fun formatMmSs(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format("%02d:%02d", mins, secs)
}
