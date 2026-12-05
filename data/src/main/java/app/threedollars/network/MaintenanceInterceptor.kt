package app.threedollars.network

import app.threedollars.common.MaintenanceStateManager
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException

class MaintenanceInterceptor : Interceptor {

    companion object {
        var FORCE_503_FOR_TESTING = false
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        if (FORCE_503_FOR_TESTING) {
            MaintenanceStateManager.setMaintenanceMode(true)
            return Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(503)
                .message("Service Unavailable - Testing Mode")
                .body("{}".toResponseBody(null))
                .build()
        }

        return try {
            val response = chain.proceed(request)

            when (response.code) {
                503 -> {
                    MaintenanceStateManager.setMaintenanceMode(true)
                    response
                }
                in 200..299 -> {
                    MaintenanceStateManager.setMaintenanceMode(false)
                    response
                }
                else -> {
                    response
                }
            }
        } catch (e: IOException) {
            throw e
        }
    }
}