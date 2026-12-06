package app.threedollars.manager.feature.home

import com.naver.maps.geometry.LatLng
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

internal object AddressLookupPolicy {
    const val IDLE_DEBOUNCE_MILLIS = 700L
    const val MIN_MOVE_METERS = 30.0

    fun shouldLookup(lastLookup: GeoPoint?, target: GeoPoint): Boolean =
        lastLookup == null || lastLookup.distanceMetersTo(target) > MIN_MOVE_METERS

    fun plan(isOpen: Boolean, storeLocation: GeoPoint, cameraTarget: GeoPoint, lastLookup: GeoPoint?): AddressLookup? {
        val target = if (isOpen) storeLocation else cameraTarget
        if (!shouldLookup(lastLookup, target)) return null
        return AddressLookup(target = target, delayMillis = if (isOpen) 0L else IDLE_DEBOUNCE_MILLIS)
    }
}

internal data class AddressLookup(val target: GeoPoint, val delayMillis: Long)

internal data class GeoPoint(val latitude: Double, val longitude: Double) {
    fun distanceMetersTo(other: GeoPoint): Double {
        val deltaLatitude = Math.toRadians(other.latitude - latitude)
        val deltaLongitude = Math.toRadians(other.longitude - longitude)
        val haversine = sin(deltaLatitude / 2).pow(2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(other.latitude)) * sin(deltaLongitude / 2).pow(2)
        return 2 * EARTH_RADIUS_METERS * asin(sqrt(haversine))
    }

    private companion object {
        const val EARTH_RADIUS_METERS = 6_371_000.0
    }
}

internal fun LatLng.toGeoPoint() = GeoPoint(latitude = latitude, longitude = longitude)
