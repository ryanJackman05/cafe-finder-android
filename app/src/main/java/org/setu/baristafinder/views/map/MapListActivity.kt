package org.setu.baristafinder.views.map

import org.setu.baristafinder.views.barista.AddEditActivity
import org.setu.baristafinder.views.baristalist.ListActivity
import org.setu.baristafinder.views.home.MainActivity
import org.setu.baristafinder.main.AppData
import org.setu.baristafinder.R

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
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
class MapListActivity : AppCompatActivity() {
    private lateinit var mapView: MapView

    private lateinit var editButton: Button
    private lateinit var txtName: TextView
    private lateinit var txtInfo: TextView // may be updated with real desc (not address) later
    private lateinit var imgPlace: ImageView

    private var currentBaristaId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_list)

        // Initialise views
        mapView = findViewById(R.id.mapList)
        editButton = findViewById(R.id.map_editBarista)
        txtName = findViewById(R.id.mapNameText)
        txtInfo = findViewById(R.id.mapInfoText)
        imgPlace = findViewById(R.id.mapImageView)

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Show map attribution
        mapView.overlays.add(CopyrightOverlay(this))

        editButton.setOnClickListener { // initialise editing
            val intent =
                Intent(this, AddEditActivity::class.java)
            intent.putExtra("id", currentBaristaId)

            startActivity(intent)
        }

        // Markers are loaded in onResume, which also runs straight after onCreate
    }

    private fun loadMarkers() {

        // Remove markers from a previous load, keeping other overlays (e.g. copyright)
        mapView.overlays.removeAll { it is Marker }

        val baristas = AppData.baristaStore.findAll()

        // Nothing saved yet: show a default view and placeholder text, no markers
        if (baristas.isEmpty()) {
            mapView.controller.setZoom(DEFAULT_ZOOM)
            mapView.controller.setCenter(DEFAULT_CENTER)
            txtName.text = "No baristas saved"
            txtInfo.text = "Add a barista to see it on the map" // todo check if should be replaced with string.xml declaration or equivalent
            imgPlace.setImageDrawable(null)
            mapView.invalidate()
            return
        }

        baristas.forEach { barista ->

            val position = GeoPoint(
                barista.x,
                barista.y
            )

            val marker = Marker(mapView) //osm.Marker

            marker.position = position
            marker.title = barista.name
            marker.snippet = barista.address

            marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // Handle marker selection
            marker.setOnMarkerClickListener { clickedMarker, _ ->

                displayPlace(barista)
                currentBaristaId = barista.id
                editButton.isEnabled = true
                // Return true to consume the click
                true
            }

            val bottomNavigation =
                findViewById<BottomNavigationView>(
                    R.id.mapNavBar
                )

            bottomNavigation.setOnItemSelectedListener { item ->

                when (item.itemId) {

                    R.id.m_viewSaved -> {
                        startActivity(
                            Intent(this, ListActivity::class.java)
                        )
                        true
                    }

                    R.id.m_addNew -> {
                        startActivity(
                            Intent(this, AddEditActivity::class.java)
                        )
                        true
                    }

                    R.id.m_viewMap -> {
                        startActivity(
                            Intent(this, MainActivity::class.java)
                        )
                        true
                    }

                    else -> false
                }
            }

            mapView.overlays.add(marker)
        }

        // grab map
        val points = baristas.map { GeoPoint(it.x, it.y) }

        if (points.distinct().size == 1) {
            // prevent map trying to fit to a 0x0 box
            mapView.controller.setZoom(SINGLE_MARKER_ZOOM)
            mapView.controller.setCenter(points.first())
        } else {

            val box = BoundingBox.fromGeoPointsSafe(points) // method suggested by Claude AI
            if (mapView.isLayoutOccurred) {
                // Returning to the screen: the map already has a size, so fit now
                mapView.zoomToBoundingBox(box, false, FIT_PADDING_PX)
            } else {
                mapView.addOnFirstLayoutListener { _, _, _, _, _ -> // _ unused parameter placeholder
                    mapView.zoomToBoundingBox(box, false, FIT_PADDING_PX)
                }
            }
        }

        mapView.invalidate()
    }

    private fun displayPlace(barista: BaristaModel) {

        txtName.text = barista.name
        txtInfo.text = barista.address

        if (barista.imageUri != null) {
            imgPlace.setImageURI(
                Uri.parse(barista.imageUri)
            )
        } else {
            imgPlace.setImageDrawable(null)
        }
    }

    private fun clearSelection() {
        currentBaristaId = -1
        editButton.isEnabled = false
        txtName.text = "Select a barista"
        txtInfo.text = ""
        imgPlace.setImageDrawable(null)
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()

        // The list may have changed while away (edit/delete), so start fresh
        clearSelection()
        loadMarkers()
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

