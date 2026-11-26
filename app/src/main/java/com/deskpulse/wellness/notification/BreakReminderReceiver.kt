package com.deskpulse.wellness.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.deskpulse.wellness.audio.TonePlayer
import com.deskpulse.wellness.data.WellnessRepository
import com.deskpulse.wellness.model.TimerTone

class BreakReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE)
            ?.ifBlank { null }
            ?: "Time for your 2-min DeskPulse Reset"
        val body = intent.getStringExtra(NotificationHelper.EXTRA_BODY)
            ?.ifBlank { null }
            ?: "Look 20ft away for 20s, sip 150ml water, and stretch your back & knees."

        val settings = WellnessRepository(context).loadSettings()
        if (settings.soundEnabled) {
            val tone = runCatching { TimerTone.valueOf(settings.timerToneName) }
                .getOrDefault(TimerTone.ZEN_BOWL)
            TonePlayer.play(tone, shortCue = false)
        }

        NotificationHelper.showBreakNotification(context, title, body)
    }
}

