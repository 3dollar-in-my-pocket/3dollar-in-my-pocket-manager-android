package app.threedollars.manager.feature.home

import org.junit.Assert.assertFalse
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
}
