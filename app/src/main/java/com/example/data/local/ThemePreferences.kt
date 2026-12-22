package com.example.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Uygulama tek tasarım kimliği kullanır: "Neon Sinema" koyu tema. Açık tema kaldırıldı;
 * eski kurulumlarda kayıtlı "açık tema" tercihi yok sayılır ve koyuya çevrilir.
 * API (setDarkMode/toggleTheme) geriye dönük uyum için durur ama her zaman koyu kalır.
 */
object ThemePreferences {
    private const val PREFS_NAME = "ne_izlesek_theme_prefs"
    private const val KEY_IS_DARK_MODE = "is_dark_mode"

    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun init(context: Context) {
        val sharedPrefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!sharedPrefs.getBoolean(KEY_IS_DARK_MODE, true)) {
            sharedPrefs.edit().putBoolean(KEY_IS_DARK_MODE, true).apply()
        }
        _isDarkMode.value = true
    }

    @Suppress("UNUSED_PARAMETER")
    fun setDarkMode(isDark: Boolean) {
        _isDarkMode.value = true
    }

    fun toggleTheme(): Boolean = true
}
