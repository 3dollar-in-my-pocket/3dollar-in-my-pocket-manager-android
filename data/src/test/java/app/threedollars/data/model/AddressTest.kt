package app.threedollars.data.model

import app.threedollars.domain.dto.AddressDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class AddressTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun fixture(name: String): String =
        checkNotNull(javaClass.classLoader?.getResourceAsStream(name)) { "fixture not found: $name" }
            .bufferedReader().use { it.readText() }

    @Test
    fun `TH1688_TC1_좌표_주소_응답의_fullAddress가_그대로_매핑된다`() {
        val response = json.decodeFromString<Address>(fixture("addressByLocation.json"))

        val dto = response.toDto()

        assertEquals(AddressDto(fullAddress = "서울특별시 강남구 역삼동 858"), dto)
    }

    @Test
    fun `TH1688_TC3_주소가_없는_위치의_빈_응답은_빈_주소로_떨어진다`() {
        val response = json.decodeFromString<Address>(fixture("addressByLocationEmpty.json"))

        val dto = response.toDto()

        assertEquals(AddressDto(fullAddress = ""), dto)
    }

    @Test
    fun `TH1688_TC3_fullAddress가_null이면_빈_주소로_떨어진다`() {
        val response = json.decodeFromString<Address>("""{"fullAddress":null}""")

        val dto = response.toDto()

        assertEquals(AddressDto(fullAddress = ""), dto)
    }
}
