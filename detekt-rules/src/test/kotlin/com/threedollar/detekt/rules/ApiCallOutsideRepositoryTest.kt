package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class ApiCallOutsideRepositoryTest {
    private val rule = ApiCallOutsideRepository()

    @Test
    fun `ViewModel 에서 네트워크 import 를 잡는다`() {
        val code = """
            package app.threedollars.manager.sign.viewmodel
            import app.threedollars.network.NetworkService
            class LoginViewModel(private val api: NetworkService)
        """.trimIndent()
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `feature 패키지의 Composable 파일도 잡는다`() {
        val code = """
            package app.threedollars.manager.feature.home
            import app.threedollars.data.response.BossStoreResponse
            fun screen(store: BossStoreResponse) = Unit
        """.trimIndent()
        assertEquals(1, rule.lint(code).size)
    }

    @Test
    fun `데이터 계층은 허용한다`() {
        val code = """
            package app.threedollars.repository
            import app.threedollars.network.NetworkService
            class BossStoreRepositoryImpl(private val api: NetworkService)
        """.trimIndent()
        assertEquals(0, rule.lint(code).size)
    }
}
