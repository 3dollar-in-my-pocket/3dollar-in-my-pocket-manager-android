package app.threedollars.manager.feature.storemanagement.components.menumanagement

import app.threedollars.domain.dto.MenusDto
import app.threedollars.manager.feature.storemanagement.components.reorder.moved
import app.threedollars.manager.feature.storemanagement.model.MenuModel
import app.threedollars.manager.feature.storemanagement.model.MenusVo
import app.threedollars.manager.feature.storemanagement.model.toModel
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuEditingTest {

    private val newImage = ByteArray(1).toRequestBody()

    @Test
    fun `TH1679_TC29_갯수가_있으면_갯수와_가격을_함께_보여준다`() {
        assertEquals("5개 2,000원", menuPriceLabel(count = 5, price = 2000))
        assertEquals("2,000원", menuPriceLabel(count = null, price = 2000))
    }

    @Test
    fun `TH1679_TC29_갯수는_1_이상_숫자만_받고_비우면_null이다`() {
        assertEquals(5, parseMenuCount("5"))
        assertEquals(12, parseMenuCount("1a2"))
        assertNull(parseMenuCount(""))
        assertNull(parseMenuCount("0"))
        assertEquals(999, parseMenuCount("99999"))
    }

    @Test
    fun `TH1679_TC30_저장_요청에_갯수가_들어가고_비운_갯수는_null로_보낸다`() {
        val menus = listOf(
            MenuModel(name = "붕어빵", price = 2000, count = 5, imageUrl = "https://a"),
            MenuModel(name = "어묵", price = 1000, count = null, imageUrl = "https://b"),
        )

        val dtos = menus.toMenusDtos()

        assertEquals(
            listOf(
                MenusDto(imageUrl = "https://a", name = "붕어빵", price = 2000, count = 5),
                MenusDto(imageUrl = "https://b", name = "어묵", price = 1000, count = null),
            ),
            dtos,
        )
    }

    @Test
    fun `TH1679_TC31_사진을_바꾸지_않은_메뉴는_기존_사진_URL을_그대로_보낸다`() {
        val loaded = MenusVo(imageUrl = "https://old", name = "붕어빵", price = 2000).toModel()

        val dtos = listOf(loaded).withUploadedImageUrls(emptyList()).toMenusDtos()

        assertEquals("https://old", dtos.single().imageUrl)
    }

    @Test
    fun `TH1679_TC32_순서를_바꾼_뒤_새_사진을_올려도_URL이_원래_메뉴에_들어간다`() {
        val a = MenuModel(name = "A", price = 1, imageUrl = "https://a")
        val b = MenuModel(name = "B", price = 2, imageRequestBody = newImage)
        val c = MenuModel(name = "C", price = 3, imageRequestBody = newImage)
        val reordered = listOf(a, b, c).moved(fromIndex = 2, toIndex = 0)

        val result = reordered.withUploadedImageUrls(listOf("https://c-new", "https://b-new")).toMenusDtos()

        assertEquals(listOf("C", "A", "B"), result.map { it.name })
        assertEquals(listOf("https://c-new", "https://a", "https://b-new"), result.map { it.imageUrl })
    }

    @Test
    fun `TH1679_TC33_메뉴_행은_고유_id를_가져_삭제해도_다른_행의_값이_섞이지_않는다`() {
        val menus = listOf(MenuModel(name = "A"), MenuModel(name = "B"), MenuModel(name = "C"))

        val remaining = menus.filterNot { it.id == menus[1].id }

        assertEquals(3, menus.map { it.id }.toSet().size)
        assertEquals(listOf("A", "C"), remaining.map { it.name })
        assertEquals(listOf(menus[0].id, menus[2].id), remaining.map { it.id })
    }

    @Test
    fun `TH1679_TC34_가격_입력은_콤마와_원을_빼고_원을_지우면_마지막_숫자를_지운다`() {
        assertEquals("2,000원", formatMenuPrice(2000))
        assertEquals("", formatMenuPrice(null))
        assertEquals(20000, parseMenuPriceInput(previousText = "2,000원", newText = "2,0000원"))
        assertEquals(200, parseMenuPriceInput(previousText = "2,000원", newText = "2,000"))
        assertNull(parseMenuPriceInput(previousText = "2원", newText = "2"))
        assertEquals(999_999_999, parseMenuPriceInput(previousText = "", newText = "99999999999"))
    }

    @Test
    fun `TH1679_TC34_이름_가격_사진_중_빠진_것이_있으면_미완성이다`() {
        assertFalse(MenuModel(name = "A", price = 1, imageUrl = "https://a").isIncomplete)
        assertFalse(MenuModel(name = "A", price = 1, imageRequestBody = newImage).isIncomplete)
        assertTrue(MenuModel(name = "A", price = 1).isIncomplete)
        assertTrue(MenuModel(name = "", price = 1, imageUrl = "https://a").isIncomplete)
    }
}
