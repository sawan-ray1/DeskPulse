package com.deskpulse.wellness.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class AppThemeStyle(val label: String, val subtitle: String) {
    BOTANICAL_DAYLIGHT("Botanical Linen", "Warm cream, sage & terracotta"),
    ESPRESSO_COPPER("Espresso Copper", "Warm dark roast & copper gold"),
    NORDIC_MIST("Nordic Mist", "Crisp cloud, slate-blue & plum")
}

data class DeskPalette(
    val isDark: Boolean,
    val bgDeep: Color,
    val bgElevated: Color,
    val cardSurface: Color,
    val cardSurfaceBright: Color,
    val cardBorder: Color,
    val mint: Color,          // Primary brand accent (Sage / Copper / Spruce)
    val mintSoft: Color,
    val onMint: Color,
    val cyan: Color,          // Hydration & Eye accent
    val cyanSoft: Color,
    val onCyan: Color,
    val amber: Color,         // Streak / Metabolic / Snooze accent
    val amberSoft: Color,
    val coral: Color,         // Neck / Urgent accent
    val coralSoft: Color,
    val violet: Color,        // Knees & Legs accent
    val violetSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val heroTintTop: Color,
    val heroTintBottom: Color
)

val BotanicalDaylightPalette = DeskPalette(
    isDark = false,
    bgDeep = Color(0xFFF6F2EA),          // Warm alabaster linen
    bgElevated = Color(0xFFFFFFFF),      // Crisp porcelain
    cardSurface = Color(0xFFFFFDFA),     // Soft ivory card
    cardSurfaceBright = Color(0xFFEFE9DD),
    cardBorder = Color(0xFFE4DCCD),
    mint = Color(0xFF1B6B50),            // Botanical forest sage
    mintSoft = Color(0x1F1B6B50),
    onMint = Color(0xFFFFFFFF),
    cyan = Color(0xFF196E8D),            // Deep ocean cerulean
    cyanSoft = Color(0x1F196E8D),
    onCyan = Color(0xFFFFFFFF),
    amber = Color(0xFFD06338),           // Warm terracotta
    amberSoft = Color(0x1FD06338),
    coral = Color(0xFFC24656),           // Rose clay
    coralSoft = Color(0x1FC24656),
    violet = Color(0xFF6B53B6),          // Soft plum iris
    violetSoft = Color(0x1F6B53B6),
    textPrimary = Color(0xFF1D2420),     // Espresso charcoal ink
    textSecondary = Color(0xFF56615B),
    textMuted = Color(0xFF88928C),
    heroTintTop = Color(0xFFFDFBF6),
    heroTintBottom = Color(0xFFF0EAE0)
)

val EspressoCopperPalette = DeskPalette(
    isDark = true,
    bgDeep = Color(0xFF14110F),          // Deep warm espresso (NOT blue-slate!)
    bgElevated = Color(0xFF1E1916),
    cardSurface = Color(0xFF211C18),
    cardSurfaceBright = Color(0xFF2C2520),
    cardBorder = Color(0xFF3A3029),
    mint = Color(0xFFE2935A),            // Burnished copper gold
    mintSoft = Color(0x26E2935A),
    onMint = Color(0xFF1C120B),
    cyan = Color(0xFF5FB8A6),            // Eucalyptus jade
    cyanSoft = Color(0x245FB8A6),
    onCyan = Color(0xFF0A211C),
    amber = Color(0xFFF0B45A),           // Warm honey amber
    amberSoft = Color(0x24F0B45A),
    coral = Color(0xFFE57373),           // Terracotta rose
    coralSoft = Color(0x24E57373),
    violet = Color(0xFFB59AE8),          // Soft lavender
    violetSoft = Color(0x24B59AE8),
    textPrimary = Color(0xFFF5EFEA),
    textSecondary = Color(0xFFBBAE9F),
    textMuted = Color(0xFF877A6E),
    heroTintTop = Color(0xFF1A1512),
    heroTintBottom = Color(0xFF261E19)
)

val NordicMistPalette = DeskPalette(
    isDark = false,
    bgDeep = Color(0xFFEEF2F6),          // Soft misty sky
    bgElevated = Color(0xFFFFFFFF),
    cardSurface = Color(0xFFFAFBFD),
    cardSurfaceBright = Color(0xFFE3EAF2),
    cardBorder = Color(0xFFD3DCE8),
    mint = Color(0xFF2B59C3),            // Cobalt wellness blue
    mintSoft = Color(0x1D2B59C3),
    onMint = Color(0xFFFFFFFF),
    cyan = Color(0xFF0E7C7B),            // Nordic teal
    cyanSoft = Color(0x1D0E7C7B),
    onCyan = Color(0xFFFFFFFF),
    amber = Color(0xFFD97706),           // Sunlit amber
    amberSoft = Color(0x1FD97706),
    coral = Color(0xFFD1495B),           // Coral berry
    coralSoft = Color(0x1FD1495B),
    violet = Color(0xFF7B4AE2),          // Iris purple
    violetSoft = Color(0x1D7B4AE2),
    textPrimary = Color(0xFF16202E),
    textSecondary = Color(0xFF4F5D73),
    textMuted = Color(0xFF8492A6),
    heroTintTop = Color(0xFFF8FAFC),
    heroTintBottom = Color(0xFFE6EDF5)
)

private val LocalDeskPalette = staticCompositionLocalOf { BotanicalDaylightPalette }

object DeskColors {
    val current: DeskPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalDeskPalette.current

    val BgDeep: Color @Composable @ReadOnlyComposable get() = current.bgDeep
    val BgElevated: Color @Composable @ReadOnlyComposable get() = current.bgElevated
    val CardSurface: Color @Composable @ReadOnlyComposable get() = current.cardSurface
    val CardSurfaceBright: Color @Composable @ReadOnlyComposable get() = current.cardSurfaceBright
    val CardBorder: Color @Composable @ReadOnlyComposable get() = current.cardBorder
    val Mint: Color @Composable @ReadOnlyComposable get() = current.mint
    val MintSoft: Color @Composable @ReadOnlyComposable get() = current.mintSoft
    val OnMint: Color @Composable @ReadOnlyComposable get() = current.onMint
    val Cyan: Color @Composable @ReadOnlyComposable get() = current.cyan
    val CyanSoft: Color @Composable @ReadOnlyComposable get() = current.cyanSoft
    val OnCyan: Color @Composable @ReadOnlyComposable get() = current.onCyan
    val Amber: Color @Composable @ReadOnlyComposable get() = current.amber
    val AmberSoft: Color @Composable @ReadOnlyComposable get() = current.amberSoft
    val Coral: Color @Composable @ReadOnlyComposable get() = current.coral
    val CoralSoft: Color @Composable @ReadOnlyComposable get() = current.coralSoft
    val Violet: Color @Composable @ReadOnlyComposable get() = current.violet
    val VioletSoft: Color @Composable @ReadOnlyComposable get() = current.violetSoft
    val TextPrimary: Color @Composable @ReadOnlyComposable get() = current.textPrimary
    val TextSecondary: Color @Composable @ReadOnlyComposable get() = current.textSecondary
    val TextMuted: Color @Composable @ReadOnlyComposable get() = current.textMuted
    val HeroTintTop: Color @Composable @ReadOnlyComposable get() = current.heroTintTop
    val HeroTintBottom: Color @Composable @ReadOnlyComposable get() = current.heroTintBottom
    val IsDark: Boolean @Composable @ReadOnlyComposable get() = current.isDark
}

private val DeskPulseTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 29.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun DeskPulseTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.BOTANICAL_DAYLIGHT,
    content: @Composable () -> Unit
) {
    val palette = when (themeStyle) {
        AppThemeStyle.BOTANICAL_DAYLIGHT -> BotanicalDaylightPalette
        AppThemeStyle.ESPRESSO_COPPER -> EspressoCopperPalette
        AppThemeStyle.NORDIC_MIST -> NordicMistPalette
    }

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.mint,
            onPrimary = palette.onMint,
            secondary = palette.cyan,
            onSecondary = palette.onCyan,
            tertiary = palette.amber,
            background = palette.bgDeep,
            onBackground = palette.textPrimary,
            surface = palette.cardSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardSurfaceBright,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder
        )
    } else {
        lightColorScheme(
            primary = palette.mint,
            onPrimary = palette.onMint,
            secondary = palette.cyan,
            onSecondary = palette.onCyan,
            tertiary = palette.amber,
            background = palette.bgDeep,
            onBackground = palette.textPrimary,
            surface = palette.cardSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.cardSurfaceBright,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder
        )
    }

    CompositionLocalProvider(LocalDeskPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DeskPulseTypography,
            content = content
        )
    }
}
