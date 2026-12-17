package app.threedollars.data.response

import app.threedollars.domain.dto.SnsLinkStatus
import app.threedollars.domain.dto.SnsPlatform
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SnsLinkResponseTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun fixture(name: String): String =
        checkNotNull(javaClass.classLoader?.getResourceAsStream(name)) { "fixture not found: $name" }
            .bufferedReader().use { it.readText() }

    @Test
    fun `TH1734_TC1_연결목록_응답이_플랫폼_상태_계정명으로_매핑되고_서버순서를_지킨다`() {
        val response = json.decodeFromString<SnsLinkListResponse>(fixture("snsLinkList.json"))

        val links = response.toDtos()

        assertEquals(listOf("1789234501234567890", "1789234509876543210", "1789234512345678901", "1789234588888888888"), links.map { it.snsLinkId })
        assertEquals(SnsPlatform.THREADS, links[0].platform)
        assertEquals(SnsLinkStatus.CONNECTED, links[0].status)
        assertEquals("my_store", links[0].username)
        assertEquals(SnsLinkStatus.EXPIRED, links[1].status)
        assertEquals(SnsPlatform.INSTAGRAM, links[2].platform)
    }

    @Test
    fun `TH1734_TC1_앱이_모르는_플랫폼은_목록에서_빼고_모르는_상태는_만료로_다룬다`() {
        val response = json.decodeFromString<SnsLinkListResponse>(fixture("snsLinkList.json"))

        val links = response.toDtos()

        assertEquals(false, links.any { it.username == "my_store_tt" })
        assertEquals(SnsLinkStatus.EXPIRED, links.first { it.username == "my_store_old" }.status)
    }

    @Test
    fun `TH1734_TC1_snsLinkId가_비어있으면_항목을_만들지_않는다`() {
        val response = SnsLinkResponse(snsLinkId = "", snsPlatform = "THREADS", status = "CONNECTED", username = "a")

        assertNull(response.toDtoOrNull())
    }
}
