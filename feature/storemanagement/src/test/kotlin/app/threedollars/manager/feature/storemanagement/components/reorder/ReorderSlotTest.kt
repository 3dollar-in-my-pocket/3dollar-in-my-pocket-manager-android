package app.threedollars.manager.feature.storemanagement.components.reorder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReorderSlotTest {

    private val slots = listOf(
        ReorderSlot(key = 1L, index = 0, offset = 0, size = 100),
        ReorderSlot(key = 2L, index = 1, offset = 100, size = 100),
        ReorderSlot(key = 3L, index = 2, offset = 200, size = 100),
        ReorderSlot(key = "add", index = 3, offset = 300, size = 50),
    )

    private val isMenu: (Any) -> Boolean = { it is Long }

    @Test
    fun `TH1679_TC35_아래로_끌어_끝이_다음_행의_가운데를_넘으면_자리를_바꾼다`() {
        assertNull(findReorderTarget(slots[0], dragOffset = 40f, slots = slots, isMovable = isMenu))
        assertEquals(2L, findReorderTarget(slots[0], dragOffset = 60f, slots = slots, isMovable = isMenu)?.key)
    }

    @Test
    fun `TH1679_TC35_위로_끌어_끝이_이전_행의_가운데를_넘으면_자리를_바꾼다`() {
        assertNull(findReorderTarget(slots[2], dragOffset = -40f, slots = slots, isMovable = isMenu))
        assertEquals(2L, findReorderTarget(slots[2], dragOffset = -60f, slots = slots, isMovable = isMenu)?.key)
    }

    @Test
    fun `TH1679_TC36_메뉴_추가_버튼과는_자리를_바꾸지_않는다`() {
        assertNull(findReorderTarget(slots[2], dragOffset = 90f, slots = slots, isMovable = isMenu))
    }

    @Test
    fun `TH1679_TC36_자리를_바꾸면_끌던_행의_새_위치를_계산한다`() {
        assertEquals(100, offsetAfterMove(dragged = slots[0], target = slots[1]))
        assertEquals(100, offsetAfterMove(dragged = slots[2], target = slots[1]))
    }

    @Test
    fun `TH1679_TC36_목록을_옮기면_나머지_순서는_유지된다`() {
        assertEquals(listOf("b", "c", "a"), listOf("a", "b", "c").moved(fromIndex = 0, toIndex = 2))
        assertEquals(listOf("c", "a", "b"), listOf("a", "b", "c").moved(fromIndex = 2, toIndex = 0))
        assertEquals(listOf("a", "b"), listOf("a", "b").moved(fromIndex = 0, toIndex = 5))
    }

    @Test
    fun `TH1679_TC36_화면_끝을_넘어_끌면_넘은_방향과_양을_계산한다`() {
        assertEquals(-20f, edgeOverscroll(start = -20f, end = 80f, viewportStart = 0, viewportEnd = 500))
        assertEquals(30f, edgeOverscroll(start = 430f, end = 530f, viewportStart = 0, viewportEnd = 500))
        assertEquals(0f, edgeOverscroll(start = 100f, end = 200f, viewportStart = 0, viewportEnd = 500))
    }

    @Test
    fun `TH1679_TC36_가장자리_스크롤은_한_프레임에_최대_40px만_움직인다`() {
        assertEquals(10f, edgeScrollStep(40f))
        assertEquals(40f, edgeScrollStep(1000f))
        assertEquals(-40f, edgeScrollStep(-1000f))
    }
}
