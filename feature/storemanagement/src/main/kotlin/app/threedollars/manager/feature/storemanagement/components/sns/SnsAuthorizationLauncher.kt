package app.threedollars.manager.feature.storemanagement.components.sns

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent

internal fun openSnsAuthorization(context: Context, authorizeUrl: String): Boolean =
    try {
        CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()
            .launchUrl(context, Uri.parse(authorizeUrl))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
