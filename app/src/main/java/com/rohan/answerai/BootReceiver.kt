package com.rohan.answerai

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Phone restart ke baad bubble wapas ON karne ke liye (agar pehle ON tha). */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val prefs = context.getSharedPreferences("answer_ai", Context.MODE_PRIVATE)
        if (prefs.getBoolean("bubble_on", false)) {
            context.startForegroundService(Intent(context, FloatingBubbleService::class.java))
        }
    }
}
