package app.threedollars.manager.sign.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Test

class RegistrationStatusTest {

    @Test
    fun `TH1679_TC28_계정_조회가_성공하면_승인으로_본다`() {
        assertEquals(RegistrationStatus.APPROVED, RegistrationStatus.fromAccountResponseCode("200"))
    }

    @Test
    fun `TH1679_TC28_403은_심사_대기로_본다`() {
        assertEquals(RegistrationStatus.WAITING, RegistrationStatus.fromAccountResponseCode("403"))
    }

    @Test
    fun `TH1679_TC28_404는_가입_신청이_없는_반려로_본다`() {
        assertEquals(RegistrationStatus.REJECTED, RegistrationStatus.fromAccountResponseCode("404"))
    }

    @Test
    fun `TH1679_TC28_네트워크_오류나_다른_코드는_판단하지_않고_다음_주기에_다시_확인한다`() {
        assertEquals(RegistrationStatus.UNKNOWN, RegistrationStatus.fromAccountResponseCode(null))
        assertEquals(RegistrationStatus.UNKNOWN, RegistrationStatus.fromAccountResponseCode("500"))
        assertEquals(RegistrationStatus.UNKNOWN, RegistrationStatus.fromAccountResponseCode("401"))
    }
}
