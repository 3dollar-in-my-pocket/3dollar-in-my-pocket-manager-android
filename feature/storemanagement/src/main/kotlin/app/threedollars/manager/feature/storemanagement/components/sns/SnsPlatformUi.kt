package app.threedollars.manager.feature.storemanagement.components.sns

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import app.threedollars.domain.dto.SnsPlatform
import app.threedollars.manager.feature.storemanagement.R

@get:StringRes
internal val SnsPlatform.labelRes: Int
    get() = when (this) {
        SnsPlatform.THREADS -> R.string.sns_platform_threads
        SnsPlatform.INSTAGRAM -> R.string.sns_platform_instagram
    }

@get:StringRes
internal val SnsPlatform.hintRes: Int
    get() = when (this) {
        SnsPlatform.THREADS -> R.string.sns_platform_threads_hint
        SnsPlatform.INSTAGRAM -> R.string.sns_platform_instagram_hint
    }

@get:DrawableRes
internal val SnsPlatform.iconRes: Int
    get() = when (this) {
        SnsPlatform.THREADS -> R.drawable.ic_sns_threads
        SnsPlatform.INSTAGRAM -> R.drawable.ic_sns_instagram
    }

internal val SnsPlatform.iconBackground: Brush
    get() = when (this) {
        SnsPlatform.THREADS -> SolidColor(SnsLinkColors.threadsIconBackground)
        SnsPlatform.INSTAGRAM -> Brush.linearGradient(
            colorStops = arrayOf(
                0.143f to SnsLinkColors.instagramGradient[0],
                0.357f to SnsLinkColors.instagramGradient[1],
                0.571f to SnsLinkColors.instagramGradient[2],
                0.857f to SnsLinkColors.instagramGradient[3],
            ),
            start = Offset(0f, Float.POSITIVE_INFINITY),
            end = Offset(Float.POSITIVE_INFINITY, 0f),
        )
    }
