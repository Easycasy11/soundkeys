package com.easycasy11.soundkeys

import android.content.Context

/**
 * All user settings live here (SharedPreferences). No network, no analytics.
 */
object Prefs {
    private const val FILE = "soundkeys"

    private const val K_WANT = "want_service"
    private const val K_BOOT = "boot_restart"
    private const val K_LANG = "lang"
    private const val K_SIZE = "btn_size"
    private const val K_ALPHA = "btn_alpha"
    private const val K_POS_Y = "btn_pos_y"
    private const val K_EDGE = "btn_edge"

    private fun p(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun lang(c: Context): String {
        val v = p(c).getString(K_LANG, "ar")
        return if (v == "en") "en" else "ar"
    }

    fun setLang(c: Context, v: String) {
        p(c).edit().putString(K_LANG, if (v == "en") "en" else "ar").apply()
    }

    /** The user's wish: should the floating button be on? */
    fun wantService(c: Context): Boolean = p(c).getBoolean(K_WANT, false)

    fun setWantService(c: Context, v: Boolean) {
        p(c).edit().putBoolean(K_WANT, v).apply()
    }

    fun bootRestart(c: Context): Boolean = p(c).getBoolean(K_BOOT, true)

    fun setBootRestart(c: Context, v: Boolean) {
        p(c).edit().putBoolean(K_BOOT, v).apply()
    }

    /** Button diameter in dp, 40..80 */
    fun btnSize(c: Context): Int = p(c).getInt(K_SIZE, 56).coerceIn(40, 80)

    fun setBtnSize(c: Context, v: Int) {
        p(c).edit().putInt(K_SIZE, v.coerceIn(40, 80)).apply()
    }

    /** 0.25f..1f */
    fun btnAlpha(c: Context): Float = p(c).getFloat(K_ALPHA, 0.85f).coerceIn(0.25f, 1f)

    fun setBtnAlpha(c: Context, v: Float) {
        p(c).edit().putFloat(K_ALPHA, v.coerceIn(0.25f, 1f)).apply()
    }

    /** vertical position as a fraction of screen height, 0..1 */
    fun btnPosY(c: Context): Float = p(c).getFloat(K_POS_Y, 0.55f).coerceIn(0f, 1f)

    fun setBtnPosY(c: Context, v: Float) {
        p(c).edit().putFloat(K_POS_Y, v.coerceIn(0f, 1f)).apply()
    }

    /** 0 = left edge, 1 = right edge */
    fun btnEdge(c: Context): Int = p(c).getInt(K_EDGE, 1)

    fun setBtnEdge(c: Context, v: Int) {
        p(c).edit().putInt(K_EDGE, if (v == 0) 0 else 1).apply()
    }

    fun resetPosition(c: Context) {
        p(c).edit().putFloat(K_POS_Y, 0.55f).putInt(K_EDGE, 1).apply()
    }
}
