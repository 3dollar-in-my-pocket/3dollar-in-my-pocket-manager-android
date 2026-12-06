package app.threedollars.manager.deeplink

import android.content.Intent
import android.net.Uri

const val PUSH_LINK_KEY = "link"

fun Uri.toManagerDeepLink(): ManagerDeepLink? {
    if (!isHierarchical) return null
    return ManagerDeepLink.parse(
        scheme = scheme,
        path = lastPathSegment ?: host,
        tabQuery = getQueryParameter(ManagerDeepLink.TAB_QUERY),
    )
}

fun Intent.pushDeepLink(): ManagerDeepLink? =
    getStringExtra(PUSH_LINK_KEY)
        ?.takeIf { it.isNotBlank() }
        ?.let { Uri.parse(it).toManagerDeepLink() }
