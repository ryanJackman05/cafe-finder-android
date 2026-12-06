package org.setu.baristafinder.views.settings

import android.content.Intent
import androidx.appcompat.app.AppCompatDelegate
import org.setu.baristafinder.main.AppData

// Presenter for the settings screen: saves/applies the theme choice and clears the barista store.
class SettingsPresenter(private val view: SettingsActivity) {

    private val app: AppData = view.application as AppData

    init {
        view.showThemeMode(app.settingsStore.themeMode)
    }

    fun doSetThemeMode(mode: Int) {
        if (mode == app.settingsStore.themeMode) return
        app.settingsStore.themeMode = mode
        AppCompatDelegate.setDefaultNightMode(mode) // open screens are recreated with the new theme
    }

    fun doClearAll() {
        app.baristaStore.deleteAll()

        // release the read access kept for images picked for saved baristas
        val resolver = view.contentResolver
        resolver.persistedUriPermissions.forEach {
            resolver.releasePersistableUriPermission(it.uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        view.showCleared()
    }

    fun doBack() {
        view.finish()
    }
}
