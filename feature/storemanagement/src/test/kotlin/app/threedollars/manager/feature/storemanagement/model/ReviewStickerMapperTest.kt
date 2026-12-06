package app.threedollars.manager.feature.storemanagement.model

import app.threedollars.domain.dto.StoreReviewDto
import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewStickerMapperTest {

    @Test
    fun `TH1679_TC26_스티커가_빈_리뷰도_크래시_없이_기본_스티커로_매핑한다`() {
        val review = StoreReviewDto.StoreReview(contents = "맛있어요", stickers = emptyList())

        val vo = review.dtoToVo()

        assertEquals(ReviewVo.Sticker(), vo.sticker)
    }
}
