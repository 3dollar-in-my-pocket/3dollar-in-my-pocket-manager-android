package app.threedollars.domain.sns

object SnsLinkReturnUrl {
    const val PATH = "snsLink"
    const val QUERY_PLATFORM = "snsPlatform"
    const val QUERY_STATE = "state"
    const val QUERY_HANDOFF = "handoff"
    const val QUERY_RESULT = "result"
    private const val RELEASE_SCHEME = "dollars-manager"
    private const val DEV_SCHEME = "dollars-manager-dev"

    fun of(isDevBuild: Boolean): String = "${schemeOf(isDevBuild)}://$PATH"

    fun matches(scheme: String?, target: String?, isDevBuild: Boolean): Boolean =
        scheme == schemeOf(isDevBuild) && target == PATH

    private fun schemeOf(isDevBuild: Boolean): String = if (isDevBuild) DEV_SCHEME else RELEASE_SCHEME
}
