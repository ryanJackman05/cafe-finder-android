package org.setu.baristafinder.views.home

import android.content.Intent
import org.setu.baristafinder.views.barista.AddEditActivity
import org.setu.baristafinder.views.baristalist.ListActivity
import org.setu.baristafinder.views.map.MapListActivity
import org.setu.baristafinder.views.settings.SettingsActivity

// Presenter for the home screen: only navigation, so it doesn't need the store.
class MainPresenter(private val view: MainActivity) {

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
