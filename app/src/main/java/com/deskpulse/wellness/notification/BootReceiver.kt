package com.deskpulse.wellness.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.deskpulse.wellness.data.WellnessRepository

/**
 * Restores any pending break alarm if the device reboots during an active workday.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val repo = WellnessRepository(context)
        val settings = repo.loadSettings()
        if (!settings.notificationsEnabled) return

        val pending = repo.getPendingTimerTarget() ?: return
        val (targetEpochMs, _) = pending
        if (targetEpochMs > System.currentTimeMillis() + 3000L) {
            NotificationHelper.scheduleBreakReminder(
                context = context,
                triggerAtMillis = targetEpochMs,
                title = "DeskPulse · 30-Min Break Ready",
                body = "Look 20ft away, sip water, and decompress your back & knees."
            )
        }
    }
}

