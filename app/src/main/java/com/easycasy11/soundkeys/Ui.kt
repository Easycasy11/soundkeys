package com.easycasy11.soundkeys

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.StateListDrawable
import android.content.res.ColorStateList
import android.view.Gravity
import android.view.View
import android.widget.CompoundButton
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView

/** Small styling helpers shared by the settings screen and the floating panel. */
object Ui {

    val BG = 0xFF0E1116.toInt()
    val CARD = 0xFF171B22.toInt()
    val CARD_EDGE = 0x1FFFFFFF
    val TEXT = 0xFFF2F5F8.toInt()
    val MUTED = 0xFF97A1B0.toInt()
    val ACCENT = 0xFF3B82F6.toInt()
    val ACCENT_DEEP = 0xFF1D4ED8.toInt()
    val OK = 0xFF34D399.toInt()
    val WARN = 0xFFFBBF24.toInt()

    fun dp(c: Context, v: Int): Int = (v * c.resources.displayMetrics.density + 0.5f).toInt()

    fun round(c: Context, color: Int, radiusDp: Int, strokeColor: Int = 0, strokeDp: Int = 0): GradientDrawable {
        val d = GradientDrawable()
        d.shape = GradientDrawable.RECTANGLE
        d.cornerRadius = dp(c, radiusDp).toFloat()
        d.setColor(color)
        if (strokeDp > 0) d.setStroke(dp(c, strokeDp), strokeColor)
        return d
    }

    fun circle(c: Context, color: Int, strokeColor: Int = 0, strokeDp: Int = 0): GradientDrawable {
        val d = GradientDrawable()
        d.shape = GradientDrawable.OVAL
        d.setColor(color)
        if (strokeDp > 0) d.setStroke(dp(c, strokeDp), strokeColor)
        return d
    }

    fun card(c: Context): LinearLayout {
        val box = LinearLayout(c)
        box.orientation = LinearLayout.VERTICAL
        box.background = round(c, CARD, 20, CARD_EDGE, 1)
        val p = dp(c, 18)
        box.setPadding(p, p, p, p)
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.bottomMargin = dp(c, 14)
        box.layoutParams = lp
        return box
    }

    fun text(c: Context, value: String, sizeSp: Float, color: Int, bold: Boolean = false): TextView {
        val tv = TextView(c)
        tv.text = value
        tv.setTextSize(sizeSp)
        tv.setTextColor(color)
        if (bold) tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL))
        tv.setLineSpacing(0f, 1.15f)
        return tv
    }

    fun cardTitle(c: Context, value: String): TextView =
        text(c, value, 16f, TEXT, true)

    fun cardBody(c: Context, value: String): TextView {
        val tv = text(c, value, 13f, MUTED)
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        lp.topMargin = dp(c, 8)
        tv.layoutParams = lp
        return tv
    }

    fun pill(c: Context, label: String, filled: Boolean, onClick: () -> Unit): TextView {
        val tv = text(c, label, 14f, if (filled) Color.WHITE else TEXT, true)
        tv.gravity = Gravity.CENTER
        val bg = if (filled) round(c, ACCENT, 24) else round(c, 0x22FFFFFF, 24, 0x33FFFFFF, 1)
        val pressed = if (filled) round(c, ACCENT_DEEP, 24) else round(c, 0x33FFFFFF, 24, 0x33FFFFFF, 1)
        val states = StateListDrawable()
        states.addState(intArrayOf(android.R.attr.state_pressed), pressed)
        states.addState(intArrayOf(), bg)
        tv.background = states
        tv.isClickable = true
        tv.isFocusable = true
        tv.setPadding(dp(c, 18), dp(c, 11), dp(c, 18), dp(c, 11))
        tv.setOnClickListener { onClick() }
        return tv
    }

    fun smallPill(c: Context, label: String, filled: Boolean, onClick: () -> Unit): TextView {
        val tv = pill(c, label, filled, onClick)
        tv.setTextSize(13f)
        tv.setPadding(dp(c, 12), dp(c, 9), dp(c, 12), dp(c, 9))
        return tv
    }

    fun toggle(c: Context, checked: Boolean, onChange: (Boolean) -> Unit): Switch {
        val sw = Switch(c)
        sw.isChecked = checked
        sw.buttonTintList = ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_checked),
                intArrayOf()
            ),
            intArrayOf(ACCENT, 0x44FFFFFF)
        )
        sw.setOnCheckedChangeListener { _: CompoundButton, value: Boolean -> onChange(value) }
        return sw
    }

    fun spacer(c: Context, heightDp: Int): View {
        val v = View(c)
        v.layoutParams = LinearLayout.LayoutParams(1, dp(c, heightDp))
        return v
    }

    fun horizontal(c: Context): LinearLayout {
        val row = LinearLayout(c)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        return row
    }
}
