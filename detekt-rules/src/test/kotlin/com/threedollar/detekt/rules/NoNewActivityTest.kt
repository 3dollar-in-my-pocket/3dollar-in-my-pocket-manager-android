package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class NoNewActivityTest {
    private val rule = NoNewActivity()

    @Test
    fun `Activity 상속을 잡는다`() {
        val code = """
            class CouponActivity : ComponentActivity()
            class LegacyActivity : androidx.appcompat.app.AppCompatActivity()
        """.trimIndent()
        assertEquals(2, rule.lint(code).size)
    }

    @Test
    fun `Activity 가 아니면 통과한다`() {
        assertEquals(0, rule.lint("class CouponViewModel : BaseViewModel()").size)
    }
}
