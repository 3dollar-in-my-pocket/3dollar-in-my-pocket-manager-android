package app.threedollars.manager.feature.storemanagement.components.sns

import app.threedollars.domain.dto.SnsLinkDto
import app.threedollars.domain.dto.SnsLinkStatus
import app.threedollars.domain.dto.SnsPlatform
import app.threedollars.domain.sns.SnsLinkCallback
import app.threedollars.domain.sns.SnsLinkFailure

internal data class SnsLinkState(
    val storeId: String = "",
    val links: List<SnsLinkDto> = listOf(),
    val isLoaded: Boolean = false,
    val isProcessing: Boolean = false,
    val isAwaitingAuthorization: Boolean = false,
    val disconnectTarget: SnsLinkDto? = null,
    val proGuideStep: SnsProGuideStep? = null,
    val isPrecheckDontShowAgainChecked: Boolean = false,
    val isInstagramPrecheckSkippedOnDevice: Boolean = false,
) {
    val platformGroups: List<SnsPlatformGroup>
        get() = SnsPlatform.entries.map { platform ->
            SnsPlatformGroup(platform = platform, links = links.filter { it.platform == platform })
        }

    val expiredPlatforms: List<SnsPlatform>
        get() = links.filter { it.status == SnsLinkStatus.EXPIRED }.map { it.platform }.distinct()

    fun withLink(link: SnsLinkDto): SnsLinkState {
        val replaced = links.map { if (it.snsLinkId == link.snsLinkId) link else it }
        return copy(links = if (links.any { it.snsLinkId == link.snsLinkId }) replaced else links + link)
    }

    fun withoutLink(snsLinkId: String): SnsLinkState = copy(links = links.filterNot { it.snsLinkId == snsLinkId })

    fun needsInstagramPrecheck(platform: SnsPlatform): Boolean =
        platform == SnsPlatform.INSTAGRAM &&
            !isInstagramPrecheckSkippedOnDevice &&
            links.none { it.platform == SnsPlatform.INSTAGRAM }

    val shouldRememberPrecheckDismissal: Boolean
        get() = proGuideStep == SnsProGuideStep.PRECHECK && isPrecheckDontShowAgainChecked

    fun withProGuide(step: SnsProGuideStep?): SnsLinkState = copy(
        proGuideStep = step,
        isPrecheckDontShowAgainChecked = isPrecheckDontShowAgainChecked && step == SnsProGuideStep.PRECHECK,
    )
}

internal enum class SnsProGuideStep {
    PRECHECK,
    GUIDE,
    FAILED,
}

internal data class SnsPlatformGroup(
    val platform: SnsPlatform,
    val links: List<SnsLinkDto>,
)

internal enum class SnsLinkNotice {
    CONNECTED,
    DISCONNECTED,
    CANCELED,
    EXPIRED_REQUEST,
    FAILED,
}

internal sealed interface SnsLinkEffect {
    data class OpenAuthorization(val authorizeUrl: String) : SnsLinkEffect

    data class ShowNotice(val notice: SnsLinkNotice, val platform: SnsPlatform) : SnsLinkEffect

    data class ShowServerMessage(val message: String?) : SnsLinkEffect
}

internal val SnsLinkCallback.Failed.needsProfessionalAccountGuide: Boolean
    get() = platform == SnsPlatform.INSTAGRAM && failure == SnsLinkFailure.FAILED
