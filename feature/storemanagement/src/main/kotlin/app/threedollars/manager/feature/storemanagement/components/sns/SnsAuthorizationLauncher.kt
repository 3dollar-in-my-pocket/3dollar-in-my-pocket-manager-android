package app.threedollars.manager.feature.storemanagement.components.sns

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

internal fun openSnsAuthorization(context: Context, authorizeUrl: String): Boolean =
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(authorizeUrl)))
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
