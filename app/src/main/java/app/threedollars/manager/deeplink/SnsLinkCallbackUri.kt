package app.threedollars.manager.deeplink

import android.net.Uri
import app.threedollars.domain.sns.SnsLinkCallback
import app.threedollars.domain.sns.SnsLinkReturnUrl

fun Uri.toSnsLinkCallback(): SnsLinkCallback? {
    if (!isHierarchical) return null
    if (!SnsLinkReturnUrl.matches(scheme = scheme, target = host ?: lastPathSegment)) return null
    return SnsLinkCallback.from(
        platformKey = getQueryParameter(SnsLinkReturnUrl.QUERY_PLATFORM),
        state = getQueryParameter(SnsLinkReturnUrl.QUERY_STATE),
        handoff = getQueryParameter(SnsLinkReturnUrl.QUERY_HANDOFF),
        result = getQueryParameter(SnsLinkReturnUrl.QUERY_RESULT),
    )
}
