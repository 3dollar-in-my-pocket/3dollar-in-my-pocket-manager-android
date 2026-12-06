package app.threedollars.manager.feature.review.components

import androidx.paging.LoadState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewListEmptyTest {

    @Test
    fun `TH1679_TC27_리뷰가_0개고_첫_로딩이_끝나면_빈_상태를_보여준다`() {
        assertTrue(isReviewListEmpty(itemCount = 0, refresh = LoadState.NotLoading(endOfPaginationReached = true)))
    }

    @Test
    fun `TH1679_TC27_로딩_중이거나_실패했거나_리뷰가_있으면_빈_상태를_보여주지_않는다`() {
        assertFalse(isReviewListEmpty(itemCount = 0, refresh = LoadState.Loading))
        assertFalse(isReviewListEmpty(itemCount = 0, refresh = LoadState.Error(IllegalStateException())))
        assertFalse(isReviewListEmpty(itemCount = 2, refresh = LoadState.NotLoading(endOfPaginationReached = true)))
    }
}
