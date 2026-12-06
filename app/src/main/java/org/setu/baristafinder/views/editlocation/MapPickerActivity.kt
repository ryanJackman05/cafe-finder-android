package org.setu.baristafinder.views.editlocation

import org.setu.baristafinder.R

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.setu.baristafinder.helpers.LOCATION_PERMISSIONS
import org.setu.baristafinder.models.BaristaModel
import java.util.Locale

// View for the location picker: owns the MapView and defers all decisions to MapPickerPresenter
// MapPickerPresenter was not super necessary, but was done anyway for brevity and to keep Activity format consistent.
class MapPickerActivity : AppCompatActivity() {
    private lateinit var presenter: MapPickerPresenter

    private lateinit var map: MapView
    private var marker: Marker? = null
    private var myLocationMarker: Marker? = null
    private lateinit var myLocationButton: Button

    // location permission prompt (only an Activity can show it); the presenter decides what happens next
    private val locationPermissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            presenter.doLocationPermissionResult(results.values.any { it })
        }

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

        myLocationButton = findViewById(R.id.myLocationButton)
        myLocationButton.setOnClickListener {
            presenter.doUseMyLocation()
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

    fun showMyLocation(point: GeoPoint) {
        if (myLocationMarker == null) {
            myLocationMarker = Marker(map).apply {
                icon = ContextCompat.getDrawable(this@MapPickerActivity, R.drawable.ic_my_location)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = getString(R.string.my_location_title)
            }
            map.overlays.add(myLocationMarker)
        }

        myLocationMarker?.position = point
        // the exact value "Use My Location" will return
        myLocationMarker?.snippet = String.format(Locale.US, "%.6f, %.6f", point.latitude, point.longitude)
        myLocationButton.isEnabled = true
        map.invalidate()
    }

    fun showLocationSearching() {
        myLocationButton.isEnabled = false // re-enabled by showMyLocation once there's a position
    }

    fun requestLocationPermission() {
        locationPermissionRequest.launch(LOCATION_PERMISSIONS)
    }

    fun showMessage(@StringRes message: Int) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    fun showExistingMarkers(baristas: List<BaristaModel>) {
        val pinIcon = ContextCompat.getDrawable(this, R.drawable.ic_map_pin) // cup pin, shared by all markers

        baristas.forEach { barista ->
            val point = GeoPoint(
                barista.x, // latitude
                barista.y  // longitude
            )

            val marker = Marker(map).apply {
                icon = pinIcon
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
        presenter.startLocationUpdates()
    }

    override fun onPause() {
        presenter.stopLocationUpdates()
        map.onPause()
        super.onPause()
    }
}
