package app.threedollars.manager.feature.home

import app.threedollars.domain.dto.StorePreferenceDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoOpenCloseStateTest {

    @Test
    fun `TH242_TC4_자동_변경_ON_상태에서_셔터를_내리면_영업_종료_대신_안내_팝업을_띄운다`() {
        val state = AutoOpenCloseState().withPreference(StorePreferenceDto(autoOpenCloseControl = true))

        val action = state.manualChangeAction
        val next = state.onManualChangeClick()

        assertEquals(ManualChangeAction.SHOW_AUTO_OPEN_CLOSE_ALERT, action)
        assertTrue(next.showAlert)
    }

    @Test
    fun `TH242_TC5_안내_팝업을_닫으면_팝업만_사라지고_자동_변경_설정은_유지된다`() {
        val state = AutoOpenCloseState(autoOpenCloseControl = true).onManualChangeClick()

        val next = state.dismissAlert()

        assertFalse(next.showAlert)
        assertTrue(next.autoOpenCloseControl)
    }

    @Test
    fun `TH242_TC6_자동_변경_OFF_상태에서_셔터를_내리면_기존처럼_영업을_종료한다`() {
        val state = AutoOpenCloseState().withPreference(StorePreferenceDto(autoOpenCloseControl = false))

        val action = state.manualChangeAction
        val next = state.onManualChangeClick()

        assertEquals(ManualChangeAction.PROCEED, action)
        assertFalse(next.showAlert)
    }

    @Test
    fun `TH242_TC6_홈_재진입_시_다시_조회한_설정이_OFF면_셔터가_영업_종료로_돌아온다`() {
        val state = AutoOpenCloseState(autoOpenCloseControl = true)

        val refreshed = state.withPreference(StorePreferenceDto(autoOpenCloseControl = false))

        assertEquals(ManualChangeAction.PROCEED, refreshed.manualChangeAction)
    }

    @Test
    fun `TH1723_TC1_자동_변경_ON_상태에서_영업_시작을_누르면_영업_시작_대신_종료와_같은_안내_팝업을_띄운다`() {
        val state = AutoOpenCloseState().withPreference(StorePreferenceDto(autoOpenCloseControl = true))

        val action = state.manualChangeAction
        val next = state.onManualChangeClick()

        assertEquals(ManualChangeAction.SHOW_AUTO_OPEN_CLOSE_ALERT, action)
        assertTrue(next.showAlert)
    }

    @Test
    fun `TH1723_TC2_자동_변경_OFF_상태에서_영업_시작을_누르면_기존처럼_영업_시작으로_진행한다`() {
        val state = AutoOpenCloseState().withPreference(StorePreferenceDto(autoOpenCloseControl = false))

        val action = state.manualChangeAction
        val next = state.onManualChangeClick()

        assertEquals(ManualChangeAction.PROCEED, action)
        assertFalse(next.showAlert)
    }
}
