package com.example.readvox.data

import android.content.Context
import com.example.readvox.model.UserPreferences

interface PreferencesCache {
    fun load(): UserPreferences
    fun save(preferences: UserPreferences)
}

class LocalPreferencesStore(context: Context) : PreferencesCache {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): UserPreferences {
        return UserPreferences(
            appLanguageTag = prefs.getString(KEY_APP_LANGUAGE, "en") ?: "en",
            speechLanguageTag = prefs.getString(KEY_SPEECH_LANGUAGE, "en-US") ?: "en-US",
            speechSpeed = prefs.getFloat(KEY_SPEECH_SPEED, 1.0f),
            speechPitch = prefs.getFloat(KEY_SPEECH_PITCH, 1.0f),
            fontSizeSp = prefs.getInt(KEY_FONT_SIZE_SP, 16),
            autoOcrEnabled = prefs.getBoolean(KEY_AUTO_OCR, false),
            darkMode = prefs.getBoolean(KEY_DARK_MODE, false),
            updatedAtMillis = prefs.getLong(KEY_UPDATED_AT, 0L)
        ).clamped()
    }

    override fun save(preferences: UserPreferences) {
        val clean = preferences.clamped()
        prefs.edit()
            .putString(KEY_APP_LANGUAGE, clean.appLanguageTag)
            .putString(KEY_SPEECH_LANGUAGE, clean.speechLanguageTag)
            .putFloat(KEY_SPEECH_SPEED, clean.speechSpeed)
            .putFloat(KEY_SPEECH_PITCH, clean.speechPitch)
            .putInt(KEY_FONT_SIZE_SP, clean.fontSizeSp)
            .putBoolean(KEY_AUTO_OCR, clean.autoOcrEnabled)
            .putBoolean(KEY_DARK_MODE, clean.darkMode)
            .putLong(KEY_UPDATED_AT, clean.updatedAtMillis)
            .apply()
    }

    companion object {
        const val PREFS_NAME = "readvox_preferences"
        private const val KEY_APP_LANGUAGE = "app_language"
        private const val KEY_SPEECH_LANGUAGE = "speech_language"
        private const val KEY_SPEECH_SPEED = "speech_speed"
        private const val KEY_SPEECH_PITCH = "speech_pitch"
        private const val KEY_FONT_SIZE_SP = "font_size_sp"
        private const val KEY_AUTO_OCR = "auto_ocr_enabled"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_UPDATED_AT = "prefs_updated_at"
    }
}
