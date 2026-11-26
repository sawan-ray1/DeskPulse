package com.deskpulse.wellness.data

import android.content.Context
import android.content.SharedPreferences
import com.deskpulse.wellness.model.DailyStats
import com.deskpulse.wellness.model.ErgonomicCheckItem
import com.deskpulse.wellness.model.SymptomCategory
import com.deskpulse.wellness.model.TimerTone
import com.deskpulse.wellness.model.UserSettings
import com.deskpulse.wellness.model.WellnessCatalog
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Lightweight local persistence backed by SharedPreferences + org.json.
 * Stores daily wellness metrics, multi-day history, streak, ergonomic audit, and settings.
 */
class WellnessRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("deskpulse_prefs", Context.MODE_PRIVATE)

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayKey(): String = LocalDate.now().format(dateFormatter)

    fun loadSettings(): UserSettings {
        val raw = prefs.getString(KEY_SETTINGS, null) ?: return UserSettings()
        return try {
            val obj = JSONObject(raw)
            val focusArray = obj.optJSONArray("focusAreas")
            val focusAreas = mutableSetOf<SymptomCategory>()
            if (focusArray != null) {
                for (i in 0 until focusArray.length()) {
                    runCatching { SymptomCategory.valueOf(focusArray.getString(i)) }
                        .getOrNull()?.let { focusAreas.add(it) }
                }
            }
            UserSettings(
                workHoursPerDay = obj.optInt("workHoursPerDay", 9),
                sprintMinutes = obj.optInt("sprintMinutes", 30),
                microBreakSeconds = obj.optInt("microBreakSeconds", 120),
                powerBreakMinutes = obj.optInt("powerBreakMinutes", 5),
                powerBreakEveryN = obj.optInt("powerBreakEveryN", 3),
                waterGoalMl = obj.optInt("waterGoalMl", 2400),
                sipAmountMl = obj.optInt("sipAmountMl", 150),
                notificationsEnabled = obj.optBoolean("notificationsEnabled", true),
                soundEnabled = obj.optBoolean("soundEnabled", true),
                vibrationEnabled = obj.optBoolean("vibrationEnabled", true),
                eye20MinPingEnabled = obj.optBoolean("eye20MinPingEnabled", false),
                themeStyleName = obj.optString("themeStyleName", "BOTANICAL_DAYLIGHT"),
                timerToneName = obj.optString("timerToneName", TimerTone.ZEN_BOWL.name),
                focusAreas = focusAreas.ifEmpty { UserSettings().focusAreas }
            )
        } catch (_: Exception) {
            UserSettings()
        }
    }

    fun saveSettings(settings: UserSettings) {
        val obj = JSONObject().apply {
            put("workHoursPerDay", settings.workHoursPerDay)
            put("sprintMinutes", settings.sprintMinutes)
            put("microBreakSeconds", settings.microBreakSeconds)
            put("powerBreakMinutes", settings.powerBreakMinutes)
            put("powerBreakEveryN", settings.powerBreakEveryN)
            put("waterGoalMl", settings.waterGoalMl)
            put("sipAmountMl", settings.sipAmountMl)
            put("notificationsEnabled", settings.notificationsEnabled)
            put("soundEnabled", settings.soundEnabled)
            put("vibrationEnabled", settings.vibrationEnabled)
            put("eye20MinPingEnabled", settings.eye20MinPingEnabled)
            put("themeStyleName", settings.themeStyleName)
            put("timerToneName", settings.timerToneName)
            put("focusAreas", JSONArray(settings.focusAreas.map { it.name }))
        }
        prefs.edit().putString(KEY_SETTINGS, obj.toString()).apply()
    }

    fun loadAllStats(): Map<String, DailyStats> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyMap()
        val result = linkedMapOf<String, DailyStats>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val key = obj.getString("dateKey")
                result[key] = DailyStats(
                    dateKey = key,
                    breaksCompleted = obj.optInt("breaksCompleted", 0),
                    powerBreaksCompleted = obj.optInt("powerBreaksCompleted", 0),
                    waterMl = obj.optInt("waterMl", 0),
                    eyeResets = obj.optInt("eyeResets", 0),
                    backStretches = obj.optInt("backStretches", 0),
                    legStretches = obj.optInt("legStretches", 0),
                    metabolicBreaks = obj.optInt("metabolicBreaks", 0),
                    activeBreakSeconds = obj.optInt("activeBreakSeconds", 0),
                    xpEarned = obj.optInt("xpEarned", 0),
                    eyeComfortRating = obj.optInt("eyeComfortRating", 0),
                    backComfortRating = obj.optInt("backComfortRating", 0),
                    legComfortRating = obj.optInt("legComfortRating", 0)
                )
            }
        } catch (_: Exception) {
            // Fall back safely on corrupt cache
        }
        return result
    }

    fun loadTodayStats(): DailyStats {
        val key = todayKey()
        return loadAllStats()[key] ?: DailyStats(dateKey = key)
    }

    fun saveDayStats(stats: DailyStats) {
        val map = loadAllStats().toMutableMap()
        map[stats.dateKey] = stats
        // Keep last 60 days to stay compact
        val sorted = map.values.sortedBy { it.dateKey }.takeLast(60)
        val arr = JSONArray()
        for (day in sorted) {
            arr.put(
                JSONObject().apply {
                    put("dateKey", day.dateKey)
                    put("breaksCompleted", day.breaksCompleted)
                    put("powerBreaksCompleted", day.powerBreaksCompleted)
                    put("waterMl", day.waterMl)
                    put("eyeResets", day.eyeResets)
                    put("backStretches", day.backStretches)
                    put("legStretches", day.legStretches)
                    put("metabolicBreaks", day.metabolicBreaks)
                    put("activeBreakSeconds", day.activeBreakSeconds)
                    put("xpEarned", day.xpEarned)
                    put("eyeComfortRating", day.eyeComfortRating)
                    put("backComfortRating", day.backComfortRating)
                    put("legComfortRating", day.legComfortRating)
                }
            )
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    /**
     * Returns the last 7 calendar days ordered oldest -> today, filling missing days with zero stats.
     */
    fun getLast7Days(): List<DailyStats> {
        val map = loadAllStats()
        val today = LocalDate.now()
        return (6 downTo 0).map { offset ->
            val key = today.minusDays(offset.toLong()).format(dateFormatter)
            map[key] ?: DailyStats(dateKey = key)
        }
    }

    /**
     * Counts consecutive days (ending today or yesterday) with at least 1 completed break or 500 ml water.
     */
    fun computeCurrentStreak(): Int {
        val map = loadAllStats()
        var cursor = LocalDate.now()
        val todayStats = map[cursor.format(dateFormatter)]
        val todayActive = (todayStats?.breaksCompleted ?: 0) > 0 || (todayStats?.waterMl ?: 0) >= 500
        if (!todayActive) {
            cursor = cursor.minusDays(1)
        }
        var streak = 0
        while (true) {
            val stats = map[cursor.format(dateFormatter)]
            val active = (stats?.breaksCompleted ?: 0) > 0 || (stats?.waterMl ?: 0) >= 500
            if (active) {
                streak++
                cursor = cursor.minusDays(1)
            } else {
                break
            }
        }
        return streak
    }

    fun loadErgonomicChecklist(): List<ErgonomicCheckItem> {
        val checkedIdsRaw = prefs.getString(KEY_ERGO_CHECKED, "") ?: ""
        val checkedSet = checkedIdsRaw.split(",").filter { it.isNotBlank() }.toSet()
        return WellnessCatalog.defaultErgonomicChecklist.map {
            it.copy(isChecked = it.id in checkedSet)
        }
    }

    fun saveErgonomicChecklist(items: List<ErgonomicCheckItem>) {
        val checked = items.filter { it.isChecked }.joinToString(",") { it.id }
        prefs.edit().putString(KEY_ERGO_CHECKED, checked).apply()
    }

    fun saveTimerTargetEpochMs(epochMs: Long, isBreakNotification: Boolean) {
        prefs.edit()
            .putLong(KEY_TARGET_EPOCH, epochMs)
            .putBoolean(KEY_TARGET_IS_BREAK, isBreakNotification)
            .apply()
    }

    fun clearTimerTarget() {
        prefs.edit().remove(KEY_TARGET_EPOCH).apply()
    }

    fun getPendingTimerTarget(): Pair<Long, Boolean>? {
        val target = prefs.getLong(KEY_TARGET_EPOCH, -1L)
        if (target <= 0L) return null
        val isBreak = prefs.getBoolean(KEY_TARGET_IS_BREAK, true)
        return target to isBreak
    }

    companion object {
        private const val KEY_SETTINGS = "settings_json"
        private const val KEY_HISTORY = "history_json"
        private const val KEY_ERGO_CHECKED = "ergo_checked_ids"
        private const val KEY_TARGET_EPOCH = "pending_timer_epoch_ms"
        private const val KEY_TARGET_IS_BREAK = "pending_timer_is_break"
    }
}

