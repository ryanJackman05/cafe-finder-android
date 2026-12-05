package org.setu.baristafinder.views.editlocation

import org.setu.baristafinder.R

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.setu.baristafinder.models.BaristaModel

// View for the location picker: owns the MapView and defers all decisions to MapPickerPresenter
// MapPickerPresenter was not super necessary, but was done anyway for brevity and to keep Activity format consistent.
class MapPickerActivity : AppCompatActivity() {
    private lateinit var presenter: MapPickerPresenter

    private lateinit var map: MapView
    private var marker: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map)

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        // created after the map is set up, since it positions the map straight away
        presenter = MapPickerPresenter(this)

        val receiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(point: GeoPoint): Boolean {
                presenter.doSelectPoint(point)
                return true
            }

            override fun longPressHelper(point: GeoPoint): Boolean {
                presenter.doSelectPoint(point)
                return true
            }
        }
        map.overlays.add(MapEventsOverlay(receiver))

        findViewById<Button>(R.id.confirmLocationButton).setOnClickListener {
            presenter.doConfirmLocation()
        }
    }

    // methods the presenter calls to update the screen
    fun centreOn(point: GeoPoint) {
        map.controller.setZoom(18.0)
        map.controller.setCenter(point)
    }

    fun showSelectedPoint(point: GeoPoint) {
        if (marker == null) {
            marker = Marker(map).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            }
            map.overlays.add(marker)
        }

        marker?.position = point
        marker?.title = "Selected location"
        map.invalidate()
    }

    fun showExistingMarkers(baristas: List<BaristaModel>) {
        baristas.forEach { barista ->
            val point = GeoPoint(
                barista.x, // latitude
                barista.y  // longitude
            )

            val marker = Marker(map).apply {
                position = point
                title = barista.name
                snippet = barista.address
                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )
            }

            map.overlays.add(marker)
        }

        map.invalidate()
    }

    // map lifecycle

    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        map.onPause()
        super.onPause()
    }
}
