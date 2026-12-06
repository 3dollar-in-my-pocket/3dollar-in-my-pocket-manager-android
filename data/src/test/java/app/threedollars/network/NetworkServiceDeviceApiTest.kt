package app.threedollars.network

import app.threedollars.data.request.BossDeviceRequest
import app.threedollars.di.NetworkModule
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT

class NetworkServiceDeviceApiTest {

    private val endpointPaths: List<String> = NetworkService::class.java.declaredMethods.mapNotNull { method ->
        method.getAnnotation(PUT::class.java)?.value
            ?: method.getAnnotation(GET::class.java)?.value
            ?: method.getAnnotation(POST::class.java)?.value
            ?: method.getAnnotation(PATCH::class.java)?.value
            ?: method.getAnnotation(DELETE::class.java)?.value
    }

    @Test
    fun `TH1673_TC1_디바이스_등록은_PUT_v2_device_하나로만_호출한다`() {
        val putBossDevice = NetworkService::class.java.declaredMethods.single { it.name == "putBossDevice" }

        assertEquals("v2/device", putBossDevice.getAnnotation(PUT::class.java)?.value)
        assertTrue(endpointPaths.none { it.startsWith("v1/device") })
    }

    @Test
    fun `TH1673_TC1_v2_device_요청_본문은_pushPlatformType과_pushToken을_담는다`() {
        val request = BossDeviceRequest(pushPlatformType = "FCM", pushToken = "fcm-token")

        val body = NetworkModule.provideJson().encodeToJsonElement(BossDeviceRequest.serializer(), request).jsonObject

        assertEquals(setOf("pushPlatformType", "pushToken"), body.keys)
        assertEquals("FCM", body.getValue("pushPlatformType").jsonPrimitive.content)
        assertEquals("fcm-token", body.getValue("pushToken").jsonPrimitive.content)
    }
}
