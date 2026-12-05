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
 * R7: 새 UI 는 Composable 로 만든다. View·위젯·Fragment 를 상속한 클래스를 막는다.
 * XML 레이아웃·ViewBinding 은 `scripts/check-compose-only.sh` 가 막는다. iOS `no_new_uikit_view` 와 같다.
 */
class NoNewAndroidView(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = javaClass.simpleName,
        severity = Severity.Maintainability,
        description = "[R7] 새 UI 는 Composable 로 만든다.",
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
                "[R7] ${klass.name} 이 $superType 를 상속한다. 새 UI 는 Composable 함수로 만든다. " +
                    "고치기: 화면은 XxxRoute → XxxScreen(Composable) + XxxContract + XxxViewModel, 하위 UI 는 components/ 의 Composable 로 옮긴다. " +
                    "다이얼로그는 :common 의 BaseDialog. Compose API 가 없는 SDK 뷰는 상속하지 말고 AndroidView { } 로 감싼다. " +
                    "꼭 필요하면 @Suppress(\"NoNewAndroidView\") // {Compose 로 안 되는 이유}.",
            ),
        )
    }

    private companion object {
        val DEFAULT_FORBIDDEN_SUPER_TYPES = listOf(
            "View", "ViewGroup", "FrameLayout", "LinearLayout", "RelativeLayout", "ConstraintLayout",
            "RecyclerView", "ScrollView", "TextView", "ImageView", "Button", "EditText",
            "AppCompatTextView", "AppCompatImageView", "AppCompatButton", "AppCompatEditText",
            "Fragment", "DialogFragment", "BottomSheetDialogFragment", "BaseFragment",
        )
    }
}
