package app.threedollars.domain.usecase

import app.threedollars.common.Resource
import app.threedollars.domain.dto.SnsLinkDto
import app.threedollars.domain.repository.SnsLinkRepository
import javax.inject.Inject

class GetSnsLinksUseCase @Inject constructor(
    private val snsLinkRepository: SnsLinkRepository,
) {
    suspend operator fun invoke(storeId: String): Resource<List<SnsLinkDto>> = snsLinkRepository.getSnsLinks(storeId)
}
