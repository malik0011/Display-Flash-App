package com.malikstudios.best.display.flash.app.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Central place for all app settings stored in SharedPreferences.
 * Use applicationContext when initializing.
 */
object SettingsPreferences {

    private const val PREFS_NAME = "app_settings"
    private const val KEY_COLOR_TYPE = "color_type"
    private const val KEY_FLASH_TYPE = "flash_type"

    const val COLOR_WHITE = "white"
    const val COLOR_WARM = "warm"

    const val FLASH_BLOCK_LIGHT = "block_light"
    const val FLASH_CORNER_RIGHT = "corner_right"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    private fun requirePrefs(): SharedPreferences {
        return prefs ?: throw IllegalStateException("SettingsPreferences not initialized. Call init(context) in Application or MainActivity.")
    }

    fun getColorType(): String {
        return requirePrefs().getString(KEY_COLOR_TYPE, COLOR_WHITE) ?: COLOR_WHITE
    }

    fun setColorType(value: String) {
        requirePrefs().edit().putString(KEY_COLOR_TYPE, value).apply()
    }

    fun getFlashType(): String {
        return requirePrefs().getString(KEY_FLASH_TYPE, FLASH_BLOCK_LIGHT) ?: FLASH_BLOCK_LIGHT
    }

    fun setFlashType(value: String) {
        requirePrefs().edit().putString(KEY_FLASH_TYPE, value).apply()
    }

    /** Returns Android color int for the selected color type (for overlay background). */
    fun getFlashColorInt(): Int {
        return when (getColorType()) {
            COLOR_WARM -> 0xFFFFF4E6.toInt() // warm tone
            else -> 0xFFFFFFFF.toInt()       // white
        }
    }
}
