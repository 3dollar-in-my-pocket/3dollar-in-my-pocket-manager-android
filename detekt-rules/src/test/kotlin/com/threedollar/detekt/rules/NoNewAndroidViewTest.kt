package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class NoNewAndroidViewTest {
    private val rule = NoNewAndroidView()

    @Test
    fun `View 와 Fragment 상속을 잡는다`() {
        val code = """
            class BadgeView(context: Context) : FrameLayout(context)
            class HomeFragment : androidx.fragment.app.Fragment()
        """.trimIndent()
        assertEquals(2, rule.lint(code).size)
    }

    @Test
    fun `Composable 과 일반 클래스는 통과한다`() {
        val code = """
            @Composable
            fun Badge() = Unit
            class HomeViewModel : BaseViewModel()
        """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }
}
