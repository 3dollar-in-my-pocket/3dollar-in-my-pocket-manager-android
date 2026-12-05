package app.threedollars.common.ui.photo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoViewerStateTest {

    @Test
    fun `TH242_TC7_대표_사진_3장이면_1_3부터_표시한다`() {
        val total = 3

        val position = PhotoViewerPosition.of(initialIndex = 0, total = total)

        assertEquals(1, position.displayIndex)
        assertEquals(3, position.total)
    }

    @Test
    fun `TH242_TC11_리뷰_사진_3장_중_두_번째를_누르면_2_3으로_열린다`() {
        val tappedIndex = 1

        val position = PhotoViewerPosition.of(initialIndex = tappedIndex, total = 3)

        assertEquals(2, position.displayIndex)
        assertEquals(3, position.total)
        assertTrue(position.isPreviousVisible)
        assertTrue(position.isNextVisible)
    }

    @Test
    fun `TH242_TC11_핀치_확대는_1배에서_4배_사이로_제한된다`() {
        val tooSmall = 0.5f
        val tooLarge = 6f

        val min = clampPhotoScale(tooSmall)
        val max = clampPhotoScale(tooLarge)

        assertEquals(1f, min)
        assertEquals(4f, max)
        assertEquals(2.5f, clampPhotoScale(2.5f))
    }

    @Test
    fun `TH242_TC11_확대하지_않으면_이동할_수_없고_확대하면_확대된_만큼만_이동한다`() {
        val size = 100f

        val notZoomed = clampPhotoOffset(offset = 30f, scale = 1f, size = size)
        val zoomed = clampPhotoOffset(offset = 300f, scale = 2f, size = size)

        assertEquals(0f, notZoomed)
        assertEquals(50f, zoomed)
    }

    @Test
    fun `TH242_TC12_첫_장에서는_이전_버튼이_마지막_장에서는_다음_버튼이_숨겨진다`() {
        val total = 3

        val first = PhotoViewerPosition(index = 0, total = total)
        val last = PhotoViewerPosition(index = 2, total = total)

        assertFalse(first.isPreviousVisible)
        assertTrue(first.isNextVisible)
        assertTrue(last.isPreviousVisible)
        assertFalse(last.isNextVisible)
    }

    @Test
    fun `TH242_TC12_사진이_1장이면_이전_다음_버튼이_모두_숨겨지고_범위를_벗어난_시작_위치는_보정된다`() {
        val total = 1

        val position = PhotoViewerPosition.of(initialIndex = 5, total = total)

        assertEquals(0, position.index)
        assertFalse(position.isPreviousVisible)
        assertFalse(position.isNextVisible)
    }
}
