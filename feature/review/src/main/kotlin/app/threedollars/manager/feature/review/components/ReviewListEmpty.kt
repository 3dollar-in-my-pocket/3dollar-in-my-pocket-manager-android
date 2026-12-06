package app.threedollars.manager.feature.review.components

import androidx.paging.LoadState

internal fun isReviewListEmpty(itemCount: Int, refresh: LoadState): Boolean =
    itemCount == 0 && refresh is LoadState.NotLoading
