package app.threedollars.data.response

import app.threedollars.domain.dto.StoreCategoriesDto
import app.threedollars.network.NetworkService
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.http.GET

class StoreCategoriesResponseTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private fun fixture(name: String): String =
        checkNotNull(javaClass.classLoader?.getResourceAsStream(name)) { "fixture not found: $name" }
            .bufferedReader().use { it.readText() }

    private fun getPathOf(methodName: String): String =
        NetworkService::class.java.declaredMethods
            .first { it.name == methodName }
            .getAnnotation(GET::class.java)
            .value

    @Test
    fun `TH1674_TC1_카테고리_목록은_v2_store_categories를_부른다`() {
        assertEquals("v2/store-categories", getPathOf("getStoreCategories"))
    }

    @Test
    fun `TH1674_TC1_가게_카테고리를_부르는_GET은_v2_store_categories_하나뿐이다`() {
        val categoryPaths = NetworkService::class.java.declaredMethods
            .mapNotNull { it.getAnnotation(GET::class.java)?.value }
            .filter { it.contains("categories") }
            .toSet()

        assertEquals(setOf("v2/store-categories", "v1/faq/categories"), categoryPaths)
    }

    @Test
    fun `TH1674_TC2_v2_응답의_카테고리가_모두_기존_모델로_매핑된다`() {
        val responses = json.decodeFromString<List<StoreCategoriesResponse>>(fixture("storeCategoriesV2.json"))

        val dtos = responses.toDto()

        assertEquals(26, dtos.size)
        assertTrue(dtos.all { it.categoryId.isNotEmpty() && it.name.isNotEmpty() && it.imageUrl.isNotEmpty() })
        assertEquals(
            StoreCategoriesDto(
                category = "BUNGEOPPANG",
                categoryId = "BUNGEOPPANG",
                description = "붕어빵 만나기 30초 전",
                imageUrl = "https://storage.threedollars.co.kr/menu/v1_bungeoppang.png?version=1",
                isNew = false,
                name = "붕어빵",
            ),
            dtos.first { it.categoryId == "BUNGEOPPANG" },
        )
    }
}
