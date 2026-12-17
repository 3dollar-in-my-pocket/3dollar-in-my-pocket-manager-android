package app.threedollars.domain.usecase

import app.threedollars.domain.repository.AppConfigRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class InstagramPrecheckUseCase @Inject constructor(
    private val appConfigRepository: AppConfigRepository,
) {
    fun isSkippedOnDevice(): Flow<Boolean> = combine(
        appConfigRepository.isInstagramPrecheckDismissed(),
        appConfigRepository.isInstagramConnectedOnDevice(),
    ) { dismissed, connectedBefore -> dismissed || connectedBefore }

    suspend fun markDontShowAgain() = appConfigRepository.saveInstagramPrecheckDismissed()

    suspend fun markInstagramConnected() = appConfigRepository.saveInstagramConnectedOnDevice()
}
