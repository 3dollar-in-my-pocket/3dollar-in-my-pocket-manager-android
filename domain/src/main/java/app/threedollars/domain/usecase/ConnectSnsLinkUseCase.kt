package app.threedollars.domain.usecase

import app.threedollars.common.Resource
import app.threedollars.domain.dto.SnsLinkDto
import app.threedollars.domain.dto.SnsPlatform
import app.threedollars.domain.repository.SnsLinkRepository
import javax.inject.Inject

class ConnectSnsLinkUseCase @Inject constructor(
    private val snsLinkRepository: SnsLinkRepository,
) {
    suspend operator fun invoke(storeId: String, platform: SnsPlatform, state: String, handoff: String): Resource<SnsLinkDto?> =
        snsLinkRepository.connect(storeId = storeId, platform = platform, state = state, handoff = handoff)
}
