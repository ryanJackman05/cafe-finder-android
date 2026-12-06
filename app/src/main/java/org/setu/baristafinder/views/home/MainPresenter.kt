package org.setu.baristafinder.views.home

import android.content.Intent
import android.location.Location
import org.setu.baristafinder.helpers.requestCurrentLocation
import org.setu.baristafinder.main.AppData
import org.setu.baristafinder.models.BaristaModel
import org.setu.baristafinder.views.barista.AddEditActivity
import org.setu.baristafinder.views.baristalist.ListActivity
import org.setu.baristafinder.views.map.MapListActivity
import org.setu.baristafinder.views.settings.SettingsActivity

// Presenter for the home screen: picks a random barista to suggest, and handles navigation.
class MainPresenter(private val view: MainActivity) {

    private val app: AppData = view.application as AppData
    private var suggestion: BaristaModel? = null

    // called from onResume, so the suggestion reflects any adds/deletes made elsewhere
    fun loadSuggestion() {
        val baristas = app.baristaStore.findAll()
        view.clearDistance()

        if (baristas.isEmpty()) {
            suggestion = null
            view.showNoBaristas()
            return
        }

        val barista = baristas.random()
        suggestion = barista
        view.showSuggestion(barista)

        // only shown if location permission was already granted (e.g. in the map picker) and location is on
        requestCurrentLocation(view) { location ->
            if (suggestion != barista) return@requestCurrentLocation // a newer suggestion was picked meanwhile
            val target = Location("").apply {
                latitude = barista.x
                longitude = barista.y
            }
            view.showDistance(Math.round(location.distanceTo(target)))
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
