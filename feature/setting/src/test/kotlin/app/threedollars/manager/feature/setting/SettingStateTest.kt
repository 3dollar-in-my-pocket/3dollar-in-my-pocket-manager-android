package app.threedollars.manager.feature.setting

import app.threedollars.domain.dto.BossAccountInfoDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingStateTest {

    private fun loadedState(enableActivitiesPush: Boolean) = SettingState(
        bossAccountInfo = BossAccountInfoDto(
            bossId = "boss-1",
            settings = BossAccountInfoDto.Settings(enableActivitiesPush = enableActivitiesPush)
        )
    )

    @Test
    fun `TH1405_TC5_토글하면_즉시_반영되고_요청이_끝날때까지_토글이_잠긴다`() {
        val state = loadedState(enableActivitiesPush = true)

        val updating = state.startPushUpdate(enable = false)

        assertFalse(updating.isActivitiesPushEnabled)
        assertFalse(updating.isPushToggleEnabled)
        assertTrue(updating.finishPushUpdate().isPushToggleEnabled)
        assertFalse(updating.finishPushUpdate().isActivitiesPushEnabled)
    }

    @Test
    fun `TH1405_TC5_요청이_실패하면_이전_값으로_되돌리고_에러를_띄운다`() {
        val updating = loadedState(enableActivitiesPush = true).startPushUpdate(enable = false)

        val failed = updating.failPushUpdate(rollback = true, message = null)

        assertTrue(failed.isActivitiesPushEnabled)
        assertTrue(failed.isPushToggleEnabled)
        assertEquals(SettingState.DEFAULT_PUSH_ERROR_MESSAGE, failed.pushErrorMessage)
        assertNull(failed.dismissPushError().pushErrorMessage)
    }

    @Test
    fun `TH1405_TC5_네트워크_오류면_예외_원문이_아니라_기본_안내_문구를_띄운다`() {
        val networkError = SettingState.pushErrorMessageOf(code = null, errorMessage = "Unable to resolve host \"dev.threedollars.co.kr\"")
        val serverError = SettingState.pushErrorMessageOf(code = "400", errorMessage = """{"ok":false,"message":"잘못된 요청입니다"}""")

        val failed = SettingState().failPushUpdate(rollback = true, message = networkError)

        assertEquals(SettingState.DEFAULT_PUSH_ERROR_MESSAGE, failed.pushErrorMessage)
        assertEquals("잘못된 요청입니다", serverError)
    }

    @Test
    fun `TH1405_TC6_계정_정보를_받기_전에는_토글이_잠긴다`() {
        val state = SettingState()

        val isEnabled = state.isPushToggleEnabled

        assertFalse(isEnabled)
    }
}
