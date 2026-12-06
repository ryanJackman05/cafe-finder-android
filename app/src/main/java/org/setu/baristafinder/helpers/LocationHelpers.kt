package org.setu.baristafinder.helpers

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat

// Permissions needed for the device location (precise or approximate)
val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

// true if the user has granted either precise or approximate location
fun hasLocationPermission(context: Context): Boolean {
    return LOCATION_PERMISSIONS.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
}

// One-off current position, without asking for permission.
// Returns false (and never calls back) if permission hasn't been granted or location is turned off.
@SuppressLint("MissingPermission") // permission is checked by hasLocationPermission() first
fun requestCurrentLocation(context: Context, onLocation: (Location) -> Unit): Boolean {
    if (!hasLocationPermission(context)) return false

    val locationManager = context.getSystemService(LocationManager::class.java)
    val provider = listOf(
        LocationManager.FUSED_PROVIDER,
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER
    ).firstOrNull { locationManager.isProviderEnabled(it) } ?: return false

    locationManager.getCurrentLocation(provider, null, context.mainExecutor) { location ->
        if (location != null) onLocation(location)
    }
    return true
}
