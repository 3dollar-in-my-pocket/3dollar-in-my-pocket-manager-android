package app.threedollars.repository

import app.threedollars.domain.repository.AppConfigRepository
import app.threedollars.source.LocalDataSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AppConfigRepositoryImpl @Inject constructor(
    private val localDataSource: LocalDataSource
) : AppConfigRepository {
    override suspend fun saveVersionName(version: String): Flow<Unit> = localDataSource.saveVersionName(version)

    override suspend fun saveApplicationId(applicationId: String): Flow<Unit> = localDataSource.saveApplicationId(applicationId)

    override fun isCouponNewBadgeShown(): Flow<Boolean> = localDataSource.isCouponNewBadgeShown()

    override suspend fun saveCouponNewBadgeShown() = localDataSource.saveCouponNewBadgeShown()

    override fun isCouponTooltipShown(): Flow<Boolean> = localDataSource.isCouponTooltipShown()

    override suspend fun saveCouponTooltipShown() = localDataSource.saveCouponTooltipShown()

    override fun isMessageMainTabTooltipShown(): Flow<Boolean> = localDataSource.isMessageMainTabTooltipShown()

    override suspend fun saveMessageMainTabTooltipShown() = localDataSource.saveMessageMainTabTooltipShown()

    override fun isMessageSubTabTooltipShown(): Flow<Boolean> = localDataSource.isMessageSubTabTooltipShown()

    override suspend fun saveMessageSubTabTooltipShown() = localDataSource.saveMessageSubTabTooltipShown()

    override suspend fun clearMessageTooltipShown() = localDataSource.clearMessageTooltipShown()

    override fun isInstagramPrecheckDismissed(): Flow<Boolean> = localDataSource.isInstagramPrecheckDismissed()

    override suspend fun saveInstagramPrecheckDismissed() = localDataSource.saveInstagramPrecheckDismissed()

    override fun isInstagramConnectedOnDevice(): Flow<Boolean> = localDataSource.isInstagramConnectedOnDevice()

    override suspend fun saveInstagramConnectedOnDevice() = localDataSource.saveInstagramConnectedOnDevice()
}
