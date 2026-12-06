package app.threedollars.manager.deeplink

import app.threedollars.common.StoreManagementTab
import app.threedollars.manager.navigation.factory.TabType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ManagerDeepLinkTest {

    @Test
    fun `TH1698_TC1_home경로면_홈탭으로_이동한다`() {
        val deepLink = ManagerDeepLink.parse(scheme = "dollars-manager", path = "home", tabQuery = null)

        assertEquals(ManagerDeepLink.Home, deepLink)
        assertEquals(TabType.HOME, deepLink?.mainTab)
    }

    @Test
    fun `TH1698_TC2_storePreferences경로면_홈탭의_영업설정으로_이동한다`() {
        val deepLink = ManagerDeepLink.parse(scheme = "dollars-manager-dev", path = "store-preferences", tabQuery = null)

        assertEquals(ManagerDeepLink.StorePreferences, deepLink)
        assertEquals(TabType.HOME, deepLink?.mainTab)
    }

    @Test
    fun `TH1698_TC3_my경로면_설정탭으로_이동한다`() {
        val deepLink = ManagerDeepLink.parse(scheme = "dollars-manager", path = "my", tabQuery = null)

        assertEquals(ManagerDeepLink.My, deepLink)
        assertEquals(TabType.SETTING, deepLink?.mainTab)
    }

    @Test
    fun `TH1698_TC4_store경로의_tab값마다_가게관리_화면종류를_고른다`() {
        val expected = mapOf(
            "info" to StoreManagementTab.INFO,
            "reviews" to StoreManagementTab.REVIEWS,
            "news" to StoreManagementTab.NEWS,
            "messages" to StoreManagementTab.MESSAGES,
            "coupons" to StoreManagementTab.COUPONS,
        )

        expected.forEach { (query, tab) ->
            val deepLink = ManagerDeepLink.parse(scheme = "dollars-manager", path = "store", tabQuery = query)
            assertEquals(ManagerDeepLink.StoreManagement(tab), deepLink)
            assertEquals(TabType.STORE_MANAGEMENT, deepLink?.mainTab)
        }
    }

    @Test
    fun `TH1698_TC5_store경로에_tab이_없거나_모르는값이면_가게정보로_간다`() {
        val withoutTab = ManagerDeepLink.parse(scheme = "dollars-manager", path = "store", tabQuery = null)
        val unknownTab = ManagerDeepLink.parse(scheme = "dollars-manager", path = "store", tabQuery = "unknown")
        val upperCaseTab = ManagerDeepLink.parse(scheme = "dollars-manager", path = "store", tabQuery = "COUPONS")

        assertEquals(ManagerDeepLink.StoreManagement(StoreManagementTab.INFO), withoutTab)
        assertEquals(ManagerDeepLink.StoreManagement(StoreManagementTab.INFO), unknownTab)
        assertEquals(ManagerDeepLink.StoreManagement(StoreManagementTab.INFO), upperCaseTab)
    }

    @Test
    fun `TH1698_TC7_기존_reviewList경로는_가게관리_리뷰통계로_간다`() {
        val deepLink = ManagerDeepLink.parse(scheme = "dollars-manager", path = "reviewList", tabQuery = null)

        assertEquals(ManagerDeepLink.StoreManagement(StoreManagementTab.REVIEWS), deepLink)
    }

    @Test
    fun `TH1698_TC8_모르는경로나_다른스킴이면_이동하지_않는다`() {
        assertNull(ManagerDeepLink.parse(scheme = "dollars-manager", path = "unknown", tabQuery = null))
        assertNull(ManagerDeepLink.parse(scheme = "dollars-manager", path = null, tabQuery = null))
        assertNull(ManagerDeepLink.parse(scheme = "https", path = "home", tabQuery = null))
        assertNull(ManagerDeepLink.parse(scheme = null, path = "home", tabQuery = null))
    }

    @Test
    fun `TH1698_TC9_MainActivity_extra로_넘긴_탭과_하위화면이_그대로_복원된다`() {
        val deepLinks = listOf(
            ManagerDeepLink.Home,
            ManagerDeepLink.StorePreferences,
            ManagerDeepLink.My,
        ) + StoreManagementTab.entries.map { ManagerDeepLink.StoreManagement(it) }

        deepLinks.forEach { deepLink ->
            val restored = ManagerDeepLink.fromExtras(mainTab = deepLink.mainTab.name, subScreen = deepLink.subScreen)
            assertEquals(deepLink, restored)
        }
    }

    @Test
    fun `TH1698_TC9_extra가_없거나_모르는_탭이면_이동하지_않는다`() {
        assertNull(ManagerDeepLink.fromExtras(mainTab = null, subScreen = null))
        assertNull(ManagerDeepLink.fromExtras(mainTab = "UNKNOWN", subScreen = null))
        assertNull(ManagerDeepLink.fromExtras(mainTab = TabType.AI.name, subScreen = null))
    }
}
