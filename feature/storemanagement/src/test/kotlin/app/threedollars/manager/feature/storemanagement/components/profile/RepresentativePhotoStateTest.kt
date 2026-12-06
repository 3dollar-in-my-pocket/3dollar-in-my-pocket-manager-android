package app.threedollars.manager.feature.storemanagement.components.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RepresentativePhotoStateTest {

    private fun urls(count: Int) = (1..count).map { "https://cdn/image$it.png" }

    @Test
    fun `TH242_TC8_사진이_9장이면_1장만_더_추가된다`() {
        val state = RepresentativePhotoState.from(urls(9))

        val added = state.add(listOf("content://new1", "content://new2"))

        assertEquals(1, state.remainingCount)
        assertEquals(10, added.count)
        assertEquals("content://new1", added.photos.first().model)
        assertFalse(added.canAdd)
    }

    @Test
    fun `TH242_TC8_사진이_10장이면_더_추가할_수_없다`() {
        val state = RepresentativePhotoState.from(urls(10))

        val added = state.add(listOf("content://new1"))

        assertFalse(state.canAdd)
        assertEquals(0, state.remainingCount)
        assertEquals(state, added)
    }

    @Test
    fun `TH242_TC9_사진이_1장이면_삭제할_수_없다`() {
        val state = RepresentativePhotoState.from(urls(1))

        val removed = state.remove(0)

        assertFalse(state.canDelete)
        assertEquals(state, removed)
    }

    @Test
    fun `TH242_TC9_사진이_2장이면_삭제할_수_있고_삭제_후_1장이면_삭제_버튼이_사라진다`() {
        val state = RepresentativePhotoState.from(urls(2))

        val removed = state.remove(0)

        assertTrue(state.canDelete)
        assertEquals(listOf("https://cdn/image2.png"), removed.photos.map { it.model })
        assertFalse(removed.canDelete)
    }

    @Test
    fun `TH242_TC10_새로_추가한_사진은_맨_앞에_들어가고_새_사진만_업로드_대상이다`() {
        val state = RepresentativePhotoState.from(urls(2))

        val added = state.add(listOf("content://a", "content://b"))

        assertEquals(listOf("content://a", "content://b", "https://cdn/image1.png", "https://cdn/image2.png"), added.photos.map { it.model })
        assertEquals(listOf("content://a", "content://b"), added.uploadTargets.map { it.uri })
    }

    @Test
    fun `TH242_TC10_업로드된_URL을_새_사진_자리에_채워_전체_목록을_만든다`() {
        val state = RepresentativePhotoState.from(urls(3))
            .add(listOf("content://a"))
            .remove(2)

        val imageUrls = state.resolveImageUrls(listOf("https://cdn/uploaded-a.png"))

        assertEquals(listOf("https://cdn/uploaded-a.png", "https://cdn/image1.png", "https://cdn/image3.png"), imageUrls)
        assertNull(state.resolveImageUrls(listOf()))
    }

    @Test
    fun `TH242_TC10_이미_목록에_있는_사진을_다시_골라도_중복으로_추가되지_않는다`() {
        val state = RepresentativePhotoState.from(urls(1)).add(listOf("content://a"))

        val added = state.add(listOf("content://a", "content://a", "content://b"))

        assertEquals(listOf("content://b", "content://a", "https://cdn/image1.png"), added.photos.map { it.model })
    }

    @Test
    fun `TH242_TC10_사진을_삭제만_해도_변경으로_판단하고_추가_삭제가_없으면_변경이_아니다`() {
        val original = urls(3)
        val state = RepresentativePhotoState.from(original)

        val removed = state.remove(1)

        assertFalse(state.isChangedFrom(original))
        assertTrue(removed.isChangedFrom(original))
        assertEquals(listOf("https://cdn/image1.png", "https://cdn/image3.png"), removed.resolveImageUrls(listOf()))
    }

    @Test
    fun `회귀_대표_정보_저장_시_바꾸지_않은_이름_SNS_카테고리는_보내지_않고_연락처는_기존_값을_유지한다`() {
        val original = ProfileEditForm(
            name = "붕어빵 트럭",
            snsUrl = "https://instagram.com/store",
            categoryIds = listOf("BUNGEOPPANG"),
            contactNumber = "010-1234-5678",
            photos = RepresentativePhotoState.from(urls(2)),
        )

        val patch = original.copy(photos = original.photos.add(listOf("content://a"))).toPatch(original)

        assertNull(patch.name)
        assertNull(patch.snsUrl)
        assertNull(patch.categoriesIds)
        assertEquals("010-1234-5678", patch.contactNumber)
        assertTrue(patch.isPhotoChanged)
        assertTrue(patch.hasChanges)
    }

    @Test
    fun `회귀_대표_정보에서_이름만_바꾸면_이름만_변경_대상이다`() {
        val original = ProfileEditForm(
            name = "붕어빵 트럭",
            snsUrl = "",
            categoryIds = listOf("BUNGEOPPANG"),
            contactNumber = "",
            photos = RepresentativePhotoState.from(urls(1)),
        )

        val patch = original.copy(name = "호떡 트럭").toPatch(original)

        assertEquals("호떡 트럭", patch.name)
        assertNull(patch.snsUrl)
        assertNull(patch.categoriesIds)
        assertFalse(patch.isPhotoChanged)
    }
}
