package app.threedollars.network

import okhttp3.Interceptor
import okhttp3.Response

internal class SensitiveRequestSkippingInterceptor(
    private val loggingInterceptor: Interceptor,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        return if (isSnsLinkHandshake(method = request.method, encodedPath = request.url.encodedPath)) {
            chain.proceed(request)
        } else {
            loggingInterceptor.intercept(chain)
        }
    }

    companion object {
        private const val SNS_LINK_PATH = "/sns-link/"

        fun isSnsLinkHandshake(method: String, encodedPath: String): Boolean =
            method == "POST" && encodedPath.contains(SNS_LINK_PATH)
    }
}
