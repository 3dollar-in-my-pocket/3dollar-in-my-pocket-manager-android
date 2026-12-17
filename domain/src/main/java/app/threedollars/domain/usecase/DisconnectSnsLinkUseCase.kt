package app.threedollars.domain.usecase

import app.threedollars.common.Resource
import app.threedollars.domain.repository.SnsLinkRepository
import javax.inject.Inject

class DisconnectSnsLinkUseCase @Inject constructor(
    private val snsLinkRepository: SnsLinkRepository,
) {
    suspend operator fun invoke(storeId: String, snsLinkId: String): Resource<String> =
        snsLinkRepository.disconnect(storeId = storeId, snsLinkId = snsLinkId)
}
