package app.threedollars.manager.feature.storemanagement

import app.threedollars.common.StoreManagementTab
import org.junit.Assert.assertEquals
import org.junit.Test

class StoreManagementTabMappingTest {

    @Test
    fun `TH1698_TC4_딥링크_tab값이_가게관리_화면종류로_바뀐다`() {
        val expected = mapOf(
            StoreManagementTab.INFO to ScreenType.STORE_INFO,
            StoreManagementTab.REVIEWS to ScreenType.REVIEW_INFO,
            StoreManagementTab.NEWS to ScreenType.STORE_POST,
            StoreManagementTab.MESSAGES to ScreenType.MESSAGE,
            StoreManagementTab.COUPONS to ScreenType.COUPON,
        )

        expected.forEach { (tab, screenType) -> assertEquals(screenType, tab.toScreenType()) }
    }
}
