package org.setu.baristafinder

import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.CopyrightOverlay
import org.setu.baristafinder.models.BaristaModel

class MapListActivity : AppCompatActivity() {
    private lateinit var mapView: MapView

    private lateinit var txtName: TextView
    private lateinit var txtInfo: TextView // may be updated with real desc (not address) later
    private lateinit var imgPlace: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_list)

        // Initialise views
        mapView = findViewById(R.id.mapList)
        txtName = findViewById(R.id.mapNameText)
        txtInfo = findViewById(R.id.mapInfoText)
        imgPlace = findViewById(R.id.mapImageView)

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Show map attribution
        mapView.overlays.add(CopyrightOverlay(this))

        // Load placemarks
        loadMarkers()
    }

    private fun loadMarkers() {

        val baristas = AppData.baristaStore.findAll()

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
                // Return true to consume the click
                true
            }

            mapView.overlays.add(marker)
        }

        // Centre map on first placemark
        baristas.firstOrNull()?.let { first ->

            mapView.controller.setZoom(12.0)

            mapView.controller.setCenter(
                GeoPoint(first.x, first.y)
            )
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

    override fun onResume() {
        super.onResume()
        mapView.onResume()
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

