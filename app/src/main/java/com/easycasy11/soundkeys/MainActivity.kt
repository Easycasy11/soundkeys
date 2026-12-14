package com.easycasy11.soundkeys

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

/** Settings screen: service switch, permissions, button look, language, about. */
class MainActivity : Activity() {

    private lateinit var t: Texts
    private var preview: FrameLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        t = texts(this)
        window.statusBarColor = Ui.BG
        window.navigationBarColor = Ui.BG
        build()

        if (intent?.getBooleanExtra(EXTRA_AUTOSTART, false) == true) {
            Prefs.setWantService(this, true)
            if (Settings.canDrawOverlays(this)) startOverlayService(null)
        }
        if (intent?.getBooleanExtra(EXTRA_OPEN_PANEL, false) == true) {
            Prefs.setWantService(this, true)
            if (Settings.canDrawOverlays(this)) startOverlayService(OverlayService.ACTION_SHOW_PANEL)
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (intent != null) setIntent(intent)
        if (intent?.getBooleanExtra(EXTRA_OPEN_PANEL, false) == true) {
            Prefs.setWantService(this, true)
            if (Settings.canDrawOverlays(this)) startOverlayService(OverlayService.ACTION_SHOW_PANEL)
        }
    }

    override fun onResume() {
        super.onResume()
        build()
    }

    // ---------------------------------------------------------------- layout

    private fun build() {
        t = texts(this)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.layoutDirection = if (t.isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        root.setBackgroundColor(Ui.BG)
        val side = Ui.dp(this, 16)
        root.setPadding(side, Ui.dp(this, 26), side, Ui.dp(this, 32))

        root.addView(header())
        root.addView(serviceCard())
        root.addView(permissionCard())
        root.addView(customCard())
        root.addView(languageCard())
        root.addView(bootCard())
        notificationCard()?.let { root.addView(it) }
        dndCard()?.let { root.addView(it) }
        root.addView(aboutCard())

        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Ui.BG)
        scroll.isFillViewport = true
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun header(): View {
        val row = Ui.horizontal(this)
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.bottomMargin = Ui.dp(this, 22)
        row.layoutParams = lp

        val icon = ImageView(this)
        icon.setImageResource(R.mipmap.ic_launcher)
        val size = Ui.dp(this, 54)
        val iconLp = LinearLayout.LayoutParams(size, size)
        iconLp.marginEnd = Ui.dp(this, 14)
        row.addView(icon, iconLp)

        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.addView(Ui.text(this, t.appName, 21f, Ui.TEXT, true))
        col.addView(Ui.text(this, t.tagline, 12.5f, Ui.MUTED))
        row.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        return row
    }

    private fun switchRow(title: String, desc: String?, checked: Boolean, onChange: (Boolean) -> Unit): View {
        val row = Ui.horizontal(this)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.addView(Ui.cardTitle(this, title))
        if (desc != null) col.addView(Ui.cardBody(this, desc))
        val colLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        colLp.marginEnd = Ui.dp(this, 12)
        row.addView(col, colLp)
        row.addView(Ui.toggle(this, checked, onChange))
        return row
    }

    private fun statusLine(text: String, good: Boolean): TextView {
        val tv = Ui.text(this, text, 12.5f, if (good) Ui.OK else Ui.WARN, true)
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.topMargin = Ui.dp(this, 10)
        tv.layoutParams = lp
        return tv
    }

    // ---------------------------------------------------------------- cards

    private fun serviceCard(): View {
        val card = Ui.card(this)
        card.addView(
            switchRow(t.serviceTitle, t.serviceDesc, Prefs.wantService(this)) { on ->
                if (on) {
                    if (!Settings.canDrawOverlays(this)) {
                        Prefs.setWantService(this, false)
                        toast(t.overlayNeededToast)
                        openOverlaySettings()
                    } else {
                        Prefs.setWantService(this, true)
                        startOverlayService(null)
                    }
                } else {
                    Prefs.setWantService(this, false)
                    stopOverlayService()
                }
                refreshLater()
            }
        )
        val on = Prefs.wantService(this)
        card.addView(statusLine(if (on) t.serviceOn else t.serviceOff, on))
        return card
    }

    private fun permissionCard(): View {
        val card = Ui.card(this)
        card.addView(Ui.cardTitle(this, t.permTitle))
        card.addView(Ui.cardBody(this, t.permDesc))
        val granted = Settings.canDrawOverlays(this)
        card.addView(statusLine(if (granted) t.permGranted else t.permMissing, granted))
        if (!granted) {
            val btn = Ui.pill(this, t.permButton, true) { openOverlaySettings() }
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            lp.topMargin = Ui.dp(this, 14)
            btn.layoutParams = lp
            card.addView(btn)
        }
        return card
    }

    private fun customCard(): View {
        val card = Ui.card(this)
        card.addView(Ui.cardTitle(this, t.customTitle))

        val sizeRow = Ui.horizontal(this)
        sizeRow.addView(Ui.text(this, t.sizeLabel, 13.5f, Ui.MUTED), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val sizeValue = Ui.text(this, "${Prefs.btnSize(this)}dp", 13f, 0xFF7FB0FF.toInt(), true)
        sizeRow.addView(sizeValue)
        val sizeRowLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        sizeRowLp.topMargin = Ui.dp(this, 16)
        card.addView(sizeRow, sizeRowLp)

        val sizeBar = SeekBar(this)
        sizeBar.max = 40
        sizeBar.progress = Prefs.btnSize(this) - 40
        tintBar(sizeBar)
        sizeBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val value = 40 + progress
                sizeValue.text = "${value}dp"
                applyPreview(value, Prefs.btnAlpha(this@MainActivity))
            }

            override fun onStartTrackingTouch(sb: SeekBar?) {}

            override fun onStopTrackingTouch(sb: SeekBar?) {
                Prefs.setBtnSize(this@MainActivity, 40 + (sb?.progress ?: 0))
                startOverlayService(OverlayService.ACTION_REFRESH)
            }
        })
        card.addView(sizeBar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        val alphaRow = Ui.horizontal(this)
        alphaRow.addView(Ui.text(this, t.alphaLabel, 13.5f, Ui.MUTED), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val alphaValue = Ui.text(this, "${Math.round(Prefs.btnAlpha(this) * 100)}%", 13f, 0xFF7FB0FF.toInt(), true)
        alphaRow.addView(alphaValue)
        val alphaRowLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        alphaRowLp.topMargin = Ui.dp(this, 14)
        card.addView(alphaRow, alphaRowLp)

        val alphaBar = SeekBar(this)
        alphaBar.max = 75
        alphaBar.progress = Math.round(Prefs.btnAlpha(this) * 100) - 25
        tintBar(alphaBar)
        alphaBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                val pct = 25 + progress
                alphaValue.text = "$pct%"
                applyPreview(Prefs.btnSize(this@MainActivity), pct / 100f)
            }

            override fun onStartTrackingTouch(sb: SeekBar?) {}

            override fun onStopTrackingTouch(sb: SeekBar?) {
                val pct = 25 + (sb?.progress ?: 0)
                Prefs.setBtnAlpha(this@MainActivity, pct / 100f)
                startOverlayService(OverlayService.ACTION_REFRESH)
            }
        })
        card.addView(alphaBar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        val footRow = Ui.horizontal(this)
        footRow.layoutDirection = if (t.isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        val footLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        footLp.topMargin = Ui.dp(this, 16)
        footRow.layoutParams = footLp

        val holder = FrameLayout(this)
        val previewSize = Ui.dp(this, 64)
        holder.layoutParams = LinearLayout.LayoutParams(previewSize, previewSize)
        preview = holder
        footRow.addView(holder)

        val resetLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        resetLp.marginStart = Ui.dp(this, 12)
        val reset = Ui.pill(this, t.resetPos, false) {
            Prefs.resetPosition(this)
            startOverlayService(OverlayService.ACTION_REFRESH)
            toast(t.resetDone)
        }
        footRow.addView(reset, resetLp)
        card.addView(footRow)

        applyPreview(Prefs.btnSize(this), Prefs.btnAlpha(this))
        return card
    }

    private fun tintBar(bar: SeekBar) {
        bar.progressTintList = ColorStateList.valueOf(Ui.ACCENT)
        bar.thumbTintList = ColorStateList.valueOf(0xFFFFFFFF.toInt())
        bar.setPadding(Ui.dp(this, 2), 0, Ui.dp(this, 2), 0)
    }

    private fun applyPreview(sizeDp: Int, alpha: Float) {
        val holder = preview ?: return
        holder.removeAllViews()
        val box = FrameLayout(this)
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xFF4F8DF7.toInt(), 0xFF1D4ED8.toInt())
        )
        bg.shape = GradientDrawable.OVAL
        bg.setStroke(Ui.dp(this, 1), 0x66FFFFFF)
        box.background = bg
        box.alpha = alpha
        val icon = ImageView(this)
        icon.setImageResource(R.drawable.ic_speaker)
        box.addView(icon, FrameLayout.LayoutParams(Ui.dp(this, 20), Ui.dp(this, 20), Gravity.CENTER))
        val px = Ui.dp(this, (sizeDp * 0.75f).toInt())
        holder.addView(box, FrameLayout.LayoutParams(px, px, Gravity.CENTER))
    }

    private fun languageCard(): View {
        val card = Ui.card(this)
        card.addView(Ui.cardTitle(this, t.langTitle))
        val row = Ui.horizontal(this)
        row.layoutDirection = if (t.isArabic) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.topMargin = Ui.dp(this, 14)
        row.layoutParams = lp

        val current = Prefs.lang(this)
        val arLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        arLp.marginEnd = Ui.dp(this, 8)
        row.addView(Ui.pill(this, t.arabic, current == "ar") {
            Prefs.setLang(this, "ar")
            startOverlayService(OverlayService.ACTION_REFRESH)
            refreshLater()
        }, arLp)

        val enLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        enLp.marginStart = Ui.dp(this, 8)
        row.addView(Ui.pill(this, t.english, current == "en") {
            Prefs.setLang(this, "en")
            startOverlayService(OverlayService.ACTION_REFRESH)
            refreshLater()
        }, enLp)
        card.addView(row)
        return card
    }

    private fun bootCard(): View {
        val card = Ui.card(this)
        card.addView(switchRow(t.bootTitle, t.bootDesc, Prefs.bootRestart(this)) { on ->
            Prefs.setBootRestart(this, on)
        })
        return card
    }

    private fun notificationCard(): View? {
        if (Build.VERSION.SDK_INT < 33) return null
        val granted = checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (granted) return null
        val card = Ui.card(this)
        card.addView(Ui.cardTitle(this, t.notifTitle))
        card.addView(Ui.cardBody(this, t.notifDesc))
        val btn = Ui.pill(this, t.notifButton, true) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 11)
        }
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.topMargin = Ui.dp(this, 14)
        btn.layoutParams = lp
        card.addView(btn)
        return card
    }

    private fun dndCard(): View? {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (nm.isNotificationPolicyAccessGranted) return null
        val card = Ui.card(this)
        card.addView(Ui.cardTitle(this, t.dndTitle))
        card.addView(Ui.cardBody(this, t.dndDesc))
        card.addView(statusLine(t.dndMissing, false))
        val btn = Ui.pill(this, t.dndButton, false) { openDndSettings() }
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.topMargin = Ui.dp(this, 14)
        btn.layoutParams = lp
        card.addView(btn)
        return card
    }

    private fun aboutCard(): View {
        val card = Ui.card(this)
        card.addView(Ui.cardTitle(this, t.aboutTitle))
        card.addView(Ui.cardBody(this, t.aboutDesc))

        val tg = Ui.horizontal(this)
        val tgLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        tgLp.topMargin = Ui.dp(this, 16)
        tg.layoutParams = tgLp
        tg.background = Ui.round(this, 0x1AFFFFFF, 16, 0x22FFFFFF, 1)
        val pad = Ui.dp(this, 14)
        tg.setPadding(pad, pad, pad, pad)
        tg.isClickable = true

        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        col.addView(Ui.text(this, t.telegramRow, 14f, Ui.TEXT, true))
        col.addView(Ui.text(this, Links.TELEGRAM_LABEL, 12.5f, 0xFF7FB0FF.toInt()))
        tg.addView(col, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        tg.addView(Ui.text(this, "\u2197", 18f, Ui.ACCENT, true))
        tg.setOnClickListener { openTelegram() }
        card.addView(tg)

        val version = try {
            val info = packageManager.getPackageInfo(packageName, 0)
            info.versionName ?: ""
        } catch (e: Exception) {
            ""
        }
        val vLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        vLp.topMargin = Ui.dp(this, 14)
        val vText = Ui.text(this, "${t.versionLabel} $version", 12f, 0xFF6B7482.toInt())
        vText.layoutParams = vLp
        card.addView(vText)
        return card
    }

    // ---------------------------------------------------------------- actions

    private fun refreshLater() {
        window.decorView.post { build() }
    }

    private fun startOverlayService(action: String?) {
        if (!Settings.canDrawOverlays(this)) return
        val i = OverlayService.intent(this)
        if (action != null) i.action = action
        try {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(i) else startService(i)
        } catch (e: Exception) {
            toast(t.overlayNeededToast)
        }
    }

    private fun stopOverlayService() {
        try {
            stopService(OverlayService.intent(this))
        } catch (e: Exception) {
            // ignore
        }
    }

    private fun openOverlaySettings() {
        try {
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
        } catch (e: Exception) {
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
            } catch (e2: Exception) {
                toast(t.overlayNeededToast)
            }
        }
    }

    private fun openDndSettings() {
        try {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        } catch (e: Exception) {
            toast(t.dndButton)
        }
    }

    private fun openTelegram() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Links.TELEGRAM_URL)))
        } catch (e: Exception) {
            toast(Links.TELEGRAM_URL)
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    companion object {
        const val EXTRA_AUTOSTART = "autostart"
        const val EXTRA_OPEN_PANEL = "openpanel"
    }
}
