package com.deskpulse.wellness.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.deskpulse.wellness.audio.TonePlayer
import com.deskpulse.wellness.data.WellnessRepository
import com.deskpulse.wellness.model.AchievementBadge
import com.deskpulse.wellness.model.BreakPhase
import com.deskpulse.wellness.model.DailyStats
import com.deskpulse.wellness.model.DailyWellnessSummary
import com.deskpulse.wellness.model.ErgonomicCheckItem
import com.deskpulse.wellness.model.MicroExercise
import com.deskpulse.wellness.model.SymptomCategory
import com.deskpulse.wellness.model.TimerMode
import com.deskpulse.wellness.model.TimerTone
import com.deskpulse.wellness.model.UserSettings
import com.deskpulse.wellness.model.WellnessCalculator
import com.deskpulse.wellness.model.WellnessCatalog
import com.deskpulse.wellness.notification.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ActiveBreakSession(
    val isPowerBreak: Boolean,
    val phase: BreakPhase,
    val eyeExercise: MicroExercise,
    val stretchExercise: MicroExercise,
    val phaseRemainingSeconds: Int,
    val phaseTotalSeconds: Int,
    val isPhaseTimerRunning: Boolean = false,
    val isPhaseTimerDone: Boolean = false,
    val waterSipLogged: Boolean = false,
    val totalActiveSeconds: Int = 0
)

data class DeskPulseUiState(
    val settings: UserSettings = UserSettings(),
    val todayStats: DailyStats = DailyStats(dateKey = ""),
    val weeklyStats: List<DailyStats> = emptyList(),
    val summary: DailyWellnessSummary = WellnessCalculator.summarizeToday(DailyStats(""), UserSettings()),
    val currentStreak: Int = 0,
    val badges: List<AchievementBadge> = emptyList(),
    val ergonomicChecklist: List<ErgonomicCheckItem> = emptyList(),
    val timerMode: TimerMode = TimerMode.IDLE,
    val remainingSeconds: Int = 30 * 60,
    val totalSprintSeconds: Int = 30 * 60,
    val eyePingAlertVisible: Boolean = false,
    val activeBreak: ActiveBreakSession? = null,
    val quickExercise: MicroExercise? = null,
    val quickExerciseRemainingSeconds: Int = 0,
    val quickExerciseRunning: Boolean = false,
    val quickExerciseDone: Boolean = false,
    val selectedCategoryFilter: SymptomCategory? = null
)

class DeskPulseViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = WellnessRepository(application)
    private val _uiState = MutableStateFlow(DeskPulseUiState())
    val uiState: StateFlow<DeskPulseUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var quickExerciseJob: Job? = null

    init {
        NotificationHelper.ensureChannel(application)
        refreshAllState()
    }

    fun refreshAllState() {
        val settings = repo.loadSettings()
        val today = repo.loadTodayStats()
        val weekly = repo.getLast7Days()
        val streak = repo.computeCurrentStreak()
        val allStats = repo.loadAllStats().values.toList().ifEmpty { listOf(today) }
        val summary = WellnessCalculator.summarizeToday(today, settings)
        val badges = WellnessCalculator.computeBadges(allStats, streak, settings)
        val ergo = repo.loadErgonomicChecklist()

        val sprintSeconds = settings.sprintMinutes * 60
        _uiState.update { state ->
            val keepCurrentCountdown = state.timerMode != TimerMode.IDLE
            state.copy(
                settings = settings,
                todayStats = today,
                weeklyStats = weekly,
                summary = summary,
                currentStreak = streak,
                badges = badges,
                ergonomicChecklist = ergo,
                remainingSeconds = if (keepCurrentCountdown) state.remainingSeconds else sprintSeconds,
                totalSprintSeconds = if (keepCurrentCountdown) state.totalSprintSeconds else sprintSeconds
            )
        }
    }

    fun startWorkSprint() {
        val settings = _uiState.value.settings
        val sprintSec = settings.sprintMinutes * 60
        startCountdown(mode = TimerMode.WORKING, seconds = sprintSec, total = sprintSec)
    }

    fun pauseOrResumeSprint() {
        val state = _uiState.value
        when (state.timerMode) {
            TimerMode.WORKING, TimerMode.MEETING_SNOOZE -> {
                timerJob?.cancel()
                NotificationHelper.cancelScheduledReminder(getApplication())
                repo.clearTimerTarget()
                _uiState.update { it.copy(timerMode = TimerMode.IDLE) }
            }
            TimerMode.IDLE -> {
                val resumeSec = if (state.remainingSeconds > 0) state.remainingSeconds else state.totalSprintSeconds
                startCountdown(TimerMode.WORKING, resumeSec, state.totalSprintSeconds)
            }
            TimerMode.ON_BREAK -> Unit
        }
    }

    fun snoozeForMeeting(minutes: Int = 15) {
        val snoozeSec = minutes * 60
        startCountdown(mode = TimerMode.MEETING_SNOOZE, seconds = snoozeSec, total = snoozeSec)
    }

    private fun startCountdown(mode: TimerMode, seconds: Int, total: Int) {
        timerJob?.cancel()
        val triggerEpoch = System.currentTimeMillis() + (seconds * 1000L)
        if (_uiState.value.settings.notificationsEnabled) {
            val isPower = isNextBreakPower()
            val title = if (isPower) {
                "DeskPulse · 5-Min Metabolic Power Reset"
            } else {
                "DeskPulse · Time for a 2-Min Break"
            }
            val body = "Look 20ft away for 20s, sip ${_uiState.value.summary.recommendedSipMl}ml water, and relieve your back & knees."
            NotificationHelper.scheduleBreakReminder(getApplication(), triggerEpoch, title, body)
            repo.saveTimerTargetEpochMs(triggerEpoch, true)
        }

        _uiState.update {
            it.copy(
                timerMode = mode,
                remainingSeconds = seconds,
                totalSprintSeconds = total,
                eyePingAlertVisible = false
            )
        }

        timerJob = viewModelScope.launch {
            while (_uiState.value.remainingSeconds > 0 &&
                (_uiState.value.timerMode == TimerMode.WORKING || _uiState.value.timerMode == TimerMode.MEETING_SNOOZE)
            ) {
                delay(1000L)
                val current = _uiState.value
                val next = (current.remainingSeconds - 1).coerceAtLeast(0)
                val elapsed = current.totalSprintSeconds - next
                val show20MinEyePing = current.settings.eye20MinPingEnabled &&
                    current.settings.sprintMinutes > 20 &&
                    elapsed == 20 * 60

                if (show20MinEyePing) {
                    triggerGentleFeedback(shortPulse = true)
                }

                _uiState.update {
                    it.copy(
                        remainingSeconds = next,
                        eyePingAlertVisible = it.eyePingAlertVisible || show20MinEyePing
                    )
                }

                if (next == 0) {
                    onSprintFinished()
                }
            }
        }
    }

    private fun onSprintFinished() {
        triggerGentleFeedback(shortPulse = false)
        startGuidedBreak(forcePower = false)
    }

    fun dismissEyePing() {
        val today = repo.loadTodayStats()
        val updated = today.copy(
            eyeResets = today.eyeResets + 1,
            xpEarned = today.xpEarned + 5
        )
        repo.saveDayStats(updated)
        _uiState.update { it.copy(eyePingAlertVisible = false) }
        refreshAllState()
    }

    private fun isNextBreakPower(): Boolean {
        val state = _uiState.value
        val n = state.settings.powerBreakEveryN.coerceAtLeast(2)
        return (state.todayStats.breaksCompleted + 1) % n == 0
    }

    fun startGuidedBreak(forcePower: Boolean = false) {
        timerJob?.cancel()
        NotificationHelper.cancelScheduledReminder(getApplication())
        repo.clearTimerTarget()

        val state = _uiState.value
        val isPower = forcePower || isNextBreakPower()
        val eyeEx = WellnessCalculator.pickEyeReset(state.todayStats.breaksCompleted)
        val stretchEx = WellnessCalculator.pickNextStretch(
            completedBreaksToday = state.todayStats.breaksCompleted,
            settings = state.settings,
            isPowerBreak = isPower
        )

        val eyeSec = eyeEx.durationSeconds
        _uiState.update {
            it.copy(
                timerMode = TimerMode.ON_BREAK,
                eyePingAlertVisible = false,
                activeBreak = ActiveBreakSession(
                    isPowerBreak = isPower,
                    phase = BreakPhase.EYE_RESET,
                    eyeExercise = eyeEx,
                    stretchExercise = stretchEx,
                    phaseRemainingSeconds = eyeSec,
                    phaseTotalSeconds = eyeSec,
                    isPhaseTimerRunning = false,
                    isPhaseTimerDone = false
                )
            )
        }
    }

    fun toggleBreakPhaseTimer() {
        val session = _uiState.value.activeBreak ?: return
        if (session.phase == BreakPhase.HYDRATE || session.phase == BreakPhase.COMPLETED) return

        if (session.isPhaseTimerRunning) {
            timerJob?.cancel()
            _uiState.update {
                it.copy(activeBreak = session.copy(isPhaseTimerRunning = false))
            }
        } else {
            val resetRemaining = if (session.isPhaseTimerDone || session.phaseRemainingSeconds <= 0) {
                session.phaseTotalSeconds
            } else {
                session.phaseRemainingSeconds
            }
            _uiState.update {
                it.copy(
                    activeBreak = session.copy(
                        phaseRemainingSeconds = resetRemaining,
                        isPhaseTimerRunning = true,
                        isPhaseTimerDone = false
                    )
                )
            }
            runBreakTimerLoop()
        }
    }

    fun swapBreakStretch() {
        val session = _uiState.value.activeBreak ?: return
        if (session.isPhaseTimerRunning) return
        val pool = WellnessCatalog.stretchExercises
        val currentIdx = pool.indexOfFirst { it.id == session.stretchExercise.id }
        val nextStretch = pool[(currentIdx + 1) % pool.size]
        val nextSec = if (session.isPowerBreak && nextStretch.id == "meta_power_walk") {
            (_uiState.value.settings.powerBreakMinutes * 60 - 45).coerceAtLeast(120)
        } else {
            nextStretch.durationSeconds.coerceAtLeast(35)
        }
        _uiState.update {
            it.copy(
                activeBreak = session.copy(
                    stretchExercise = nextStretch,
                    phaseRemainingSeconds = if (session.phase == BreakPhase.STRETCH) nextSec else session.phaseRemainingSeconds,
                    phaseTotalSeconds = if (session.phase == BreakPhase.STRETCH) nextSec else session.phaseTotalSeconds,
                    isPhaseTimerDone = false
                )
            )
        }
    }

    private fun runBreakTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _uiState.value.activeBreak ?: break
                if (!session.isPhaseTimerRunning || session.phase == BreakPhase.COMPLETED) break

                val nextRem = (session.phaseRemainingSeconds - 1).coerceAtLeast(0)
                val nextTotalActive = session.totalActiveSeconds + 1
                val finishedNow = nextRem == 0
                if (finishedNow) {
                    triggerGentleFeedback(shortPulse = false)
                }

                _uiState.update {
                    it.copy(
                        activeBreak = session.copy(
                            phaseRemainingSeconds = nextRem,
                            totalActiveSeconds = nextTotalActive,
                            isPhaseTimerRunning = !finishedNow,
                            isPhaseTimerDone = finishedNow
                        )
                    )
                }

                if (finishedNow) break
            }
        }
    }

    fun advanceBreakPhase(autoTriggered: Boolean = false) {
        timerJob?.cancel()
        val session = _uiState.value.activeBreak ?: return
        val settings = _uiState.value.settings
        when (session.phase) {
            BreakPhase.EYE_RESET -> {
                if (autoTriggered) triggerGentleFeedback(shortPulse = true)
                _uiState.update {
                    it.copy(
                        activeBreak = session.copy(
                            phase = BreakPhase.HYDRATE,
                            phaseRemainingSeconds = 0,
                            phaseTotalSeconds = 0,
                            isPhaseTimerRunning = false,
                            isPhaseTimerDone = false
                        )
                    )
                }
            }
            BreakPhase.HYDRATE -> {
                if (autoTriggered) triggerGentleFeedback(shortPulse = true)
                val stretchSec = if (session.isPowerBreak && session.stretchExercise.id == "meta_power_walk") {
                    (settings.powerBreakMinutes * 60 - 45).coerceAtLeast(120)
                } else {
                    session.stretchExercise.durationSeconds.coerceAtLeast(35)
                }
                _uiState.update {
                    it.copy(
                        activeBreak = session.copy(
                            phase = BreakPhase.STRETCH,
                            phaseRemainingSeconds = stretchSec,
                            phaseTotalSeconds = stretchSec,
                            isPhaseTimerRunning = false,
                            isPhaseTimerDone = false
                        )
                    )
                }
            }
            BreakPhase.STRETCH -> {
                completeGuidedBreak()
            }
            BreakPhase.COMPLETED -> Unit
        }
    }

    fun logWaterInBreak() {
        val session = _uiState.value.activeBreak ?: return
        if (!session.waterSipLogged) {
            logWater(_uiState.value.summary.recommendedSipMl)
            _uiState.update {
                it.copy(activeBreak = session.copy(waterSipLogged = true))
            }
        }
        advanceBreakPhase(autoTriggered = false)
    }

    fun completeGuidedBreak() {
        timerJob?.cancel()
        val session = _uiState.value.activeBreak ?: return
        triggerGentleFeedback(shortPulse = false)

        val today = repo.loadTodayStats()
        val stretchCat = session.stretchExercise.category
        val xpBonus = if (session.isPowerBreak) 45 else 25
        val waterBonus = if (!session.waterSipLogged) 0 else 0 // already counted when tapped

        val updated = today.copy(
            breaksCompleted = today.breaksCompleted + 1,
            powerBreaksCompleted = today.powerBreaksCompleted + if (session.isPowerBreak) 1 else 0,
            eyeResets = today.eyeResets + 1,
            backStretches = today.backStretches + if (stretchCat == SymptomCategory.BACK || stretchCat == SymptomCategory.NECK_WRISTS) 1 else 0,
            legStretches = today.legStretches + if (stretchCat == SymptomCategory.KNEES_LEGS) 1 else 0,
            metabolicBreaks = today.metabolicBreaks + if (stretchCat == SymptomCategory.METABOLISM) 1 else 0,
            activeBreakSeconds = today.activeBreakSeconds + session.totalActiveSeconds.coerceAtLeast(60),
            xpEarned = today.xpEarned + xpBonus + waterBonus
        )
        repo.saveDayStats(updated)

        _uiState.update {
            it.copy(
                activeBreak = session.copy(
                    phase = BreakPhase.COMPLETED,
                    phaseRemainingSeconds = 0
                )
            )
        }
        refreshAllState()
    }

    fun finishBreakAndStartNextSprint(autoStartNext: Boolean) {
        timerJob?.cancel()
        val sprintSec = _uiState.value.settings.sprintMinutes * 60
        _uiState.update {
            it.copy(
                activeBreak = null,
                timerMode = TimerMode.IDLE,
                remainingSeconds = sprintSec,
                totalSprintSeconds = sprintSec
            )
        }
        if (autoStartNext) {
            startWorkSprint()
        }
    }

    fun cancelActiveBreak() {
        timerJob?.cancel()
        val sprintSec = _uiState.value.settings.sprintMinutes * 60
        _uiState.update {
            it.copy(
                activeBreak = null,
                timerMode = TimerMode.IDLE,
                remainingSeconds = sprintSec,
                totalSprintSeconds = sprintSec
            )
        }
    }

    fun logWater(amountMl: Int) {
        val today = repo.loadTodayStats()
        val updated = today.copy(
            waterMl = (today.waterMl + amountMl).coerceAtLeast(0),
            xpEarned = today.xpEarned + 5
        )
        repo.saveDayStats(updated)
        triggerGentleFeedback(shortPulse = true)
        refreshAllState()
    }

    fun startQuickExercise(exercise: MicroExercise) {
        quickExerciseJob?.cancel()
        _uiState.update {
            it.copy(
                quickExercise = exercise,
                quickExerciseRemainingSeconds = exercise.durationSeconds,
                quickExerciseRunning = false,
                quickExerciseDone = false
            )
        }
    }

    fun toggleQuickExerciseTimer() {
        val state = _uiState.value
        val exercise = state.quickExercise ?: return
        if (state.quickExerciseRunning) {
            quickExerciseJob?.cancel()
            _uiState.update { it.copy(quickExerciseRunning = false) }
        } else {
            val startSec = if (state.quickExerciseDone || state.quickExerciseRemainingSeconds <= 0) {
                exercise.durationSeconds
            } else {
                state.quickExerciseRemainingSeconds
            }
            _uiState.update {
                it.copy(
                    quickExerciseRemainingSeconds = startSec,
                    quickExerciseRunning = true,
                    quickExerciseDone = false
                )
            }
            quickExerciseJob?.cancel()
            quickExerciseJob = viewModelScope.launch {
                while (_uiState.value.quickExercise != null &&
                    _uiState.value.quickExerciseRunning &&
                    _uiState.value.quickExerciseRemainingSeconds > 0
                ) {
                    delay(1000L)
                    val next = (_uiState.value.quickExerciseRemainingSeconds - 1).coerceAtLeast(0)
                    val finished = next == 0
                    if (finished) {
                        triggerGentleFeedback(shortPulse = false)
                    }
                    _uiState.update {
                        it.copy(
                            quickExerciseRemainingSeconds = next,
                            quickExerciseRunning = !finished,
                            quickExerciseDone = finished
                        )
                    }
                }
            }
        }
    }

    fun completeQuickExercise() {
        quickExerciseJob?.cancel()
        val ex = _uiState.value.quickExercise ?: return
        val today = repo.loadTodayStats()
        val updated = today.copy(
            eyeResets = today.eyeResets + if (ex.category == SymptomCategory.EYES) 1 else 0,
            backStretches = today.backStretches + if (ex.category == SymptomCategory.BACK || ex.category == SymptomCategory.NECK_WRISTS) 1 else 0,
            legStretches = today.legStretches + if (ex.category == SymptomCategory.KNEES_LEGS) 1 else 0,
            metabolicBreaks = today.metabolicBreaks + if (ex.category == SymptomCategory.METABOLISM) 1 else 0,
            activeBreakSeconds = today.activeBreakSeconds + ex.durationSeconds,
            xpEarned = today.xpEarned + 15
        )
        repo.saveDayStats(updated)
        triggerGentleFeedback(shortPulse = false)
        _uiState.update {
            it.copy(
                quickExercise = null,
                quickExerciseRemainingSeconds = 0,
                quickExerciseRunning = false,
                quickExerciseDone = false
            )
        }
        refreshAllState()
    }

    fun dismissQuickExercise() {
        quickExerciseJob?.cancel()
        _uiState.update {
            it.copy(
                quickExercise = null,
                quickExerciseRemainingSeconds = 0,
                quickExerciseRunning = false,
                quickExerciseDone = false
            )
        }
    }

    fun setCategoryFilter(category: SymptomCategory?) {
        _uiState.update { it.copy(selectedCategoryFilter = category) }
    }

    fun toggleErgonomicItem(id: String) {
        val updated = _uiState.value.ergonomicChecklist.map {
            if (it.id == id) it.copy(isChecked = !it.isChecked) else it
        }
        repo.saveErgonomicChecklist(updated)
        _uiState.update { it.copy(ergonomicChecklist = updated) }
    }

    fun rateComfort(category: SymptomCategory, rating: Int) {
        val today = repo.loadTodayStats()
        val updated = when (category) {
            SymptomCategory.EYES -> today.copy(eyeComfortRating = rating)
            SymptomCategory.BACK -> today.copy(backComfortRating = rating)
            SymptomCategory.KNEES_LEGS -> today.copy(legComfortRating = rating)
            else -> today
        }
        repo.saveDayStats(updated)
        refreshAllState()
    }

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        val updated = transform(_uiState.value.settings)
        repo.saveSettings(updated)
        refreshAllState()
    }

    fun toggleFocusArea(category: SymptomCategory) {
        updateSettings { current ->
            val next = current.focusAreas.toMutableSet()
            if (category in next && next.size > 1) {
                next.remove(category)
            } else {
                next.add(category)
            }
            current.copy(focusAreas = next)
        }
    }

    fun selectAndPreviewTone(tone: TimerTone) {
        updateSettings { it.copy(timerToneName = tone.name, soundEnabled = true) }
        TonePlayer.play(tone, shortCue = false)
    }

    private fun triggerGentleFeedback(shortPulse: Boolean) {
        val settings = _uiState.value.settings
        if (settings.vibrationEnabled) {
            runCatching {
                val app = getApplication<Application>()
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = app.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                    vm.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    app.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }
                val duration = if (shortPulse) 90L else 220L
                vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        }
        if (settings.soundEnabled) {
            val tone = runCatching { TimerTone.valueOf(settings.timerToneName) }
                .getOrDefault(TimerTone.ZEN_BOWL)
            TonePlayer.play(tone, shortCue = shortPulse)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        quickExerciseJob?.cancel()
    }
}

