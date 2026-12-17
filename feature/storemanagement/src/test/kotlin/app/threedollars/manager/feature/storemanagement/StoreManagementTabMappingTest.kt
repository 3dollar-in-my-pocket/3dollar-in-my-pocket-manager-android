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

    @Test
    fun `TH1734_TC4_SNS_연동결과로_열리는_profileEdit_탭은_대표정보수정_화면이다`() {
        assertEquals(ScreenType.PROFILE_EDIT, StoreManagementTab.PROFILE_EDIT.toScreenType())
        assertEquals(StoreManagementTab.PROFILE_EDIT, StoreManagementTab.fromQueryValue("profile-edit"))
    }
}
