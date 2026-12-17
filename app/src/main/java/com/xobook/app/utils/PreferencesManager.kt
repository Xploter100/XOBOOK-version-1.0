package com.xobook.app.utils

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("xobook_prefs", Context.MODE_PRIVATE)

    // Cuenta
    var isLoggedIn: Boolean
        get() = prefs.getBoolean("is_logged_in", false)
        set(value) = prefs.edit().putBoolean("is_logged_in", value).apply()

    var userEmail: String
        get() = prefs.getString("user_email", "") ?: ""
        set(value) = prefs.edit().putString("user_email", value).apply()

    var userName: String
        get() = prefs.getString("user_name", "") ?: ""
        set(value) = prefs.edit().putString("user_name", value).apply()

    var userHandle: String
        get() = prefs.getString("user_handle", "") ?: ""
        set(value) = prefs.edit().putString("user_handle", value).apply()

    var userAge: Int
        get() = prefs.getInt("user_age", 0)
        set(value) = prefs.edit().putInt("user_age", value).apply()

    var coins: Int
        get() = prefs.getInt("coins", 0)
        set(value) = prefs.edit().putInt("coins", value).apply()

    // Carpeta SAF
    var folderUri: String?
        get() = prefs.getString("folder_uri", null)
        set(value) = prefs.edit().putString("folder_uri", value).apply()

    // Diseño
    var selectedFont: String // "arial", "times", "fast_sans"
        get() = prefs.getString("selected_font", "fast_sans") ?: "fast_sans"
        set(value) = prefs.edit().putString("selected_font", value).apply()

    var fastSansBoldCount: Int // 1, 2 o 3
        get() = prefs.getInt("fast_sans_bold", 2)
        set(value) = prefs.edit().putInt("fast_sans_bold", value.coerceIn(1, 3)).apply()

    var isDarkTheme: Boolean
        get() = prefs.getBoolean("dark_theme", false)
        set(value) = prefs.edit().putBoolean("dark_theme", value).apply()

    var isBlackAndWhite: Boolean
        get() = prefs.getBoolean("bw_mode", false)
        set(value) = prefs.edit().putBoolean("bw_mode", value).apply()

    var isGrainEnabled: Boolean
        get() = prefs.getBoolean("grain_enabled", true)
        set(value) = prefs.edit().putBoolean("grain_enabled", value).apply()

    // Idioma
    var languageCode: String // "es" o "en"
        get() = prefs.getString("lang_code", "es") ?: "es"
        set(value) = prefs.edit().putString("lang_code", value).apply()

    // Ayuda al usuario
    var antiMotionEnabled: Boolean
        get() = prefs.getBoolean("anti_motion", false)
        set(value) = prefs.edit().putBoolean("anti_motion", value).apply()

    var colorBlindMode: String
        get() = prefs.getString("cb_mode", "NONE") ?: "NONE"
        set(value) = prefs.edit().putString("cb_mode", value).apply()

    var colorBlindIntensity: Int
        get() = prefs.getInt("cb_intensity", 50)
        set(value) = prefs.edit().putInt("cb_intensity", value.coerceIn(1, 100)).apply()

    // Progreso por libro
    fun getBookProgress(bookKey: String): Int =
        prefs.getInt("progress_$bookKey", 0)

    fun setBookProgress(bookKey: String, percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        val previous = getBookProgress(bookKey)
        prefs.edit().putInt("progress_$bookKey", clamped).apply()
        if (clamped == 100 && previous < 100) {
            coins += 5 // +5 monedas al llegar al 100%
        }
    }

    fun getCustomInfo(bookKey: String): String? =
        prefs.getString("info_$bookKey", null)

    fun setCustomInfo(bookKey: String, info: String) {
        prefs.edit().putString("info_$bookKey", info).apply()
    }

    fun logout() {
        isLoggedIn = false
    }
}
