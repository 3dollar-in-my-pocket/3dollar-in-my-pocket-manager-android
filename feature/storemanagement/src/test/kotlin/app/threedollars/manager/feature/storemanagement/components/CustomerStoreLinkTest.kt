package app.threedollars.manager.feature.storemanagement.components

import org.junit.Assert.assertEquals
import org.junit.Test

class CustomerStoreLinkTest {

    @Test
    fun `TH1679_TC40_dev_빌드는_dev_유저앱과_dev_웹_링크로_간다`() {
        val link = CustomerStoreLink.of(storeId = "100167", isDevBuild = true)

        assertEquals("com.zion830.threedollars.dev", link.userAppPackage)
        assertEquals("dollars://store?storeId=100167&view=expanded", link.appUri)
        assertEquals("https://app.dev.threedollars.co.kr/store?storeId=100167&view=expanded", link.webUrl)
    }

    @Test
    fun `TH1679_TC40_운영_빌드는_운영_유저앱과_운영_웹_링크로_간다`() {
        val link = CustomerStoreLink.of(storeId = "100167", isDevBuild = false)

        assertEquals("com.zion830.threedollars", link.userAppPackage)
        assertEquals("https://app.threedollars.co.kr/store?storeId=100167&view=expanded", link.webUrl)
    }
}
