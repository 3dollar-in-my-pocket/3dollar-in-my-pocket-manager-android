package app.threedollars.manager.feature.home.model

import app.threedollars.domain.dto.AddressDto
import app.threedollars.domain.dto.BossStoreRetrieveAroundDto
import app.threedollars.domain.dto.CategoriesDto
import app.threedollars.domain.dto.OpenStatusDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BossStoreRetrieveAroundVoTest {

    @Test
    fun `TH1679_TC10_거리는_1km_미만이면_m_이상이면_소수_한자리_km로_보인다`() {
        assertEquals("0m", BossStoreRetrieveAroundVo(distanceMeters = 0).displayDistance)
        assertEquals("999m", BossStoreRetrieveAroundVo(distanceMeters = 999).displayDistance)
        assertEquals("1.0km", BossStoreRetrieveAroundVo(distanceMeters = 1000).displayDistance)
        assertEquals("2.3km", BossStoreRetrieveAroundVo(distanceMeters = 2345).displayDistance)
    }

    @Test
    fun `TH1679_TC10_거리를_모르면_거리를_숨긴다`() {
        assertEquals("", BossStoreRetrieveAroundVo(distanceMeters = -1).displayDistance)
    }

    @Test
    fun `TH1679_TC11_평점은_소수_한자리로_보인다`() {
        assertEquals("4.7", BossStoreRetrieveAroundVo(rating = 4.7).displayRating)
        assertEquals("4.0", BossStoreRetrieveAroundVo(rating = 4.0).displayRating)
        assertEquals("0.0", BossStoreRetrieveAroundVo().displayRating)
    }

    @Test
    fun `TH1679_TC11_카테고리는_최대_2개까지_보인다`() {
        val store = BossStoreRetrieveAroundVo(categoryNames = listOf("카페/디저트", "기타", "분식"))

        assertEquals("카페/디저트 · 기타", store.displayCategories)
    }

    @Test
    fun `TH1679_TC12_영업_중인_주변_가게는_영업_중으로_매핑된다`() {
        val dto = BossStoreRetrieveAroundDto(
            bossStoreId = "100167",
            name = "ddd",
            openStatus = OpenStatusDto(status = "OPEN"),
            categories = listOf(CategoriesDto(name = "카페/디저트"), CategoriesDto(name = null)),
            rating = 4.7,
            distance = 120,
            address = AddressDto("경기도 군포시 산본동 1167"),
        )

        val vo = dto.dtoToVo()

        assertTrue(vo.isOpen)
        assertEquals(listOf("카페/디저트"), vo.categoryNames)
        assertEquals(4.7, vo.rating, 0.0)
        assertEquals("120m", vo.displayDistance)
        assertEquals("경기도 군포시 산본동 1167", vo.address)
    }

    @Test
    fun `TH1679_TC12_값이_빠진_주변_가게는_준비_중과_기본값으로_매핑된다`() {
        val vo = BossStoreRetrieveAroundDto(openStatus = OpenStatusDto(status = "CLOSED")).dtoToVo()

        assertFalse(vo.isOpen)
        assertEquals("", vo.displayDistance)
        assertEquals("0.0", vo.displayRating)
        assertEquals("", vo.address)
    }
}
