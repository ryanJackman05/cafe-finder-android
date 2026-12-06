package org.setu.baristafinder.views.map

import org.setu.baristafinder.R

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.bottomnavigation.BottomNavigationView

import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.CopyrightOverlay
import org.setu.baristafinder.models.BaristaModel

// consts for map logic
private val DEFAULT_CENTER = GeoPoint(53.35, -7.7) // centre of Ireland
private val DEFAULT_ZOOM = 7.0
private val SINGLE_MARKER_ZOOM = 15.0
private val FIT_PADDING_PX = 100

// View for the map screen: owns the MapView and its lifecycle, and defers all decisions to MapListPresenter
class MapListActivity : AppCompatActivity() {
    private lateinit var presenter: MapListPresenter

    private lateinit var mapView: MapView // OSM mapview

    private lateinit var editButton: Button
    private lateinit var txtName: TextView
    private lateinit var txtInfo: TextView // may be updated with real desc (not address) later
    private lateinit var imgPlace: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_list)

        // Initialise views
        mapView = findViewById(R.id.mapList)
        editButton = findViewById(R.id.map_editBarista)
        txtName = findViewById(R.id.mapNameText)
        txtInfo = findViewById(R.id.mapInfoText)
        imgPlace = findViewById(R.id.mapImageView)

        presenter = MapListPresenter(this)

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Show map attribution
        mapView.overlays.add(CopyrightOverlay(this))

        editButton.setOnClickListener {
            presenter.doEditSelected()
        }

        val bottomNavigation =
            findViewById<BottomNavigationView>(
                R.id.mapNavBar
            )

        bottomNavigation.setOnItemSelectedListener { item ->

            when (item.itemId) {

                R.id.m_viewSaved -> {
                    presenter.doOpenList()
                    true
                }

                R.id.m_addNew -> {
                    presenter.doOpenAdd()
                    true
                }

                R.id.m_viewMap -> {
                    presenter.doOpenHome()
                    true
                }

                else -> false
            }
        }

        // Markers are loaded in onResume, which also runs straight after onCreate
    }

    // methods the presenter calls to update the screen
    fun showMarkers(baristas: List<BaristaModel>) {

        // Remove markers from a previous load, keeping other overlays (e.g. copyright)
        mapView.overlays.removeAll { it is Marker }

        val pinIcon = ContextCompat.getDrawable(this, R.drawable.ic_map_pin) // cup pin, shared by all markers

        baristas.forEach { barista ->

            val marker = Marker(mapView) //osm.Marker
            marker.icon = pinIcon

            marker.position = GeoPoint(
                barista.x,
                barista.y
            )
            marker.title = barista.name
            marker.snippet = barista.address

            marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // Handle marker selection
            marker.setOnMarkerClickListener { _, _ ->
                presenter.doSelectBarista(barista)
                // Return true to consume the click
                true
            }

            mapView.overlays.add(marker)
        }

        mapView.invalidate()
    }

    fun showEmptyMap() {
        mapView.controller.setZoom(DEFAULT_ZOOM)
        mapView.controller.setCenter(DEFAULT_CENTER)
        txtName.text = "No baristas saved"
        txtInfo.text = "Add a barista to see it on the map" // todo check if should be replaced with string.xml declaration or equivalent
        imgPlace.setImageDrawable(null)
        mapView.invalidate()
    }

    fun centreOn(point: GeoPoint) {
        mapView.controller.setZoom(SINGLE_MARKER_ZOOM)
        mapView.controller.setCenter(point)
        mapView.invalidate()
    }

    // fir map view to current points
    fun fitTo(points: List<GeoPoint>) {
        val box = BoundingBox.fromGeoPointsSafe(points) // method suggested by Claude AI
        if (mapView.isLayoutOccurred) {
            // Returning to the screen: the map already has a size, so fit now
            mapView.zoomToBoundingBox(box, false, FIT_PADDING_PX)
        } else {
            mapView.addOnFirstLayoutListener { _, _, _, _, _ -> // _ unused parameter placeholder
                mapView.zoomToBoundingBox(box, false, FIT_PADDING_PX)
            }
        }
        mapView.invalidate()
    }

    fun showBaristaInfo(barista: BaristaModel) {

        txtName.text = barista.name
        txtInfo.text = barista.address

        if (barista.imageUri != null) {
            imgPlace.setImageURI(
                Uri.parse(barista.imageUri)
            )
        } else {
            imgPlace.setImageDrawable(null)
        }

        editButton.isEnabled = true
    }

    fun showNoSelection() {
        editButton.isEnabled = false
        txtName.text = "Select a barista"
        txtInfo.text = ""
        imgPlace.setImageDrawable(null)
    }

    // map lifecycle
    override fun onResume() {
        super.onResume()
        mapView.onResume()
        presenter.loadBaristas()
    }
    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }
    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }
    override fun onLowMemory() {
        super.onLowMemory()

        mapView.tileProvider.clearTileCache()
        mapView.invalidate()
    }
}
