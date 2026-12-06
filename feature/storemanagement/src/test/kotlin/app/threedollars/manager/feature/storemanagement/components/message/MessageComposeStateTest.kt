package app.threedollars.manager.feature.storemanagement.components.message

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageComposeStateTest {

    @Test
    fun `TH391_TC9_작성_시트는_빈_입력_기본_상태로_열린다`() {
        val compose = MessageComposeState()

        val length = compose.body.length

        assertEquals(0, length)
        assertEquals(MessageInputState.NORMAL, compose.inputState)
    }

    @Test
    fun `TH391_TC10_입력창에_포커스되면_포커스_상태가_된다`() {
        val compose = MessageComposeState()

        val focused = compose.withFocusChanged(focused = true)

        assertEquals(MessageInputState.FOCUSED, focused.inputState)
    }

    @Test
    fun `TH391_TC10_100자를_넘는_입력은_붙여넣기여도_100자로_잘린다`() {
        val compose = MessageComposeState()
        val pasted = "가".repeat(150)

        val updated = compose.withBody(pasted)

        assertEquals(MESSAGE_MAX_LENGTH, updated.body.length)
    }

    @Test
    fun `TH391_TC11_10자_미만이면_유효하지_않고_에러_상태가_된다`() {
        val compose = MessageComposeState(body = "가".repeat(9), inputState = MessageInputState.FOCUSED)

        val validated = if (compose.isValid) compose else compose.withValidationError()

        assertFalse(compose.isValid)
        assertEquals(MessageInputState.ERROR, validated.inputState)
    }

    @Test
    fun `TH391_TC11_에러_상태에서_포커스가_빠져도_에러_상태를_유지한다`() {
        val compose = MessageComposeState(body = "짧음", inputState = MessageInputState.ERROR)

        val blurred = compose.withFocusChanged(focused = false)

        assertEquals(MessageInputState.ERROR, blurred.inputState)
    }

    @Test
    fun `TH391_TC12_에러_상태에서_입력창을_터치하면_포커스_상태로_돌아간다`() {
        val compose = MessageComposeState(body = "짧음", inputState = MessageInputState.ERROR)

        val touched = compose.withTouched()

        assertEquals(MessageInputState.FOCUSED, touched.inputState)
    }

    @Test
    fun `TH391_TC13_10자에서_100자_사이면_유효하다`() {
        val min = MessageComposeState(body = "가".repeat(MESSAGE_MIN_LENGTH))
        val max = MessageComposeState(body = "가".repeat(MESSAGE_MAX_LENGTH))

        val results = listOf(min.isValid, max.isValid)

        assertEquals(listOf(true, true), results)
    }

    @Test
    fun `TH391_TC18_nonce_발급_전이거나_실패하면_전송할_수_없다`() {
        val confirm = MessageConfirmState(body = "가".repeat(MESSAGE_MIN_LENGTH), nonce = null)

        val canSend = confirm.canSend

        assertFalse(canSend)
    }

    @Test
    fun `TH391_TC18_nonce가_있으면_전송할_수_있고_전송_중에는_중복_전송하지_않는다`() {
        val confirm = MessageConfirmState(body = "가".repeat(MESSAGE_MIN_LENGTH), nonce = "nonce")

        val sending = confirm.copy(isSending = true)

        assertTrue(confirm.canSend)
        assertFalse(sending.canSend)
    }
}
