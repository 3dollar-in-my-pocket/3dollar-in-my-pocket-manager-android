package app.threedollars.domain.usecase

import app.threedollars.common.Resource
import app.threedollars.domain.dto.SnsPlatform
import app.threedollars.domain.repository.SnsLinkRepository
import javax.inject.Inject

class StartSnsLinkUseCase @Inject constructor(
    private val snsLinkRepository: SnsLinkRepository,
) {
    suspend operator fun invoke(storeId: String, platform: SnsPlatform, returnUrl: String): Resource<String> =
        snsLinkRepository.createAuthorization(storeId = storeId, platform = platform, returnUrl = returnUrl)
}
