package org.setu.baristafinder.views.map

import android.content.Intent
import org.osmdroid.util.GeoPoint
import org.setu.baristafinder.main.AppData
import org.setu.baristafinder.models.BaristaModel
import org.setu.baristafinder.views.barista.AddEditActivity
import org.setu.baristafinder.views.baristalist.ListActivity
import org.setu.baristafinder.views.home.MainActivity

// Presenter for the map screen: loads the baristas, decides how the map should be framed,
// and tracks which barista is selected.
class MapListPresenter(private val view: MapListActivity) {

    private val app: AppData = view.application as AppData
    private var currentBaristaId: Long = -1

    // The list may have changed while away (edit/delete), so start fresh
    fun loadBaristas() {
        currentBaristaId = -1
        view.showNoSelection()

        val baristas = app.baristaStore.findAll()
        view.showMarkers(baristas) // replaces markers from a previous load

        // Nothing saved yet: show a default view and placeholder text, no markers
        if (baristas.isEmpty()) {
            view.showEmptyMap()
            return
        }

        val points = baristas.map { GeoPoint(it.x, it.y) }

        if (points.distinct().size == 1) {
            // prevent map trying to fit to a 0x0 box
            view.centreOn(points.first())
        } else {
            view.fitTo(points)
        }
    }

    // on clicking a map marker
    fun doSelectBarista(barista: BaristaModel) {
        currentBaristaId = barista.id
        view.showBaristaInfo(barista)
    }

    // on clicking the top-left edit button
    fun doEditSelected() { // initialise editing
        val intent =
            Intent(view, AddEditActivity::class.java)
        intent.putExtra("id", currentBaristaId)

        view.startActivity(intent)
    }

    // bottom navigation
    fun doOpenList() {
        view.startActivity(Intent(view, ListActivity::class.java))
    }
    fun doOpenAdd() {
        view.startActivity(Intent(view, AddEditActivity::class.java))
    }
    fun doOpenHome() {
        view.startActivity(Intent(view, MainActivity::class.java))
    }
}
