package org.setu.baristafinder.main

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import org.setu.baristafinder.models.BaristaStore
import org.setu.baristafinder.models.SettingsStore
import java.io.File

// Application subclass: Android creates this before any activity whenever the app process starts,
// so the store is always ready, whichever screen is opened first (e.g. after the process is killed).
class AppData : Application() {
    lateinit var baristaStore: BaristaStore
        private set
    lateinit var settingsStore: SettingsStore
        private set

    override fun onCreate() {
        super.onCreate()
        baristaStore = BaristaStore(
            File(filesDir, "barista_list.json")
        )
        settingsStore = SettingsStore(this)

        // apply the saved light/dark/system choice before any screen opens
        AppCompatDelegate.setDefaultNightMode(settingsStore.themeMode)
    }
}
