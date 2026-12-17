package app.threedollars.domain.usecase

import app.threedollars.domain.repository.AppConfigRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstagramPrecheckUseCaseTest {

    private class FakeAppConfigRepository : AppConfigRepository {
        val precheckDismissed = MutableStateFlow(false)
        val instagramConnected = MutableStateFlow(false)

        override fun isInstagramPrecheckDismissed(): Flow<Boolean> = precheckDismissed
        override suspend fun saveInstagramPrecheckDismissed() {
            precheckDismissed.value = true
        }
        override fun isInstagramConnectedOnDevice(): Flow<Boolean> = instagramConnected
        override suspend fun saveInstagramConnectedOnDevice() {
            instagramConnected.value = true
        }

        override suspend fun saveVersionName(version: String): Flow<Unit> = flowOf(Unit)
        override suspend fun saveApplicationId(applicationId: String): Flow<Unit> = flowOf(Unit)
        override fun isCouponNewBadgeShown(): Flow<Boolean> = flowOf(false)
        override suspend fun saveCouponNewBadgeShown() = Unit
        override fun isCouponTooltipShown(): Flow<Boolean> = flowOf(false)
        override suspend fun saveCouponTooltipShown() = Unit
        override fun isMessageMainTabTooltipShown(): Flow<Boolean> = flowOf(false)
        override suspend fun saveMessageMainTabTooltipShown() = Unit
        override fun isMessageSubTabTooltipShown(): Flow<Boolean> = flowOf(false)
        override suspend fun saveMessageSubTabTooltipShown() = Unit
        override suspend fun clearMessageTooltipShown() = Unit
    }

    private val repository = FakeAppConfigRepository()
    private val useCase = InstagramPrecheckUseCase(repository)

    @Test
    fun `TH1734_TC11_처음_쓰는_기기에서는_연결_전_확인_시트를_건너뛰지_않는다`() = runBlocking {
        assertFalse(useCase.isSkippedOnDevice().first())
    }

    @Test
    fun `TH1734_TC11_다시_보지_않기를_저장하면_그_기기에서는_확인_시트를_건너뛴다`() = runBlocking {
        useCase.markDontShowAgain()

        assertTrue(useCase.isSkippedOnDevice().first())
    }

    @Test
    fun `TH1734_TC11_인스타_연결에_한번이라도_성공한_기기는_확인_시트를_건너뛴다`() = runBlocking {
        useCase.markInstagramConnected()

        assertTrue(useCase.isSkippedOnDevice().first())
    }
}
