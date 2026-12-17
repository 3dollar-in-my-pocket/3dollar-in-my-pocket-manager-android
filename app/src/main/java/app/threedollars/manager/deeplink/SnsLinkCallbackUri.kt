package app.threedollars.manager.deeplink

import android.net.Uri
import app.threedollars.domain.sns.SnsLinkCallback
import app.threedollars.domain.sns.SnsLinkReturnUrl

fun Uri.isSnsLinkReturn(isDevBuild: Boolean): Boolean =
    isHierarchical && SnsLinkReturnUrl.matches(scheme = scheme, target = host ?: lastPathSegment, isDevBuild = isDevBuild)

fun Uri.toSnsLinkCallback(): SnsLinkCallback? =
    SnsLinkCallback.from(
        platformKey = getQueryParameter(SnsLinkReturnUrl.QUERY_PLATFORM),
        state = getQueryParameter(SnsLinkReturnUrl.QUERY_STATE),
        handoff = getQueryParameter(SnsLinkReturnUrl.QUERY_HANDOFF),
        result = getQueryParameter(SnsLinkReturnUrl.QUERY_RESULT),
    )
