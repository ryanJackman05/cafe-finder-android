package org.setu.baristafinder.views.editlocation

import android.annotation.SuppressLint
import android.app.Activity
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import org.osmdroid.util.GeoPoint
import org.setu.baristafinder.R
import org.setu.baristafinder.helpers.hasLocationPermission
import org.setu.baristafinder.main.AppData

// Presenter for the location picker: reads the starting point, tracks the selected point and the
// device's current location, and returns the chosen point to the caller (AddEditPresenter).
class MapPickerPresenter(private val view: MapPickerActivity) {

    private val app: AppData = view.application as AppData
    private var selectedPoint: GeoPoint? = null

    // device location: shown by the "You are here" marker and returned by doUseMyLocation()
    private val locationManager = view.getSystemService(LocationManager::class.java)
    private val locationListener = LocationListener { onLocationUpdate(it) }
    private var myLocation: GeoPoint? = null
    private var listening = false

    // AddEdit only passes a start point when editing an existing barista
    private val editing = view.intent.hasExtra("latitude")
    private var userPicked = false   // set once the user taps the map
    private var centredOnMe = false  // only follow the first location fix

    init {
        val lat = view.intent.getDoubleExtra("latitude", 52.245954)
        val lon = view.intent.getDoubleExtra("longitude", -7.139539)
        val start = GeoPoint(lat, lon)

        view.centreOn(start)
        select(start)
        view.showExistingMarkers(app.baristaStore.findAll())
    }

    fun doSelectPoint(point: GeoPoint) {
        userPicked = true
        select(point)
    }

    fun doConfirmLocation() {
        val point = selectedPoint ?: return
        returnLocation(point)
    }

    fun doUseMyLocation() {
        if (!hasLocationPermission(view)) {
            view.requestLocationPermission() // asked on first use, result comes back to doLocationPermissionResult
            return
        }
        val point = myLocation
        if (point == null) {
            if (!listening) startLocationUpdates(userRequested = true) // e.g. location was turned on since
            else view.showMessage(R.string.location_finding)
            return
        }
        returnLocation(point) // the same point the "You are here" marker shows
    }

    fun doLocationPermissionResult(granted: Boolean) {
        if (granted) {
            startLocationUpdates(userRequested = true)
        } else {
            view.showMessage(R.string.location_permission_needed)
        }
    }

    // called from the view's onResume; quietly does nothing until permission is granted
    @SuppressLint("MissingPermission") // permission is checked by hasLocationPermission() first
    fun startLocationUpdates(userRequested: Boolean = false) {
        if (listening || !hasLocationPermission(view)) return

        // platform fused provider (Android 12+) when available, otherwise GPS, then network
        val provider = listOf(
            LocationManager.FUSED_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER
        ).firstOrNull { locationManager.isProviderEnabled(it) }

        if (provider == null) {
            if (userRequested) view.showMessage(R.string.location_off)
            return
        }

        view.showLocationSearching()
        listening = true

        // show a recent last-known position straight away, if there is one
        locationManager.getLastKnownLocation(provider)
            ?.takeIf { System.currentTimeMillis() - it.time < 2 * 60 * 1000 }
            ?.let { onLocationUpdate(it) }

        locationManager.requestLocationUpdates(provider, 2000L, 0f, locationListener, Looper.getMainLooper())
    }

    // called from the view's onPause, so location isn't tracked in the background
    fun stopLocationUpdates() {
        if (!listening) return
        locationManager.removeUpdates(locationListener)
        listening = false
    }

    private fun onLocationUpdate(location: Location) {
        val point = GeoPoint(location.latitude, location.longitude)
        myLocation = point
        view.showMyLocation(point)

        // adding a new barista: start on the user's position the first time, unless they've already picked a spot
        if (!editing && !centredOnMe && !userPicked) {
            centredOnMe = true
            view.centreOn(point)
            select(point)
        }
    }

    private fun select(point: GeoPoint) {
        selectedPoint = point
        view.showSelectedPoint(point)
    }

    private fun returnLocation(point: GeoPoint) {
        val result = view.intent
            .putExtra("latitude", point.latitude)
            .putExtra("longitude", point.longitude)

        view.setResult(Activity.RESULT_OK, result)
        view.finish()
    }
}
