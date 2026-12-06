package org.setu.baristafinder.views.home

import android.content.Intent
import org.setu.baristafinder.main.AppData
import org.setu.baristafinder.views.barista.AddEditActivity
import org.setu.baristafinder.views.baristalist.ListActivity
import org.setu.baristafinder.views.map.MapListActivity
import org.setu.baristafinder.views.settings.SettingsActivity

// Presenter for the home screen: picks a random barista to suggest, and handles navigation.
class MainPresenter(private val view: MainActivity) {

    private val app: AppData = view.application as AppData

    // called from onResume, so the suggestion reflects any adds/deletes made elsewhere
    fun loadSuggestion() {
        val baristas = app.baristaStore.findAll()
        if (baristas.isEmpty()) {
            view.showNoBaristas()
        } else {
            view.showSuggestion(baristas.random())
        }
    }

    // Navigation methods
    fun doOpenList() {
        view.startActivity(Intent(view, ListActivity::class.java))
    }
    fun doOpenAdd() {
        view.startActivity(Intent(view, AddEditActivity::class.java))
    }
    fun doOpenMap() {
        view.startActivity(Intent(view, MapListActivity::class.java))
    }
    fun doOpenSettings() {
        view.startActivity(Intent(view, SettingsActivity::class.java))
    }
}
