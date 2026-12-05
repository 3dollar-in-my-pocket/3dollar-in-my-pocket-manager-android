package app.threedollars.source

import app.threedollars.common.Resource
import app.threedollars.data.BaseResponse
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class SafeApiCallTest {

    @Test
    fun `회귀_네트워크_예외는_Resource_Error로_변환된다`() {
        val call: suspend () -> Response<BaseResponse<String>> = { throw IOException("Unable to resolve host") }

        val result = runBlocking { safeApiCall(call) }

        assertTrue(result is Resource.Error)
        assertEquals("Unable to resolve host", result.errorMessage)
    }

    @Test
    fun `회귀_성공_응답은_Resource_Success로_변환된다`() {
        val call: suspend () -> Response<BaseResponse<String>> = { Response.success(BaseResponse(data = "OK")) }

        val result = runBlocking { safeApiCall(call) }

        assertTrue(result is Resource.Success)
        assertEquals("OK", result.data)
        assertEquals("200", result.code)
    }

    @Test
    fun `TH718_TC20_서버_에러_응답은_message만_담긴_Resource_Error로_변환된다`() {
        val body = """{"ok":false,"resultCode":"BR001","message":"사용 기간이 올바르지 않습니다"}"""
            .toResponseBody("application/json".toMediaType())
        val call: suspend () -> Response<BaseResponse<String>> = { Response.error(400, body) }

        val result = runBlocking { safeApiCall(call) }

        assertTrue(result is Resource.Error)
        assertEquals("사용 기간이 올바르지 않습니다", result.errorMessage)
        assertEquals("400", result.code)
    }
}
