package com.easycasy11.soundkeys

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings

/** Brings the floating button back after the phone restarts, if the user asked for it. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != "android.intent.action.QUICKBOOT_POWERON" &&
            action != "com.htc.intent.action.QUICKBOOT_POWERON"
        ) {
            return
        }
        if (!Prefs.wantService(context)) return
        if (!Prefs.bootRestart(context)) return
        if (!Settings.canDrawOverlays(context)) return

        try {
            val i = OverlayService.intent(context)
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(i) else context.startService(i)
        } catch (e: Exception) {
            // Android may block a background start; the user can open the app instead.
        }
    }
}
