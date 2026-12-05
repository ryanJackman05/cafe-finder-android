package org.setu.baristafinder.views.editlocation

import android.app.Activity
import org.osmdroid.util.GeoPoint
import org.setu.baristafinder.main.AppData

// Presenter for the location picker: reads the starting point, tracks the selected point,
// and returns it to the caller (AddEditPresenter) on confirm.
class MapPickerPresenter(private val view: MapPickerActivity) {

    private val app: AppData = view.application as AppData
    private var selectedPoint: GeoPoint? = null

    init {
        val lat = view.intent.getDoubleExtra("latitude", 52.245954)
        val lon = view.intent.getDoubleExtra("longitude", -7.139539)
        val start = GeoPoint(lat, lon)

        view.centreOn(start)
        doSelectPoint(start)
        view.showExistingMarkers(app.baristaStore.findAll())
    }

    fun doSelectPoint(point: GeoPoint) {
        selectedPoint = point
        view.showSelectedPoint(point)
    }

    fun doConfirmLocation() {
        val point = selectedPoint ?: return
        val result = view.intent
            .putExtra("latitude", point.latitude)
            .putExtra("longitude", point.longitude)

        view.setResult(Activity.RESULT_OK, result)
        view.finish()
    }
}
