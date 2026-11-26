package com.deskpulse.wellness

import com.deskpulse.wellness.model.DailyStats
import com.deskpulse.wellness.model.SymptomCategory
import com.deskpulse.wellness.model.UserSettings
import com.deskpulse.wellness.model.WellnessCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WellnessCalculatorTest {

    @Test
    fun `9h workday with 30m sprints yields 18 breaks and ~133ml sip target`() {
        val settings = UserSettings(workHoursPerDay = 9, sprintMinutes = 30, waterGoalMl = 2400)
        val summary = WellnessCalculator.summarizeToday(DailyStats("2026-11-26"), settings)

        assertEquals(18, summary.targetBreaks)
        assertEquals(133, summary.recommendedSipMl)
        assertEquals(0, summary.wellnessScore)
    }

    @Test
    fun `full completion yields 100 wellness score and 58 percent glucose spike protection`() {
        val settings = UserSettings(workHoursPerDay = 8, sprintMinutes = 30, waterGoalMl = 2400)
        val stats = DailyStats(
            dateKey = "2026-11-26",
            breaksCompleted = 16,
            waterMl = 2400,
            eyeResets = 16,
            backStretches = 8,
            legStretches = 8,
            activeBreakSeconds = 1800,
            xpEarned = 420
        )
        val summary = WellnessCalculator.summarizeToday(stats, settings)

        assertEquals(100, summary.wellnessScore)
        assertEquals(58, summary.glucoseProtectionPercent)
        assertTrue(summary.neatCaloriesBurned > 90)
        assertEquals(3, summary.levelNumber)
    }

    @Test
    fun `power break selects 5-min metabolic walk`() {
        val settings = UserSettings()
        val power = WellnessCalculator.pickNextStretch(
            completedBreaksToday = 2,
            settings = settings,
            isPowerBreak = true
        )
        assertEquals("meta_power_walk", power.id)
        assertEquals(300, power.durationSeconds)
    }

    @Test
    fun `rotates stretches across user focus areas`() {
        val settings = UserSettings(
            focusAreas = setOf(SymptomCategory.BACK, SymptomCategory.KNEES_LEGS)
        )
        val pickedIds = (0..5).map { idx ->
            WellnessCalculator.pickNextStretch(idx, settings, isPowerBreak = false).category
        }.toSet()

        assertTrue(SymptomCategory.BACK in pickedIds)
        assertTrue(SymptomCategory.KNEES_LEGS in pickedIds)
    }
}

