package app.threedollars.manager.feature.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AddressLookupPolicyTest {

    private val origin = GeoPoint(latitude = 37.2849, longitude = 127.0446)

    @Test
    fun `TH1679_TC13_첫_조회는_항상_주소를_조회한다`() {
        assertTrue(AddressLookupPolicy.shouldLookup(lastLookup = null, target = origin))
    }

    @Test
    fun `TH1679_TC13_30m_이내로_움직이면_주소를_다시_조회하지_않는다`() {
        val nearby = GeoPoint(latitude = origin.latitude + 0.0002, longitude = origin.longitude)

        assertFalse(AddressLookupPolicy.shouldLookup(lastLookup = origin, target = nearby))
    }

    @Test
    fun `TH1679_TC13_30m_넘게_움직이면_주소를_다시_조회한다`() {
        val far = GeoPoint(latitude = origin.latitude + 0.0005, longitude = origin.longitude)

        assertTrue(AddressLookupPolicy.shouldLookup(lastLookup = origin, target = far))
    }

    @Test
    fun `TH1679_TC13_영업_전에는_지도_가운데를_0_7초_뒤에_조회한다`() {
        val cameraTarget = GeoPoint(latitude = origin.latitude + 0.001, longitude = origin.longitude)

        val lookup = AddressLookupPolicy.plan(isOpen = false, storeLocation = origin, cameraTarget = cameraTarget, lastLookup = origin)

        assertEquals(AddressLookup(target = cameraTarget, delayMillis = 700L), lookup)
    }

    @Test
    fun `TH1679_TC18_영업_중에는_지도를_옮겨도_영업_위치를_바로_조회한다`() {
        val storeLocation = GeoPoint(latitude = origin.latitude + 0.001, longitude = origin.longitude)
        val cameraTarget = GeoPoint(latitude = origin.latitude + 0.01, longitude = origin.longitude)

        val lookup = AddressLookupPolicy.plan(isOpen = true, storeLocation = storeLocation, cameraTarget = cameraTarget, lastLookup = origin)

        assertEquals(AddressLookup(target = storeLocation, delayMillis = 0L), lookup)
    }

    @Test
    fun `TH1679_TC18_영업_위치를_이미_조회했으면_지도를_옮겨도_다시_조회하지_않는다`() {
        val cameraTarget = GeoPoint(latitude = origin.latitude + 0.01, longitude = origin.longitude)

        val lookup = AddressLookupPolicy.plan(isOpen = true, storeLocation = origin, cameraTarget = cameraTarget, lastLookup = origin)

        assertNull(lookup)
    }
}
