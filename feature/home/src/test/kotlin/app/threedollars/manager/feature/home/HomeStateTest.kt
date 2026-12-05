package app.threedollars.manager.feature.home

import app.threedollars.domain.dto.StorePreferenceDto
import app.threedollars.manager.feature.home.model.BossStoreRetrieveAroundVo
import com.naver.maps.geometry.LatLng
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeStateTest {

    private val stores = listOf(
        BossStoreRetrieveAroundVo(bossStoreId = "1", name = "a"),
        BossStoreRetrieveAroundVo(bossStoreId = "2", name = "b"),
    )

    private fun homeState(showOtherStores: Boolean = false): HomeState {
        val origin = LatLng(37.2849, 127.0446)
        return HomeState(
            openLocation = origin,
            location = origin,
            currentLocation = origin,
            bossStoreRetrieveArounds = stores,
            showOtherStores = showOtherStores,
        )
    }

    @Test
    fun `TH1679_TC14_다른_가게_보기를_켠_상태에서_마커를_누르면_그_가게가_선택된다`() {
        val state = homeState().toggleOtherStores()

        val next = state.selectAroundStore("2")

        assertEquals("b", next.selectedAroundStore?.name)
    }

    @Test
    fun `TH1679_TC14_지도를_누르면_선택이_풀린다`() {
        val state = homeState(showOtherStores = true).selectAroundStore("1")

        val next = state.clearAroundStoreSelection()

        assertNull(next.selectedAroundStore)
    }

    @Test
    fun `TH1679_TC14_다른_가게_보기를_끄면_선택도_풀린다`() {
        val state = homeState(showOtherStores = true).selectAroundStore("1")

        val next = state.toggleOtherStores()

        assertFalse(next.showOtherStores)
        assertNull(next.selectedAroundStoreId)
        assertNull(next.selectedAroundStore)
    }

    @Test
    fun `TH1679_TC15_자동_변경이_꺼져_있으면_설정_안내가_보인다`() {
        val state = AutoOpenCloseState().withPreference(StorePreferenceDto(autoOpenCloseControl = false))

        assertTrue(state.showSettingGuide)
    }

    @Test
    fun `TH1679_TC15_자동_변경이_켜져_있거나_설정을_아직_못_불러왔으면_안내가_안_보인다`() {
        val autoOn = AutoOpenCloseState().withPreference(StorePreferenceDto(autoOpenCloseControl = true))

        assertFalse(autoOn.showSettingGuide)
        assertFalse(AutoOpenCloseState().showSettingGuide)
    }

    @Test
    fun `TH1679_TC18_영업_위치가_있으면_가게_마커는_영업_위치에_놓인다`() {
        val openLocation = LatLng(37.3692, 126.9325)

        val state = homeState().copy(openLocation = openLocation)

        assertEquals(openLocation, state.storeMarkerLocation)
    }

    @Test
    fun `TH1679_TC18_영업_위치를_모르면_가게_마커는_현재_위치에_놓인다`() {
        val state = homeState().copy(openLocation = null)

        assertEquals(state.currentLocation, state.storeMarkerLocation)
    }
}
