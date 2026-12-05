package app.threedollars.common.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneNumberUtilsTest {

    @Test
    fun `TH1679_TC37_숫자만_입력해도_번호_종류별로_하이픈을_붙인다`() {
        assertEquals("010-1234-5678", PhoneNumberUtils.formatPhoneNumber("01012345678"))
        assertEquals("02-123-4567", PhoneNumberUtils.formatPhoneNumber("021234567"))
        assertEquals("02-1234-5678", PhoneNumberUtils.formatPhoneNumber("0212345678"))
        assertEquals("031-123-4567", PhoneNumberUtils.formatPhoneNumber("0311234567"))
        assertEquals("031-1234-5678", PhoneNumberUtils.formatPhoneNumber("03112345678"))
        assertEquals("0507-1234-5678", PhoneNumberUtils.formatPhoneNumber("050712345678"))
        assertEquals("1588-1234", PhoneNumberUtils.formatPhoneNumber("15881234"))
    }

    @Test
    fun `TH1679_TC37_입력하는_중에도_자리에_맞게_하이픈을_붙인다`() {
        assertEquals("010-1234", PhoneNumberUtils.formatPhoneNumber("0101234"))
        assertEquals("02-123", PhoneNumberUtils.formatPhoneNumber("02123"))
        assertEquals("0507-12", PhoneNumberUtils.formatPhoneNumber("050712"))
        assertEquals("158", PhoneNumberUtils.formatPhoneNumber("158"))
    }

    @Test
    fun `TH1679_TC37_완성된_번호만_저장할_수_있다`() {
        assertTrue(PhoneNumberUtils.isCompletePhoneNumber("010-1234-5678"))
        assertTrue(PhoneNumberUtils.isCompletePhoneNumber("02-123-4567"))
        assertTrue(PhoneNumberUtils.isCompletePhoneNumber("1588-1234"))
        assertFalse(PhoneNumberUtils.isCompletePhoneNumber("010-1234-567"))
        assertFalse(PhoneNumberUtils.isCompletePhoneNumber("0507-1234"))
        assertEquals("031-123-4567", PhoneNumberUtils.toApiFormat("0311234567"))
        assertEquals("", PhoneNumberUtils.toApiFormat("0311234"))
    }

    @Test
    fun `TH1679_TC37_지원하지_않는_앞자리나_자릿수_초과는_입력을_막는다`() {
        assertTrue(PhoneNumberUtils.isValidPhoneNumberInput(""))
        assertTrue(PhoneNumberUtils.isValidPhoneNumberInput("1"))
        assertTrue(PhoneNumberUtils.isValidPhoneNumberInput("16"))
        assertFalse(PhoneNumberUtils.isValidPhoneNumberInput("2"))
        assertFalse(PhoneNumberUtils.isValidPhoneNumberInput("19"))
        assertFalse(PhoneNumberUtils.isValidPhoneNumberInput("010123456789"))
        assertFalse(PhoneNumberUtils.isValidPhoneNumberInput("158812345"))
        assertFalse(PhoneNumberUtils.isValidPhoneNumberInput("00"))
        assertFalse(PhoneNumberUtils.isValidPhoneNumberInput("09"))
        assertTrue(PhoneNumberUtils.isValidPhoneNumberInput("0701234"))
    }
}
