package com.easycasy11.soundkeys

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.ColorStateList
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.Icon
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

/**
 * Draws the floating button and the volume panel on top of every app.
 * Runs as a foreground service so Android keeps it alive.
 */
class OverlayService : Service() {

    companion object {
        const val CHANNEL_ID = "floating_button"
        const val NOTIF_ID = 41
        const val ACTION_STOP = "com.easycasy11.soundkeys.action.STOP"
        const val ACTION_REFRESH = "com.easycasy11.soundkeys.action.REFRESH"
        const val ACTION_SHOW_PANEL = "com.easycasy11.soundkeys.action.SHOW_PANEL"

        fun intent(context: Context): Intent = Intent(context, OverlayService::class.java)
    }

    private lateinit var wm: WindowManager
    private lateinit var audio: AudioManager

    private var buttonView: FrameLayout? = null
    private var buttonParams: WindowManager.LayoutParams? = null
    private var panelView: View? = null
    private var panelParams: WindowManager.LayoutParams? = null

    private var downRawX = 0f
    private var downRawY = 0f
    private var startX = 0
    private var startY = 0
    private var moved = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP) {
            Prefs.setWantService(this, false)
            stopSelf()
            return START_NOT_STICKY
        }

        startForegroundSafely()

        if (!Settings.canDrawOverlays(this)) {
            Prefs.setWantService(this, false)
            stopSelf()
            return START_NOT_STICKY
        }

        if (action == ACTION_REFRESH) {
            removeButton()
            removePanel()
        }
        if (buttonView == null) addButton()
        if (action == ACTION_SHOW_PANEL && panelView == null) showPanel()
        return START_STICKY
    }

    override fun onDestroy() {
        removePanel()
        removeButton()
        super.onDestroy()
    }

    // ---------------------------------------------------------------- foreground

    private fun startForegroundSafely() {
        val t = texts(this)
        val notification = buildNotification(t)
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
            } else {
                startForeground(NOTIF_ID, notification)
            }
        } catch (e: Exception) {
            // Never let a notification problem take the service down.
        }
    }

    private fun buildNotification(t: Texts): Notification {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(CHANNEL_ID, t.notifChannelName, NotificationManager.IMPORTANCE_LOW)
                channel.setShowBadge(false)
                channel.enableVibration(false)
                channel.setSound(null, null)
                channel.lockscreenVisibility = Notification.VISIBILITY_SECRET
                nm.createNotificationChannel(channel)
            }
        }

        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stop = PendingIntent.getService(
            this, 1, intent(this).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopAction = Notification.Action.Builder(
            Icon.createWithResource(this, R.drawable.ic_stat_sound), t.notifStop, stop
        ).build()

        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
        return builder
            .setSmallIcon(R.drawable.ic_stat_sound)
            .setContentTitle(t.notifTitleRun)
            .setContentText(t.notifBody)
            .setOngoing(true)
            .setShowWhen(false)
            .setOnlyAlertOnce(true)
            .setPriority(Notification.PRIORITY_LOW)
            .setContentIntent(open)
            .addAction(stopAction)
            .build()
    }

    // ---------------------------------------------------------------- floating button

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

    private fun addButton() {
        val metrics = resources.displayMetrics
        val screenW = metrics.widthPixels
        val screenH = metrics.heightPixels
        val sizePx = Ui.dp(this, Prefs.btnSize(this))
        val margin = Ui.dp(this, 6)

        val box = FrameLayout(this)
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xFF4F8DF7.toInt(), 0xFF1D4ED8.toInt())
        )
        bg.shape = GradientDrawable.OVAL
        bg.setStroke(Ui.dp(this, 1), 0x66FFFFFF)
        box.background = bg
        box.alpha = Prefs.btnAlpha(this)
        box.contentDescription = texts(this).appName

        val icon = ImageView(this)
        icon.setImageResource(R.drawable.ic_speaker)
        val iconSize = (sizePx * 0.46f).toInt()
        box.addView(icon, FrameLayout.LayoutParams(iconSize, iconSize, Gravity.CENTER))

        val lp = WindowManager.LayoutParams(
            sizePx, sizePx, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.TOP or Gravity.LEFT
        lp.x = if (Prefs.btnEdge(this) == 1) screenW - sizePx - margin else margin
        lp.y = ((screenH - sizePx) * Prefs.btnPosY(this)).toInt().coerceIn(margin, screenH - sizePx - margin)

        val slop = ViewConfiguration.get(this).scaledTouchSlop

        box.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downRawX = event.rawX
                    downRawY = event.rawY
                    startX = lp.x
                    startY = lp.y
                    moved = false
                    v.alpha = 1f
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downRawX).toInt()
                    val dy = (event.rawY - downRawY).toInt()
                    if (!moved && (Math.abs(dx) > slop || Math.abs(dy) > slop)) moved = true
                    if (moved) {
                        lp.x = (startX + dx).coerceIn(0, (screenW - sizePx).coerceAtLeast(0))
                        lp.y = (startY + dy).coerceIn(0, (screenH - sizePx).coerceAtLeast(0))
                        safeUpdate(v, lp)
                        hidePanel()
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.alpha = Prefs.btnAlpha(this)
                    if (moved) {
                        snapToEdge(lp, screenW, screenH, sizePx, margin)
                        safeUpdate(v, lp)
                    } else {
                        togglePanel()
                    }
                    true
                }
                else -> false
            }
        }

        buttonView = box
        buttonParams = lp
        try {
            wm.addView(box, lp)
        } catch (e: Exception) {
            buttonView = null
            buttonParams = null
        }
    }

    private fun snapToEdge(lp: WindowManager.LayoutParams, screenW: Int, screenH: Int, sizePx: Int, margin: Int) {
        val edge = if (lp.x + sizePx / 2 > screenW / 2) 1 else 0
        lp.x = if (edge == 1) screenW - sizePx - margin else margin
        Prefs.setBtnEdge(this, edge)
        val span = (screenH - sizePx).coerceAtLeast(1)
        Prefs.setBtnPosY(this, lp.y.toFloat() / span)
    }

    private fun safeUpdate(view: View, lp: WindowManager.LayoutParams) {
        try {
            wm.updateViewLayout(view, lp)
        } catch (e: Exception) {
            // window gone
        }
    }

    private fun removeButton() {
        val v = buttonView ?: return
        try {
            wm.removeView(v)
        } catch (e: Exception) {
            // already detached
        }
        buttonView = null
        buttonParams = null
    }

    private fun removePanel() {
        val v = panelView ?: return
        try {
            wm.removeView(v)
        } catch (e: Exception) {
            // already detached
        }
        panelView = null
        panelParams = null
    }

    // ---------------------------------------------------------------- panel

    private fun togglePanel() {
        if (panelView != null) hidePanel() else showPanel()
    }

    private fun hidePanel() {
        removePanel()
    }

    private fun showPanel() {
        val t = texts(this)
        val metrics = resources.displayMetrics
        val screenW = metrics.widthPixels
        val screenH = metrics.heightPixels
        val width = minOf(Ui.dp(this, 302), screenW - Ui.dp(this, 20))

        val panel = LinearLayout(this)
        panel.orientation = LinearLayout.VERTICAL
        panel.layoutDirection = if (t.isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        panel.background = Ui.round(this, 0xF5101317.toInt(), 22, 0x26FFFFFF, 1)
        panel.isClickable = true
        val pad = Ui.dp(this, 16)
        panel.setPadding(pad, Ui.dp(this, 14), pad, Ui.dp(this, 14))

        // header
        val header = LinearLayout(this)
        header.orientation = LinearLayout.HORIZONTAL
        header.gravity = Gravity.CENTER_VERTICAL
        val title = Ui.text(this, t.panelTitle, 16f, Ui.TEXT, true)
        header.addView(title, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val close = Ui.text(this, "\u2715", 16f, Ui.MUTED, true)
        close.setPadding(Ui.dp(this, 8), Ui.dp(this, 2), Ui.dp(this, 8), Ui.dp(this, 2))
        close.isClickable = true
        close.setOnClickListener { hidePanel() }
        header.addView(close)
        panel.addView(header)

        addStreamRow(panel, t, AudioManager.STREAM_MUSIC, t.streamMedia)
        addStreamRow(panel, t, AudioManager.STREAM_RING, t.streamRing)
        addStreamRow(panel, t, AudioManager.STREAM_NOTIFICATION, t.streamNotif)
        addStreamRow(panel, t, AudioManager.STREAM_ALARM, t.streamAlarm)

        val divider = View(this)
        divider.setBackgroundColor(0x1FFFFFFF)
        val dLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 1))
        dLp.topMargin = Ui.dp(this, 14)
        panel.addView(divider, dLp)

        val actions = LinearLayout(this)
        actions.orientation = LinearLayout.HORIZONTAL
        actions.gravity = Gravity.CENTER_VERTICAL
        actions.layoutDirection = panel.layoutDirection
        val aLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        aLp.topMargin = Ui.dp(this, 12)

        val muteBtn = Ui.smallPill(this, t.mute, false) { muteAll(t) }
        val vibBtn = Ui.smallPill(this, t.vibrate, false) { setRinger(t, AudioManager.RINGER_MODE_VIBRATE, t.vibrateToast) }
        val silBtn = Ui.smallPill(this, t.silent, false) { setRinger(t, AudioManager.RINGER_MODE_SILENT, t.silentToast) }

        fun wrap(v: View): LinearLayout.LayoutParams {
            val p = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            p.marginEnd = Ui.dp(this, 6)
            p.marginStart = Ui.dp(this, 6)
            return p
        }
        actions.addView(muteBtn, wrap(muteBtn))
        actions.addView(vibBtn, wrap(vibBtn))
        actions.addView(silBtn, wrap(silBtn))
        panel.addView(actions, aLp)

        panel.setOnTouchListener { _, event ->
            if (event.actionMasked == MotionEvent.ACTION_OUTSIDE) {
                hidePanel()
                true
            } else false
        }

        val lp = WindowManager.LayoutParams(
            width, WindowManager.LayoutParams.WRAP_CONTENT, overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.TOP or Gravity.LEFT

        panelView = panel
        panelParams = lp
        try {
            wm.addView(panel, lp)
        } catch (e: Exception) {
            panelView = null
            panelParams = null
            return
        }

        panel.post {
            val pw = panel.width
            val ph = panel.height
            val bLp = buttonParams
            if (pw <= 0 || ph <= 0 || bLp == null) return@post
            val gap = Ui.dp(this, 10)
            val edge = Ui.dp(this, 6)
            var x = if (bLp.x + bLp.width / 2 > screenW / 2) bLp.x - pw - gap else bLp.x + bLp.width + gap
            x = x.coerceIn(edge, (screenW - pw - edge).coerceAtLeast(edge))
            var y = bLp.y + bLp.width / 2 - ph / 2
            y = y.coerceIn(Ui.dp(this, 30), (screenH - ph - Ui.dp(this, 30)).coerceAtLeast(Ui.dp(this, 30)))
            lp.x = x
            lp.y = y
            safeUpdate(panel, lp)
        }
    }

    private fun addStreamRow(panel: LinearLayout, t: Texts, stream: Int, label: String) {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        row.layoutDirection = panel.layoutDirection

        val name = Ui.text(this, label, 13.5f, Ui.MUTED)
        row.addView(name, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        val value = Ui.text(this, "", 13f, 0xFF7FB0FF.toInt(), true)
        row.addView(value)

        val rowLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        rowLp.topMargin = Ui.dp(this, 12)
        panel.addView(row, rowLp)

        val max = audio.getStreamMaxVolume(stream).coerceAtLeast(1)
        val bar = SeekBar(this)
        bar.max = max
        bar.progress = audio.getStreamVolume(stream).coerceIn(0, max)
        value.text = percent(bar.progress, max)
        bar.progressTintList = ColorStateList.valueOf(Ui.ACCENT)
        bar.thumbTintList = ColorStateList.valueOf(0xFFFFFFFF.toInt())
        bar.setPadding(Ui.dp(this, 2), 0, Ui.dp(this, 2), 0)

        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                value.text = percent(progress, max)
                if (fromUser) {
                    try {
                        audio.setStreamVolume(stream, progress, 0)
                    } catch (e: Exception) {
                        // some streams can refuse the change
                    }
                }
            }

            override fun onStartTrackingTouch(sb: SeekBar?) {}

            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })
        panel.addView(bar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
    }

    private fun percent(value: Int, max: Int): String {
        val pct = if (max <= 0) 0 else Math.round(value * 100f / max)
        return "$pct%"
    }

    private fun muteAll(t: Texts) {
        for (stream in intArrayOf(
            AudioManager.STREAM_MUSIC,
            AudioManager.STREAM_RING,
            AudioManager.STREAM_NOTIFICATION,
            AudioManager.STREAM_ALARM
        )) {
            try {
                audio.setStreamVolume(stream, 0, 0)
            } catch (e: Exception) {
                // ignore
            }
        }
        toast(t.mutedToast)
        hidePanel()
    }

    private fun setRinger(t: Texts, mode: Int, okMessage: String) {
        try {
            audio.ringerMode = mode
            toast(okMessage)
        } catch (e: SecurityException) {
            toast(t.silentBlocked)
        } catch (e: Exception) {
            toast(t.silentBlocked)
        }
        hidePanel()
    }

    private fun toast(message: String) {
        try {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            // ignore
        }
    }
}
