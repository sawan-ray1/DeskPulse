package com.deskpulse.wellness.model

import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Evidence-based daily wellness math and smart break recommendation engine.
 */
object WellnessCalculator {

    private const val XP_PER_LEVEL = 200
    private const val NEAT_KCAL_PER_ACTIVE_MINUTE = 3.6

    /**
     * Computes realistic targets and live health impact metrics for an IT workday.
     */
    fun summarizeToday(stats: DailyStats, settings: UserSettings): DailyWellnessSummary {
        val workMinutes = (settings.workHoursPerDay * 60).coerceAtLeast(60)
        val targetBreaks = (workMinutes / settings.sprintMinutes.coerceAtLeast(15)).coerceIn(6, 24)

        val recommendedSipMl = (settings.waterGoalMl.toFloat() / targetBreaks.toFloat())
            .roundToInt()
            .coerceIn(100, 250)

        val breakRatio = min(1f, stats.breaksCompleted.toFloat() / targetBreaks.toFloat())
        val waterRatio = min(1f, stats.waterMl.toFloat() / settings.waterGoalMl.coerceAtLeast(500).toFloat())
        val eyeRatio = min(1f, stats.eyeResets.toFloat() / targetBreaks.toFloat())
        val stretchCount = stats.backStretches + stats.legStretches + stats.metabolicBreaks
        val stretchRatio = min(1f, stretchCount.toFloat() / targetBreaks.toFloat())

        val score = (
            (breakRatio * 35f) +
                (waterRatio * 25f) +
                (eyeRatio * 20f) +
                (stretchRatio * 20f)
            ).roundToInt().coerceIn(0, 100)

        val activeMinutes = stats.activeBreakSeconds / 60f
        val neatCalories = (activeMinutes * NEAT_KCAL_PER_ACTIVE_MINUTE).roundToInt()

        // Columbia University trial benchmark: regular 30-min breaks yield up to ~58% glucose spike reduction.
        val glucoseProtection = min(58, (breakRatio * 58f).roundToInt())

        val totalXp = stats.xpEarned.coerceAtLeast(0)
        val levelNumber = (totalXp / XP_PER_LEVEL) + 1
        val xpIntoLevel = totalXp % XP_PER_LEVEL

        return DailyWellnessSummary(
            wellnessScore = score,
            targetBreaks = targetBreaks,
            recommendedSipMl = recommendedSipMl,
            neatCaloriesBurned = neatCalories,
            glucoseProtectionPercent = glucoseProtection,
            levelNumber = levelNumber,
            levelTitle = levelTitleFor(levelNumber),
            xpIntoCurrentLevel = xpIntoLevel,
            xpNeededForNextLevel = XP_PER_LEVEL
        )
    }

    fun levelTitleFor(level: Int): String = when {
        level <= 1 -> "Desk Rookie"
        level == 2 -> "Posture Apprentice"
        level == 3 -> "Hydration Hacker"
        level == 4 -> "Flow Guardian"
        level == 5 -> "Ergonomic Ninja"
        else -> "Wellness Architect"
    }

    /**
     * Picks the best next stretch for a break based on the user's selected pain areas,
     * rotating across categories so knees, back, and metabolism all get relief.
     * Every Nth break (power break) prioritizes the Columbia 5-min metabolic walk.
     */
    fun pickNextStretch(
        completedBreaksToday: Int,
        settings: UserSettings,
        isPowerBreak: Boolean
    ): MicroExercise {
        if (isPowerBreak) {
            return WellnessCatalog.stretchExercises.first { it.id == "meta_power_walk" }
        }

        val activeCategories = settings.focusAreas
            .filter { it != SymptomCategory.EYES }
            .ifEmpty {
                listOf(
                    SymptomCategory.BACK,
                    SymptomCategory.KNEES_LEGS,
                    SymptomCategory.METABOLISM,
                    SymptomCategory.NECK_WRISTS
                )
            }

        val pool = WellnessCatalog.stretchExercises.filter {
            it.category in activeCategories && it.id != "meta_power_walk"
        }.ifEmpty { WellnessCatalog.stretchExercises.filter { it.id != "meta_power_walk" } }

        return pool[completedBreaksToday % pool.size]
    }

    /**
     * Rotates eye care steps so the user gets 20-20-20 most often, plus periodic
     * closed-eye cool water / palming reminders.
     */
    fun pickEyeReset(completedBreaksToday: Int): MicroExercise {
        return when {
            completedBreaksToday % 4 == 3 -> WellnessCatalog.eyeProtocol[1] // Closed-eye cool refresh
            completedBreaksToday % 4 == 1 -> WellnessCatalog.eyeProtocol[2] // Warm palm reset
            else -> WellnessCatalog.eyeProtocol[0] // 20-20-20 Gaze & Blink
        }
    }

    fun computeBadges(history: List<DailyStats>, currentStreak: Int, settings: UserSettings): List<AchievementBadge> {
        val totalBreaks = history.sumOf { it.breaksCompleted }
        val totalWaterLiters = history.sumOf { it.waterMl } / 1000f
        val today = history.lastOrNull()
        val hydratedToday = (today?.waterMl ?: 0) >= settings.waterGoalMl

        return listOf(
            AchievementBadge(
                id = "first_break",
                title = "Cycle Breaker",
                description = "Complete your very first 30-min microbreak",
                unlocked = totalBreaks >= 1,
                progressLabel = "${totalBreaks.coerceAtMost(1)}/1 break"
            ),
            AchievementBadge(
                id = "hydration_hero",
                title = "Hydration Hero",
                description = "Hit your full daily water target",
                unlocked = hydratedToday || history.any { it.waterMl >= settings.waterGoalMl },
                progressLabel = "${today?.waterMl ?: 0}/${settings.waterGoalMl} ml today"
            ),
            AchievementBadge(
                id = "glucose_shield",
                title = "Metabolic Shield",
                description = "Complete 6+ breaks in a single workday",
                unlocked = history.any { it.breaksCompleted >= 6 },
                progressLabel = "${today?.breaksCompleted ?: 0}/6 breaks"
            ),
            AchievementBadge(
                id = "streak_3",
                title = "3-Day Momentum",
                description = "Stay consistent for 3 consecutive workdays",
                unlocked = currentStreak >= 3,
                progressLabel = "${currentStreak.coerceAtMost(3)}/3 days"
            ),
            AchievementBadge(
                id = "streak_7",
                title = "Week of Wellness",
                description = "Maintain a 7-day IT wellness streak",
                unlocked = currentStreak >= 7,
                progressLabel = "${currentStreak.coerceAtMost(7)}/7 days"
            ),
            AchievementBadge(
                id = "liter_club",
                title = "20L Hydration Club",
                description = "Log 20 liters of water across your workdays",
                unlocked = totalWaterLiters >= 20f,
                progressLabel = String.format("%.1f / 20.0 L", totalWaterLiters.coerceAtMost(20f))
            )
        )
    }
}

