package app.threedollars.manager.feature.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.threedollars.common.ui.Gray50
import app.threedollars.common.ui.Gray90
import app.threedollars.common.ui.Green
import app.threedollars.common.ui.Green100
import app.threedollars.common.ui.White
import app.threedollars.manager.feature.home.R
import app.threedollars.manager.feature.home.model.BossStoreRetrieveAroundVo

@Composable
internal fun AroundStoreBubble(
    store: BossStoreRetrieveAroundVo,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .widthIn(max = 280.dp)
            .shadow(elevation = 4.dp, shape = shape)
            .background(White, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = store.name,
                style = HomeTextStyles.bubbleName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Text(
                text = stringResource(
                    id = if (store.isOpen) R.string.home_around_store_open else R.string.home_around_store_preparing
                ),
                style = HomeTextStyles.bubbleStatus.copy(color = if (store.isOpen) Green else Gray50),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = listOf(store.displayCategories, store.displayDistance).filter { it.isNotEmpty() }.joinToString(" · "),
                style = HomeTextStyles.bubbleMeta,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            RatingBadge(rating = store.displayRating)
        }
        if (store.address.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = store.address,
                style = HomeTextStyles.bubbleAddress,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RatingBadge(rating: String) {
    Row(
        modifier = Modifier
            .background(Green100, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_home_rating_star),
            contentDescription = null,
            tint = Green,
        )
        Text(text = rating, style = HomeTextStyles.ratingBadge.copy(color = Gray90))
    }
}
