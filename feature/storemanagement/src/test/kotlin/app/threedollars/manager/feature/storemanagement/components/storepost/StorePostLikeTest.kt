package app.threedollars.manager.feature.storemanagement.components.storepost

import app.threedollars.domain.dto.StorePostDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StorePostLikeTest {

    private fun post(id: String = "1", stickers: List<StorePostDto.Sticker> = emptyList()) = StorePostDto(postId = id, stickers = stickers)

    private fun likeSticker(count: Int, reactedByMe: Boolean) = StorePostDto.Sticker(stickerId = LIKE_STICKER_ID, count = count, reactedByMe = reactedByMe)

    @Test
    fun `TH1679_TC22_스티커가_비어_있으면_좋아요_0개_미선택으로_본다`() {
        val empty = post()

        assertEquals(0, empty.likeCount)
        assertFalse(empty.isLikedByMe)
    }

    @Test
    fun `TH1679_TC23_좋아요하지_않은_소식은_LIKE를_보내고_성공하면_개수가_1_늘고_하트가_찬다`() {
        val notLiked = post(stickers = listOf(likeSticker(count = 3, reactedByMe = false)))

        val requestIds = likeRequestStickerIds(liked = !notLiked.isLikedByMe)
        val toggled = notLiked.withLiked(liked = true)

        assertEquals(listOf(LIKE_STICKER_ID), requestIds)
        assertEquals(4, toggled.likeCount)
        assertTrue(toggled.isLikedByMe)
    }

    @Test
    fun `TH1679_TC23_스티커가_빈_소식을_좋아요하면_LIKE_스티커가_1개로_생긴다`() {
        val toggled = post().withLiked(liked = true)

        assertEquals(1, toggled.likeCount)
        assertTrue(toggled.isLikedByMe)
        assertEquals(listOf(LIKE_STICKER_ID), toggled.stickers.map { it.stickerId })
    }

    @Test
    fun `TH1679_TC24_좋아요한_소식은_빈_목록을_보내고_성공하면_개수가_1_줄고_하트가_빈다`() {
        val liked = post(stickers = listOf(likeSticker(count = 1, reactedByMe = true)))

        val requestIds = likeRequestStickerIds(liked = !liked.isLikedByMe)
        val toggled = liked.withLiked(liked = false)

        assertEquals(emptyList<String>(), requestIds)
        assertEquals(0, toggled.likeCount)
        assertFalse(toggled.isLikedByMe)
    }

    @Test
    fun `TH1679_TC24_개수가_0인데_취소해도_음수가_되지_않는다`() {
        val inconsistent = post(stickers = listOf(likeSticker(count = 0, reactedByMe = true)))

        assertEquals(0, inconsistent.withLiked(liked = false).likeCount)
    }

    @Test
    fun `TH1679_TC25_목록에서_누른_소식만_좋아요가_바뀐다`() {
        val state = StorePostState().withFirstPage(page = listOf(post("1"), post("2")), nextCursor = null, hasMore = false)

        val toggled = state.withLiked(postId = "2", liked = true)

        assertEquals(listOf(false, true), toggled.posts.map { it.isLikedByMe })
        assertEquals(listOf(0, 1), toggled.posts.map { it.likeCount })
    }

    @Test
    fun `TH1679_TC25_목록을_새로_받아_이미_반영된_소식은_성공_응답이_와도_다시_뒤집지_않는다`() {
        val refreshed = post(stickers = listOf(likeSticker(count = 4, reactedByMe = true)))

        val applied = refreshed.withLiked(liked = true)

        assertEquals(4, applied.likeCount)
        assertTrue(applied.isLikedByMe)
    }
}
