package com.threedollar.detekt.rules

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtClass

/**
 * R7: 새 화면은 Activity 가 아니라 Compose Navigation 목적지로 만든다. iOS `no_new_view_controller` 와 같다.
 */
class NoNewActivity(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = javaClass.simpleName,
        severity = Severity.Maintainability,
        description = "[R7] 새 화면은 Compose Navigation 목적지로 만든다.",
        debt = Debt.TWENTY_MINS,
    )

    private val forbiddenSuperTypes = valueOrDefault("forbiddenSuperTypes", DEFAULT_FORBIDDEN_SUPER_TYPES)

    override fun visitClass(klass: KtClass) {
        super.visitClass(klass)
        val superType = klass.directSuperTypeNames().firstOrNull { it in forbiddenSuperTypes } ?: return
        report(
            CodeSmell(
                issue,
                Entity.atName(klass),
                "[R7] ${klass.name} 이 $superType 를 상속한다. 새 화면은 Activity 를 만들지 않는다. " +
                    "고치기: feature 모듈에 XxxRoute/XxxScreen Composable 과 navigation/XxxNavigation.kt(RouteModel 목적지)를 만들고 " +
                    ":navigation·:app 의 NavHost 에 연결한다. SDK 가 Activity 를 요구하는 경우만 " +
                    "@Suppress(\"NoNewActivity\") // {사유} 로 예외를 둔다.",
            ),
        )
    }

    private companion object {
        val DEFAULT_FORBIDDEN_SUPER_TYPES = listOf("Activity", "ComponentActivity", "AppCompatActivity", "FragmentActivity")
    }
}
