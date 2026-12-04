package com.example.data.local

import android.content.Context
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * İlk açılıştaki "zevkini seç" ekranının gösterilip gösterilmeyeceği.
 * Robolectric testlerinde otomatik gösterilmez (testler ana ekrandan başlar); Ayarlar'dan her zaman açılabilir.
 */
object OnboardingPreferences {
    private const val PREFS = "ne_izlesek_onboarding_prefs"
    private const val KEY_DONE = "taste_onboarding_done_v1"

    private var prefs: android.content.SharedPreferences? = null
    private val _shouldShow = MutableStateFlow(false)
    val shouldShow: StateFlow<Boolean> = _shouldShow.asStateFlow()

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = sp
        _shouldShow.value = !sp.getBoolean(KEY_DONE, false) && Build.FINGERPRINT != "robolectric"
    }

    private const val KEY_KIND = "taste_kind_v2"
    private const val KEY_PLATFORMS = "taste_platforms_v2"

    /** İlk kullanımın 1. ve 3. adımı: içerik türü (`movies|series|both`) ve kullanılan platformlar. */
    fun saveBasics(kindId: String, platforms: Set<String>) {
        prefs?.edit()?.putString(KEY_KIND, kindId)?.putStringSet(KEY_PLATFORMS, platforms)?.apply()
    }

    fun savedKindId(): String? = prefs?.getString(KEY_KIND, null)

    fun savedPlatforms(): Set<String> = prefs?.getStringSet(KEY_PLATFORMS, null)?.toSet().orEmpty()

    fun markDone() {
        _shouldShow.value = false
        prefs?.edit()?.putBoolean(KEY_DONE, true)?.apply()
    }
}
