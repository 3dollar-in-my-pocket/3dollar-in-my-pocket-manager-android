package app.threedollars.manager.feature.home.preference

import app.threedollars.domain.dto.StorePreferenceDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StorePreferenceStateTest {

    @Test
    fun `TH242_TC1_서버_설정값으로_두_토글이_초기화되고_조회_전에는_토글이_비활성이다`() {
        val initial = StorePreferenceState(storeId = "store-1")

        val loaded = initial.withPreference(StorePreferenceDto(retainLocationOnClose = true, autoOpenCloseControl = false))

        assertFalse(initial.isToggleEnabled)
        assertEquals(initial, initial.toggleRetainLocationOnClose())
        assertTrue(loaded.isToggleEnabled)
        assertTrue(loaded.retainLocationOnClose)
        assertFalse(loaded.autoOpenCloseControl)
    }

    @Test
    fun `TH242_TC2_위치_노출을_ON으로_바꾸면_retainLocationOnClose_true로_저장한다`() {
        val state = StorePreferenceState(storeId = "store-1")
            .withPreference(StorePreferenceDto(retainLocationOnClose = false, autoOpenCloseControl = false))

        val request = state.toggleRetainLocationOnClose().toPreference()

        assertEquals(StorePreferenceDto(retainLocationOnClose = true, autoOpenCloseControl = false), request)
    }

    @Test
    fun `TH242_TC3_자동_변경을_ON으로_바꾸면_위치_노출_값과_함께_저장한다`() {
        val state = StorePreferenceState(storeId = "store-1")
            .withPreference(StorePreferenceDto(retainLocationOnClose = true, autoOpenCloseControl = false))

        val request = state.toggleAutoOpenCloseControl().toPreference()

        assertEquals(StorePreferenceDto(retainLocationOnClose = true, autoOpenCloseControl = true), request)
    }

    @Test
    fun `TH242_TC3_저장_실패해도_토글은_되돌리지_않고_에러만_노출한다`() {
        val toggled = StorePreferenceState(storeId = "store-1")
            .withPreference(StorePreferenceDto())
            .toggleAutoOpenCloseControl()

        val failed = toggled.withError("에러")

        assertTrue(failed.autoOpenCloseControl)
        assertTrue(failed.showError)
        assertFalse(failed.dismissError().showError)
    }
}
