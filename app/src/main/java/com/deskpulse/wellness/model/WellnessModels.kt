package com.deskpulse.wellness.model

/**
 * Primary symptom and wellness focus areas experienced by IT professionals
 * who sit 9-10 hours daily.
 */
enum class SymptomCategory(
    val displayName: String,
    val shortLabel: String,
    val targetGoalNote: String
) {
    EYES(
        displayName = "Eye Strain & Blur",
        shortLabel = "Eyes",
        targetGoalNote = "20-20-20 gaze + conscious blinks"
    ),
    BACK(
        displayName = "Back & Spine Pain",
        shortLabel = "Back",
        targetGoalNote = "Thoracic & lumbar decompression"
    ),
    KNEES_LEGS(
        displayName = "Knee & Leg Stiffness",
        shortLabel = "Knees & Legs",
        targetGoalNote = "Calf venous pump & quad release"
    ),
    METABOLISM(
        displayName = "Fat & Metabolic Burn",
        shortLabel = "Metabolism",
        targetGoalNote = "Glucose clearance & LPL activation"
    ),
    NECK_WRISTS(
        displayName = "Tech Neck & Wrists",
        shortLabel = "Neck & Wrists",
        targetGoalNote = "Cervical & carpal relief"
    )
}

/**
 * Visual pose archetype rendered inside the stretch guide card and active break timer.
 */
enum class ExerciseVisual {
    EYE_GAZE,
    EYE_COOL_COMPRESS,
    EYE_PALMING,
    HYDRATE,
    SPINAL_TWIST,
    CHEST_OPENER,
    DESK_DECOMPRESS,
    KNEE_EXTENSION,
    CALF_PUMP,
    QUAD_STRETCH,
    SIT_TO_STAND,
    BRISK_WALK,
    CHIN_TUCK
}

/**
 * A realistic, desk-compatible micro-action grounded in verified medical guidance.
 */
data class MicroExercise(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: SymptomCategory,
    val durationSeconds: Int,
    val steps: List<String>,
    val whyItWorks: String,
    val verifiedSource: String,
    val safetyNote: String = "Move gently within a pain-free range. Stop immediately if you feel sharp, shooting, or joint-locking pain.",
    val visual: ExerciseVisual
)

/**
 * Steps inside a guided break session.
 */
enum class BreakPhase(val title: String, val subtitle: String) {
    EYE_RESET("Step 1 · Eye Reset", "Relax focusing muscles & restore tear film"),
    HYDRATE("Step 2 · Stand & Hydrate", "Reset posture & sip water steadily"),
    STRETCH("Step 3 · Targeted Relief", "Undo sitting tension in under 90 seconds"),
    COMPLETED("Break Complete!", "Metabolism & focus refreshed")
}

/**
 * Aggregated metrics stored per calendar day (YYYY-MM-DD).
 */
data class DailyStats(
    val dateKey: String,
    val breaksCompleted: Int = 0,
    val powerBreaksCompleted: Int = 0,
    val waterMl: Int = 0,
    val eyeResets: Int = 0,
    val backStretches: Int = 0,
    val legStretches: Int = 0,
    val metabolicBreaks: Int = 0,
    val activeBreakSeconds: Int = 0,
    val xpEarned: Int = 0,
    val eyeComfortRating: Int = 0,   // 1..5 optional daily check-in
    val backComfortRating: Int = 0,  // 1..5 optional daily check-in
    val legComfortRating: Int = 0    // 1..5 optional daily check-in
)

/**
 * Curated pleasant timer chimes synthesized cleanly without external audio files.
 */
enum class TimerTone(val title: String, val description: String) {
    ZEN_BOWL("Zen Singing Bowl", "Warm 432Hz meditative chime"),
    CRYSTAL_BELL("Crystal Bell", "Pure bright two-harmonic bell"),
    ASCENDING_CHIME("Ascending Chime", "Uplifting 3-note focus triad"),
    SOFT_WOODBLOCK("Soft Woodblock", "Crisp minimal office tap"),
    DOUBLE_PULSE("Gentle Double Pulse", "Calm two-beat desk nudge"),
    CALM_HARP("Calm Harp", "Soothing 4-note pentatonic ripple")
}

/**
 * User preferences tailored around a realistic IT workday.
 */
data class UserSettings(
    val workHoursPerDay: Int = 9,
    val sprintMinutes: Int = 30,
    val microBreakSeconds: Int = 120,
    val powerBreakMinutes: Int = 5,
    val powerBreakEveryN: Int = 3,
    val waterGoalMl: Int = 2400,
    val sipAmountMl: Int = 150,
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val eye20MinPingEnabled: Boolean = false,
    val themeStyleName: String = "BOTANICAL_DAYLIGHT",
    val timerToneName: String = TimerTone.ZEN_BOWL.name,
    val focusAreas: Set<SymptomCategory> = setOf(
        SymptomCategory.EYES,
        SymptomCategory.BACK,
        SymptomCategory.KNEES_LEGS,
        SymptomCategory.METABOLISM
    )
)

/**
 * Interactive workstation ergonomic checklist item.
 */
data class ErgonomicCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val source: String,
    val isChecked: Boolean = false
)

/**
 * Gamified badge to make healthy desk habits sticky and rewarding.
 */
data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressLabel: String
)

/**
 * Summary calculations used across Dashboard and Progress screens.
 */
data class DailyWellnessSummary(
    val wellnessScore: Int,
    val targetBreaks: Int,
    val recommendedSipMl: Int,
    val neatCaloriesBurned: Int,
    val glucoseProtectionPercent: Int,
    val levelNumber: Int,
    val levelTitle: String,
    val xpIntoCurrentLevel: Int,
    val xpNeededForNextLevel: Int
)

/**
 * Timer state for the work sprint & guided break engine.
 */
enum class TimerMode {
    IDLE,
    WORKING,
    MEETING_SNOOZE,
    ON_BREAK
}

