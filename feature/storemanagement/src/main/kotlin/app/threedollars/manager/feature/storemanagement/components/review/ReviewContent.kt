package app.threedollars.manager.feature.storemanagement.components.review

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.threedollars.manager.feature.storemanagement.components.review.component.ReviewListView
import app.threedollars.manager.feature.storemanagement.model.ReviewVo

@Composable
internal fun ReviewContent(
    rating: Double,
    reviewTotalCount: Int,
    storeName: String,
    reviews: List<ReviewVo>,
    onAllReviewNavigate: (String?) -> Unit,
    onStickerClick: (String, String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ReviewListView(
            reviewTotalCount = reviewTotalCount,
            rating = rating,
            reviews = reviews,
            storeName = storeName,
            onAllReviewNavigate = onAllReviewNavigate,
            onStickerClick = onStickerClick
        )
    }
}
