package org.setu.baristafinder.models

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

// Small key-value store for app settings, saved in SharedPreferences
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    // one of AppCompatDelegate.MODE_NIGHT_NO / MODE_NIGHT_YES / MODE_NIGHT_FOLLOW_SYSTEM
    var themeMode: Int
        get() = prefs.getInt(KEY_THEME_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        set(value) = prefs.edit().putInt(KEY_THEME_MODE, value).apply()

    private companion object {
        const val KEY_THEME_MODE = "theme_mode"
    }
}
