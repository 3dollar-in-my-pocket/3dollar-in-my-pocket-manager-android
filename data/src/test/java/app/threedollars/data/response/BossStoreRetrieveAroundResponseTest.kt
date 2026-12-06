package app.threedollars.data.response

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BossStoreRetrieveAroundResponseTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun fixtureData(name: String): String {
        val raw = checkNotNull(javaClass.classLoader?.getResourceAsStream(name)) { "fixture not found: $name" }
            .bufferedReader().use { it.readText() }
        return json.parseToJsonElement(raw).jsonObject.getValue("data").toString()
    }

    @Test
    fun `TH1679_TC9_주변_가게_응답의_평점과_주소가_DTO로_매핑된다`() {
        val responses = json.decodeFromString<List<BossStoreRetrieveAroundResponse>>(fixtureData("bossStoresAround.json"))

        val dto = responses.toDto().first()

        assertEquals("100167", dto.bossStoreId)
        assertEquals(4.7, dto.rating!!, 0.0)
        assertEquals("경기도 군포시 산본동 1167", dto.address?.fullAddress)
        assertEquals(listOf("카페/디저트", "기타"), dto.categories.map { it.name })
        assertEquals("OPEN", dto.openStatus.status)
    }

    @Test
    fun `TH1679_TC9_평점과_주소가_없어도_파싱된다`() {
        val responses = json.decodeFromString<List<BossStoreRetrieveAroundResponse>>(
            """[{"bossStoreId":"1","name":"a","openStatus":{"status":"CLOSED"}}]"""
        )

        val dto = responses.toDto().first()

        assertNull(dto.rating)
        assertNull(dto.address)
    }
}
