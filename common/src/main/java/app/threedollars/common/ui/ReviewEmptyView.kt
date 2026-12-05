package app.threedollars.common.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.threedollars.common.R

private val REVIEW_EMPTY_HEIGHT = 146.dp
private val REVIEW_EMPTY_IMAGE_SIZE = 48.dp

@Composable
fun ReviewEmptyView(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(REVIEW_EMPTY_HEIGHT)
            .background(White),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_review),
            contentDescription = null,
            modifier = Modifier.size(REVIEW_EMPTY_IMAGE_SIZE),
        )
        Text(
            text = stringResource(id = R.string.review_empty_title),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Gray40,
        )
    }
}
